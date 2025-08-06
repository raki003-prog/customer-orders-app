package com.example.app1.customer_orders_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.app1.customer_orders_app.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}

