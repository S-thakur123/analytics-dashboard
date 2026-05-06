import React, { useEffect, useState } from 'react';
import axios from 'axios';

const StatsBar = () => {
  const [topUsers, setTopUsers] = useState({});

  useEffect(() => {
    const fetchStats = async () => {
      try {
        const res = await axios.get("http://localhost:8080/api/analytics/search/top-spenders");
        setTopUsers(res.data);
      } catch (e) { console.error("Stats failed", e); }
    };

    fetchStats();
    const interval = setInterval(fetchStats, 5000); // Refresh stats every 5s
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="stats-bar">
      {Object.entries(topUsers).map(([user, total]) => (
        <div key={user} className="stat-card">
          <span className="user-id">{user}</span>
          <span className="user-total">${total.toLocaleString(undefined, {minimumFractionDigits: 2})}</span>
        </div>
      ))}
    </div>
  );
};

export default StatsBar;