package com.bookworm.service.impl;

import com.bookworm.dto.CartResponse;
import com.bookworm.dto.CheckoutRequest;
import com.bookworm.dto.OrderResponse;
import com.bookworm.dto.PageResponse;
import com.bookworm.dto.PricingResponse;
import com.bookworm.entity.Book;
import com.bookworm.entity.Cart;
import com.bookworm.entity.CartItem;
import com.bookworm.entity.Order;
import com.bookworm.entity.OrderItem;
import com.bookworm.entity.OrderStatus;
import com.bookworm.entity.User;
import com.bookworm.exception.BusinessException;
import com.bookworm.exception.ErrorCode;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.mapper.OrderMapper;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.CartRepository;
import com.bookworm.repository.OrderRepository;
import com.bookworm.service.CartService;
import com.bookworm.service.OrderService;
import com.bookworm.service.PaymentService;
import com.bookworm.service.support.PricingCalculator;
import com.bookworm.service.support.UserLoader;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter ORDER_DATE = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final UserLoader userLoader;
    private final OrderMapper orderMapper;
    private final PricingCalculator pricingCalculator;
    private final PaymentService paymentService;
    private final CartService cartService;
    private final Clock clock;

    @Override
    public OrderResponse placeOrder(Long userId, CheckoutRequest request) {
        User user = userLoader.require(userId);
        Cart cart = cartRepository.findByUserId(userId)
                .filter(c -> !c.getItems().isEmpty())
                .orElseThrow(() -> new BusinessException(ErrorCode.EMPTY_CART, "Your cart is empty."));

        // Lock first (ascending ids => no deadlocks) so stock checks use the committed, current values.
        Map<Long, Book> books = lockBooks(cart.getItems().stream().map(i -> i.getBook().getId()).toList());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem line : cart.getItems()) {
            Book book = books.get(line.getBook().getId());
            if (line.getQuantity() > book.availableQuantity()) {
                throw new BusinessException(ErrorCode.OUT_OF_STOCK,
                        "Only " + book.availableQuantity() + " copies of '" + book.getTitle() + "' are available.");
            }
            subtotal = subtotal.add(book.getPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
        }

        int pointsToRedeem = request.pointsToRedeem() == null ? 0 : request.pointsToRedeem();
        PricingResponse pricing = pricingCalculator.calculate(
                subtotal, request.couponCode(), pointsToRedeem, user.getGiftPoints());

        Order order = new Order();
        order.setOrderNumber(newOrderNumber());
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setSubtotal(pricing.subtotal());
        order.setCouponCode(pricing.couponCode());
        order.setCouponDiscount(pricing.couponDiscount());
        order.setPointsRedeemed(pricing.pointsRedeemed());
        order.setPointsDiscount(pricing.pointsDiscount());
        order.setTaxAmount(pricing.taxAmount());
        order.setTotal(pricing.total());
        order.setShippingAddress(orderMapper.toEntity(request.shippingAddress()));

        for (CartItem line : cart.getItems()) {
            Book book = books.get(line.getBook().getId());
            OrderItem item = new OrderItem();
            item.setBook(book);
            item.setTitle(book.getTitle());
            item.setQuantity(line.getQuantity());
            item.setUnitPrice(book.getPrice());
            item.setLineTotal(book.getPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
            order.addItem(item);
            book.reserve(line.getQuantity());
        }

        user.setGiftPoints(user.getGiftPoints() - pricing.pointsRedeemed());
        cart.getItems().clear();

        return orderMapper.toResponse(orderRepository.saveAndFlush(order));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> listOrders(Long userId, OrderStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        var result = status == null
                ? orderRepository.findByUserId(userId, pageable)
                : orderRepository.findByUserIdAndStatus(userId, status, pageable);
        return PageResponse.from(result, orderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long userId, Long orderId) {
        return orderMapper.toResponse(requireOwnedOrder(userId, orderId));
    }

    @Override
    public OrderResponse cancelOrder(Long userId, Long orderId) {
        // Lock the order row so a concurrent payment / second cancel cannot interleave.
        Order order = orderRepository.findForUpdate(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));

        String blocked = switch (order.getStatus()) {
            case PENDING, CONFIRMED -> null;
            case SHIPPED, DELIVERED -> "A " + order.getStatus().name().toLowerCase(Locale.ROOT)
                    + " order can no longer be cancelled.";
            case CANCELLED -> "The order is already cancelled.";
        };
        if (blocked != null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_CANCELLABLE, blocked);
        }

        // Exact comparison: 48h00m01s is already outside the window (toHours() would truncate and let it pass).
        Instant now = clock.instant();
        if (Duration.between(order.getCreatedAt(), now).compareTo(Order.CANCELLATION_WINDOW) > 0) {
            throw new BusinessException(ErrorCode.CANCELLATION_WINDOW_EXPIRED,
                    "Orders can only be cancelled within 48 hours of placement (until "
                            + order.getCancellableUntil() + ").");
        }

        Map<Long, Book> books = lockBooks(order.getItems().stream().map(i -> i.getBook().getId()).toList());
        order.getItems().forEach(item -> books.get(item.getBook().getId()).restock(item.getQuantity()));

        paymentService.refundSuccessfulPayments(order);

        // Reverse gift points: give back what was redeemed, take back what was earned (never below zero).
        User user = order.getUser();
        user.setGiftPoints(Math.max(0, user.getGiftPoints() + order.getPointsRedeemed() - order.getPointsEarned()));

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(now);
        return orderMapper.toResponse(orderRepository.saveAndFlush(order));
    }

    @Override
    public CartResponse buyAgain(Long userId, Long orderId) {
        Order order = requireOwnedOrder(userId, orderId);
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        order.getItems().forEach(i -> quantities.merge(i.getBook().getId(), i.getQuantity(), Integer::sum));
        return cartService.mergeItems(userId, quantities);
    }

    // ---------------------------------------------------------------- helpers

    private Order requireOwnedOrder(Long userId, Long orderId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
    }

    private Map<Long, Book> lockBooks(Collection<Long> bookIds) {
        List<Book> locked = bookRepository.lockAllByIdIn(bookIds);
        return locked.stream().collect(Collectors.toMap(Book::getId, Function.identity()));
    }

    private String newOrderNumber() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
        return "BW-" + ORDER_DATE.format(clock.instant()) + "-" + suffix;
    }
}
