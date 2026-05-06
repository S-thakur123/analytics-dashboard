import React, { useState } from 'react';
import axios from 'axios';
import { generatePDF } from '../utils/reportGenerator';

const FilterSidebar = ({ onSearchExecuted, onReset, currentData, isLive }) => {
  const [filters, setFilters] = useState({ min: '', max: '', userId: '' });
  const [loading, setLoading] = useState(false);

  const handleSearch = async () => {
    setLoading(true);
    try {
      let url = "http://localhost:8080/api/analytics/search/";
      let params = {};

      if (filters.userId) {
        url += "user-search";
        params = { userId: filters.userId };
      } else if (filters.min || filters.max) {
        url += "range";
        params = { min: filters.min || 0, max: filters.max || 99999 };
      }

      const response = await axios.get(url, { params });
      onSearchExecuted(response.data); // Pass results back to parent
    } catch (err) {
      console.error("Search failed", err);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="sidebar">
      <h3>Advanced Filters</h3>
      <div className="filter-group">
        <label>User ID Pattern</label>
        <input
          type="text"
          placeholder="e.g. user_1"
          value={filters.userId}
          onChange={(e) => setFilters({...filters, userId: e.target.value})}
        />
      </div>

      <div className="filter-group">
        <label>Value Range ($)</label>
        <div className="range-inputs">
          <input
            type="number" placeholder="Min"
            onChange={(e) => setFilters({...filters, min: e.target.value})}
          />
          <input
            type="number" placeholder="Max"
            onChange={(e) => setFilters({...filters, max: e.target.value})}
          />
        </div>
      </div>

      <button className="search-btn" onClick={handleSearch}>
        {loading ? "Searching..." : "Apply Filters"}
      </button>

      <button className="download-btn" onClick={() => generatePDF(currentData, isLive)}
              disabled={currentData.length === 0}
      >
              📥 Download PDF
      </button>

      <button className="reset-btn" onClick={onReset}>Clear & Go Live</button>
    </div>
  );
};

export default FilterSidebar;