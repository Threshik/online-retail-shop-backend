package com.example.retail.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.retail.model.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

}
