package com.enterprise.lab.bff.client;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeoutException;

import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.ReactiveCircuitBreakerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.enterprise.lab.bff.dto.ProductResponse;
import com.enterprise.lab.bff.exception.ServiceTimeoutException;
import com.enterprise.lab.bff.exception.ServiceUnavailableException;

import reactor.core.publisher.Mono;

@Component
public class InventoryClient {

	private final WebClient inventoryWebClient;

	private final ReactiveCircuitBreakerFactory<?, ?> circuitBreakerFactory;
	
	InventoryClient(WebClient inventoryWebClient, ReactiveCircuitBreakerFactory<?, ?> circuitBreakerFactory) {
		this.inventoryWebClient = inventoryWebClient;
		this.circuitBreakerFactory = circuitBreakerFactory;
	}

	public Mono<List<ProductResponse>> findByIds(List<Long> productIds, String authorization) {

		ReactiveCircuitBreaker circuitBreaker = circuitBreakerFactory.create("inventoryService");

		return circuitBreaker.run(inventoryWebClient.get()
				.uri(uriBuilder -> uriBuilder.path("/api/products/by-ids").queryParam("ids", productIds).build())
				.header("Authorization", authorization).retrieve()
				.bodyToMono(new ParameterizedTypeReference<List<ProductResponse>>() {
				}).timeout(Duration.ofSeconds(5))
				.onErrorMap(TimeoutException.class, _ -> new ServiceTimeoutException("Inventory Service")),
				throwable -> {
					if (throwable instanceof ServiceTimeoutException) {
						System.out.println("ENTROU NO FALLBACK DO INVENTORY");
					    System.out.println("ERRO: " + throwable.getClass().getName());
					    System.out.println("MENSAGEM: " + throwable.getMessage());
						return Mono.error(throwable);
					}

					return Mono.error(new ServiceUnavailableException("Inventory Service is unavailable"));
				});
	}
}
