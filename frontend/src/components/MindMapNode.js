import React, { useState } from 'react';

function MindMapNode({ node, depth = 0, isLast = false }) {
  const [expanded, setExpanded] = useState(depth < 2);
  const [showDetails, setShowDetails] = useState(false);

  const hasChildren = node.children && node.children.length > 0;
  const isRoot = node.type === 'root';
  const isBranch = node.type === 'branch';
  const color = node.color || '#7c3aed';

  const nodeSize = isRoot ? 180 : isBranch ? 150 : 130;

  return (
    <div style={{
      display: 'flex', flexDirection: 'column', alignItems: 'center',
      position: 'relative', margin: '0 8px'
    }}>
      {/* Connector line from parent */}
      {depth > 0 && (
        <div style={{
          width: 2, height: 24,
          background: `linear-gradient(to bottom, ${color}80, ${color})`,
          marginBottom: 0
        }} />
      )}

      {/* Node box */}
      <div
        onClick={() => { setShowDetails(!showDetails); if (hasChildren) setExpanded(!expanded); }}
        style={{
          width: nodeSize,
          background: isRoot
            ? `linear-gradient(135deg, ${color}30, ${color}10)`
            : `rgba(28,28,40,0.9)`,
          border: `2px solid ${color}`,
          borderRadius: isRoot ? '50%' : '12px',
          padding: isRoot ? '20px' : '12px',
          textAlign: 'center',
          cursor: 'pointer',
          transition: 'all 0.2s',
          boxShadow: `0 0 20px ${color}30`,
          position: 'relative',
          zIndex: 2,
          ...(isRoot ? { height: nodeSize, display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center' } : {})
        }}
      >
        <div style={{ fontSize: isRoot ? '2rem' : '1.3rem', marginBottom: '4px' }}>
          {node.icon || '📌'}
        </div>
        <div style={{
          fontSize: isRoot ? '0.85rem' : '0.75rem', fontWeight: 700,
          color: color, lineHeight: 1.2, wordBreak: 'break-word'
        }}>
          {node.label}
        </div>
        {hasChildren && (
          <div style={{ fontSize: '0.6rem', color: '#475569', marginTop: '4px' }}>
            {expanded ? '▲' : '▼'} {node.children.length}
          </div>
        )}
      </div>

      {/* Detail popup */}
      {showDetails && (
        <div style={{
          position: 'absolute', top: '110%', left: '50%', transform: 'translateX(-50%)',
          width: 280, background: '#13131a',
          border: `1px solid ${color}60`, borderRadius: '12px',
          padding: '1rem', zIndex: 100,
          boxShadow: `0 8px 32px rgba(0,0,0,0.5), 0 0 0 1px ${color}30`
        }}
          onClick={e => e.stopPropagation()}
        >
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '8px' }}>
            <div style={{ fontSize: '0.85rem', fontWeight: 700, color: color }}>
              {node.icon} {node.label}
            </div>
            <button onClick={() => setShowDetails(false)}
              style={{ background: 'none', border: 'none', color: '#475569', cursor: 'pointer', fontSize: '1rem' }}>
              ✕
            </button>
          </div>
          {node.description && (
            <p style={{ fontSize: '0.75rem', color: '#94a3b8', marginBottom: '10px', lineHeight: 1.5 }}>
              {node.description}
            </p>
          )}
          {node.points && node.points.length > 0 && (
            <ul style={{ listStyle: 'none', padding: 0 }}>
              {node.points.map((pt, i) => (
                <li key={i} style={{
                  fontSize: '0.72rem', color: '#e2e8f0', padding: '4px 0',
                  borderBottom: '1px solid #1c1c28', display: 'flex', gap: '8px'
                }}>
                  <span style={{ color: color, flexShrink: 0 }}>▸</span>
                  <span>{pt}</span>
                </li>
              ))}
            </ul>
          )}
        </div>
      )}

      {/* Children */}
      {hasChildren && expanded && (
        <div style={{ position: 'relative', marginTop: 0 }}>
          {/* Horizontal connector line */}
          <div style={{
            width: 2, height: 20,
            background: `linear-gradient(to bottom, ${color}, ${color}80)`,
            margin: '0 auto'
          }} />
          <div style={{
            display: 'flex', alignItems: 'flex-start', justifyContent: 'center',
            gap: '0', position: 'relative'
          }}>
            {/* Top horizontal bar */}
            <div style={{
              position: 'absolute', top: 0, left: '10%', right: '10%',
              height: 2, background: `${color}60`
            }} />
            {node.children.map((child, i) => (
              <MindMapNode key={child.id || i} node={child} depth={depth + 1} isLast={i === node.children.length - 1} />
            ))}
          </div>
        </div>
      )}
    </div>
  );
}

export default MindMapNode;
