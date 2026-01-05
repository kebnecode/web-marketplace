import React from 'react';
import { useWallet } from '../context/WalletContext';
import './WalletButton.css';

const WalletButton = () => {
  const { isConnected, address, balance, connectWallet, disconnectWallet } = useWallet();

  const formatAddress = (addr) => {
    if (!addr) return '';
    return `${addr.substring(0, 6)}...${addr.substring(addr.length - 4)}`;
  };

  return (
    <div className="wallet-button">
      {isConnected ? (
        <div className="connected-wallet">
          <span className="wallet-address">{formatAddress(address)}</span>
          <span className="wallet-balance">{balance ? `${parseFloat(balance).toFixed(4)} ETH` : '0.00 ETH'}</span>
          <button onClick={disconnectWallet} className="btn btn-disconnect">Disconnect</button>
        </div>
      ) : (
        <button onClick={connectWallet} className="btn btn-connect">Connect Wallet</button>
      )}
    </div>
  );
};

export default WalletButton;