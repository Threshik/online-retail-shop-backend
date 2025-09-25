package com.example.retail.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.retail.model.CartItem;
import com.example.retail.model.Product;
import com.example.retail.repositories.CartItemRepository;
import com.example.retail.repositories.ProductRepository;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    @Autowired
    private CartItemRepository cartItemRepo;

    @Autowired
    private ProductRepository productRepo;

    @GetMapping
    public List<CartItem> getCartItems() {
        return cartItemRepo.findAll();
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> addToCart(@RequestParam Long productId, @RequestParam int quantity) {
        Product product = productRepo.findById(productId).orElse(null);

        if (product == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Product not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }

        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(quantity);
        cartItemRepo.save(item);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Added to cart.");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public void removeCartItem(@PathVariable Long id) {
        cartItemRepo.deleteById(id);
    }

    @DeleteMapping("/clear")
    public void clearCart() {
        cartItemRepo.deleteAll();
    }

    @PutMapping("/update")
    public ResponseEntity<Map<String, String>> updateCartItemQuantity(
            @RequestBody Map<String, Object> payload) {

        Long cartItemId = Long.valueOf(payload.get("cartItemId").toString());
        int quantity = Integer.parseInt(payload.get("quantity").toString());

        Optional<CartItem> optionalItem = cartItemRepo.findById(cartItemId);
        if (optionalItem.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Cart item not found"));
        }

        CartItem item = optionalItem.get();
        item.setQuantity(quantity);
        cartItemRepo.save(item);

        return ResponseEntity.ok(Map.of("message", "Cart item updated"));
    }

}
