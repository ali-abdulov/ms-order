package com.ali.msorder.dto;

import com.ali.msorder.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDto {

    private Long id;
    private String customerName;
    private String pickupAddress;
    private String deliveryAddress;
    private Long courierId;
    private BigDecimal price;
    private OrderStatus status;
    private LocalDateTime createdAt;
}