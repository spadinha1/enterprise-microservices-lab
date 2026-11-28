
package com.enterprise.lab.bff.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
class WebClientConfig {

	@Bean
	WebClient.Builder webClientBuilder() {
		return WebClient.builder();
	}

	@Bean
	WebClient orderWebClient(WebClient.Builder builder, @Value("${services.order.url}") String orderUrl) {

		return builder.clone().baseUrl(orderUrl).build();
	}

	@Bean
	WebClient inventoryWebClient(WebClient.Builder builder, @Value("${services.inventory.url}") String inventoryUrl) {

		return builder.clone().baseUrl(inventoryUrl).build();
	}
}
