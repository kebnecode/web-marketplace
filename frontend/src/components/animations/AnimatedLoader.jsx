import React from 'react';
import './AnimatedLoader.css';

const AnimatedLoader = () => {
  return (
    <div className="animated-loader">
      <div className="spinner">
        <div className="spinner-circle"></div>
        <div className="spinner-circle spinner-circle-2"></div>
        <div className="spinner-circle spinner-circle-3"></div>
      </div>
      <p className="loading-text">Loading products...</p>
    </div>
  );
};

export default AnimatedLoader;