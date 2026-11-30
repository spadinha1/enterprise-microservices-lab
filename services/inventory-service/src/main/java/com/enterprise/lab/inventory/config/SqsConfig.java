package com.enterprise.lab.inventory.config;

import java.net.URI;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

@Configuration
public class SqsConfig {

	@Bean
	SqsClient sqsClient() {
//		return SqsClient.builder().endpointOverride(URI.create("http://localhost:4566")).region(Region.US_EAST_1)
//				.credentialsProvider(DefaultCredentialsProvider.builder().build()).build();
		
		return SqsClient.builder()
				.endpointOverride(URI.create(System.getenv().getOrDefault("AWS_ENDPOINT_URL", "http://localhost:4566")))
				.region(Region.US_EAST_1).credentialsProvider(DefaultCredentialsProvider.builder().build()).build();
	}
}