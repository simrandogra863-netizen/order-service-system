package com.example.order_service_system.service;

public class OrderNotFoundException extends RuntimeException{
	public OrderNotFoundException(Long id) {
        super("Order not found with id: " + id);
    }

}
