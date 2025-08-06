package com.example.app1.customer_orders_app.repository;



import org.springframework.data.jpa.repository.JpaRepository;

import com.example.app1.customer_orders_app.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {
}

