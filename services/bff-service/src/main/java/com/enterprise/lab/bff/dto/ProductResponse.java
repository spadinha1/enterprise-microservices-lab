
package com.enterprise.lab.bff.dto;

import java.math.BigDecimal;

public record ProductResponse(Long id, String name, Integer availableQuantity, BigDecimal price) {
}
