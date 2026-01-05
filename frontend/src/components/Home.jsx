import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import './Home.css';

const Home = () => {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Fetch featured products from the backend
    fetchProducts();
  }, []);

  const fetchProducts = async () => {
    try {
      const response = await fetch('http://localhost:8080/api/products?size=8');
      const data = await response.json();
      setProducts(data.content || []);
      setLoading(false);
    } catch (error) {
      console.error('Error fetching products:', error);
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="spinner"></div>;
  }

  return (
    <div className="home">
      <section className="hero">
        <div className="hero-content">
          <h1>Welcome to Web3 Marketplace</h1>
          <p>Buy and sell products with cryptocurrency and traditional payment methods</p>
          <div className="hero-buttons">
            <Link to="/products" className="btn btn-primary btn-animated">Shop Now</Link>
            <Link to="/register" className="btn btn-secondary btn-animated">Sell Products</Link>
          </div>
        </div>
      </section>

      <section className="featured-products">
        <h2>Featured Products</h2>
        <div className="product-grid">
          {products.map(product => (
            <div key={product.id} className="product-card slide-in">
              <img 
                src={product.imageUrls ? JSON.parse(product.imageUrls)[0] : '/placeholder-image.jpg'} 
                alt={product.name} 
                className="product-image"
              />
              <div className="product-info">
                <h3>{product.name}</h3>
                <p className="product-price">₦{product.price?.toLocaleString()}</p>
                <Link to={`/product/${product.id}`} className="btn btn-sm btn-primary">View Details</Link>
              </div>
            </div>
          ))}
        </div>
        <div className="text-center">
          <Link to="/products" className="btn btn-outline">View All Products</Link>
        </div>
      </section>

      <section className="features">
        <div className="feature-grid">
          <div className="feature-card">
            <i className="fas fa-shield-alt"></i>
            <h3>Secure Payments</h3>
            <p>Safe and secure transactions with multiple payment options</p>
          </div>
          <div className="feature-card">
            <i className="fas fa-wallet"></i>
            <h3>Wallet Integration</h3>
            <p>Connect your crypto wallet for seamless transactions</p>
          </div>
          <div className="feature-card">
            <i className="fas fa-globe"></i>
            <h3>Global Marketplace</h3>
            <p>Buy and sell from anywhere in the world</p>
          </div>
        </div>
      </section>
    </div>
  );
};

export default Home;