import React, { createContext, useContext, useReducer } from 'react';
import { ethers } from 'ethers';

// Initial state
const initialState = {
  isConnected: false,
  address: null,
  balance: null,
  chainId: null,
  provider: null,
  signer: null,
};

// Action types
const CONNECT_WALLET = 'CONNECT_WALLET';
const DISCONNECT_WALLET = 'DISCONNECT_WALLET';
const UPDATE_BALANCE = 'UPDATE_BALANCE';
const UPDATE_CHAIN = 'UPDATE_CHAIN';

// Wallet context
const WalletContext = createContext();

// Reducer function
const walletReducer = (state, action) => {
  switch (action.type) {
    case CONNECT_WALLET:
      return {
        ...state,
        isConnected: true,
        address: action.payload.address,
        provider: action.payload.provider,
        signer: action.payload.signer,
      };
    case DISCONNECT_WALLET:
      return {
        ...initialState,
      };
    case UPDATE_BALANCE:
      return {
        ...state,
        balance: action.payload,
      };
    case UPDATE_CHAIN:
      return {
        ...state,
        chainId: action.payload,
      };
    default:
      return state;
  }
};

// Wallet provider component
export const WalletProvider = ({ children }) => {
  const [state, dispatch] = useReducer(walletReducer, initialState);

  // Connect wallet function (simplified)
  const connectWallet = async () => {
    try {
      // Check if MetaMask is installed
      if (window.ethereum) {
        // Request account access
        const accounts = await window.ethereum.request({
          method: 'eth_requestAccounts',
        });
        
        const provider = new ethers.providers.Web3Provider(window.ethereum);
        const signer = provider.getSigner();
        const network = await provider.getNetwork();
        
        dispatch({
          type: CONNECT_WALLET,
          payload: {
            address: accounts[0],
            provider,
            signer,
          },
        });
        
        dispatch({
          type: UPDATE_CHAIN,
          payload: network.chainId,
        });
        
        // Update balance
        updateBalance(provider, accounts[0]);
      } else {
        alert('Please install MetaMask to use this feature');
      }
    } catch (error) {
      console.error('Error connecting wallet:', error);
    }
  };

  // Disconnect wallet function
  const disconnectWallet = () => {
    dispatch({ type: DISCONNECT_WALLET });
  };

  // Update balance function
  const updateBalance = async (provider, address) => {
    if (provider && address) {
      const balance = await provider.getBalance(address);
      const balanceInEth = ethers.utils.formatEther(balance);
      dispatch({
        type: UPDATE_BALANCE,
        payload: balanceInEth,
      });
    }
  };

  // Check if wallet is connected
  const checkConnection = async () => {
    if (window.ethereum) {
      const accounts = await window.ethereum.request({ method: 'eth_accounts' });
      if (accounts.length > 0) {
        const provider = new ethers.providers.Web3Provider(window.ethereum);
        const network = await provider.getNetwork();
        
        dispatch({
          type: CONNECT_WALLET,
          payload: {
            address: accounts[0],
            provider,
            signer: provider.getSigner(),
          },
        });
        
        dispatch({
          type: UPDATE_CHAIN,
          payload: network.chainId,
        });
        
        updateBalance(provider, accounts[0]);
      }
    }
  };

  // Initialize connection check
  React.useEffect(() => {
    checkConnection();
    
    // Add event listeners for account and network changes
    if (window.ethereum) {
      window.ethereum.on('accountsChanged', (accounts) => {
        if (accounts.length === 0) {
          disconnectWallet();
        } else {
          const provider = new ethers.providers.Web3Provider(window.ethereum);
          dispatch({
            type: CONNECT_WALLET,
            payload: {
              address: accounts[0],
              provider,
              signer: provider.getSigner(),
            },
          });
          updateBalance(provider, accounts[0]);
        }
      });
      
      window.ethereum.on('chainChanged', (chainId) => {
        dispatch({
          type: UPDATE_CHAIN,
          payload: parseInt(chainId),
        });
      });
    }
  }, []);

  const value = {
    ...state,
    connectWallet,
    disconnectWallet,
    updateBalance,
  };

  return <WalletContext.Provider value={value}>{children}</WalletContext.Provider>;
};

// Custom hook to use wallet context
export const useWallet = () => {
  const context = useContext(WalletContext);
  if (!context) {
    throw new Error('useWallet must be used within a WalletProvider');
  }
  return context;
};