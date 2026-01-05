import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { apiRequest, processCryptoPayment } from '../utils/api';
import { useWallet } from '../context/WalletContext';
import './Checkout.css';

const Checkout = () => {
  const [cartItems, setCartItems] = useState([]);
  const [shippingInfo, setShippingInfo] = useState({
    fullName: '',
    address: '',
    city: '',
    state: '',
    zipCode: '',
    country: ''
  });
  const [paymentMethod, setPaymentMethod] = useState('paypal'); // Default to PayPal
  const [loading, setLoading] = useState(false);
  const [orderPlaced, setOrderPlaced] = useState(false);
  const [transactionHash, setTransactionHash] = useState('');
  const navigate = useNavigate();
  const { address: walletAddress, isConnected } = useWallet();

  useEffect(() => {
    // Load cart items from localStorage
    const savedCart = localStorage.getItem('cart');
    if (savedCart) {
      setCartItems(JSON.parse(savedCart));
    }
  }, []);

  const getTotalNairaPrice = () => {
    return cartItems.reduce((total, item) => {
      const price = parseFloat(item.price || 0);
      return total + (price * item.quantity);
    }, 0).toFixed(2);
  };
  
  const getTotalEthPrice = () => {
    return cartItems.reduce((total, item) => {
      const ethPrice = parseFloat(item.ethPrice || 0);
      return total + (ethPrice * item.quantity);
    }, 0).toFixed(6);
  };

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setShippingInfo(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handlePayment = async () => {
    if (!shippingInfo.fullName || !shippingInfo.address || !shippingInfo.city || !shippingInfo.state || !shippingInfo.zipCode || !shippingInfo.country) {
      alert('Please fill in all shipping information');
      return;
    }

    setLoading(true);

    try {
      // Create order first
      const orderData = {
        orderItems: cartItems.map(item => ({
          productId: item.id,
          quantity: item.quantity,
          unitPrice: parseFloat(item.price)
        })),
        shippingAddress: `${shippingInfo.address}, ${shippingInfo.city}, ${shippingInfo.state}, ${shippingInfo.zipCode}, ${shippingInfo.country}`,
        billingAddress: `${shippingInfo.address}, ${shippingInfo.city}, ${shippingInfo.state}, ${shippingInfo.zipCode}, ${shippingInfo.country}`
      };

      const orderResponse = await apiRequest('/orders', {
        method: 'POST',
        body: JSON.stringify(orderData)
      });

      if (!orderResponse.success) {
        throw new Error('Failed to create order');
      }

      const orderId = orderResponse.data.id;

      // Process payment based on selected method
      if (paymentMethod === 'crypto') {
        if (!isConnected) {
          alert('Please connect your wallet first');
          setLoading(false);
          return;
        }

        // For crypto payment, we'll need the user to provide the transaction hash
        // This would normally happen after the user completes the transaction on their wallet
        if (!transactionHash) {
          alert('Please provide the transaction hash');
          setLoading(false);
          return;
        }

        const paymentResponse = await processCryptoPayment(walletAddress, transactionHash, orderId);
        if (paymentResponse.success) {
          setOrderPlaced(true);
          // Clear cart after successful order
          localStorage.removeItem('cart');
        } else {
          alert('Payment failed');
        }
      } else if (paymentMethod === 'paypal') {
        // PayPal payment processing
        const paypalResponse = await apiRequest(`/payments/paypal/create?orderId=${orderId}&cancelUrl=http://localhost:3000/cart&successUrl=http://localhost:3000/checkout`, {
          method: 'POST'
        });
        
        if (paypalResponse.success) {
          // Redirect to PayPal approval URL
          console.log('PayPal payment initiated', paypalResponse.data);
          setOrderPlaced(true);
          // Clear cart after successful order
          localStorage.removeItem('cart');
        } else {
          alert('PayPal payment failed');
        }
      } else if (paymentMethod === 'quickteller') {
        // Quickteller payment processing
        const quicktellerResponse = await apiRequest(`/payments/quickteller/initiate?orderId=${orderId}&customerEmail=user@example.com&customerPhone=1234567890`, {
          method: 'POST'
        });
        
        if (quicktellerResponse.success) {
          // Handle Quickteller payment
          console.log('Quickteller payment initiated', quicktellerResponse.data);
          setOrderPlaced(true);
          // Clear cart after successful order
          localStorage.removeItem('cart');
        } else {
          alert('Quickteller payment failed');
        }
      }
    } catch (error) {
      console.error('Checkout error:', error);
      alert('An error occurred during checkout');
    } finally {
      setLoading(false);
    }
  };

  if (orderPlaced) {
    return (
      <div className="checkout-success">
        <div className="success-container">
          <h1>Order Placed Successfully!</h1>
          <p>Thank you for your purchase. Your order has been placed successfully.</p>
          <button className="btn btn-primary" onClick={() => navigate('/')}>
            Continue Shopping
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="checkout">
      <div className="checkout-container">
        <h1>Checkout</h1>
        
        <div className="checkout-content">
          <div className="checkout-form">
            <h2>Shipping Information</h2>
            <div className="form-group">
              <label htmlFor="fullName">Full Name</label>
              <input
                type="text"
                id="fullName"
                name="fullName"
                value={shippingInfo.fullName}
                onChange={handleInputChange}
                required
              />
            </div>
            
            <div className="form-group">
              <label htmlFor="address">Address</label>
              <input
                type="text"
                id="address"
                name="address"
                value={shippingInfo.address}
                onChange={handleInputChange}
                required
              />
            </div>
            
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="city">City</label>
                <input
                  type="text"
                  id="city"
                  name="city"
                  value={shippingInfo.city}
                  onChange={handleInputChange}
                  required
                />
              </div>
              
              <div className="form-group">
                <label htmlFor="state">State</label>
                <input
                  type="text"
                  id="state"
                  name="state"
                  value={shippingInfo.state}
                  onChange={handleInputChange}
                  required
                />
              </div>
            </div>
            
            <div className="form-row">
              <div className="form-group">
                <label htmlFor="zipCode">ZIP Code</label>
                <input
                  type="text"
                  id="zipCode"
                  name="zipCode"
                  value={shippingInfo.zipCode}
                  onChange={handleInputChange}
                  required
                />
              </div>
              
              <div className="form-group">
                <label htmlFor="country">Country</label>
                <input
                  type="text"
                  id="country"
                  name="country"
                  value={shippingInfo.country}
                  onChange={handleInputChange}
                  required
                />
              </div>
            </div>
            
            <h2>Payment Method</h2>
            <div className="payment-methods">
              <label className="payment-option">
                <input
                  type="radio"
                  name="paymentMethod"
                  value="paypal"
                  checked={paymentMethod === 'paypal'}
                  onChange={(e) => setPaymentMethod(e.target.value)}
                />
                <span>PayPal</span>
              </label>
              
              <label className="payment-option">
                <input
                  type="radio"
                  name="paymentMethod"
                  value="quickteller"
                  checked={paymentMethod === 'quickteller'}
                  onChange={(e) => setPaymentMethod(e.target.value)}
                />
                <span>Quickteller</span>
              </label>
              
              <label className="payment-option">
                <input
                  type="radio"
                  name="paymentMethod"
                  value="crypto"
                  checked={paymentMethod === 'crypto'}
                  onChange={(e) => setPaymentMethod(e.target.value)}
                />
                <span>Cryptocurrency</span>
              </label>
            </div>
            
            {paymentMethod === 'crypto' && (
              <div className="crypto-payment-section">
                <h3>Cryptocurrency Payment</h3>
                <p>Connected Wallet: {isConnected ? walletAddress : 'Not connected'}</p>
                <div className="form-group">
                  <label htmlFor="transactionHash">Transaction Hash</label>
                  <input
                    type="text"
                    id="transactionHash"
                    value={transactionHash}
                    onChange={(e) => setTransactionHash(e.target.value)}
                    placeholder="Enter transaction hash after completing payment"
                  />
                </div>
              </div>
            )}
            
            <button 
              className="btn btn-primary checkout-btn" 
              onClick={handlePayment}
              disabled={loading}
            >
              {loading ? 'Processing...' : `Pay ₦${getTotalNairaPrice()} / ${getTotalEthPrice()} ETH`}
            </button>
          </div>
          
          <div className="checkout-summary">
            <h2>Order Summary</h2>
            <div className="order-items">
              {cartItems.map(item => (
                <div key={item.id} className="order-item">
                  <img 
                    src={item.imageUrls ? JSON.parse(item.imageUrls)[0] : '/placeholder-image.jpg'} 
                    alt={item.name} 
                    className="order-item-image"
                  />
                  <div className="order-item-details">
                    <h3>{item.name}</h3>
                    <p>Qty: {item.quantity}</p>
                    <div className="order-item-price-container">
                      <p className="order-item-price-naira">₦{(parseFloat(item.price) * item.quantity).toLocaleString()}</p>
                      <p className="order-item-price-eth">{(parseFloat(item.ethPrice) * item.quantity).toFixed(6)} ETH</p>
                    </div>
                  </div>
                </div>
              ))}
            </div>
            
            <div className="order-total">
              <div className="total-row">
                <span>Subtotal (Naira)</span>
                <span>₦{getTotalNairaPrice()}</span>
              </div>
              <div className="total-row">
                <span>Subtotal (ETH)</span>
                <span>{getTotalEthPrice()} ETH</span>
              </div>
              <div className="total-row">
                <span>Shipping</span>
                <span>$0.00</span>
              </div>
              <div className="total-row total">
                <span>Total</span>
                <span>${getTotalPrice()}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Checkout;