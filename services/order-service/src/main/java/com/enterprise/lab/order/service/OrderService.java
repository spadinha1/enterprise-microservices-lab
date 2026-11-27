package com.enterprise.lab.order.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.order.domain.Order;
import com.enterprise.lab.order.domain.OrderItem;
import com.enterprise.lab.order.dto.OrderItemRequest;
import com.enterprise.lab.order.dto.OrderItemResponse;
import com.enterprise.lab.order.dto.OrderRequest;
import com.enterprise.lab.order.dto.OrderResponse;
import com.enterprise.lab.order.exception.OrderNotFoundException;
import com.enterprise.lab.order.repository.OrderRepository;

@Service
public class OrderService {

	private final OrderRepository orderRepository;

	public OrderService(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	@Transactional
	public OrderResponse create(OrderRequest request) {

		if (request.items() == null || request.items().isEmpty()) {
			throw new IllegalArgumentException("Order must contain at least one item");
		}

		Order order = new Order(request.customerId());

		for (OrderItemRequest itemRequest : request.items()) {

			OrderItem item = new OrderItem(itemRequest.productId(), itemRequest.sku(), itemRequest.productName(),
					itemRequest.quantity(), itemRequest.unitPrice());

			order.addItem(item);
		}

		Order saved = orderRepository.save(order);

		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	public OrderResponse findById(Long id) {

//		Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found: " + id));
		Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));

		return toResponse(order);
	}

	@Transactional(readOnly = true)
	public Page<OrderResponse> findAll(Pageable pageable) {

		return orderRepository.findAll(pageable).map(this::toResponse);
	}

	private OrderResponse toResponse(Order order) {

		List<OrderItemResponse> items = order.getItems().stream()
				.map(item -> new OrderItemResponse(item.getId(), item.getProductId(), item.getSku(),
						item.getProductName(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal()))
				.toList();

		return new OrderResponse(order.getId(), order.getOrderNumber(), order.getCustomerId(), order.getStatus(),
				order.getTotalAmount(), items, order.getCreatedAt(), order.getVersion());
	}
}