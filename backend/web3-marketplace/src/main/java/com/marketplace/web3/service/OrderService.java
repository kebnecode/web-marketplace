package com.marketplace.web3.service;

import com.marketplace.web3.entity.Order;
import com.marketplace.web3.entity.OrderStatus;
import com.marketplace.web3.entity.User;
import com.marketplace.web3.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    public Page<Order> getOrdersByUser(User user, Pageable pageable) {
        return orderRepository.findByBuyer(user, pageable);
    }

    public Order updateOrderStatus(Long orderId, OrderStatus status) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            Order order = orderOpt.get();
            order.setStatus(status);
            return orderRepository.save(order);
        } else {
            throw new RuntimeException("Order not found");
        }
    }

    public Page<Order> getOrdersForUser(Long userId, Pageable pageable) {
        return orderRepository.findOrdersByBuyerOrSeller(userId, pageable);
    }
}