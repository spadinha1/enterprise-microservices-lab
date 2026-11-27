
package com.enterprise.lab.inventory.messaging;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.enterprise.lab.inventory.exception.InsufficientStockException;
import com.enterprise.lab.inventory.service.OrderEventProcessingService;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
public class OrderEventConsumer {

	private final SqsClient sqsClient;
	private final ObjectMapper objectMapper;
	private final String queueName;

	private final OrderEventProcessingService orderEventProcessingService;

	private final StockReservationFailedPublisher stockReservationFailedPublisher;

	public OrderEventConsumer(SqsClient sqsClient, ObjectMapper objectMapper,
			OrderEventProcessingService orderEventProcessingService,
			StockReservationFailedPublisher stockReservationFailedPublisher,
			@Value("${app.aws.sqs.order-created-queue}") String queueName) {

		this.sqsClient = sqsClient;
		this.objectMapper = objectMapper;
		this.queueName = queueName;

		this.orderEventProcessingService = orderEventProcessingService;
		this.stockReservationFailedPublisher = stockReservationFailedPublisher;
	}

	@Scheduled(fixedDelay = 5000)
	public void consumeMessages() {

		String queueUrl = sqsClient.getQueueUrl(builder -> builder.queueName(queueName)).queueUrl();

		List<Message> messages = sqsClient.receiveMessage(
				ReceiveMessageRequest.builder().queueUrl(queueUrl).maxNumberOfMessages(5).waitTimeSeconds(10).build())
				.messages();

		for (Message message : messages) {
			OrderCreatedEvent event = null;
			try {
				event = objectMapper.readValue(message.body(), OrderCreatedEvent.class);

				boolean processed = orderEventProcessingService.process(event);

				if (processed) {
					System.out.println("Order event received: " + event);
				}

			} catch (InsufficientStockException e) {
				StockReservationFailedEvent failureEvent = new StockReservationFailedEvent(event.orderId(),
						event.orderNumber(), e.getMessage());

				stockReservationFailedPublisher.publish(failureEvent);

			} catch (JacksonException e) {
				System.err.println("Could not deserialize order event: " + e.getMessage());
				continue;
			}

			sqsClient.deleteMessage(
					DeleteMessageRequest.builder().queueUrl(queueUrl).receiptHandle(message.receiptHandle()).build());
		}
	}
}
