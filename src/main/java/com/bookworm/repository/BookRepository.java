package com.bookworm.repository;

import com.bookworm.entity.Book;
import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {

    /** Row-locks the books (ascending id order avoids deadlocks) for stock reservation / restocking. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id in :ids order by b.id")
    List<Book> lockAllByIdIn(@Param("ids") Collection<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") Long id);

    List<Book> findAllByPublishedDateLessThanEqualOrderByPublishedDateDescIdDesc(LocalDate today, Pageable pageable);

    /** Top rated books that are not in {@code excludedIds} (callers pass a sentinel id when nothing is excluded). */
    @Query("""
            select b from Book b
            where b.id not in :excludedIds
            order by b.averageRating desc, b.ratingCount desc, b.id asc
            """)
    List<Book> findTopRatedExcluding(@Param("excludedIds") Collection<Long> excludedIds, Pageable pageable);

    /** Books sharing at least one category with the given ones, best rated first. */
    @Query("""
            select b from Book b
            where b.id in (select b2.id from Book b2 join b2.categories c where c.id in :categoryIds)
              and b.id not in :excludedIds
            order by b.averageRating desc, b.ratingCount desc, b.id asc
            """)
    List<Book> findInCategoriesExcluding(@Param("categoryIds") Collection<Long> categoryIds,
                                         @Param("excludedIds") Collection<Long> excludedIds,
                                         Pageable pageable);
}
