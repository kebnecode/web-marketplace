package com.marketplace.web3.service;

import com.marketplace.web3.dto.ProductDto;
import com.marketplace.web3.entity.Category;
import com.marketplace.web3.entity.Product;
import com.marketplace.web3.entity.ProductStatus;
import com.marketplace.web3.entity.User;
import com.marketplace.web3.repository.CategoryRepository;
import com.marketplace.web3.repository.ProductRepository;
import com.marketplace.web3.repository.UserRepository;
import com.marketplace.web3.util.FileUploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public Page<Product> getProducts(Pageable pageable) {
        return productRepository.findByStatus(ProductStatus.ACTIVE, pageable);
    }
    
    public Page<Product> getProducts(Pageable pageable, Long categoryId) {
        if (categoryId != null) {
            return productRepository.findByStatusAndCategoryId(ProductStatus.ACTIVE, categoryId, pageable);
        }
        return productRepository.findByStatus(ProductStatus.ACTIVE, pageable);
    }

    public Product createProduct(Product product, User user, List<MultipartFile> images) throws IOException {
        // Set the vendor
        product.setUser(user);
        product.setStatus(ProductStatus.ACTIVE);

        // Process and save images
        if (images != null && !images.isEmpty()) {
            List<String> imageUrls = new ArrayList<>();
            for (MultipartFile image : images) {
                if (!image.isEmpty()) {
                    String fileName = FileUploadUtil.uploadFile(image, uploadDir);
                    imageUrls.add("/uploads/" + fileName);
                }
            }
            // Store as JSON string
            product.setImageUrls(generateJsonArray(imageUrls));
        }

        return productRepository.save(product);
    }

    public Product updateProduct(Long productId, Product updatedProduct, User user, List<MultipartFile> newImages) throws IOException {
        Optional<Product> existingProductOpt = productRepository.findById(productId);

        if (existingProductOpt.isPresent()) {
            Product existingProduct = existingProductOpt.get();

            // Check if the current user is the owner of the product
            if (!existingProduct.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("You don't have permission to update this product");
            }

            // Update product details
            existingProduct.setName(updatedProduct.getName());
            existingProduct.setDescription(updatedProduct.getDescription());
            existingProduct.setPrice(updatedProduct.getPrice());
            existingProduct.setQuantity(updatedProduct.getQuantity());
            existingProduct.setCategory(updatedProduct.getCategory());
            existingProduct.setEthPrice(updatedProduct.getEthPrice());

            // Process and save new images
            if (newImages != null && !newImages.isEmpty()) {
                List<String> imageUrls = new ArrayList<>();
                
                // Add existing images if they exist
                if (existingProduct.getImageUrls() != null && !existingProduct.getImageUrls().isEmpty()) {
                    List<String> existingImageUrls = parseJsonArray(existingProduct.getImageUrls());
                    imageUrls.addAll(existingImageUrls);
                }
                
                // Add new images
                for (MultipartFile image : newImages) {
                    if (!image.isEmpty()) {
                        String fileName = FileUploadUtil.uploadFile(image, uploadDir);
                        imageUrls.add("/uploads/" + fileName);
                    }
                }
                
                existingProduct.setImageUrls(generateJsonArray(imageUrls));
            }

            return productRepository.save(existingProduct);
        } else {
            throw new RuntimeException("Product not found");
        }
    }

    public void deleteProduct(Long productId, User user) {
        Optional<Product> productOpt = productRepository.findById(productId);

        if (productOpt.isPresent()) {
            Product product = productOpt.get();

            // Check if the current user is the owner of the product
            if (!product.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("You don't have permission to delete this product");
            }

            // For soft delete, update status
            product.setStatus(ProductStatus.DELETED);
            productRepository.save(product);
        } else {
            throw new RuntimeException("Product not found");
        }
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Page<Product> getProductsByVendor(Long userId, Pageable pageable) {
        return productRepository.findByStatusAndUserId(ProductStatus.ACTIVE, userId, pageable);
    }

    public Page<Product> searchProducts(String searchTerm, Pageable pageable) {
        return productRepository.findByStatusAndSearchTerm(ProductStatus.ACTIVE, searchTerm, pageable);
    }
    
    public Page<Product> searchProducts(String searchTerm, Pageable pageable, Long categoryId) {
        if (categoryId != null) {
            return productRepository.findByStatusAndCategoryIdAndSearchTerm(ProductStatus.ACTIVE, categoryId, searchTerm, pageable);
        }
        return productRepository.findByStatusAndSearchTerm(ProductStatus.ACTIVE, searchTerm, pageable);
    }

    private String generateJsonArray(List<String> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(items.get(i)).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    private List<String> parseJsonArray(String jsonArray) {
        if (jsonArray == null || jsonArray.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Remove brackets and quotes
        String content = jsonArray.replace("[", "").replace("]", "").replace("\"", "");
        if (content.isEmpty()) {
            return new ArrayList<>();
        }
        
        String[] items = content.split(",");
        return Arrays.asList(items);
    }
    
    // Methods to convert Product to ProductDto
    public ProductDto convertToDto(Product product) {
        if (product == null) return null;
        
        String username = null;
        String categoryName = null;
        
        if (product.getUser() != null) {
            username = product.getUser().getUsername();
        }
        
        if (product.getCategory() != null) {
            categoryName = product.getCategory().getName();
        }
        
        return new ProductDto(
            product.getId(),
            product.getName(),
            product.getDescription(),
            product.getPrice(),
            product.getEthPrice(),
            product.getQuantity(),
            product.getStatus(),
            product.getImageUrls(),
            product.getContractAddress(),
            product.getTokenId(),
            product.getUser() != null ? product.getUser().getId() : null,
            username,
            product.getCategory() != null ? product.getCategory().getId() : null,
            categoryName,
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }
    
    public Page<ProductDto> getProductsDto(Pageable pageable) {
        Page<Product> products = productRepository.findByStatus(ProductStatus.ACTIVE, pageable);
        return products.map(this::convertToDto);
    }
    
    public Page<ProductDto> getProductsDto(Pageable pageable, Long categoryId) {
        if (categoryId != null) {
            Page<Product> products = productRepository.findByStatusAndCategoryId(ProductStatus.ACTIVE, categoryId, pageable);
            return products.map(this::convertToDto);
        }
        Page<Product> products = productRepository.findByStatus(ProductStatus.ACTIVE, pageable);
        return products.map(this::convertToDto);
    }
    
    public Optional<ProductDto> getProductByIdDto(Long id) {
        Optional<Product> productOpt = productRepository.findById(id);
        return productOpt.map(this::convertToDto);
    }
    
    public Page<ProductDto> getProductsByVendorDto(Long userId, Pageable pageable) {
        Page<Product> products = productRepository.findByStatusAndUserId(ProductStatus.ACTIVE, userId, pageable);
        return products.map(this::convertToDto);
    }
    
    public Page<ProductDto> searchProductsDto(String searchTerm, Pageable pageable) {
        Page<Product> products = productRepository.findByStatusAndSearchTerm(ProductStatus.ACTIVE, searchTerm, pageable);
        return products.map(this::convertToDto);
    }
    
    public Page<ProductDto> searchProductsDto(String searchTerm, Pageable pageable, Long categoryId) {
        if (categoryId != null) {
            Page<Product> products = productRepository.findByStatusAndCategoryIdAndSearchTerm(ProductStatus.ACTIVE, categoryId, searchTerm, pageable);
            return products.map(this::convertToDto);
        }
        Page<Product> products = productRepository.findByStatusAndSearchTerm(ProductStatus.ACTIVE, searchTerm, pageable);
        return products.map(this::convertToDto);
    }
}