package com.example.order_service_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.order_service_system.model.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>  {

}
