package com.bookworm.mapper;

import com.bookworm.dto.Address;
import com.bookworm.dto.OrderItemResponse;
import com.bookworm.dto.OrderResponse;
import com.bookworm.dto.PricingResponse;
import com.bookworm.entity.Order;
import com.bookworm.entity.OrderItem;
import com.bookworm.entity.ShippingAddress;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "pricing", expression = "java(toPricing(order))")
    OrderResponse toResponse(Order order);

    @Mapping(target = "bookId", source = "book.id")
    OrderItemResponse toItem(OrderItem item);

    PricingResponse toPricing(Order order);

    Address toAddress(ShippingAddress address);

    ShippingAddress toEntity(Address address);
}
