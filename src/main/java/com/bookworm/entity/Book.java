package com.bookworm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "books", indexes = {
        @Index(name = "idx_books_price", columnList = "price"),
        @Index(name = "idx_books_published_date", columnList = "published_date DESC, id DESC"),
        @Index(name = "idx_books_rating", columnList = "average_rating DESC, rating_count DESC"),
        @Index(name = "idx_books_format", columnList = "format")
})
@Getter
@Setter
@NoArgsConstructor
public class Book extends BaseEntity {

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 20)
    private String isbn;

    @Column(columnDefinition = "text")
    private String description;

    @Column(length = 150)
    private String publisher;

    @Column(name = "published_date", nullable = false)
    private LocalDate publishedDate;

    @Column(name = "page_count")
    private Integer pageCount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookFormat format;

    @Column(nullable = false, length = 50)
    private String language;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @Column(name = "cover_image_url", length = 500)
    private String coverImageUrl;

    @Column(name = "average_rating", nullable = false, precision = 3, scale = 2)
    private BigDecimal averageRating = BigDecimal.ZERO;

    @Column(name = "rating_count", nullable = false)
    private int ratingCount;

    @Version
    private Long version;

    @ManyToMany
    @JoinTable(name = "book_authors",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "author_id"))
    @OrderBy("name ASC")
    private Set<Author> authors = new LinkedHashSet<>();

    @ManyToMany
    @JoinTable(name = "book_categories",
            joinColumns = @JoinColumn(name = "book_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"))
    @OrderBy("name ASC")
    private Set<Category> categories = new LinkedHashSet<>();

    /** E-books are digital: they have no physical stock to deplete. */
    public boolean isDigital() {
        return format == BookFormat.EBOOK;
    }

    /** Derived (not persisted – the entity uses field access). */
    public boolean isInStock() {
        return isDigital() || stockQuantity > 0;
    }

    /** Units that can currently be sold. */
    public int availableQuantity() {
        return isDigital() ? Integer.MAX_VALUE : stockQuantity;
    }

    /** Removes units from stock; callers must have verified {@link #availableQuantity()} first. */
    public void reserve(int quantity) {
        if (!isDigital()) {
            stockQuantity -= quantity;
        }
    }

    public void restock(int quantity) {
        if (!isDigital()) {
            stockQuantity += quantity;
        }
    }
}
