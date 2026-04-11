import React, { useState } from 'react';

function RevisionSection({ node, depth = 0 }) {
  const [open, setOpen] = useState(depth === 0);
  const color = node.color || '#7c3aed';
  const hasChildren = node.children && node.children.length > 0;

  return (
    <div style={{ marginBottom: depth === 0 ? '16px' : '8px' }}>
      <div
        onClick={() => setOpen(!open)}
        style={{
          display: 'flex', alignItems: 'center', gap: '10px',
          padding: `${depth === 0 ? '14px' : '10px'} 16px`,
          background: depth === 0 ? `rgba(28,28,40,0.9)` : `rgba(19,19,26,0.6)`,
          border: `1px solid ${color}40`, borderRadius: '10px',
          cursor: 'pointer', marginLeft: `${depth * 20}px`,
          transition: 'all 0.2s'
        }}
      >
        <span style={{ fontSize: depth === 0 ? '1.3rem' : '1rem' }}>{node.icon}</span>
        <span style={{ flex: 1, fontWeight: depth === 0 ? 700 : 600, fontSize: depth === 0 ? '0.95rem' : '0.85rem', color }}>
          {node.label}
        </span>
        <span style={{ color: '#475569', fontSize: '0.75rem' }}>{open ? '▲' : '▼'}</span>
      </div>

      {open && (
        <div style={{ marginLeft: `${(depth + 1) * 20}px`, marginTop: '8px' }}>
          {node.description && (
            <div style={{
              background: 'rgba(19,19,26,0.4)', border: `1px solid ${color}20`,
              borderRadius: '8px', padding: '10px 14px', marginBottom: '8px',
              fontSize: '0.82rem', color: '#94a3b8', lineHeight: 1.6,
              borderLeft: `3px solid ${color}`
            }}>
              {node.description}
            </div>
          )}
          {node.points && node.points.length > 0 && (
            <div style={{ marginBottom: '8px' }}>
              {node.points.map((pt, i) => (
                <div key={i} style={{
                  display: 'flex', gap: '10px', padding: '6px 12px',
                  fontSize: '0.8rem', color: '#cbd5e1',
                  borderBottom: '1px solid #1c1c28'
                }}>
                  <span style={{ color, fontWeight: 700, flexShrink: 0 }}>0{i + 1}</span>
                  <span style={{ lineHeight: 1.5 }}>{pt}</span>
                </div>
              ))}
            </div>
          )}
          {hasChildren && node.children.map((child, i) => (
            <RevisionSection key={child.id || i} node={child} depth={depth + 1} />
          ))}
        </div>
      )}
    </div>
  );
}

export default RevisionSection;
