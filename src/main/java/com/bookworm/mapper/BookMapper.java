package com.bookworm.mapper;

import com.bookworm.dto.AuthorResponse;
import com.bookworm.dto.BookDetailResponse;
import com.bookworm.dto.BookSummaryResponse;
import com.bookworm.dto.CategoryResponse;
import com.bookworm.entity.Author;
import com.bookworm.entity.Book;
import com.bookworm.entity.Category;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BookMapper {

    BookSummaryResponse toSummary(Book book);

    List<BookSummaryResponse> toSummaries(List<Book> books);

    BookDetailResponse toDetail(Book book);

    AuthorResponse toAuthor(Author author);

    CategoryResponse toCategory(Category category);

    List<CategoryResponse> toCategories(List<Category> categories);
}
