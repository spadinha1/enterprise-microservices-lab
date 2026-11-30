package com.enterprise.lab.inventory.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.CreateQueueRequest;

@Configuration
@ConditionalOnProperty(name = "app.aws.sqs.initialize-queues", havingValue = "true")
public class SqsQueueInitializer {

	@Bean
	ApplicationRunner initializeQueue(SqsClient sqsClient,
			@Value("${app.aws.sqs.order-created-queue}") String orderQueueName,
			@Value("${app.aws.sqs.stock-reservation-failed-queue}") String stockQueueName) {

		return _ -> {

			var orderQueue = sqsClient.createQueue(CreateQueueRequest.builder().queueName(orderQueueName).build());

			System.out.println("Order Queue URL: " + orderQueue.queueUrl());

			var stockQueue = sqsClient.createQueue(CreateQueueRequest.builder().queueName(stockQueueName).build());

			System.out.println("Stock Failure Queue URL: " + stockQueue.queueUrl());
		};
	}
}