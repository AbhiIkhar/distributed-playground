package com.example.ecom.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartResponse {
    private Long productId;
    private Integer quantity;
    private BigDecimal price;
}
