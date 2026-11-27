package com.enterprise.lab.order.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.enterprise.lab.order.service.OrderService;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OrderService orderService;

	@Test
	void shouldReturnBadRequestWhenQuantityIsZero() throws Exception {

		String request = """
				{
				    "customerId": 150,
				    "items": [
				        {
				            "productId": 1,
				            "sku": "PROD-001",
				            "productName": "Produto de teste",
				            "quantity": 0,
				            "unitPrice": 49.90
				        }
				    ]
				}
				""";

		mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(request))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(orderService);
	}

	@Test
	void shouldReturnBadRequestWhenUnitPriceIsZero() throws Exception {

		String request = """
				{
				    "customerId": 150,
				    "items": [
				        {
				            "productId": 1,
				            "sku": "PROD-001",
				            "productName": "Produto de teste",
				            "quantity": 1,
				            "unitPrice": 0.00
				        }
				    ]
				}
				""";

		mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(request))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(orderService);
	}

	@Test
	void shouldReturnBadRequestWhenCustomerIdIsNull() throws Exception {

		String request = """
								{
				  "customerId": null,
				  "items": [
				    {
				      "productId": 1,
				      "sku": "PROD-001",
				      "productName": "Produto de teste",
				      "quantity": 1,
				      "unitPrice": 49.90
				    }
				  ]
				}
								""";

		mockMvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(request))
				.andExpect(status().isBadRequest());

		verifyNoInteractions(orderService);
	}
}