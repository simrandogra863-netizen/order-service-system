package com.example.order_service_system.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.order_service_system.dto.OrderRequest;
import com.example.order_service_system.kafka.OrderEventProducer;
import com.example.order_service_system.model.Order;
import com.example.order_service_system.model.OrderStatus;
import com.example.order_service_system.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;
    public OrderService(OrderRepository orderRepository, OrderEventProducer orderEventProducer) {
        this.orderRepository = orderRepository;
        this.orderEventProducer = orderEventProducer;
    }

    public Order createOrder(OrderRequest request) {
        Order order = new Order(
                request.getCustomerName(),
                request.getProductName(),
                request.getQuantity(),
                request.getTotalPrice()
        );
        Order saved = orderRepository.save(order);

        orderEventProducer.publishOrderPlaced(saved);

        return saved;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));
    }

    public Order updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = getOrderById(id);
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        Order order = getOrderById(id);
        orderRepository.delete(order);
    }
}
