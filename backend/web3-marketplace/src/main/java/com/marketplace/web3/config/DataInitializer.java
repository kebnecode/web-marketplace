package com.marketplace.web3.config;

import com.marketplace.web3.entity.Category;
import com.marketplace.web3.entity.Product;
import com.marketplace.web3.entity.ProductStatus;
import com.marketplace.web3.entity.User;
import com.marketplace.web3.entity.UserRole;
import com.marketplace.web3.repository.CategoryRepository;
import com.marketplace.web3.repository.ProductRepository;
import com.marketplace.web3.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        // Only initialize if there are no products in the database
        if (productRepository.count() == 0) {
            initializeCategories();
            initializeProducts();
        }
    }

    private void initializeCategories() {
        List<String> categoryNames = Arrays.asList(
            "Electronics", "Fashion", "Home & Garden", "Sports", "Books", 
            "Beauty", "Toys", "Automotive", "Health", "Food"
        );

        for (String categoryName : categoryNames) {
            if (categoryRepository.findByName(categoryName).isEmpty()) {
                Category category = new Category();
                category.setName(categoryName);
                category.setDescription("Products in " + categoryName + " category");
                categoryRepository.save(category);
            }
        }
    }

    private void initializeProducts() {
        // Find the default admin user to use as vendor
        User adminUser = userRepository.findByUsername("admin").orElse(null);
        if (adminUser == null) {
            // If no admin user exists, create one
            adminUser = new User();
            adminUser.setUsername("admin");
            adminUser.setEmail("admin@marketplace.com");
            adminUser.setFirstName("Admin");
            adminUser.setLastName("User");
            adminUser.setPassword("$2a$10$DOWg3.q1qYqT7qYJvFVQ2O00kzqFVX00kzqFVX00kzqFVX00kzqFVX00kzq"); // Encoded 'admin' password
            adminUser.setRole(UserRole.ADMIN);
            adminUser.setEnabled(true);
            adminUser = userRepository.save(adminUser);
        }

        // Get categories
        Category electronics = categoryRepository.findByName("Electronics").orElse(null);
        Category fashion = categoryRepository.findByName("Fashion").orElse(null);
        Category homeGarden = categoryRepository.findByName("Home & Garden").orElse(null);
        Category sports = categoryRepository.findByName("Sports").orElse(null);
        Category books = categoryRepository.findByName("Books").orElse(null);
        Category beauty = categoryRepository.findByName("Beauty").orElse(null);

        // Create 20 sample products with realistic names, Ethereum prices, and Naira prices
        Product[] products = {
            createProduct("iPhone 15 Pro Max 256GB", 
                "Latest iPhone with A17 Pro chip and titanium design", 
                new BigDecimal("0.5"), 250000.0, 10, electronics, adminUser),
            createProduct("Samsung Galaxy S24 Ultra", 
                "Flagship Android smartphone with S Pen support", 
                new BigDecimal("0.4"), 200000.0, 15, electronics, adminUser),
            createProduct("MacBook Pro 14-inch M3", 
                "Professional laptop with M3 chip and 18-hour battery life", 
                new BigDecimal("1.2"), 600000.0, 8, electronics, adminUser),
            createProduct("Sony WH-1000XM5 Wireless Headphones", 
                "Industry-leading noise canceling with premium sound", 
                new BigDecimal("0.15"), 75000.0, 25, electronics, adminUser),
            createProduct("Dell XPS 13 Laptop", 
                "Ultrabook with 12th Gen Intel Core processor", 
                new BigDecimal("0.7"), 350000.0, 12, electronics, adminUser),
            createProduct("Nike Air Max 270", 
                "Running shoes with 270-degree visible Air Max unit", 
                new BigDecimal("0.08"), 40000.0, 50, fashion, adminUser),
            createProduct("Adidas Ultraboost 22", 
                "Running shoes with responsive BOOST midsole", 
                new BigDecimal("0.07"), 35000.0, 40, fashion, adminUser),
            createProduct("Levi's 501 Original Fit Jeans", 
                "Classic straight-leg jeans for men", 
                new BigDecimal("0.05"), 25000.0, 30, fashion, adminUser),
            createProduct("Gucci GG Supreme Canvas Tote", 
                "Designer tote bag with GG Supreme canvas", 
                new BigDecimal("0.8"), 400000.0, 5, fashion, adminUser),
            createProduct("Rolex Submariner Watch", 
                "Luxury diving watch with waterproof design", 
                new BigDecimal("5.0"), 2500000.0, 2, fashion, adminUser),
            createProduct("KitchenAid Artisan Stand Mixer", 
                "Professional-grade mixer with 10 speeds", 
                new BigDecimal("0.2"), 100000.0, 18, homeGarden, adminUser),
            createProduct("Dyson V15 Detect Cordless Vacuum", 
                "High-performance vacuum with laser dust detection", 
                new BigDecimal("0.3"), 150000.0, 10, homeGarden, adminUser),
            createProduct("Nespresso Vertuo Next Coffee Machine", 
                "Coffee and espresso machine with barcode recognition", 
                new BigDecimal("0.12"), 60000.0, 20, homeGarden, adminUser),
            createProduct("iRobot Roomba j7+ Self-Emptying Robot Vacuum", 
                "Smart robot vacuum with automatic dirt disposal", 
                new BigDecimal("0.45"), 225000.0, 7, homeGarden, adminUser),
            createProduct("Nikon D850 DSLR Camera", 
                "Professional camera with 45.7MP full-frame sensor", 
                new BigDecimal("0.9"), 450000.0, 6, electronics, adminUser),
            createProduct("Yonex EZONE 98 Tennis Racket", 
                "Tennis racket with ISOMETRIC frame technology", 
                new BigDecimal("0.1"), 50000.0, 22, sports, adminUser),
            createProduct("Wilson Pro Staff RF97 Autograph Tennis Racket", 
                "Signature racket of Roger Federer", 
                new BigDecimal("0.18"), 90000.0, 15, sports, adminUser),
            createProduct("Nike Dri-FIT Running Shorts", 
                "Moisture-wicking shorts for running and training", 
                new BigDecimal("0.03"), 15000.0, 60, sports, adminUser),
            createProduct("The Psychology of Money", 
                "Timeless lessons on wealth, greed, and happiness", 
                new BigDecimal("0.02"), 10000.0, 100, books, adminUser),
            createProduct("Sephora Collection Pro Brush Set", 
                "Set of professional makeup brushes", 
                new BigDecimal("0.06"), 30000.0, 35, beauty, adminUser)
        };

        for (Product product : products) {
            if (productRepository.findByName(product.getName()).isEmpty()) {
                productRepository.save(product);
            }
        }
    }

    private Product createProduct(String name, String description, BigDecimal ethPrice, 
                                 Double nairaPrice, int quantity, Category category, User vendor) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setEthPrice(ethPrice);
        product.setPrice(BigDecimal.valueOf(nairaPrice));
        product.setQuantity(quantity);
        product.setCategory(category);
        product.setUser(vendor);
        product.setStatus(ProductStatus.ACTIVE);
        product.setImageUrls("[\"https://picsum.photos/400/400?random=1\", \"https://picsum.photos/400/400?random=2\"]");
        return product;
    }
}