package com.enterprise.lab.order.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrderItemRequest(

    @NotNull
    Long productId,

    @NotBlank
    @Size(max = 50)
    String sku,

    @NotBlank
    @Size(max = 150)
    String productName,

    @NotNull
    @Min(1)
    Integer quantity,

    @NotNull
    @DecimalMin("0.01")
    BigDecimal unitPrice

) {}