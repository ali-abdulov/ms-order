package com.ali.msorder.constant;

public final class RabbitConstants {

    private RabbitConstants() {
    }

    public static final String ORDER_EXCHANGE = "order.exchange";

    public static final String ORDER_CREATED_ROUTING_KEY = "order.created";
    public static final String ORDER_ASSIGNED_ROUTING_KEY = "order.assigned";
    public static final String ORDER_DELIVERED_ROUTING_KEY = "order.delivered";
}