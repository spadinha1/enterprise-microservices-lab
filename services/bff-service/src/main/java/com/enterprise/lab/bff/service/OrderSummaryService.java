
package com.enterprise.lab.bff.service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.enterprise.lab.bff.client.InventoryClient;
import com.enterprise.lab.bff.client.OrderClient;
import com.enterprise.lab.bff.dto.OrderResponse;
import com.enterprise.lab.bff.dto.OrderSummaryResponse;
import com.enterprise.lab.bff.dto.ProductResponse;

import reactor.core.publisher.Mono;

@Service
public class OrderSummaryService {

	private final OrderClient orderClient;
	private final InventoryClient inventoryClient;

	OrderSummaryService(OrderClient orderClient, InventoryClient inventoryClient) {
		this.orderClient = orderClient;
		this.inventoryClient = inventoryClient;
	}
	
	public Mono<OrderSummaryResponse> getOrderSummary(
	        Long orderId,
	        String authorization) {

		return orderClient.findById(orderId, authorization).flatMap(order -> {

			List<Long> productIds = order.items().stream().map(OrderResponse.OrderItemResponse::productId).distinct()
					.toList();

			return inventoryClient.findByIds(productIds, authorization).map(products -> {

				Map<Long, ProductResponse> productMap = products.stream()
						.collect(Collectors.toMap(ProductResponse::id, Function.identity()));

				List<OrderSummaryResponse.OrderItemSummary> items = order.items().stream().map(item -> {

					ProductResponse product = productMap.get(item.productId());

					return new OrderSummaryResponse.OrderItemSummary(item.productId(),
							product != null ? product.name() : "Unknown", item.quantity(),
							product != null ? product.availableQuantity() : 0, item.unitPrice());
				}).toList();

				return new OrderSummaryResponse(order.id(), order.orderNumber(), order.customerId(), order.status(),
						order.totalAmount(), items);
			});
		});
	}
}
