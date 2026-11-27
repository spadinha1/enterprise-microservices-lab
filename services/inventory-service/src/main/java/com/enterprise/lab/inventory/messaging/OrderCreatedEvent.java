package com.enterprise.lab.inventory.messaging;

import java.math.BigDecimal;
import java.util.List;

public record OrderCreatedEvent(Long orderId, String orderNumber, Long customerId, BigDecimal totalAmount,
		List<OrderItemEvent> items) {
}