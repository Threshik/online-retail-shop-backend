package com.example.retail.controllers;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.retail.model.CartItem;
import com.example.retail.model.Order;
import com.example.retail.model.OrderItem;
import com.example.retail.repositories.CartItemRepository;
import com.example.retail.repositories.OrderItemRepository;
import com.example.retail.repositories.OrderRepository;

import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderRepository orderRepo;

    @Autowired
    private OrderItemRepository orderItemRepo;

    @Autowired
    private CartItemRepository cartItemRepo;

    private double calculateTotal(List<CartItem> cartItems) {
        return cartItems.stream()
                .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                .sum();
    }

    @PostMapping("/place")
    @Transactional
    public ResponseEntity<?> placeOrder() {
        List<CartItem> cartItems = cartItemRepo.findAll();

        double total = calculateTotal(cartItems);
        System.out.println("Calculated total: " + total);
        System.out.println("Number of cart items: " + cartItems.size());

        Order newOrder = new Order();
        newOrder.setOrderDate(LocalDateTime.now());
        newOrder.setTotalAmount(total);

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem(
                    cartItem.getProduct(),
                    cartItem.getQuantity(),
                    newOrder);
            orderItems.add(orderItem);
        }
        newOrder.setItems(orderItems);

        System.out.println("Number of order items: " + orderItems.size());
        orderRepo.save(newOrder);
        cartItemRepo.deleteAll();
        Map<String, String> response = new HashMap<>();
        response.put("message", "Order placed successfully.");
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepo.findAll();
    }
}
