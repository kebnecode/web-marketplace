package com.marketplace.web3.repository;

import com.marketplace.web3.entity.Order;
import com.marketplace.web3.entity.OrderStatus;
import com.marketplace.web3.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByBuyer(User buyer, Pageable pageable);
    List<Order> findByBuyerAndStatus(User buyer, OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.buyer.id = :userId OR o.id IN " +
           "(SELECT oi.product.user.id FROM OrderItem oi WHERE oi.order.id = o.id AND oi.product.user.id = :userId)")
    Page<Order> findOrdersByBuyerOrSeller(@Param("userId") Long userId, Pageable pageable);
    
    Optional<Order> findByTransactionHash(String transactionHash);
    Optional<Order> findByPaymentReference(String paymentReference);
}