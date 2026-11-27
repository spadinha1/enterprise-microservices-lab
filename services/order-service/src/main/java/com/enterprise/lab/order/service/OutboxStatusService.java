
package com.enterprise.lab.order.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.order.repository.OutboxEventRepository;

@Service
public class OutboxStatusService {

	private final OutboxEventRepository outboxEventRepository;

	public OutboxStatusService(OutboxEventRepository outboxEventRepository) {
		this.outboxEventRepository = outboxEventRepository;
	}

	@Transactional
	public boolean markPublished(Long eventId, String claimToken) {

		int updated = outboxEventRepository.markPublished(eventId, claimToken);

		return updated == 1;
	}

	@Transactional
	public boolean releaseForRetry(Long eventId, String claimToken) {

		int updated = outboxEventRepository.releaseForRetry(eventId, claimToken);

		return updated == 1;
	}
}
