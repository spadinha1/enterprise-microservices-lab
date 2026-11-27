package com.enterprise.lab.inventory.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProductRequest(

		@NotBlank @Size(max = 50) String sku,

		@NotBlank @Size(max = 150) String name,

		@NotNull @Min(0) Integer availableQuantity,

		@NotNull @DecimalMin("0.01") BigDecimal unitPrice

) {
}