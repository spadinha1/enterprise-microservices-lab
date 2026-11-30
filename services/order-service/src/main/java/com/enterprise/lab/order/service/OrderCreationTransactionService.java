package com.enterprise.lab.order.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.order.domain.IdempotencyKey;
import com.enterprise.lab.order.domain.Order;
import com.enterprise.lab.order.domain.OrderItem;
import com.enterprise.lab.order.dto.OrderItemRequest;
import com.enterprise.lab.order.dto.OrderItemResponse;
import com.enterprise.lab.order.dto.OrderRequest;
import com.enterprise.lab.order.dto.OrderResponse;
import com.enterprise.lab.order.exception.OrderNotFoundException;
import com.enterprise.lab.order.messaging.OrderCreatedEvent;
import com.enterprise.lab.order.messaging.OrderItemEvent;
import com.enterprise.lab.order.repository.IdempotencyKeyRepository;
import com.enterprise.lab.order.repository.OrderRepository;

@Service
public class OrderCreationTransactionService {

	private final OrderRepository orderRepository;
	private final IdempotencyKeyRepository idempotencyKeyRepository;
	private final OutboxService outboxService;

	public OrderCreationTransactionService(OrderRepository orderRepository,
			IdempotencyKeyRepository idempotencyKeyRepository, OutboxService outboxService) {

		this.orderRepository = orderRepository;
		this.idempotencyKeyRepository = idempotencyKeyRepository;
		this.outboxService = outboxService;
	}

	@Transactional
	public OrderResponse create(OrderRequest request, String idempotencyKey, String requestHash) {

		Order order = new Order(request.customerId());

		for (OrderItemRequest itemRequest : request.items()) {

			OrderItem item = new OrderItem(itemRequest.productId(), itemRequest.sku(), itemRequest.productName(),
					itemRequest.quantity(), itemRequest.unitPrice());

			order.addItem(item);
		}

		Order saved = orderRepository.save(order);

		idempotencyKeyRepository.save(new IdempotencyKey(idempotencyKey, saved.getId(), requestHash));

		List<OrderItemEvent> items = saved.getItems().stream()
				.map(item -> new OrderItemEvent(item.getProductId(), item.getSku(), item.getQuantity())).toList();

		OrderCreatedEvent event = new OrderCreatedEvent(saved.getId(), saved.getOrderNumber(), saved.getCustomerId(),
				saved.getTotalAmount(), items);

		outboxService.save("OrderCreatedEvent", event);

		return toResponse(saved);
	}

	OrderResponse toResponse(Order order) {
		List<OrderItemResponse> items = order.getItems().stream()
				.map(item -> new OrderItemResponse(item.getId(), item.getProductId(), item.getSku(),
						item.getProductName(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal()))
				.toList();

		return new OrderResponse(order.getId(), order.getOrderNumber(), order.getCustomerId(), order.getStatus(),
				order.getTotalAmount(), items, order.getCreatedAt(), order.getVersion(), order.getPaidAt());
	}

	@Transactional(readOnly = true)
	public OrderResponse findExistingOrderResponse(Long orderId) {
		Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));

		return toResponse(order);
	}
}
