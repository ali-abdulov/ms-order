package com.ali.msorder.mapper;

import com.ali.msorder.dto.CreateOrderRequest;
import com.ali.msorder.dto.OrderResponseDto;
import com.ali.msorder.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", constant = "ASSIGNED")
    Order toEntity(CreateOrderRequest request, Long courierId, BigDecimal price);

    OrderResponseDto toDto(Order order);
}