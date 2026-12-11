package com.bookworm.mapper;

import com.bookworm.dto.UserResponse;
import com.bookworm.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);
}
