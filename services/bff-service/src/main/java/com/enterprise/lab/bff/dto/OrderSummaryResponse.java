package com.enterprise.lab.bff.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderSummaryResponse(Long orderId, String orderNumber, Long customerId, String status,
		BigDecimal totalAmount, List<OrderItemSummary> items) {
	public record OrderItemSummary(Long productId, String productName, Integer orderedQuantity,
			Integer availableQuantity, BigDecimal unitPrice) {
	}
}
