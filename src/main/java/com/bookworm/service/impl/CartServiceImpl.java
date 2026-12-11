package com.bookworm.service.impl;

import com.bookworm.dto.CartItemRequest;
import com.bookworm.dto.CartItemUpdateRequest;
import com.bookworm.dto.CartResponse;
import com.bookworm.entity.Book;
import com.bookworm.entity.Cart;
import com.bookworm.entity.CartItem;
import com.bookworm.entity.User;
import com.bookworm.exception.BusinessException;
import com.bookworm.exception.ErrorCode;
import com.bookworm.exception.ResourceNotFoundException;
import com.bookworm.mapper.CartMapper;
import com.bookworm.repository.BookRepository;
import com.bookworm.repository.CartRepository;
import com.bookworm.service.CartService;
import com.bookworm.service.support.PricingCalculator;
import com.bookworm.service.support.UserLoader;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CartServiceImpl implements CartService {

    public static final int MAX_LINE_QUANTITY = 10;

    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final UserLoader userLoader;
    private final CartMapper cartMapper;
    private final PricingCalculator pricingCalculator;

    @Override
    public CartResponse getCart(Long userId, String couponCode, int pointsToRedeem) {
        User user = userLoader.require(userId);
        return toResponse(getOrCreateCart(user), user, couponCode, pointsToRedeem);
    }

    @Override
    public CartResponse addItem(Long userId, CartItemRequest request) {
        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book", request.bookId()));
        User user = userLoader.require(userId);
        Cart cart = getOrCreateCart(user);

        Optional<CartItem> existing = findLine(cart, book.getId());
        int quantity = request.quantity() + existing.map(CartItem::getQuantity).orElse(0);
        ensureQuantityAllowed(book, quantity);

        if (existing.isPresent()) {
            existing.get().setQuantity(quantity);
        } else {
            CartItem line = new CartItem();
            line.setBook(book);
            line.setQuantity(quantity);
            cart.addItem(line);
        }
        cartRepository.saveAndFlush(cart);
        return toResponse(cart, user, null, 0);
    }

    @Override
    public CartResponse updateItem(Long userId, Long itemId, CartItemUpdateRequest request) {
        User user = userLoader.require(userId);
        Cart cart = getOrCreateCart(user);
        CartItem line = cart.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", itemId));
        ensureQuantityAllowed(line.getBook(), request.quantity());
        line.setQuantity(request.quantity());
        cartRepository.saveAndFlush(cart);
        return toResponse(cart, user, null, 0);
    }

    @Override
    public CartResponse removeItem(Long userId, Long itemId) {
        User user = userLoader.require(userId);
        Cart cart = getOrCreateCart(user);
        boolean removed = cart.getItems().removeIf(i -> i.getId().equals(itemId));
        if (!removed) {
            throw new ResourceNotFoundException("Cart item", itemId);
        }
        cartRepository.saveAndFlush(cart);
        return toResponse(cart, user, null, 0);
    }

    @Override
    public void clear(Long userId) {
        cartRepository.findByUserId(userId).ifPresent(cart -> {
            cart.getItems().clear();
            cartRepository.saveAndFlush(cart);
        });
    }

    @Override
    public CartResponse mergeItems(Long userId, Map<Long, Integer> quantitiesByBookId) {
        User user = userLoader.require(userId);
        Cart cart = getOrCreateCart(user);
        Map<Long, Book> books = bookRepository.findAllById(quantitiesByBookId.keySet()).stream()
                .collect(Collectors.toMap(Book::getId, Function.identity()));

        quantitiesByBookId.forEach((bookId, wanted) -> {
            Book book = books.get(bookId);
            if (book == null) {
                return;
            }
            Optional<CartItem> existing = findLine(cart, bookId);
            int current = existing.map(CartItem::getQuantity).orElse(0);
            int target = Math.min(Math.min(current + wanted, MAX_LINE_QUANTITY), book.availableQuantity());
            if (target <= current) {
                return; // sold out, or already at the cap
            }
            if (existing.isPresent()) {
                existing.get().setQuantity(target);
            } else {
                CartItem line = new CartItem();
                line.setBook(book);
                line.setQuantity(target);
                cart.addItem(line);
            }
        });
        cartRepository.saveAndFlush(cart);
        return toResponse(cart, user, null, 0);
    }

    // ---------------------------------------------------------------- helpers

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUserId(user.getId()).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.saveAndFlush(cart);
        });
    }

    private static Optional<CartItem> findLine(Cart cart, Long bookId) {
        return cart.getItems().stream().filter(i -> i.getBook().getId().equals(bookId)).findFirst();
    }

    private static void ensureQuantityAllowed(Book book, int quantity) {
        if (quantity > MAX_LINE_QUANTITY) {
            throw new BusinessException(ErrorCode.QUANTITY_LIMIT_EXCEEDED,
                    "At most " + MAX_LINE_QUANTITY + " copies of a book can be in the cart.");
        }
        if (quantity > book.availableQuantity()) {
            throw new BusinessException(ErrorCode.OUT_OF_STOCK,
                    "Only " + book.availableQuantity() + " copies of '" + book.getTitle() + "' are available.");
        }
    }

    private CartResponse toResponse(Cart cart, User user, String couponCode, int pointsToRedeem) {
        BigDecimal subtotal = cart.getItems().stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(
                cart.getId(),
                cartMapper.toItems(cart.getItems()),
                pricingCalculator.calculate(subtotal, couponCode, pointsToRedeem, user.getGiftPoints()));
    }
}
