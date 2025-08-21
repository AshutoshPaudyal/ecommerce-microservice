package com.microservice.order_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderLineItemsDto {
    @NotBlank(message = "Sku code is mandatory")
    private String skuCode;
    @NotNull(message = "Price is mandatory")
    private BigDecimal price;
    @NotNull(message = "Quantity is mandatory")
    private Integer quantity;
}
