import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import MindMapView from './pages/MindMapView';
import History from './pages/History';
import Navbar from './components/Navbar';

export default function App() {
  return (
    <Router>
      <div className="noise-overlay" />
      <Navbar />
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/map/:id" element={<MindMapView />} />
        <Route path="/history" element={<History />} />
      </Routes>
    </Router>
  );
}
