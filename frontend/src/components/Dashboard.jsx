import React from 'react';
import { useWallet } from '../context/WalletContext';
import './Dashboard.css';

const Dashboard = () => {
  const { account, connectWallet, disconnectWallet, isConnected } = useWallet();

  return (
    <div className="dashboard">
      <div className="dashboard-container">
        <h1>Dashboard</h1>
        <div className="dashboard-content">
          <div className="wallet-section">
            <h2>Wallet Information</h2>
            {isConnected ? (
              <div className="wallet-info">
                <p><strong>Connected Wallet:</strong> {account}</p>
                <button className="btn btn-secondary" onClick={disconnectWallet}>
                  Disconnect Wallet
                </button>
              </div>
            ) : (
              <div className="wallet-connect">
                <p>Connect your wallet to interact with the marketplace</p>
                <button className="btn btn-primary" onClick={connectWallet}>
                  Connect Wallet
                </button>
              </div>
            )}
          </div>
          
          <div className="dashboard-section">
            <h2>Your Activity</h2>
            <p>Recent activity and orders will appear here.</p>
          </div>
          
          <div className="dashboard-section">
            <h2>Quick Actions</h2>
            <div className="quick-actions">
              <button className="btn btn-outline">View Orders</button>
              <button className="btn btn-outline">Manage Products</button>
              <button className="btn btn-outline">Update Profile</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;