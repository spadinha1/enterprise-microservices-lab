
package com.enterprise.lab.inventory.messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class StockReservationFailedPublisher {

	private final SqsClient sqsClient;
	private final ObjectMapper objectMapper;
	private final String queueName;

	public StockReservationFailedPublisher(SqsClient sqsClient, ObjectMapper objectMapper,
			@Value("${app.aws.sqs.stock-reservation-failed-queue}") String queueName) {

		this.sqsClient = sqsClient;
		this.objectMapper = objectMapper;
		this.queueName = queueName;
	}

	public void publish(StockReservationFailedEvent event) {
		try {
			String messageBody = objectMapper.writeValueAsString(event);

			String queueUrl = sqsClient.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build())
					.queueUrl();

			sqsClient.sendMessage(SendMessageRequest.builder().queueUrl(queueUrl).messageBody(messageBody).build());

		} catch (JacksonException e) {
			throw new IllegalStateException("Could not serialize stock reservation failure event", e);
		}
	}
}
