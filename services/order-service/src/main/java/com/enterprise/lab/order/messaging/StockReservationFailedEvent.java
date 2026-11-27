package com.enterprise.lab.order.messaging;

public record StockReservationFailedEvent(Long orderId, String orderNumber, String reason) {
}
