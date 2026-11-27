
package com.enterprise.lab.order.service;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.order.domain.OutboxEvent;
import com.enterprise.lab.order.messaging.OrderCreatedEvent;
import com.enterprise.lab.order.messaging.OrderEventPublisher;

import tools.jackson.databind.ObjectMapper;

@Component
public class OutboxPublisher {

//	private final OutboxEventRepository outboxEventRepository;
	private final OutboxClaimService outboxClaimService;
	private final OutboxStatusService outboxStatusService;
	private final OrderEventPublisher orderEventPublisher;
	private final ObjectMapper objectMapper;

	public OutboxPublisher(OutboxClaimService outboxClaimService, OutboxStatusService outboxStatusService,
			OrderEventPublisher orderEventPublisher, ObjectMapper objectMapper) {
//		this.outboxEventRepository = outboxEventRepository;

		this.outboxClaimService = outboxClaimService;
		this.outboxStatusService = outboxStatusService;
		this.orderEventPublisher = orderEventPublisher;
		this.objectMapper = objectMapper;
	}

	@Transactional
	@Scheduled(fixedDelay = 5000)
	public void publishPendingEvents() {

		int released = outboxClaimService.releaseExpiredEvents();

		if (released > 0) {
			System.out.println("Expired outbox events released: " + released);
		}

//		List<OutboxEvent> events = outboxEventRepository.findByPublishedFalseOrderByCreatedAtAsc();
//		List<OutboxEvent> events = outboxEventRepository.findPendingEventsForUpdate();
		List<OutboxEvent> events = outboxClaimService.claimPendingEvents();

		for (OutboxEvent event : events) {

			String claimToken = event.getClaimToken();
			try {
				OrderCreatedEvent orderEvent = objectMapper.readValue(event.getPayload(), OrderCreatedEvent.class);

				orderEventPublisher.publish(orderEvent);

//				event.setPublished(true);
//				outboxEventRepository.save(event);
				outboxStatusService.markPublished(event.getId(), claimToken);

				System.out.println("Outbox event published: " + event.getId());

			} catch (Exception e) {

				outboxStatusService.releaseForRetry(event.getId(), claimToken);

				System.err.println("Failed to publish outbox event " + event.getId() + ": " + e.getMessage());
//			} catch (JacksonException e) {
//				System.err.println("Could not deserialize outbox event " + event.getId() + ": " + e.getMessage());
			}
		}
	}

}
