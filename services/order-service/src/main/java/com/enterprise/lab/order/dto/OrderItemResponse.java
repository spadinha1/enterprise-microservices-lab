package com.enterprise.lab.order.dto;

import java.math.BigDecimal;

public record OrderItemResponse(

    Long id,
    Long productId,
    String sku,
    String productName,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal subtotal

) {}