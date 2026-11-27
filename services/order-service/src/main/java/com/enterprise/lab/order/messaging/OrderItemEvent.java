package com.enterprise.lab.order.messaging;

public record OrderItemEvent(Long productId, String sku, Integer quantity) {
}