package com.marketplace.web3.controller;

import com.marketplace.web3.entity.Product;
import com.marketplace.web3.entity.User;
import com.marketplace.web3.repository.ProductRepository;
import com.marketplace.web3.repository.UserRepository;
import com.marketplace.web3.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserService userService;

    // In-memory cart storage (in production, you'd want to store this in the database)
    private static final Map<String, CartItem> cartStorage = new ConcurrentHashMap<>();

    // Add item to cart
    @PostMapping
    public ResponseEntity<?> addToCart(@RequestBody AddToCartRequest request, Authentication authentication) {
        try {
            User user = (User) userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Product product = productRepository.findById(request.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            
            // Check if product is available
            if (product.getQuantity() < request.getQuantity()) {
                return ResponseEntity.badRequest().body("Insufficient quantity available");
            }
            
            String cartKey = user.getId().toString();
            CartItem cartItem = cartStorage.get(cartKey);
            
            if (cartItem == null) {
                cartItem = new CartItem();
                cartItem.setItems(new ArrayList<>());
            }
            
            // Check if item already exists in cart
            boolean itemExists = false;
            for (CartItemDetail detail : cartItem.getItems()) {
                if (detail.getProductId().equals(request.getProductId())) {
                    detail.setQuantity(detail.getQuantity() + request.getQuantity());
                    itemExists = true;
                    break;
                }
            }
            
            if (!itemExists) {
                CartItemDetail detail = new CartItemDetail();
                detail.setProductId(product.getId());
                detail.setProductName(product.getName());
                detail.setPrice(product.getPrice());
                detail.setQuantity(request.getQuantity());
                detail.setProductImageUrl(product.getImageUrls()); // Use getImageUrls() instead of getImageUrl()
                cartItem.getItems().add(detail);
            }
            
            cartStorage.put(cartKey, cartItem);
            
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error adding to cart: " + e.getMessage());
        }
    }

    // Get cart items
    @GetMapping
    public ResponseEntity<?> getCart(Authentication authentication) {
        try {
            User user = (User) userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            String cartKey = user.getId().toString();
            CartItem cartItem = cartStorage.get(cartKey);
            
            if (cartItem == null) {
                cartItem = new CartItem();
                cartItem.setItems(new ArrayList<>());
                cartStorage.put(cartKey, cartItem);
            }
            
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error getting cart: " + e.getMessage());
        }
    }

    // Remove item from cart
    @DeleteMapping("/{productId}")
    public ResponseEntity<?> removeFromCart(@PathVariable Long productId, Authentication authentication) {
        try {
            User user = (User) userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            String cartKey = user.getId().toString();
            CartItem cartItem = cartStorage.get(cartKey);
            
            if (cartItem != null) {
                cartItem.getItems().removeIf(item -> item.getProductId().equals(productId));
                cartStorage.put(cartKey, cartItem);
            }
            
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error removing from cart: " + e.getMessage());
        }
    }

    // Update item quantity in cart
    @PutMapping("/{productId}/quantity")
    public ResponseEntity<?> updateQuantity(@PathVariable Long productId, @RequestBody UpdateQuantityRequest request, Authentication authentication) {
        try {
            User user = (User) userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            
            // Check if requested quantity is available
            if (product.getQuantity() < request.getQuantity()) {
                return ResponseEntity.badRequest().body("Insufficient quantity available");
            }
            
            String cartKey = user.getId().toString();
            CartItem cartItem = cartStorage.get(cartKey);
            
            if (cartItem != null) {
                for (CartItemDetail detail : cartItem.getItems()) {
                    if (detail.getProductId().equals(productId)) {
                        detail.setQuantity(request.getQuantity());
                        break;
                    }
                }
                cartStorage.put(cartKey, cartItem);
            }
            
            return ResponseEntity.ok(cartItem);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating quantity: " + e.getMessage());
        }
    }

    // DTOs
    public static class AddToCartRequest {
        private Long productId;
        private Integer quantity;

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    public static class UpdateQuantityRequest {
        private Integer quantity;

        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    public static class CartItem {
        private List<CartItemDetail> items;
        private BigDecimal total;

        public List<CartItemDetail> getItems() { return items; }
        public void setItems(List<CartItemDetail> items) { this.items = items; }
        
        public BigDecimal getTotal() {
            if (items != null) {
                total = items.stream()
                    .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
            return total;
        }
        public void setTotal(BigDecimal total) { this.total = total; }
    }

    public static class CartItemDetail {
        private Long productId;
        private String productName;
        private String productImageUrl;
        private BigDecimal price;
        private Integer quantity;

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        
        public String getProductImageUrl() { return productImageUrl; }
        public void setProductImageUrl(String productImageUrl) { this.productImageUrl = productImageUrl; }
        
        public BigDecimal getPrice() { return price; }
        public void setPrice(BigDecimal price) { this.price = price; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
}