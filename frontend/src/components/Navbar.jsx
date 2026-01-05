import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import WalletButton from './WalletButton';
import './Navbar.css';

const Navbar = () => {
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  const [userRole, setUserRole] = useState('');
  const [username, setUsername] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    // Check if user is logged in by checking for token in localStorage
    const token = localStorage.getItem('token');
    const userData = localStorage.getItem('user');
    
    if (token && userData) {
      setIsLoggedIn(true);
      const user = JSON.parse(userData);
      setUsername(user.username);
      setUserRole(user.role);
    }
  }, []);

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setIsLoggedIn(false);
    setUserRole('');
    setUsername('');
    navigate('/');
  };

  return (
    <nav className="navbar">
      <div className="nav-container">
        <Link to="/" className="nav-logo">
          <h2>Naija Decentralized blockchain</h2>
        </Link>
        <ul className="nav-menu">
          <li className="nav-item">
            <Link to="/" className="nav-link">Home</Link>
          </li>
          <li className="nav-item">
            <Link to="/products" className="nav-link">Products</Link>
          </li>
          {isLoggedIn && (
            <>
              <li className="nav-item">
                <Link to="/dashboard" className="nav-link">Dashboard</Link>
              </li>
              {userRole === 'VENDOR' && (
                <li className="nav-item">
                  <Link to="/dashboard/products" className="nav-link">My Products</Link>
                </li>
              )}
              {userRole === 'ADMIN' && (
                <li className="nav-item">
                  <Link to="/admin" className="nav-link">Admin</Link>
                </li>
              )}
            </>
          )}
          <li className="nav-item cart-icon">
            <Link to="/cart" className="nav-link">
              <i className="fas fa-shopping-cart"></i> Cart
            </Link>
          </li>
        </ul>
        <div className="nav-auth">
          <WalletButton />
          {isLoggedIn ? (
            <div className="user-menu">
              <span>Welcome, {username}</span>
              <button onClick={handleLogout} className="btn btn-logout">Logout</button>
            </div>
          ) : (
            <>
              <Link to="/login" className="btn btn-login">Login</Link>
              <Link to="/register" className="btn btn-register">Register</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;