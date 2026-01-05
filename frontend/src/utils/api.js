// API utility functions
const API_BASE_URL = 'http://localhost:8080/api';

// Function to get token from localStorage
const getAuthToken = () => {
  return localStorage.getItem('token');
};

// Generic API request function
export const apiRequest = async (endpoint, options = {}) => {
  const url = `${API_BASE_URL}${endpoint}`;
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  };

  // Add authorization header if token exists
  const token = getAuthToken();
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  try {
    const response = await fetch(url, {
      ...options,
      headers,
    });

    // Handle different response types
    if (response.headers.get('content-type')?.includes('application/json')) {
      const data = await response.json();
      return { success: response.ok, data, response };
    } else {
      return { success: response.ok, response };
    }
  } catch (error) {
    console.error('API request error:', error);
    return { success: false, error: error.message };
  }
};

// Authentication API calls
export const login = async (credentials) => {
  return apiRequest('/auth/signin', {
    method: 'POST',
    body: JSON.stringify(credentials),
  });
};

export const register = async (userData, isVendor = false) => {
  const endpoint = isVendor ? '/auth/signup-vendor' : '/auth/signup';
  return apiRequest(endpoint, {
    method: 'POST',
    body: JSON.stringify(userData),
  });
};

// Product API calls
export const getProducts = async (page = 0, size = 12) => {
  return apiRequest(`/products?page=${page}&size=${size}`);
};

export const getProductById = async (id) => {
  return apiRequest(`/products/${id}`);
};

export const searchProducts = async (query, page = 0, size = 12) => {
  return apiRequest(`/products/search?q=${query}&page=${page}&size=${size}`);
};

export const createProduct = async (productData, images) => {
  const formData = new FormData();
  formData.append('product', new Blob([JSON.stringify(productData)], { type: 'application/json' }));
  
  images.forEach((image, index) => {
    formData.append('images', image);
  });

  return apiRequest('/products', {
    method: 'POST',
    body: formData,
    headers: {}, // Don't set Content-Type header as it will be set automatically with boundary
  });
};

// Wallet/Payment API calls
export const processCryptoPayment = async (walletAddress, transactionHash, orderId) => {
  return apiRequest('/payments/crypto/process', {
    method: 'POST',
    body: JSON.stringify({
      walletAddress,
      transactionHash,
      orderId
    }),
  });
};

export const verifyPayment = async (transactionHash) => {
  return apiRequest(`/payments/verify/${transactionHash}`);
};


// Cart API calls
export const addToCart = async (cartItem) => {
  return apiRequest('/cart', {
    method: 'POST',
    body: JSON.stringify(cartItem),
  });
};

export const getCart = async () => {
  return apiRequest('/cart');
};

export const removeFromCart = async (productId) => {
  return apiRequest(`/cart/${productId}`, {
    method: 'DELETE',
  });
};

export const updateCartItemQuantity = async (productId, quantity) => {
  return apiRequest(`/cart/${productId}/quantity`, {
    method: 'PUT',
    body: JSON.stringify({ quantity }),
  });
};

// Order API calls
export const createOrder = async (orderData) => {
  return apiRequest('/orders', {
    method: 'POST',
    body: JSON.stringify(orderData),
  });
};

export const getUserOrders = async (page = 0, size = 10) => {
  return apiRequest(`/orders?page=${page}&size=${size}`);
};

// Category API calls
export const getCategories = async () => {
  return apiRequest('/categories');
};

export const getCategoryById = async (id) => {
  return apiRequest(`/categories/${id}`);
};

// Admin API calls
export const getAllUsers = async (page = 0, size = 10) => {
  return apiRequest(`/admin/users?page=${page}&size=${size}`);
};

export const getAllProducts = async (page = 0, size = 10) => {
  return apiRequest(`/admin/products?page=${page}&size=${size}`);
};

export const getAllOrders = async (page = 0, size = 10) => {
  return apiRequest(`/admin/orders?page=${page}&size=${size}`);
};

export const updateUserRole = async (userId, role) => {
  return apiRequest(`/admin/users/${userId}/role`, {
    method: 'PUT',
    body: JSON.stringify({ role }),
  });
};

export const updateProductStatus = async (productId, status) => {
  return apiRequest(`/admin/products/${productId}/status`, {
    method: 'PUT',
    body: JSON.stringify({ status }),
  });
};

export const updateOrderStatus = async (orderId, status) => {
  return apiRequest(`/admin/orders/${orderId}/status`, {
    method: 'PUT',
    body: JSON.stringify({ status }),
  });
};

// Payment API calls
export const createPayment = async (paymentData) => {
  return apiRequest('/payments', {
    method: 'POST',
    body: JSON.stringify(paymentData),
  });
};