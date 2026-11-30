package com.enterprise.lab.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.enterprise.lab.order.domain.OrderStatus;
import com.enterprise.lab.order.dto.OrderItemRequest;
import com.enterprise.lab.order.dto.OrderItemResponse;
import com.enterprise.lab.order.dto.OrderRequest;
import com.enterprise.lab.order.dto.OrderResponse;
import com.enterprise.lab.order.exception.OrderNotFoundException;
import com.enterprise.lab.order.repository.IdempotencyKeyRepository;
import com.enterprise.lab.order.repository.OrderRepository;
import com.enterprise.lab.order.service.OrderCreationTransactionService;
import com.enterprise.lab.order.service.OrderService;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	@Mock
	private OrderRepository orderRepository;

	@Mock
	private IdempotencyKeyRepository idempotencyKeyRepository;

	@Mock
	private OrderCreationTransactionService orderCreationTransactionService;

	@InjectMocks
	private OrderService orderService;

	@Test
	void shouldCreateOrderSuccessfully() {

		// correto
		// OrderRequest request = new OrderRequest(150L,
		// List.of(new OrderItemRequest(1L, "PROD-001", "Produto de teste", 2, new
		// BigDecimal("49.90"))));

		OrderRequest request = new OrderRequest(150L,
				List.of(new OrderItemRequest(1L, "PROD-001", "Produto de teste", 2, new BigDecimal("49.90")),
						new OrderItemRequest(1L, "PROD-001", "Produto de teste", 1, new BigDecimal("49.90"))));

//		when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(idempotencyKeyRepository.findByKey("TEST-KEY-001")).thenReturn(Optional.empty());

		List<OrderItemResponse> items = List.of(
				new OrderItemResponse(1L, 1L, "PROD-001", "Produto de teste", 2, new BigDecimal("49.90"),
						new BigDecimal("99.80")),
				new OrderItemResponse(2L, 1L, "PROD-001", "Produto de teste", 1, new BigDecimal("49.90"),
						new BigDecimal("49.90")));

		OrderResponse expectedResponse = new OrderResponse(1L, "ORD-001", 150L, OrderStatus.CREATED,
				new BigDecimal("149.70"), items, LocalDateTime.now(), 0L, null);

		when(orderCreationTransactionService.create(any(OrderRequest.class), any(String.class), any(String.class)))
				.thenReturn(expectedResponse);

		OrderResponse response = orderService.create(request, "TEST-KEY-001");

		assertEquals(OrderStatus.CREATED, response.status());
//		assertEquals(new BigDecimal("99.80"), response.totalAmount());
//		assertEquals(1, response.items().size());

		assertEquals(new BigDecimal("149.70"), response.totalAmount());
		assertEquals(2, response.items().size());

		// verify(orderRepository).save(any(Order.class));
		verify(orderCreationTransactionService).create(any(OrderRequest.class), any(String.class), any(String.class));
	}

	@Test
	void shouldNotCreateOrderWithoutItems() {

		OrderRequest request = new OrderRequest(150L, List.of());

		assertThrows(IllegalArgumentException.class, () -> orderService.create(request, "TEST-KEY-001"));

		verifyNoInteractions(orderRepository);
	}

	@Test
	void shouldThrowExceptionWhenOrderDoesNotExist() {

		Long orderId = 999L;

		when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

		assertThrows(OrderNotFoundException.class, () -> orderService.findById(orderId));

		verify(orderRepository).findById(orderId);
	}

}