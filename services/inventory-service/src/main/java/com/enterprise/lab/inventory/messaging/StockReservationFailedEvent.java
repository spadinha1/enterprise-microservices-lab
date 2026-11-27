package com.enterprise.lab.inventory.messaging;

public record StockReservationFailedEvent(Long orderId, String orderNumber, String reason) {
}
