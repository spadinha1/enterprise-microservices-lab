
package com.enterprise.lab.order.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.order.domain.OutboxEvent;
import com.enterprise.lab.order.repository.OutboxEventRepository;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
public class OutboxService {

	private final OutboxEventRepository outboxEventRepository;
	private final ObjectMapper objectMapper;

	public OutboxService(OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
		this.outboxEventRepository = outboxEventRepository;
		this.objectMapper = objectMapper;
	}

	@Transactional
	public void save(String eventType, Object event) {

		try {
			OutboxEvent outboxEvent = new OutboxEvent();

			outboxEvent.setEventType(eventType);
			outboxEvent.setPayload(objectMapper.writeValueAsString(event));
			outboxEvent.setCreatedAt(LocalDateTime.now());
			
			outboxEvent.setPublished(false);
			outboxEvent.setStatus("PENDING");
			outboxEvent.setClaimedAt(null);

			outboxEventRepository.save(outboxEvent);

		} catch (JacksonException e) {
			throw new IllegalStateException("Could not serialize outbox event", e);
		}
	}
}
