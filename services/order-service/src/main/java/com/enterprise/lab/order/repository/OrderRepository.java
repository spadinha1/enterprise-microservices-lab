package com.enterprise.lab.order.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.enterprise.lab.order.domain.Order;
import com.enterprise.lab.order.domain.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {

	Optional<Order> findByOrderNumber(String orderNumber);

	List<Order> findByCustomerId(Long customerId);

	List<Order> findByStatus(OrderStatus status);

	Optional<Order> findByOrderNumberAndCustomerId(String orderNumber, Long customerId);

	Page<Order> findByStatus(OrderStatus status, Pageable pageable);

	List<Order> findByPaidAtIsNotNull();
	
	List<Order> findByCustomerIdAndPaidAtIsNotNull(Long customerId);
}