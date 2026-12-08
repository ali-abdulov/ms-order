package com.ali.msorder.service;

import com.ali.msorder.client.CourierClient;
import com.ali.msorder.dto.CourierResponseDto;
import com.ali.msorder.dto.CreateOrderRequest;
import com.ali.msorder.dto.OrderResponseDto;
import com.ali.msorder.entity.Order;
import com.ali.msorder.enums.OrderStatus;
import com.ali.msorder.mapper.OrderMapper;
import com.ali.msorder.messaging.OrderEventProducer;
import com.ali.msorder.messaging.event.OrderAssignedEvent;
import com.ali.msorder.messaging.event.OrderCreatedEvent;
import com.ali.msorder.messaging.event.OrderDeliveredEvent;
import com.ali.msorder.repository.OrderRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.ali.msorder.constant.ExceptionMessages.INVALID_ORDER_STATUS_TRANSITION;
import static com.ali.msorder.constant.ExceptionMessages.NO_AVAILABLE_COURIER;
import static com.ali.msorder.constant.ExceptionMessages.ORDER_NOT_FOUND;
import static com.ali.msorder.enums.OrderStatus.ASSIGNED;
import static com.ali.msorder.enums.OrderStatus.DELIVERED;
import static com.ali.msorder.enums.OrderStatus.PICKED_UP;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final BigDecimal BASE_FEE = BigDecimal.valueOf(3.00);
    private static final BigDecimal PER_KM_RATE = BigDecimal.valueOf(0.80);

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final CourierClient courierClient;
    private final OrderEventProducer orderEventProducer;

    @Transactional
    public OrderResponseDto createOrder(CreateOrderRequest request) {
        CourierResponseDto courier = findAvailableCourier();
        BigDecimal price = calculateDeliveryFee(request.getDistanceKm());

        Order order = orderMapper.toEntity(request, courier.getId(), price);
        Order savedOrder = orderRepository.save(order);

        orderEventProducer.publishOrderCreated(OrderCreatedEvent.builder()
                .orderId(savedOrder.getId())
                .courierId(savedOrder.getCourierId())
                .price(savedOrder.getPrice())
                .build());

        orderEventProducer.publishOrderAssigned(OrderAssignedEvent.builder()
                .orderId(String.valueOf(savedOrder.getId()))
                .courierId(String.valueOf(savedOrder.getCourierId()))
                .build());

        return orderMapper.toDto(savedOrder);
    }

    public OrderResponseDto findOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(ORDER_NOT_FOUND));

        return orderMapper.toDto(order);
    }

    public Page<OrderResponseDto> findAllOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(orderMapper::toDto);
    }

    @Transactional
    public OrderResponseDto pickUpOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(ORDER_NOT_FOUND));

        if (order.getStatus() != ASSIGNED) {
            throw new IllegalStateException(INVALID_ORDER_STATUS_TRANSITION);
        }

        order.setStatus(PICKED_UP);
        return orderMapper.toDto(order);
    }

    @Transactional
    public OrderResponseDto deliverOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(ORDER_NOT_FOUND));

        if (order.getStatus() != PICKED_UP) {
            throw new IllegalStateException(INVALID_ORDER_STATUS_TRANSITION);
        }

        order.setStatus(DELIVERED);

        orderEventProducer.publishOrderDelivered(OrderDeliveredEvent.builder()
                .orderId(String.valueOf(order.getId()))
                .courierId(String.valueOf(order.getCourierId()))
                .build());

        return orderMapper.toDto(order);
    }

    private CourierResponseDto findAvailableCourier() {
        try {
            CourierResponseDto courier = courierClient.getFirstAvailableCourier();
            if (courier == null || courier.getId() == null) {
                throw new IllegalStateException(NO_AVAILABLE_COURIER);
            }
            return courier;
        } catch (FeignException ex) {
            throw new IllegalStateException(NO_AVAILABLE_COURIER);
        }
    }

    private BigDecimal calculateDeliveryFee(Double distanceKm) {
        return BASE_FEE.add(PER_KM_RATE.multiply(BigDecimal.valueOf(distanceKm)))
                .setScale(2, RoundingMode.HALF_UP);
    }
}