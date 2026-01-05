package com.marketplace.web3.controller;

import com.marketplace.web3.entity.Order;
import com.marketplace.web3.entity.OrderItem;
import com.marketplace.web3.entity.Product;
import com.marketplace.web3.entity.User;
import com.marketplace.web3.entity.OrderStatus;
import com.marketplace.web3.entity.PaymentMethod;
import com.marketplace.web3.entity.PaymentStatus;
import com.marketplace.web3.repository.OrderRepository;
import com.marketplace.web3.repository.ProductRepository;
import com.marketplace.web3.repository.UserRepository;
import com.marketplace.web3.service.OrderService;
import com.marketplace.web3.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserService userService;

    // Create a new order
    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest request, Authentication authentication) {
        try {
            // Get the authenticated user
            User buyer = userService.getUserByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Create order
            Order order = new Order(buyer);
            order.setOrderNumber("ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            order.setShippingAddress(request.getShippingAddress());
            order.setBillingAddress(request.getBillingAddress());
            order.setPaymentMethod(request.getPaymentMethod());
            
            // Calculate total amount and create order items
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (OrderItemRequest itemRequest : request.getItems()) {
                Product product = productRepository.findById(itemRequest.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found: " + itemRequest.getProductId()));
                
                // Check if product is available
                if (product.getQuantity() < itemRequest.getQuantity()) {
                    return ResponseEntity.badRequest().body("Insufficient quantity for product: " + product.getName());
                }
                
                // Calculate item total
                BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
                totalAmount = totalAmount.add(itemTotal);
                
                // Create order item
                OrderItem orderItem = new OrderItem();
                orderItem.setProduct(product);
                orderItem.setQuantity(itemRequest.getQuantity());
                orderItem.setUnitPrice(product.getPrice());
                orderItem.setTotalPrice(itemTotal);
                
                if (order.getOrderItems() == null) {
                    order.setOrderItems(List.of(orderItem));
                    order.getOrderItems().clear(); // Clear the immutable list
                }
                
                if (order.getOrderItems() == null) {
                    order.setOrderItems(java.util.stream.Stream.of(orderItem).collect(Collectors.toList()));
                } else {
                    order.getOrderItems().add(orderItem);
                }
                
                // Reduce product quantity
                product.setQuantity(product.getQuantity() - itemRequest.getQuantity());
                productRepository.save(product);
            }
            
            order.setTotalAmount(totalAmount);
            order.setCreatedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());
            
            // Save the order
            Order savedOrder = orderService.saveOrder(order);
            return ResponseEntity.ok(savedOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating order: " + e.getMessage());
        }
    }

    // Get order by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderById(@PathVariable Long id, Authentication authentication) {
        try {
            Order order = orderService.getOrderById(id)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            
            // Check if user has permission to view this order
            User user = userService.getUserByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            if (!order.getBuyer().getId().equals(user.getId()) && !user.getRoles().contains("ROLE_ADMIN")) {
                return ResponseEntity.status(403).body("Access denied");
            }
            
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error retrieving order: " + e.getMessage());
        }
    }

    // Get all orders for authenticated user
    @GetMapping
    public ResponseEntity<?> getUserOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            Authentication authentication) {
        
        try {
            User user = userService.getUserByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Sort sort = sortDir.equalsIgnoreCase("asc") ? 
                Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);
            
            Page<Order> orders = orderService.getOrdersForUser(user.getId(), pageable);
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error retrieving orders: " + e.getMessage());
        }
    }

    // Update order status (admin only)
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long id, @RequestBody UpdateOrderStatusRequest request) {
        try {
            Order updatedOrder = orderService.updateOrderStatus(id, request.getStatus());
            return ResponseEntity.ok(updatedOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating order status: " + e.getMessage());
        }
    }

    // Update payment status
    @PutMapping("/{id}/payment-status")
    public ResponseEntity<?> updatePaymentStatus(@PathVariable Long id, @RequestBody UpdatePaymentStatusRequest request, Authentication authentication) {
        try {
            User user = userService.getUserByUsername(authentication.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            Order order = orderService.getOrderById(id)
                    .orElseThrow(() -> new RuntimeException("Order not found"));
            
            // Only allow updating payment status if user is the buyer or admin
            if (!order.getBuyer().getId().equals(user.getId()) && !user.getRoles().contains("ROLE_ADMIN")) {
                return ResponseEntity.status(403).body("Access denied");
            }
            
            order.setPaymentStatus(request.getPaymentStatus());
            order.setPaymentReference(request.getPaymentReference());
            order.setTransactionHash(request.getTransactionHash());
            order.setWalletAddress(request.getWalletAddress());
            order.setUpdatedAt(LocalDateTime.now());
            
            Order updatedOrder = orderService.saveOrder(order);
            return ResponseEntity.ok(updatedOrder);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error updating payment status: " + e.getMessage());
        }
    }

    // DTOs
    public static class CreateOrderRequest {
        private List<OrderItemRequest> items;
        private String shippingAddress;
        private String billingAddress;
        private PaymentMethod paymentMethod;

        // Getters and setters
        public List<OrderItemRequest> getItems() { return items; }
        public void setItems(List<OrderItemRequest> items) { this.items = items; }
        
        public String getShippingAddress() { return shippingAddress; }
        public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
        
        public String getBillingAddress() { return billingAddress; }
        public void setBillingAddress(String billingAddress) { this.billingAddress = billingAddress; }
        
        public PaymentMethod getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(PaymentMethod paymentMethod) { this.paymentMethod = paymentMethod; }
    }

    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;

        // Getters and setters
        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }

    public static class UpdateOrderStatusRequest {
        private OrderStatus status;

        // Getters and setters
        public OrderStatus getStatus() { return status; }
        public void setStatus(OrderStatus status) { this.status = status; }
    }

    public static class UpdatePaymentStatusRequest {
        private PaymentStatus paymentStatus;
        private String paymentReference;
        private String transactionHash;
        private String walletAddress;

        // Getters and setters
        public PaymentStatus getPaymentStatus() { return paymentStatus; }
        public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }
        
        public String getPaymentReference() { return paymentReference; }
        public void setPaymentReference(String paymentReference) { this.paymentReference = paymentReference; }
        
        public String getTransactionHash() { return transactionHash; }
        public void setTransactionHash(String transactionHash) { this.transactionHash = transactionHash; }
        
        public String getWalletAddress() { return walletAddress; }
        public void setWalletAddress(String walletAddress) { this.walletAddress = walletAddress; }
    }
}