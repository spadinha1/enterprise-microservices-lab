package com.enterprise.lab.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.enterprise.lab.inventory.domain.ProcessedOrderEvent;

public interface ProcessedOrderEventRepository
        extends JpaRepository<ProcessedOrderEvent, Long> {

    boolean existsByOrderId(Long orderId);
}
