package com.marketplace.web3.controller;

import com.marketplace.web3.entity.Order;
import com.marketplace.web3.entity.User;
import com.marketplace.web3.service.OrderService;
import com.marketplace.web3.service.PaymentService;
import com.marketplace.web3.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @PostMapping("/crypto/process")
    public ResponseEntity<?> processCryptoPayment(
            @RequestParam String walletAddress,
            @RequestParam String transactionHash,
            @RequestParam Long orderId,
            Authentication authentication) {
        
        try {
            // Get user from authentication
            User user = (User) userService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Get the order
            Optional<Order> orderOpt = orderService.getOrderById(orderId);
            if (!orderOpt.isPresent()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Order not found");
                return ResponseEntity.badRequest().body(error);
            }

            Order order = orderOpt.get();

            // Verify that the user owns this order
            if (!order.getBuyer().getId().equals(user.getId())) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "You don't have permission to pay for this order");
                return ResponseEntity.badRequest().body(error);
            }

            // Process the crypto payment
            boolean success = paymentService.processCryptoPayment(walletAddress, transactionHash, order);

            if (success) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Payment processed successfully");
                response.put("status", "SUCCESS");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Payment verification failed");
                error.put("status", "FAILED");
                return ResponseEntity.badRequest().body(error);
            }
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/verify/{transactionHash}")
    public ResponseEntity<?> verifyPayment(@PathVariable String transactionHash) {
        boolean isValid = paymentService.verifyPayment(transactionHash);
        
        Map<String, Object> response = new HashMap<>();
        response.put("isValid", isValid);
        response.put("status", paymentService.verifyPayment(transactionHash) ? "SUCCESS" : "FAILED");
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/webhook/crypto")
    public ResponseEntity<?> cryptoPaymentWebhook(@RequestBody Map<String, Object> payload) {
        // Process blockchain event/webhook
        String transactionHash = (String) payload.get("transactionHash");
        
        // Verify the transaction
        boolean isValid = paymentService.verifyPayment(transactionHash);
        
        if (isValid) {
            // Find the order associated with this transaction
            Optional<Order> orderOpt = paymentService.getOrderByTransactionHash(transactionHash);
            
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                // Update order status to completed
                orderService.updateOrderStatus(order.getId(), com.marketplace.web3.entity.OrderStatus.CONFIRMED);
            }
        }
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Webhook received");
        return ResponseEntity.ok(response);
    }
}