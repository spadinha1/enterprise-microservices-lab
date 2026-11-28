package com.enterprise.lab.bff.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(Long id, String orderNumber, Long customerId, String status, BigDecimal totalAmount,
		List<OrderItemResponse> items) {
	public record OrderItemResponse(Long productId, Integer quantity, BigDecimal unitPrice) {
	}
}
