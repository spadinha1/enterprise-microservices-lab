
package com.enterprise.lab.order;

import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.enterprise.lab.order.domain.OrderStatus;
import com.enterprise.lab.order.dto.OrderItemResponse;
import com.enterprise.lab.order.dto.OrderResponse;
import com.enterprise.lab.order.service.OrderService;

import io.restassured.module.mockmvc.RestAssuredMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(OrderContractTestConfiguration.class)
public abstract class OrderContractBaseTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OrderService orderService;

	@BeforeEach
	void setup() throws Exception {

		OrderItemResponse item = new OrderItemResponse(18L, 1L, "PROD-001", "Produto de teste", 2,
				new BigDecimal("49.90"), new BigDecimal("99.80"));

		OrderResponse order = new OrderResponse(18L, "73761a70-196f-485a-ac49-9a76e449c198", 150L, OrderStatus.CREATED,
				new BigDecimal("99.80"), List.of(item), LocalDateTime.parse("2026-11-27T12:36:37.680961"), 0L, null);

		when(orderService.findById(18L)).thenReturn(order);

		RestAssuredMockMvc.mockMvc(mockMvc);
	}
}
