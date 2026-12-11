package com.bookworm.mapper;

import com.bookworm.dto.CartItemResponse;
import com.bookworm.entity.CartItem;
import java.util.List;
import org.mapstruct.Mapper;

/** Cart totals are produced by the pricing calculator; only the lines are mapped here. */
@Mapper(componentModel = "spring", uses = BookMapper.class)
public interface CartMapper {

    CartItemResponse toItem(CartItem item);

    List<CartItemResponse> toItems(List<CartItem> items);
}
