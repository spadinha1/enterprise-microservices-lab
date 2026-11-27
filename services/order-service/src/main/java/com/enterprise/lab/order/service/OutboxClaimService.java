
package com.enterprise.lab.order.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.order.domain.OutboxEvent;
import com.enterprise.lab.order.repository.OutboxEventRepository;

@Service
public class OutboxClaimService {

	private final OutboxEventRepository outboxEventRepository;

	public OutboxClaimService(OutboxEventRepository outboxEventRepository) {
		this.outboxEventRepository = outboxEventRepository;
	}

	@Transactional
	public List<OutboxEvent> claimPendingEvents() {

		List<OutboxEvent> events = outboxEventRepository.findPendingEventsForUpdate();

		for (OutboxEvent event : events) {
			event.setStatus("PROCESSING");
			event.setClaimedAt(LocalDateTime.now());
			event.setClaimToken(UUID.randomUUID().toString());
		}

		return outboxEventRepository.saveAll(events);
	}

	@Transactional
	public int releaseExpiredEvents() {

		LocalDateTime expirationTime = LocalDateTime.now().minusMinutes(2);

		return outboxEventRepository.releaseExpiredEvents(expirationTime);
	}
}
