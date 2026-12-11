package com.bookworm.mapper;

import com.bookworm.dto.ReviewResponse;
import com.bookworm.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(target = "bookId", source = "book.id")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "reviewerName", source = "user.fullName")
    ReviewResponse toResponse(Review review);
}
