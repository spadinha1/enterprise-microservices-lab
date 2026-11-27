package com.enterprise.lab.order.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.enterprise.lab.order.domain.OutboxEvent;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

	List<OutboxEvent> findByPublishedFalseOrderByCreatedAtAsc();

//	@Query(value = """
//			SELECT *
//			FROM outbox_events
//			WHERE published = false
//			ORDER BY created_at ASC
//			LIMIT 10
//			FOR UPDATE SKIP LOCKED
//			""", nativeQuery = true)
//	List<OutboxEvent> findPendingEventsForUpdate();

	@Query(value = """
			SELECT *
			FROM outbox_events
			WHERE status = 'PENDING'
			ORDER BY created_at ASC
			LIMIT 10
			FOR UPDATE SKIP LOCKED
			""", nativeQuery = true)
	List<OutboxEvent> findPendingEventsForUpdate();

	@Query(value = """
			UPDATE outbox_events
			SET status = 'PROCESSING',
			    claimed_at = CURRENT_TIMESTAMP
			WHERE id IN (
			    SELECT id
			    FROM outbox_events
			    WHERE status = 'PENDING'
			    ORDER BY created_at ASC
			    LIMIT 10
			    FOR UPDATE SKIP LOCKED
			)
			RETURNING *
			""", nativeQuery = true)
	List<OutboxEvent> claimPendingEvents();

	@Modifying
	@Query(value = """
			UPDATE outbox_events
			SET status = 'PENDING',
			    claimed_at = NULL
			WHERE status = 'PROCESSING'
			  AND claimed_at < :expirationTime
			""", nativeQuery = true)
	int releaseExpiredEvents(@Param("expirationTime") LocalDateTime expirationTime);

	@Modifying
	@Query(value = """
			UPDATE outbox_events
			SET status = 'PENDING',
			    claimed_at = NULL,
			    claim_token = NULL
			WHERE id = :eventId
			  AND status = 'PROCESSING'
			  AND claim_token = :claimToken
			""", nativeQuery = true)
	int releaseForRetry(@Param("eventId") Long eventId, @Param("claimToken") String claimToken);

	@Modifying
	@Query(value = """
			UPDATE outbox_events
			SET status = 'PUBLISHED',
			    published = true
			WHERE id = :eventId
			  AND status = 'PROCESSING'
			  AND claim_token = :claimToken
			""", nativeQuery = true)
	int markPublished(@Param("eventId") Long eventId, @Param("claimToken") String claimToken);
}