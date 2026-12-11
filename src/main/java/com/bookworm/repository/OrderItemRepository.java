package com.bookworm.repository;

import com.bookworm.entity.OrderItem;
import com.bookworm.entity.OrderStatus;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /** Book ids ranked by units sold since {@code since} in orders whose status is not {@code excluded}. */
    @Query("""
            select oi.book.id from OrderItem oi
            where oi.order.status <> :excluded and oi.order.createdAt >= :since
            group by oi.book.id
            order by sum(oi.quantity) desc, oi.book.id asc
            """)
    List<Long> findBestsellerBookIds(@Param("since") Instant since,
                                     @Param("excluded") OrderStatus excluded,
                                     Pageable pageable);

    @Query("""
            select distinct oi.book.id from OrderItem oi
            where oi.order.user.id = :userId and oi.order.status <> :excluded
            """)
    List<Long> findPurchasedBookIds(@Param("userId") Long userId, @Param("excluded") OrderStatus excluded);

    @Query("""
            select distinct c.id from OrderItem oi join oi.book b join b.categories c
            where oi.order.user.id = :userId and oi.order.status <> :excluded
            """)
    List<Long> findPurchasedCategoryIds(@Param("userId") Long userId, @Param("excluded") OrderStatus excluded);
}
