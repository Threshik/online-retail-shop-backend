package com.example.retail.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.retail.model.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

}
