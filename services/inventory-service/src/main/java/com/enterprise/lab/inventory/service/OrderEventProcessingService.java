package com.enterprise.lab.inventory.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.inventory.domain.ProcessedOrderEvent;
import com.enterprise.lab.inventory.messaging.OrderCreatedEvent;
import com.enterprise.lab.inventory.repository.ProcessedOrderEventRepository;

@Service
public class OrderEventProcessingService {

	private final ProcessedOrderEventRepository processedOrderEventRepository;
	private final ProductService productService;

	public OrderEventProcessingService(ProcessedOrderEventRepository processedOrderEventRepository,
			ProductService productService) {
		this.processedOrderEventRepository = processedOrderEventRepository;
		this.productService = productService;
	}

	@Transactional
	public boolean process(OrderCreatedEvent event) {

		if (processedOrderEventRepository.existsByOrderId(event.orderId())) {
			System.out.println("Order already processed: " + event.orderId());
			return false;
		}

		ProcessedOrderEvent processedEvent = new ProcessedOrderEvent();
		processedEvent.setOrderId(event.orderId());
		processedEvent.setProcessedAt(LocalDateTime.now());

		processedOrderEventRepository.save(processedEvent);

		productService.reserveStock(event.items());

		return true;
	}
}
