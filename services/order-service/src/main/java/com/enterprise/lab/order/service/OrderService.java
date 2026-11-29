package com.enterprise.lab.order.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.order.domain.IdempotencyKey;
import com.enterprise.lab.order.domain.Order;
import com.enterprise.lab.order.domain.OrderStatus;
import com.enterprise.lab.order.dto.OrderRequest;
import com.enterprise.lab.order.dto.OrderResponse;
import com.enterprise.lab.order.exception.IdempotencyKeyConflictException;
import com.enterprise.lab.order.exception.OrderNotFoundException;
import com.enterprise.lab.order.repository.IdempotencyKeyRepository;
import com.enterprise.lab.order.repository.OrderRepository;

@Service
public class OrderService {

	private final OrderRepository orderRepository;

	// private final OrderEventPublisher orderEventPublisher;

	private final IdempotencyKeyRepository idempotencyKeyRepository;

//	private final OutboxService outboxService;

	private final OrderCreationTransactionService orderCreationTransactionService;

	public OrderService(OrderRepository orderRepository,
//			OutboxService outboxService,
			IdempotencyKeyRepository idempotencyKeyRepository,
			OrderCreationTransactionService orderCreationTransactionService) {
		this.orderRepository = orderRepository;
//		this.orderEventPublisher = orderEventPublisher;
//		this.outboxService = outboxService;
		this.idempotencyKeyRepository = idempotencyKeyRepository;
		this.orderCreationTransactionService = orderCreationTransactionService;
	}

	private String generateRequestHash(OrderRequest request) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			byte[] hash = digest.digest(request.toString().getBytes(StandardCharsets.UTF_8));

			return HexFormat.of().formatHex(hash);

		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256 algorithm not available", e);
		}
	}

//	@Transactional
//	public OrderResponse create(OrderRequest request) {
//
//		if (request.items() == null || request.items().isEmpty()) {
//			throw new IllegalArgumentException("Order must contain at least one item");
//		}
//
//		Order order = new Order(request.customerId());
//
//		for (OrderItemRequest itemRequest : request.items()) {
//
//			OrderItem item = new OrderItem(itemRequest.productId(), itemRequest.sku(), itemRequest.productName(),
//					itemRequest.quantity(), itemRequest.unitPrice());
//
//			order.addItem(item);
//		}
//
//		Order saved = orderRepository.save(order);
//
//		return toResponse(saved);
//	}

//	@Transactional
//	public OrderResponse create(OrderRequest request) {
//	@Transactional
//	public OrderResponse create(OrderRequest request, String idempotencyKey) {
//
//		String requestHash = generateRequestHash(request);
//
//		if (idempotencyKey == null || idempotencyKey.isBlank()) {
//			throw new IllegalArgumentException("Idempotency-Key is required");
//		}
//
//		var existing = idempotencyKeyRepository.findByKey(idempotencyKey);
//
//		if (existing.isPresent()) {
//
//			if (!existing.get().getRequestHash().equals(requestHash)) {
//				throw new IdempotencyKeyConflictException();
//			}
//
//			Order order = orderRepository.findById(existing.get().getOrderId())
//					.orElseThrow(() -> new OrderNotFoundException(existing.get().getOrderId()));
//
//			return toResponse(order);
//		}
//
//		if (request.items() == null || request.items().isEmpty()) {
//			throw new IllegalArgumentException("Order must contain at least one item");
//		}
//
//		Order order = new Order(request.customerId());
//
//		for (OrderItemRequest itemRequest : request.items()) {
//			OrderItem item = new OrderItem(itemRequest.productId(), itemRequest.sku(), itemRequest.productName(),
//					itemRequest.quantity(), itemRequest.unitPrice());
//
//			order.addItem(item);
//		}
//
//		Order saved = orderRepository.save(order);
//		idempotencyKeyRepository.save(new IdempotencyKey(idempotencyKey, saved.getId(), requestHash));
//
//		List<OrderItemEvent> items = saved.getItems().stream()
//				.map(item -> new OrderItemEvent(item.getProductId(), item.getSku(), item.getQuantity())).toList();
//
//		OrderCreatedEvent event = new OrderCreatedEvent(saved.getId(), saved.getOrderNumber(), saved.getCustomerId(),
//				saved.getTotalAmount(), items);
//
//		// orderEventPublisher.publish(event);
//		outboxService.save("OrderCreatedEvent", event);
//
//		return toResponse(saved);
//	}

	public OrderResponse create(OrderRequest request, String idempotencyKey) {

		if (idempotencyKey == null || idempotencyKey.isBlank()) {
			throw new IllegalArgumentException("Idempotency-Key is required");
		}

		if (request.items() == null || request.items().isEmpty()) {
			throw new IllegalArgumentException("Order must contain at least one item");
		}

		String requestHash = generateRequestHash(request);

		var existing = idempotencyKeyRepository.findByKey(idempotencyKey);

		if (existing.isPresent()) {
			return findExistingOrder(existing.get(), requestHash);
		}

		try {

			return orderCreationTransactionService.create(request, idempotencyKey, requestHash);
//			Order saved = orderCreationTransactionService.create(request, idempotencyKey, requestHash);
//
//			return toResponse(saved);

		} catch (DataIntegrityViolationException e) {

			// Outra requisição pode ter gravado a mesma chave.
			var concurrent = idempotencyKeyRepository.findByKey(idempotencyKey);

			if (concurrent.isEmpty()) {
				throw e;
			}

			return findExistingOrder(concurrent.get(), requestHash);
		}
	}

	private OrderResponse findExistingOrder(IdempotencyKey existing, String requestHash) {

		System.out.println("HASH EXISTENTE: " + existing.getRequestHash());
		System.out.println("HASH RECEBIDO: " + requestHash);
		
		if (!existing.getRequestHash().equals(requestHash)) {
			throw new IdempotencyKeyConflictException();
		}
//
//		Order order = orderRepository.findById(existing.getOrderId())
//				.orElseThrow(() -> new OrderNotFoundException(existing.getOrderId()));
//
//		return orderCreationTransactionService.toResponse(order);

		return orderCreationTransactionService.findExistingOrderResponse(existing.getOrderId());
	}

	@Transactional(readOnly = true)
	public OrderResponse findById(Long id) {

//		Order order = orderRepository.findById(id).orElseThrow(() -> new RuntimeException("Order not found: " + id));
		Order order = orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));

		return orderCreationTransactionService.toResponse(order);
	}

	@Transactional(readOnly = true)
	public Page<OrderResponse> findAll(Pageable pageable) {

		return orderRepository.findAll(pageable).map(orderCreationTransactionService::toResponse);
	}

//	private OrderResponse toResponse(Order order) {
//
//		List<OrderItemResponse> items = order.getItems().stream()
//				.map(item -> new OrderItemResponse(item.getId(), item.getProductId(), item.getSku(),
//						item.getProductName(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal()))
//				.toList();
//
//		return new OrderResponse(order.getId(), order.getOrderNumber(), order.getCustomerId(), order.getStatus(),
//				order.getTotalAmount(), items, order.getCreatedAt(), order.getVersion());
//	}

	@Transactional
	public void cancel(Long orderId, String reason) {

		Order order = orderRepository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));

		order.setStatus(OrderStatus.CANCELLED);

		orderRepository.save(order);

		System.out.println("Order " + order.getOrderNumber() + " cancelled. Reason: " + reason);
	}
}