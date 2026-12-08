package com.ali.msorder.messaging;

import com.ali.msorder.messaging.event.OrderAssignedEvent;
import com.ali.msorder.messaging.event.OrderCreatedEvent;
import com.ali.msorder.messaging.event.OrderDeliveredEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import static com.ali.msorder.constant.RabbitConstants.ORDER_ASSIGNED_ROUTING_KEY;
import static com.ali.msorder.constant.RabbitConstants.ORDER_CREATED_ROUTING_KEY;
import static com.ali.msorder.constant.RabbitConstants.ORDER_DELIVERED_ROUTING_KEY;
import static com.ali.msorder.constant.RabbitConstants.ORDER_EXCHANGE;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publishOrderCreated(OrderCreatedEvent event) {
        log.info("Publishing ORDER_CREATED event for orderId: {}", event.getOrderId());
        rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ORDER_CREATED_ROUTING_KEY, event);
    }

    public void publishOrderAssigned(OrderAssignedEvent event) {
        log.info("Publishing ORDER_ASSIGNED event for orderId: {}, courierId: {}",
                event.getOrderId(), event.getCourierId());
        rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ORDER_ASSIGNED_ROUTING_KEY, event);
    }

    public void publishOrderDelivered(OrderDeliveredEvent event) {
        log.info("Publishing ORDER_DELIVERED event for orderId: {}, courierId: {}",
                event.getOrderId(), event.getCourierId());
        rabbitTemplate.convertAndSend(ORDER_EXCHANGE, ORDER_DELIVERED_ROUTING_KEY, event);
    }
}