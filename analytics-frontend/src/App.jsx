import React, { useEffect, useState } from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, AreaChart, Area } from 'recharts';
import FilterSidebar from './components/FilterSidebar';
import './App.css';

function App() {
  const [data, setData] = useState([]);
  const [isLive, setIsLive] = useState(true);

  useEffect(() => {

    if (!isLive) return;
    const eventSource = new EventSource("http://localhost:8080/api/analytics/stream/PURCHASE");
    eventSource.onmessage = (event) => {
          const newEvent = JSON.parse(event.data);
          setData(prev => [...prev.slice(-19), {
            time: new Date(newEvent.timestamp).toLocaleTimeString(),
            amount: Math.round(newEvent.value)
          }]);
        };
        return () => eventSource.close();
      }, [isLive]);

      const handleSearchResults = (results) => {
        setIsLive(false); // Pause the live stream
        const formatted = results.map(r => ({
          time: new Date(r.timestamp).toLocaleTimeString(),
          amount: Math.round(r.value)
        }));
        setData(formatted);
      };

  return (
    <div className="app-layout">
        <FilterSidebar
          onSearchExecuted={handleSearchResults}
          onReset={() => setIsLive(true)}
          currentData={data} // Pass current chart data
          isLive={isLive}    // Pass current mode
        />
    <div className="dashboard-container">
      <header className="dashboard-header">
        <div className={`status-indicator ${isLive ? 'live' : 'paused'}`}>
          <span className="pulse"></span>
          {isLive ? "LIVE STREAM" : "HISTORICAL SEARCH"}
        </div>
        <h1>Enterprise Revenue Stream</h1>
      </header>


      <main className="chart-card">
        <div className="chart-info">
          <div className="stat">
            <label>Current Volatility</label>
            <p>± {data.length > 0 ? (data[data.length-1].amount % 5).toFixed(1) : 0}%</p>
          </div>
          <div className="stat">
            <label>Active Connections</label>
            <p>1,248</p>
          </div>
        </div>

        <div className="chart-wrapper">
          <ResponsiveContainer width="100%" height={400}>
            {/* Using AreaChart for a more "filled" professional look */}
            <AreaChart data={data}>
              <defs>
                <linearGradient id="colorAmt" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#00ff88" stopOpacity={0.3}/>
                  <stop offset="95%" stopColor="#00ff88" stopOpacity={0}/>
                </linearGradient>
              </defs>
              <CartesianGrid strokeDasharray="3 3" stroke="#21262d" vertical={false} />
              <XAxis dataKey="time" stroke="#8b949e" fontSize={12} tickLine={false} axisLine={false} />
              <YAxis stroke="#8b949e" fontSize={12} tickLine={false} axisLine={false} />
              <Tooltip
                contentStyle={{ backgroundColor: '#161b22', border: '1px solid #30363d', borderRadius: '8px' }}
                itemStyle={{ color: '#00ff88' }}
              />
              <Area
                type="monotone"
                dataKey="amount"
                stroke="#00ff88"
                fillOpacity={1}
                fill="url(#colorAmt)"
                strokeWidth={3}
                isAnimationActive={false}
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </main>
      </div>
    </div>
  );
}

export default App;