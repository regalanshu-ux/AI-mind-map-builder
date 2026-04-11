import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';

export default function History() {
  const [maps, setMaps] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    axios.get('/api/mindmap').then(res => {
      setMaps(res.data);
      setLoading(false);
    }).catch(() => setLoading(false));
  }, []);

  const deleteMap = async (id) => {
    if (!window.confirm('Delete this mind map?')) return;
    await axios.delete(`/api/mindmap/${id}`);
    setMaps(maps.filter(m => m._id !== id));
  };

  return (
    <div style={{ paddingTop: '80px', minHeight: '100vh', padding: '80px 2rem 2rem' }}>
      <div style={{ maxWidth: 900, margin: '0 auto' }}>
        <h1 style={{ fontSize: '2rem', fontWeight: 800, marginBottom: '0.5rem' }}>
          📚 Your Mind Maps
        </h1>
        <p style={{ color: '#64748b', marginBottom: '2rem' }}>
          {maps.length} mind map{maps.length !== 1 ? 's' : ''} generated
        </p>

        {loading && <p style={{ color: '#475569' }}>Loading...</p>}

        {!loading && maps.length === 0 && (
          <div style={{
            textAlign: 'center', padding: '4rem', background: '#13131a',
            border: '1px solid #2a2a3d', borderRadius: '16px'
          }}>
            <div style={{ fontSize: '4rem', marginBottom: '1rem' }}>🧠</div>
            <p style={{ color: '#475569', marginBottom: '1.5rem' }}>No mind maps yet. Generate your first one!</p>
            <Link to="/" style={{
              background: 'linear-gradient(135deg, #7c3aed, #4f46e5)',
              color: '#fff', padding: '10px 24px', borderRadius: '10px',
              textDecoration: 'none', fontWeight: 600
            }}>Generate Now</Link>
          </div>
        )}

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '1rem' }}>
          {maps.map(m => {
            const branches = m.tree?.children?.length || 0;
            const created = new Date(m.createdAt).toLocaleDateString();
            return (
              <div key={m._id} style={{
                background: '#13131a', border: '1px solid #2a2a3d', borderRadius: '14px',
                overflow: 'hidden', transition: 'all 0.2s',
                borderTop: '3px solid #7c3aed'
              }}
                onMouseEnter={e => e.currentTarget.style.borderColor = '#7c3aed'}
                onMouseLeave={e => e.currentTarget.style.borderColor = '#2a2a3d'}
              >
                <div style={{ padding: '1.25rem' }}>
                  <div style={{ display: 'flex', alignItems: 'flex-start', justifyContent: 'space-between', gap: '8px' }}>
                    <div style={{ fontSize: '2rem' }}>{m.tree?.icon || '🧠'}</div>
                    <button onClick={() => deleteMap(m._id)} style={{
                      background: 'none', border: 'none', color: '#475569', cursor: 'pointer',
                      fontSize: '1rem', padding: '2px'
                    }} title="Delete">🗑️</button>
                  </div>
                  <h3 style={{ fontSize: '1rem', fontWeight: 700, margin: '8px 0 4px', color: '#e2e8f0' }}>
                    {m.topic}
                  </h3>
                  {m.summary && (
                    <p style={{ color: '#64748b', fontSize: '0.78rem', lineHeight: 1.5, marginBottom: '12px' }}>
                      {m.summary.slice(0, 120)}...
                    </p>
                  )}
                  <div style={{ display: 'flex', gap: '8px', marginBottom: '14px' }}>
                    <span style={{
                      background: 'rgba(124,58,237,0.15)', color: '#a78bfa',
                      fontSize: '0.7rem', padding: '3px 8px', borderRadius: '4px'
                    }}>{branches} branches</span>
                    <span style={{
                      background: '#1c1c28', color: '#475569',
                      fontSize: '0.7rem', padding: '3px 8px', borderRadius: '4px'
                    }}>{created}</span>
                  </div>
                  <Link to={`/map/${m._id}`} style={{
                    display: 'block', textAlign: 'center',
                    background: 'rgba(124,58,237,0.15)', border: '1px solid rgba(124,58,237,0.3)',
                    color: '#a78bfa', padding: '8px', borderRadius: '8px',
                    textDecoration: 'none', fontSize: '0.85rem', fontWeight: 600,
                    transition: 'all 0.2s'
                  }}>View Mind Map →</Link>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
