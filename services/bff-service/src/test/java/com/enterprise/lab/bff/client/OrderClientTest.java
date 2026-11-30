package com.enterprise.lab.bff.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import java.math.BigDecimal;
import java.net.URL;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreakerFactory;
import org.springframework.web.reactive.function.client.WebClient;

import com.enterprise.lab.bff.dto.OrderResponse;

import okhttp3.mockwebserver.MockWebServer;
import reactor.test.StepVerifier;
import sh.stubborn.contract.stubrunner.StubsMode;
import sh.stubborn.contract.stubrunner.junit.StubRunnerExtension;

class OrderClientTest {

	private MockWebServer mockWebServer;
	private OrderClient orderClient;

	@RegisterExtension
	static StubRunnerExtension stubRunnerExtension = new StubRunnerExtension().stubsMode(StubsMode.LOCAL)
			.downloadStub("com.enterprise.lab", "order-service");

	@BeforeEach
	void setup() throws Exception {
		mockWebServer = new MockWebServer();
		mockWebServer.start();

		ReactiveCircuitBreakerFactory<?, ?> factory = mock(ReactiveCircuitBreakerFactory.class);

		ReactiveCircuitBreaker circuitBreaker = mock(ReactiveCircuitBreaker.class);

		org.mockito.Mockito.when(factory.create("orderService")).thenReturn(circuitBreaker);

		org.mockito.Mockito
				.when(circuitBreaker.run(org.mockito.ArgumentMatchers.<reactor.core.publisher.Mono<OrderResponse>>any(),
						org.mockito.ArgumentMatchers.any()))
				.thenAnswer(invocation -> {
					reactor.core.publisher.Mono<?> mono = invocation.getArgument(0);
					return mono;
				});

//		WebClient webClient = WebClient.builder().baseUrl(mockWebServer.url("/").toString()).build();
//
//		orderClient = new OrderClient(webClient, factory);

		URL stubUrl = stubRunnerExtension.findStubUrl("order-service");

		WebClient webClient = WebClient.builder().baseUrl(stubUrl.toString()).build();

		orderClient = new OrderClient(webClient, factory);
	}

	@AfterEach
	void tearDown() throws Exception {
		mockWebServer.shutdown();
	}

	@Test
	void shouldFindOrderById() throws Exception {
		
		StepVerifier.create(orderClient.findById(18L, "Bearer test-token")).assertNext(order -> {
			assertEquals(18L, order.id());
			assertEquals("CREATED", order.status());
			assertEquals(0, new BigDecimal("99.80").compareTo(order.totalAmount()));
			assertEquals(1, order.items().size());
			assertEquals(1L, order.items().get(0).productId());
			assertEquals(null, order.paidAt());
		}).verifyComplete();
		
//		mockWebServer.enqueue(
//				new MockResponse().setResponseCode(200).addHeader("Content-Type", "application/json").setBody("""
//						{
//						  "id": 18,
//						  "orderNumber": "73761a70-196f-485a-ac49-9a76e449c198",
//						  "customerId": 150,
//						  "status": "CREATED",
//						  "totalAmount": 99.80,
//						  "items": [
//						    {
//						      "productId": 1,
//						      "quantity": 2,
//						      "unitPrice": 49.90
//						    }
//						  ]
//						}
//						"""));

//		StepVerifier.create(orderClient.findById(18L, "Bearer test-token")).assertNext(order -> {
//			assertEquals(18L, order.id());
//			assertEquals("CREATED", order.status());
//			assertEquals(0, new BigDecimal("99.80").compareTo(order.totalAmount()));
//			assertEquals(1, order.items().size());
//			assertEquals(1L, order.items().get(0).productId());
//		}).verifyComplete();

//		var recordedRequest = mockWebServer.takeRequest();

//		assertEquals("GET", recordedRequest.getMethod());
//		assertEquals("/api/orders/18", recordedRequest.getPath());
//		assertEquals("Bearer test-token", recordedRequest.getHeader("Authorization"));
	}
}