package com.enterprise.lab.bff.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, String orderNumber, Long customerId, String status, BigDecimal totalAmount,
		List<OrderItemResponse> items, LocalDateTime paidAt) {
	public record OrderItemResponse(Long productId, Integer quantity, BigDecimal unitPrice) {
	}
}
