import React, { useState } from 'react';
import './AnimatedProductCard.css';

const AnimatedProductCard = ({ product, onClick }) => {
  const [isHovered, setIsHovered] = useState(false);

  return (
    <div 
      className={`animated-product-card ${isHovered ? 'hovered' : ''}`}
      onMouseEnter={() => setIsHovered(true)}
      onMouseLeave={() => setIsHovered(false)}
      onClick={onClick}
    >
      <div className="card-content">
        <div className="product-image-container">
          <img 
            src={product.imageUrls ? JSON.parse(product.imageUrls)[0] : '/placeholder-image.jpg'} 
            alt={product.name} 
            className="product-image animated-image"
          />
          <div className="product-badge">
            {product.quantity > 0 ? 'In Stock' : 'Out of Stock'}
          </div>
        </div>
        <div className="product-info">
          <h3 className="product-title">{product.name}</h3>
          <p className="product-description">{product.description.substring(0, 80)}...</p>
          <div className="product-price-container">
            <p className="product-price-naira">₦{product.price.toLocaleString()}</p>
            <p className="product-price-eth">{product.ethPrice} ETH</p>
          </div>
          <div className="product-meta">
            <span className="product-seller">By {product.user?.username || 'Vendor'}</span>
            <span className="product-quantity">{product.quantity} available</span>
          </div>
          <button className="animated-button">
            <span className="button-text">View Details</span>
          </button>
        </div>
      </div>
    </div>
  );
};

export default AnimatedProductCard;