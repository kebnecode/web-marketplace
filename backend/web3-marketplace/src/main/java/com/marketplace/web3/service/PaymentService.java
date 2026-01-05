package com.marketplace.web3.service;

import com.marketplace.web3.entity.Order;
import com.marketplace.web3.entity.OrderItem;
import com.marketplace.web3.entity.PaymentMethod;
import com.marketplace.web3.entity.PaymentStatus;
import com.marketplace.web3.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class PaymentService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private Web3Service web3Service;

    public boolean processCryptoPayment(String walletAddress, String transactionHash, Order order) {
        try {
            // Validate the transaction on the blockchain
            if (web3Service.validateTransaction(transactionHash)) {
                // Update order status
                order.setPaymentMethod(PaymentMethod.CRYPTO_WALLET);
                order.setPaymentReference(transactionHash);
                order.setWalletAddress(walletAddress);
                order.setTransactionHash(transactionHash);
                order.setPaymentStatus(PaymentStatus.COMPLETED);
                
                // Update total amount if needed
                BigDecimal totalAmount = calculateOrderTotal(order);
                order.setTotalAmount(totalAmount);
                
                orderRepository.save(order);
                return true;
            } else {
                order.setPaymentStatus(PaymentStatus.FAILED);
                orderRepository.save(order);
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            order.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(order);
            return false;
        }
    }

    public boolean verifyPayment(String transactionHash) {
        String status = web3Service.getTransactionStatus(transactionHash);
        return "SUCCESS".equals(status);
    }

    public BigDecimal calculateOrderTotal(Order order) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItem item : order.getOrderItems()) {
            total = total.add(item.getTotalPrice());
        }
        return total;
    }

    public Optional<Order> getOrderByTransactionHash(String transactionHash) {
        // Find order by transaction hash
        return orderRepository.findByTransactionHash(transactionHash);
    }
}