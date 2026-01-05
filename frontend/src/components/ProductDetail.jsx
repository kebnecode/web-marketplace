import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useWallet } from '../context/WalletContext';
import { addToCart } from '../utils/api';
import './ProductDetail.css';

const ProductDetail = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { account, connectWallet } = useWallet();
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [selectedImage, setSelectedImage] = useState(0);

  useEffect(() => {
    const fetchProduct = async () => {
      try {
        const response = await fetch(`http://localhost:8080/api/products/${id}`);
        if (response.ok) {
          const data = await response.json();
          setProduct(data);
          setSelectedImage(0);
        } else {
          setError('Product not found');
        }
      } catch (err) {
        setError('Error loading product');
      } finally {
        setLoading(false);
      }
    };

    fetchProduct();
  }, [id]);

  const handleAddToCart = async () => {
    if (!account) {
      alert('Please connect your wallet first');
      connectWallet();
      return;
    }

    if (!product) return;

    try {
      const cartItem = {
        productId: product.id,
        quantity: quantity
      };

      await addToCart(cartItem);
      alert('Product added to cart!');
    } catch (error) {
      console.error('Error adding to cart:', error);
      alert('Error adding product to cart');
    }
  };

  const handleBuyNow = () => {
    if (!account) {
      alert('Please connect your wallet first');
      connectWallet();
      return;
    }

    if (!product) return;

    // Add to cart and redirect to checkout
    handleAddToCart().then(() => {
      setTimeout(() => {
        navigate('/checkout');
      }, 1000);
    });
  };

  if (loading) {
    return (
      <div className="product-detail-loading">
        <div className="loading-spinner"></div>
        <p>Loading product...</p>
      </div>
    );
  }

  if (error || !product) {
    return (
      <div className="product-detail-error">
        <h2>Product Not Found</h2>
        <button onClick={() => navigate('/products')}>Back to Products</button>
      </div>
    );
  }

  const allImages = [product.imageUrl, ...(product.additionalImages || [])].filter(img => img);

  return (
    <div className="product-detail">
      <div className="product-detail-container">
        <div className="product-images">
          <div className="main-image">
            <img 
              src={allImages[selectedImage] || product.imageUrl} 
              alt={product.name}
              onError={(e) => {
                e.target.src = 'https://via.placeholder.com/400x400?text=No+Image';
              }}
            />
          </div>
          {allImages.length > 1 && (
            <div className="thumbnail-gallery">
              {allImages.map((image, index) => (
                <div 
                  key={index} 
                  className={`thumbnail ${selectedImage === index ? 'active' : ''}`}
                  onClick={() => setSelectedImage(index)}
                >
                  <img 
                    src={image} 
                    alt={`${product.name} ${index + 1}`}
                    onError={(e) => {
                      e.target.src = 'https://via.placeholder.com/100x100?text=No+Image';
                    }}
                  />
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="product-info">
          <h1 className="product-name">{product.name}</h1>
          <div className="product-meta">
            <div className="product-price-container">
              <span className="product-price-naira">₦{product.price?.toLocaleString()}</span>
              <span className="product-price-eth">{product.ethPrice} ETH</span>
            </div>
            <div className="product-rating">
              <span className="rating-stars">
                {'★'.repeat(Math.floor(product.rating || 0))}
                {'☆'.repeat(5 - Math.floor(product.rating || 0))}
              </span>
              <span className="rating-value">({product.rating || 0})</span>
            </div>
          </div>

          <div className="product-vendor">
            <span className="vendor-label">Sold by:</span>
            <span className="vendor-name">{product.user?.username || 'Unknown Vendor'}</span>
          </div>

          <div className="product-availability">
            <span className={`availability ${product.quantity > 0 ? 'in-stock' : 'out-of-stock'}`}>
              {product.quantity > 0 ? `In Stock (${product.quantity} available)` : 'Out of Stock'}
            </span>
          </div>

          <div className="product-description">
            <h3>Description</h3>
            <p>{product.description}</p>
          </div>

          <div className="product-specifications">
            <h3>Specifications</h3>
            <ul>
              <li><strong>Category:</strong> {product.category?.name || 'N/A'}</li>
              <li><strong>Brand:</strong> {product.brand || 'N/A'}</li>
              <li><strong>Condition:</strong> {product.condition || 'N/A'}</li>
              <li><strong>Weight:</strong> {product.weight || 'N/A'}</li>
              <li><strong>Dimensions:</strong> {product.dimensions || 'N/A'}</li>
            </ul>
          </div>

          <div className="product-actions">
            <div className="quantity-selector">
              <label htmlFor="quantity">Quantity:</label>
              <div className="quantity-controls">
                <button 
                  onClick={() => setQuantity(Math.max(1, quantity - 1))}
                  disabled={product.quantity <= 0}
                >
                  -
                </button>
                <input 
                  type="number" 
                  id="quantity"
                  value={quantity} 
                  onChange={(e) => setQuantity(Math.max(1, parseInt(e.target.value) || 1))}
                  min="1"
                  max={product.quantity}
                  disabled={product.quantity <= 0}
                />
                <button 
                  onClick={() => setQuantity(Math.min(product.quantity, quantity + 1))}
                  disabled={product.quantity <= 0}
                >
                  +
                </button>
              </div>
            </div>

            <div className="action-buttons">
              <button 
                className="add-to-cart-btn"
                onClick={handleAddToCart}
                disabled={product.quantity <= 0}
              >
                Add to Cart
              </button>
              <button 
                className="buy-now-btn"
                onClick={handleBuyNow}
                disabled={product.quantity <= 0}
              >
                Buy Now
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProductDetail;