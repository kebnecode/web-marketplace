package com.marketplace.web3.controller;

import com.marketplace.web3.entity.Order;
import com.marketplace.web3.entity.User;
import com.marketplace.web3.service.OrderService;
import com.marketplace.web3.service.UserService;
import com.marketplace.web3.service.payment.QuicktellerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/payments/quickteller")
public class QuicktellerController {

    @Autowired
    private QuicktellerService quicktellerService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @PostMapping("/initiate")
    public ResponseEntity<?> initiatePayment(
            @RequestParam Long orderId,
            @RequestParam String customerEmail,
            @RequestParam String customerPhone,
            Authentication authentication) {
        
        try {
            // Get user from authentication
            User user = (User) userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Get the order
            var orderOpt = orderService.getOrderById(orderId);
            if (!orderOpt.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order not found"));
            }

            Order order = orderOpt.get();

            // Verify that the user owns this order
            if (!order.getBuyer().getId().equals(user.getId())) {
                return ResponseEntity.badRequest().body(Map.of("error", "You don't have permission to pay for this order"));
            }

            // Initiate Quickteller payment
            Map<String, Object> response = quicktellerService.initiatePayment(order, customerEmail, customerPhone);
            
            if (response != null) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Failed to initiate Quickteller payment"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(@RequestParam String transactionReference) {
        try {
            boolean isVerified = quicktellerService.verifyPayment(transactionReference);
            
            Map<String, Object> response = new HashMap<>();
            response.put("verified", isVerified);
            response.put("transactionReference", transactionReference);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/process")
    public ResponseEntity<?> processPayment(
            @RequestParam String transactionReference,
            @RequestParam Long orderId,
            Authentication authentication) {
        
        try {
            // Get user from authentication
            User user = (User) userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Get the order
            var orderOpt = orderService.getOrderById(orderId);
            if (!orderOpt.isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Order not found"));
            }

            Order order = orderOpt.get();

            // Verify that the user owns this order
            if (!order.getBuyer().getId().equals(user.getId())) {
                return ResponseEntity.badRequest().body(Map.of("error", "You don't have permission to pay for this order"));
            }

            // Process Quickteller payment
            boolean success = quicktellerService.processQuicktellerPayment(transactionReference, order);

            if (success) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Payment processed successfully");
                response.put("status", "SUCCESS");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Payment processing failed");
                error.put("status", "FAILED");
                return ResponseEntity.badRequest().body(error);
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<?> webhook(@RequestBody Map<String, Object> payload) {
        try {
            // Handle Quickteller webhook
            String transactionReference = (String) payload.get("transactionReference");
            String status = (String) payload.get("status");
            
            if ("SUCCESS".equalsIgnoreCase(status)) {
                // Find and update the order
                // This would require finding the order by transaction reference
                // Implementation depends on how you store the mapping
            }
            
            return ResponseEntity.ok(Map.of("message", "Webhook received"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}