
package com.enterprise.lab.order.messaging;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.enterprise.lab.order.service.OrderService;

import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.DeleteMessageRequest;
import software.amazon.awssdk.services.sqs.model.Message;
import software.amazon.awssdk.services.sqs.model.ReceiveMessageRequest;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@Profile("!test")
public class StockReservationFailedConsumer {

	private final SqsClient sqsClient;
	private final ObjectMapper objectMapper;
	private final String queueName;
	private final OrderService orderService;

	public StockReservationFailedConsumer(SqsClient sqsClient, ObjectMapper objectMapper, OrderService orderService,
			@Value("${app.aws.sqs.stock-reservation-failed-queue}") String queueName) {

		this.sqsClient = sqsClient;
		this.objectMapper = objectMapper;
		this.orderService = orderService;

		this.queueName = queueName;
	}

	@Scheduled(fixedDelay = 5000)
	public void consumeMessages() {

		String queueUrl = sqsClient.getQueueUrl(builder -> builder.queueName(queueName)).queueUrl();

		List<Message> messages = sqsClient.receiveMessage(
				ReceiveMessageRequest.builder().queueUrl(queueUrl).maxNumberOfMessages(5).waitTimeSeconds(10).build())
				.messages();

		for (Message message : messages) {
			try {
				StockReservationFailedEvent event = objectMapper.readValue(message.body(),
						StockReservationFailedEvent.class);

				orderService.cancel(event.orderId(), event.reason());

				sqsClient.deleteMessage(DeleteMessageRequest.builder().queueUrl(queueUrl)
						.receiptHandle(message.receiptHandle()).build());

				System.out.println("Order cancelled: " + event.orderNumber());

			} catch (JacksonException e) {
				System.err.println("Could not deserialize stock failure event: " + e.getMessage());
			}
		}
	}
}
