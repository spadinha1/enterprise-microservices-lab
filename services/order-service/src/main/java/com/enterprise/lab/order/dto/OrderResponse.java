package com.enterprise.lab.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.enterprise.lab.order.domain.OrderStatus;

public record OrderResponse(

    Long id,
    String orderNumber,
    Long customerId,
    OrderStatus status,
    BigDecimal totalAmount,
    List<OrderItemResponse> items,
    LocalDateTime createdAt,
    Long version,
    LocalDateTime paidAt
) {}