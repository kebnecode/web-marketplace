import React, { useState, useEffect } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import AnimatedProductCard from './animations/AnimatedProductCard';
import AnimatedLoader from './animations/AnimatedLoader';
import './Products.css';

const Products = () => {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [currentPage, setCurrentPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState('');
  const [sortBy, setSortBy] = useState('id');
  const [sortDir, setSortDir] = useState('asc');
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  // Get initial params from URL
  useEffect(() => {
    const initialSearch = searchParams.get('q') || '';
    const initialCategory = searchParams.get('category') || '';
    setSearchTerm(initialSearch);
    setSelectedCategory(initialCategory);
  }, [searchParams]);

  useEffect(() => {
    fetchCategories();
  }, []);

  useEffect(() => {
    if (searchTerm) {
      searchProducts();
    } else {
      fetchProducts();
    }
  }, [searchTerm, selectedCategory, sortBy, sortDir, currentPage]);

  const fetchCategories = async () => {
    try {
      const response = await fetch('http://localhost:8080/api/categories');
      const data = await response.json();
      setCategories(data);
    } catch (error) {
      console.error('Error fetching categories:', error);
    }
  };

  const fetchProducts = async () => {
    try {
      let url = `http://localhost:8080/api/products?page=${currentPage}&size=12`;
      if (selectedCategory) url += `&categoryId=${selectedCategory}`;
      url += `&sortBy=${sortBy}&sortDir=${sortDir}`;
      
      const response = await fetch(url);
      const data = await response.json();
      setProducts(data.content || []);
      setTotalPages(data.totalPages);
      setLoading(false);
    } catch (error) {
      console.error('Error fetching products:', error);
      setLoading(false);
    }
  };

  const searchProducts = async () => {
    if (searchTerm.trim() === '') {
      fetchProducts();
      return;
    }
    
    try {
      let url = `http://localhost:8080/api/products/search?q=${searchTerm}&page=${currentPage}&size=12`;
      if (selectedCategory) url += `&categoryId=${selectedCategory}`;
      url += `&sortBy=${sortBy}&sortDir=${sortDir}`;
      
      const response = await fetch(url);
      const data = await response.json();
      setProducts(data.content || []);
      setTotalPages(data.totalPages);
      setLoading(false);
    } catch (error) {
      console.error('Error searching products:', error);
      setLoading(false);
    }
  };

  const handlePageChange = (newPage) => {
    if (newPage >= 0 && newPage < totalPages) {
      setCurrentPage(newPage);
    }
  };

  const handleCategoryChange = (e) => {
    setSelectedCategory(e.target.value);
    setCurrentPage(0); // Reset to first page when category changes
  };

  const handleSortChange = (e) => {
    setSortBy(e.target.value);
    setCurrentPage(0); // Reset to first page when sort changes
  };

  const handleSortDirChange = (e) => {
    setSortDir(e.target.value);
    setCurrentPage(0); // Reset to first page when sort direction changes
  };

  if (loading) {
    return <AnimatedLoader />;
  }

  return (
    <div className="products">
      <div className="products-header">
        <h1>All Products</h1>
        <div className="filters-container">
          <div className="search-container">
            <input
              type="text"
              placeholder="Search products..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="search-input"
            />
            <button className="search-btn">
              <i className="fas fa-search"></i>
            </button>
          </div>
          
          <div className="filter-controls">
            <select 
              value={selectedCategory} 
              onChange={handleCategoryChange}
              className="category-select"
            >
              <option value="">All Categories</option>
              {categories.map(category => (
                <option key={category.id} value={category.id}>
                  {category.name}
                </option>
              ))}
            </select>
            
            <select 
              value={sortBy} 
              onChange={handleSortChange}
              className="sort-select"
            >
              <option value="id">Default</option>
              <option value="name">Name</option>
              <option value="price">Price</option>
              <option value="createdAt">Newest</option>
            </select>
            
            <select 
              value={sortDir} 
              onChange={handleSortDirChange}
              className="sort-dir-select"
            >
              <option value="asc">Ascending</option>
              <option value="desc">Descending</option>
            </select>
          </div>
        </div>
      </div>

      <div className="product-grid">
        {products.map(product => (
          <AnimatedProductCard 
            key={product.id} 
            product={product} 
            onClick={() => navigate(`/product/${product.id}`)}
          />
        ))}
      </div>

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="pagination">
          <button 
            onClick={() => handlePageChange(currentPage - 1)} 
            disabled={currentPage === 0}
            className="pagination-btn"
          >
            Previous
          </button>
          <span className="pagination-info">
            Page {currentPage + 1} of {totalPages}
          </span>
          <button 
            onClick={() => handlePageChange(currentPage + 1)} 
            disabled={currentPage === totalPages - 1}
            className="pagination-btn"
          >
            Next
          </button>
        </div>
      )}
    </div>
  );
};

export default Products;