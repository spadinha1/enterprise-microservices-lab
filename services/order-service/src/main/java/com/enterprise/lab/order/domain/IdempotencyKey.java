package com.enterprise.lab.order.domain;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * 
 */
@Entity
@Table(name = "idempotency_keys", uniqueConstraints = {
		@UniqueConstraint(name = "uk_idempotency_key", columnNames = "idempotency_key") })
public class IdempotencyKey {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "idempotency_key", nullable = false, unique = true)
	private String key;

	@Column(name = "order_id", nullable = false)
	private Long orderId;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@Column(name = "request_hash", nullable = false, length = 64)
	private String requestHash;

	protected IdempotencyKey() {
	}

	public IdempotencyKey(String key, Long orderId, String requestHash) {
		this.key = key;
		this.orderId = orderId;
		this.requestHash = requestHash;
		this.createdAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public String getKey() {
		return key;
	}

	public Long getOrderId() {
		return orderId;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public String getRequestHash() {
		return requestHash;
	}

	public void setRequestHash(String requestHash) {
		this.requestHash = requestHash;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		IdempotencyKey other = (IdempotencyKey) obj;
		return Objects.equals(id, other.id);
	}

}
