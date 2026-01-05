# Web3 Marketplace

A complete Web3-enabled marketplace application with cryptocurrency and traditional payment support, built with Spring Boot and React.

## Table of Contents
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Setup Instructions](#setup-instructions)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Endpoints](#api-endpoints)
- [Payment Integration](#payment-integration)
- [Admin Panel](#admin-panel)
- [Wallet Integration](#wallet-integration)
- [Deployment](#deployment)

## Features

### User Features
- User registration and authentication
- Product browsing and search
- Shopping cart functionality
- Multiple payment options (crypto and traditional)
- Order management

### Vendor Features
- Product upload with image support
- Product management (update/delete)
- Order tracking
- Sales analytics

### Admin Features
- User management (roles, activation)
- Product moderation
- Order management
- System statistics
- Category management

### Technical Features
- JWT-based authentication
- Role-based access control
- Responsive UI with animations
- Web3 wallet integration
- Paystack payment gateway
- H2 database
- RESTful API

## Tech Stack

### Backend
- Java 17
- Spring Boot 3.2.0
- Spring Security
- JWT Authentication
- Spring Data JPA
- Hibernate
- H2 Database
- Web3J for blockchain integration
- Paystack SDK

### Frontend
- React 18
- React Router DOM
- Vite
- CSS3 with animations
- Ethers.js for wallet integration

## Project Structure

```
marketplace/
├── backend/
│   └── web3-marketplace/
│       ├── src/
│       │   └── main/
│       │       ├── java/com/marketplace/web3/
│       │       │   ├── config/          # Configuration classes
│       │       │   ├── controller/      # REST controllers
│       │       │   ├── dto/             # Data transfer objects
│       │       │   ├── entity/          # JPA entities
│       │       │   ├── repository/      # JPA repositories
│       │       │   ├── security/        # Security utilities
│       │       │   ├── service/         # Business logic
│       │       │   └── util/            # Utility classes
│       │       └── resources/
│       └── pom.xml
└── frontend/
    ├── src/
    │   ├── components/      # React components
    │   ├── context/         # React contexts
    │   ├── utils/           # Utility functions
    │   ├── App.jsx          # Main app component
    │   └── main.jsx         # App entry point
    ├── public/
    ├── package.json
    └── vite.config.js
```

## Setup Instructions

### Prerequisites
- Java 17 or higher
- Node.js 16 or higher
- npm or yarn
- Git

### Backend Setup

1. Navigate to the backend directory:
```bash
cd marketplace/backend/web3-marketplace
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

### Frontend Setup

1. Navigate to the frontend directory:
```bash
cd marketplace/frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm run dev
```

## Configuration

### Backend Configuration

The application uses `application.properties` for configuration:

```properties
# Server configuration
server.port=8080

# H2 Database configuration
spring.datasource.url=jdbc:h2:mem:marketplace
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA / Hibernate configuration
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# H2 Console
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JWT Configuration
app.jwtSecret=your-jwt-secret-key
app.jwtExpirationMs=86400000

# Web3 Configuration
web3.network.url=https://sepolia.infura.io/v3/YOUR_INFURA_PROJECT_ID

# Paystack Configuration
paystack.secret.key=sk_test_YOUR_PAYSTACK_SECRET_KEY

# File upload configuration
app.upload.dir=uploads
spring.servlet.multipart.enabled=true
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
```

### Frontend Configuration

The frontend uses Vite with proxy configuration in `vite.config.js`:

```javascript
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    open: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        secure: false,
      }
    }
  }
})
```

## Running the Application

### Development Mode

1. Start the backend server:
```bash
cd marketplace/backend/web3-marketplace
mvn spring-boot:run
```

2. In a new terminal, start the frontend:
```bash
cd marketplace/frontend
npm run dev
```

The application will be available at `http://localhost:3000`

### Production Build

1. Build the backend:
```bash
cd marketplace/backend/web3-marketplace
mvn clean package
```

2. Run the packaged application:
```bash
java -jar target/web3-marketplace-0.0.1-SNAPSHOT.jar
```

3. Build the frontend:
```bash
cd marketplace/frontend
npm run build
```

## API Endpoints

### Authentication
- `POST /api/auth/signup` - User registration
- `POST /api/auth/signup-vendor` - Vendor registration
- `POST /api/auth/signin` - User login

### Products
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create product (auth required)
- `PUT /api/products/{id}` - Update product (auth required)
- `DELETE /api/products/{id}` - Delete product (auth required)
- `GET /api/products/search?q={query}` - Search products
- `GET /api/products/vendor/{userId}` - Get products by vendor

### Payments
- `POST /api/payments/crypto/process` - Process crypto payment
- `GET /api/payments/verify/{transactionHash}` - Verify payment
- `POST /api/payments/paystack/initialize` - Initialize Paystack transaction
- `POST /api/payments/paystack/verify` - Verify Paystack transaction

### Admin
- `GET /api/admin/users` - Get all users
- `PUT /api/admin/users/{id}/role` - Update user role
- `DELETE /api/admin/users/{id}` - Deactivate user
- `GET /api/admin/products` - Get all products
- `PUT /api/admin/products/{id}/status` - Update product status
- `GET /api/admin/orders` - Get all orders
- `PUT /api/admin/orders/{id}/status` - Update order status
- `GET /api/admin/stats` - Get marketplace statistics

## Payment Integration

### Crypto Payments
The application supports cryptocurrency payments through Web3 integration:
- Wallet connection via MetaMask
- Transaction processing and verification
- Blockchain transaction status checking

### Traditional Payments
Paystack integration for traditional payments:
- Credit card processing
- Bank transfer options
- Multiple payment methods
- Webhook handling

## Admin Panel

The admin panel provides comprehensive management tools:
- User management with role assignment
- Product moderation
- Order tracking and status updates
- Sales and system statistics
- Category management

Access the admin panel by logging in with admin credentials and navigating to `/admin`.

## Wallet Integration

The frontend includes wallet connection functionality:
- MetaMask integration
- Balance display
- Transaction processing
- Network switching support

## Deployment

### Docker Deployment (Optional)

Create a `Dockerfile` for the backend:

```dockerfile
FROM openjdk:17-jdk-slim

COPY backend/web3-marketplace/target/web3-marketplace-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app.jar"]
```

For the frontend, use a web server like Nginx to serve the build files.

### Environment Variables

For production, set these environment variables:

Backend:
- `SPRING_DATASOURCE_URL` - Database connection URL
- `SPRING_DATASOURCE_USERNAME` - Database username
- `SPRING_DATASOURCE_PASSWORD` - Database password
- `APP_JWTSECRET` - JWT secret key
- `WEB3_NETWORK_URL` - Web3 network endpoint
- `PAYSTACK_SECRET_KEY` - Paystack secret key

## Troubleshooting

### Common Issues

1. **Port conflicts**: Ensure ports 8080 and 3000 are available
2. **Database connection**: Verify H2 console is accessible at `/h2-console`
3. **CORS errors**: Check proxy configuration in `vite.config.js`
4. **Wallet connection**: Ensure MetaMask is installed and configured

### API Testing

Use the H2 console at `http://localhost:8080/h2-console` to inspect the database during development.

## Security

- Passwords are encrypted using BCrypt
- JWT tokens with expiration
- Role-based access control
- Input validation and sanitization
- Secure session management

## License

This project is licensed under the MIT License - see the LICENSE file for details.