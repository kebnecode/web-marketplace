import React from 'react';
import './AdminPanel.css';

const AdminPanel = () => {
  return (
    <div className="admin-panel">
      <div className="admin-container">
        <h1>Admin Dashboard</h1>
        <div className="admin-content">
          <div className="admin-section">
            <h2>Manage Users</h2>
            <div className="admin-actions">
              <button className="btn btn-outline">View Users</button>
              <button className="btn btn-outline">Manage Roles</button>
            </div>
          </div>
          
          <div className="admin-section">
            <h2>Manage Products</h2>
            <div className="admin-actions">
              <button className="btn btn-outline">View Products</button>
              <button className="btn btn-outline">Approve Products</button>
            </div>
          </div>
          
          <div className="admin-section">
            <h2>Manage Orders</h2>
            <div className="admin-actions">
              <button className="btn btn-outline">View Orders</button>
              <button className="btn btn-outline">Process Orders</button>
            </div>
          </div>
          
          <div className="admin-section">
            <h2>System Overview</h2>
            <div className="stats">
              <div className="stat-card">
                <h3>Total Users</h3>
                <p>0</p>
              </div>
              <div className="stat-card">
                <h3>Total Products</h3>
                <p>0</p>
              </div>
              <div className="stat-card">
                <h3>Total Orders</h3>
                <p>0</p>
              </div>
              <div className="stat-card">
                <h3>Revenue</h3>
                <p>$0.00</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminPanel;