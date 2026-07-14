package com.example.order_service_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;

public class ProductRequest {

	@NotBlank(message = "name is required")
	private String name;

	@NotNull(message = "price is required")
	private BigDecimal price;

	@NotNull(message = "stockQuantity is required")
	@Min(value = 0, message = "stockQuantity cannot be negative")
	private Integer stockQuantity;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public BigDecimal getPrice() {
		return price;
	}

	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	public Integer getStockQuantity() {
		return stockQuantity;
	}

	public void setStockQuantity(Integer stockQuantity) {
		this.stockQuantity = stockQuantity;
	}

}
