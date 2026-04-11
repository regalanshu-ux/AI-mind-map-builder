import React from 'react';
import { Link, useLocation } from 'react-router-dom';

export default function Navbar() {
  const loc = useLocation();
  return (
    <nav style={{
      position: 'fixed', top: 0, left: 0, right: 0, zIndex: 100,
      background: 'rgba(10,10,15,0.85)', backdropFilter: 'blur(20px)',
      borderBottom: '1px solid #2a2a3d', padding: '0 2rem',
      display: 'flex', alignItems: 'center', justifyContent: 'space-between',
      height: '64px'
    }}>
      <Link to="/" style={{ textDecoration: 'none', display: 'flex', alignItems: 'center', gap: '10px' }}>
        <div style={{
          width: 36, height: 36, borderRadius: '10px',
          background: 'linear-gradient(135deg, #7c3aed, #06b6d4)',
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          fontSize: '18px'
        }}>🧠</div>
        <span style={{ fontFamily: 'Space Mono', fontWeight: 700, fontSize: '1.1rem', color: '#e2e8f0' }}>
          MindMap<span style={{ color: '#7c3aed' }}>AI</span>
        </span>
      </Link>
      <div style={{ display: 'flex', gap: '1.5rem' }}>
        {[['/', 'Generate'], ['/history', 'History']].map(([path, label]) => (
          <Link key={path} to={path} style={{
            textDecoration: 'none', fontSize: '0.875rem', fontWeight: 500,
            color: loc.pathname === path ? '#a78bfa' : '#64748b',
            borderBottom: loc.pathname === path ? '2px solid #7c3aed' : '2px solid transparent',
            paddingBottom: '4px', transition: 'all 0.2s'
          }}>{label}</Link>
        ))}
      </div>
    </nav>
  );
}
