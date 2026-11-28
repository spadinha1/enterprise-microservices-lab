package com.enterprise.lab.bff.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.enterprise.lab.bff.dto.OrderSummaryResponse;
import com.enterprise.lab.bff.service.OrderSummaryService;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/orders")
public class OrderSummaryController {

	private final OrderSummaryService orderSummaryService;

	public OrderSummaryController(OrderSummaryService orderSummaryService) {
		this.orderSummaryService = orderSummaryService;
	}

	@GetMapping("/{id}/summary")
	Mono<OrderSummaryResponse> getOrderSummary(@PathVariable Long id,
			@RequestHeader("Authorization") String authorization) {

		return orderSummaryService.getOrderSummary(id, authorization);
	}
}