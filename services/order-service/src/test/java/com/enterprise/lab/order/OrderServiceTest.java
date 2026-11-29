package com.enterprise.lab.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.enterprise.lab.order.domain.Order;
import com.enterprise.lab.order.domain.OrderStatus;
import com.enterprise.lab.order.dto.OrderItemRequest;
import com.enterprise.lab.order.dto.OrderRequest;
import com.enterprise.lab.order.dto.OrderResponse;
import com.enterprise.lab.order.exception.OrderNotFoundException;
import com.enterprise.lab.order.repository.OrderRepository;
import com.enterprise.lab.order.service.OrderService;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

	@Mock
	private OrderRepository orderRepository;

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

		when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

		OrderResponse response = orderService.create(request, "TEST-KEY-001");

		assertEquals(OrderStatus.CREATED, response.status());
//		assertEquals(new BigDecimal("99.80"), response.totalAmount());
//		assertEquals(1, response.items().size());

		assertEquals(new BigDecimal("149.70"), response.totalAmount());
		assertEquals(2, response.items().size());

		verify(orderRepository).save(any(Order.class));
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