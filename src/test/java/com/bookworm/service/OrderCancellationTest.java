package com.bookworm.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bookworm.entity.Book;
import com.bookworm.entity.BookFormat;
import com.bookworm.entity.Order;
import com.bookworm.entity.OrderItem;
import com.bookworm.entity.OrderStatus;
import com.bookworm.entity.User;
import com.bookworm.exception.BusinessException;
import com.bookworm.exception.ErrorCode;
import com.bookworm.mapper.OrderMapper;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.CartRepository;
import com.bookworm.repository.OrderRepository;
import com.bookworm.service.impl.OrderServiceImpl;
import com.bookworm.service.support.PricingCalculator;
import com.bookworm.service.support.UserLoader;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderCancellationTest {

    private static final Instant NOW = Instant.parse("2026-06-10T12:00:00Z");
    private static final long USER_ID = 7L;
    private static final long ORDER_ID = 100L;

    @Mock OrderRepository orderRepository;
    @Mock CartRepository cartRepository;
    @Mock BookRepository bookRepository;
    @Mock UserLoader userLoader;
    @Mock OrderMapper orderMapper;
    @Mock PricingCalculator pricingCalculator;
    @Mock PaymentService paymentService;
    @Mock CartService cartService;

    private OrderServiceImpl service;
    private Book book;
    private User user;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        service = new OrderServiceImpl(orderRepository, cartRepository, bookRepository, userLoader, orderMapper,
                pricingCalculator, paymentService, cartService, clock);

        book = new Book();
        book.setId(1L);
        book.setFormat(BookFormat.PAPERBACK);
        book.setStockQuantity(5);

        user = new User();
        user.setId(USER_ID);
        user.setGiftPoints(20);

        when(bookRepository.lockAllByIdIn(any())).thenReturn(List.of(book));
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void cancelsPendingOrderWithinWindowAndRestocksAndReversesPoints() {
        Order order = order(OrderStatus.CONFIRMED, Duration.ofHours(47).plusMinutes(59));
        order.setPointsRedeemed(30);
        order.setPointsEarned(9);
        when(orderRepository.findForUpdate(ORDER_ID, USER_ID)).thenReturn(Optional.of(order));

        service.cancelOrder(USER_ID, ORDER_ID);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.getCancelledAt()).isEqualTo(NOW);
        assertThat(book.getStockQuantity()).isEqualTo(5 + 2);          // 2 units returned
        assertThat(user.getGiftPoints()).isEqualTo(20 + 30 - 9);       // redeemed back, earned taken
        verify(paymentService).refundSuccessfulPayments(order);
    }

    @Test
    void allowsCancellationExactlyAtFortyEightHours() {
        Order order = order(OrderStatus.PENDING, Duration.ofHours(48));
        when(orderRepository.findForUpdate(ORDER_ID, USER_ID)).thenReturn(Optional.of(order));

        service.cancelOrder(USER_ID, ORDER_ID);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void rejectsCancellationOneSecondPastFortyEightHours() {
        Order order = order(OrderStatus.PENDING, Duration.ofHours(48).plusSeconds(1));
        when(orderRepository.findForUpdate(ORDER_ID, USER_ID)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.cancelOrder(USER_ID, ORDER_ID))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.CANCELLATION_WINDOW_EXPIRED));
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(paymentService, never()).refundSuccessfulPayments(any());
    }

    @Test
    void rejectsShippedAndDeliveredOrdersEvenInsideWindow() {
        for (OrderStatus status : List.of(OrderStatus.SHIPPED, OrderStatus.DELIVERED, OrderStatus.CANCELLED)) {
            Order order = order(status, Duration.ofHours(1));
            when(orderRepository.findForUpdate(ORDER_ID, USER_ID)).thenReturn(Optional.of(order));

            assertThatThrownBy(() -> service.cancelOrder(USER_ID, ORDER_ID))
                    .isInstanceOfSatisfying(BusinessException.class,
                            e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.ORDER_NOT_CANCELLABLE));
            assertThat(order.getStatus()).isEqualTo(status);
        }
    }

    @Test
    void unknownOrderIsNotFound() {
        when(orderRepository.findForUpdate(ORDER_ID, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancelOrder(USER_ID, ORDER_ID))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.NOT_FOUND));
    }

    private Order order(OrderStatus status, Duration age) {
        Order order = new Order();
        order.setId(ORDER_ID);
        order.setUser(user);
        order.setStatus(status);
        order.setCreatedAt(NOW.minus(age));
        OrderItem item = new OrderItem();
        item.setBook(book);
        item.setQuantity(2);
        item.setUnitPrice(BigDecimal.TEN);
        item.setLineTotal(BigDecimal.valueOf(20));
        order.addItem(item);
        return order;
    }
}
