package com.enterprise.lab.inventory.messaging;

public record OrderItemEvent(Long productId, String sku, Integer quantity) {
}