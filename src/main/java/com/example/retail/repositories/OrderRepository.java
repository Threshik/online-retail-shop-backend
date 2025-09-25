package com.example.retail.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.retail.model.Order;

public interface OrderRepository extends JpaRepository<Order, Long> {

}
