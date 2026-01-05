package com.marketplace.web3.controller;

import com.marketplace.web3.entity.Order;
import com.marketplace.web3.entity.User;
import com.marketplace.web3.service.OrderService;
import com.marketplace.web3.service.UserService;
import com.marketplace.web3.service.payment.PayPalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/payments/paypal")
public class PayPalController {

    @Autowired
    private PayPalService paypalService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @PostMapping("/create")
    public ResponseEntity<?> createPayment(
            @RequestParam Long orderId,
            @RequestParam String cancelUrl,
            @RequestParam String successUrl,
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

            // Create PayPal payment
            var payment = paypalService.createPayment(order, cancelUrl, successUrl);
            
            if (payment != null) {
                Map<String, Object> response = new HashMap<>();
                response.put("paymentId", payment.getId());
                response.put("approvalUrl", payment.getLinks().stream()
                    .filter(link -> "approval_url".equals(link.getRel()))
                    .findFirst()
                    .map(link -> link.getHref())
                    .orElse(null));
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Failed to create PayPal payment"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/execute")
    public ResponseEntity<?> executePayment(
            @RequestParam String paymentId,
            @RequestParam String payerId,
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

            // Process PayPal payment
            boolean success = paypalService.processPayPalPayment(paymentId, payerId, order);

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

    @GetMapping("/details/{paymentId}")
    public ResponseEntity<?> getPaymentDetails(@PathVariable String paymentId) {
        try {
            var payment = paypalService.getPaymentDetails(paymentId);
            if (payment != null) {
                return ResponseEntity.ok(payment);
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Payment not found"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}