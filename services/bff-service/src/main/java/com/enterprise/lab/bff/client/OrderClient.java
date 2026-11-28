
package com.enterprise.lab.bff.client;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreakerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.enterprise.lab.bff.dto.OrderResponse;
import com.enterprise.lab.bff.exception.ServiceTimeoutException;
import com.enterprise.lab.bff.exception.ServiceUnavailableException;

import reactor.core.publisher.Mono;

@Component
public class OrderClient {

	private final WebClient orderWebClient;
	private final ReactiveCircuitBreakerFactory<?, ?> circuitBreakerFactory;

	OrderClient(WebClient orderWebClient, ReactiveCircuitBreakerFactory<?, ?> circuitBreakerFactory) {
		this.orderWebClient = orderWebClient;
		this.circuitBreakerFactory = circuitBreakerFactory;
	}

//	public Mono<OrderResponse> findById(Long orderId, String authorization) {
//
//		return orderWebClient.get().uri("/api/orders/{id}", orderId).header("Authorization", authorization).retrieve()
//				.bodyToMono(OrderResponse.class);
//	}

	public Mono<OrderResponse> findById(Long orderId, String authorization) {
		ReactiveCircuitBreaker circuitBreaker = circuitBreakerFactory.create("orderService");

		return circuitBreaker.run(
				orderWebClient.get().uri("/api/orders/{id}", orderId).header("Authorization", authorization).retrieve()
						.bodyToMono(OrderResponse.class).timeout(Duration.ofSeconds(3))
						.onErrorMap(TimeoutException.class, _ -> new ServiceTimeoutException("Order Service")),

				throwable -> {
					if (throwable instanceof ServiceTimeoutException) {
						return Mono.error(throwable);
					}

					return Mono.error(new ServiceUnavailableException("Order Service is unavailable"));
				});
	}
}
