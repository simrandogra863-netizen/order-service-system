package com.example.order_service_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.order_service_system.dto.OrderRequest;
import com.example.order_service_system.dto.OrderStatusUpdateRequest;
import com.example.order_service_system.model.Order;
import com.example.order_service_system.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
	private final OrderService orderService;
	OrderController(OrderService orderService)
	{
		this.orderService = orderService;
	}

	@PostMapping
	public ResponseEntity<Order> createOrder(@Valid @RequestBody OrderRequest request)
	{
		Order created = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}
	  @GetMapping
	    public ResponseEntity<List<Order>> getAllOrders() {
	        return ResponseEntity.ok(orderService.getAllOrders());
	    }
	  @GetMapping("/{id}")
	    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
	        return ResponseEntity.ok(orderService.getOrderById(id));
	    }
	  @PatchMapping("/{id}/status")
	    public ResponseEntity<Order> updateStatus(@PathVariable Long id,
	                                               @Valid @RequestBody OrderStatusUpdateRequest request) {
	        Order updated = orderService.updateOrderStatus(id, request.getStatus());
	        return ResponseEntity.ok(updated);
	    }
	  @DeleteMapping("/{id}")
	    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
	        orderService.deleteOrder(id);
	        return ResponseEntity.noContent().build();
	    }



}
