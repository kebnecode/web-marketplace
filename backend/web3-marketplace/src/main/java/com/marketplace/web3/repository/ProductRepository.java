package com.marketplace.web3.repository;

import com.marketplace.web3.entity.Product;
import com.marketplace.web3.entity.ProductStatus;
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
public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByStatus(ProductStatus status, Pageable pageable);
    List<Product> findByUserAndStatus(User user, ProductStatus status);
    Optional<Product> findByName(String name);
    Page<Product> findByStatusAndNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            ProductStatus status, String name, String description, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.status = :status AND p.user.id = :userId")
    Page<Product> findByStatusAndUserId(@Param("status") ProductStatus status, 
                                        @Param("userId") Long userId, Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.status = :status AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Product> findByStatusAndSearchTerm(@Param("status") ProductStatus status,
                                            @Param("searchTerm") String searchTerm,
                                            Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.status = :status AND p.category.id = :categoryId")
    Page<Product> findByStatusAndCategoryId(@Param("status") ProductStatus status,
                                           @Param("categoryId") Long categoryId,
                                           Pageable pageable);
    
    @Query("SELECT p FROM Product p WHERE p.status = :status AND p.category.id = :categoryId AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Product> findByStatusAndCategoryIdAndSearchTerm(@Param("status") ProductStatus status,
                                                         @Param("categoryId") Long categoryId,
                                                         @Param("searchTerm") String searchTerm,
                                                         Pageable pageable);
}