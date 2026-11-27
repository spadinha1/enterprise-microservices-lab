package com.enterprise.lab.inventory.dto;

import java.math.BigDecimal;

public record ProductResponse(Long id, String sku, String name, Integer availableQuantity, BigDecimal unitPrice,
		Long version) {
}