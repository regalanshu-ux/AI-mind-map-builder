import React, { useEffect, useState, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import MindMapNode from '../components/MindMapNode';
import RevisionSection from '../components/RevisionPanel';
import { downloadMindMapPDF } from '../utils/pdfExport';

export default function MindMapView() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [mindMap, setMindMap] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [activeTab, setActiveTab] = useState('visual');
  const [exporting, setExporting] = useState(false);
  const mapRef = useRef();

  useEffect(() => {
    axios.get(`/api/mindmap/${id}`)
      .then(res => { setMindMap(res.data); setLoading(false); })
      .catch(err => { setError(err.response?.data?.error || 'Failed to load'); setLoading(false); });
  }, [id]);

  const handlePDF = async () => {
    setExporting(true);
    try {
      downloadMindMapPDF(mindMap);
    } finally {
      setTimeout(() => setExporting(false), 2000);
    }
  };

  if (loading) return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100vh', flexDirection: 'column', gap: '1rem' }}>
      <div style={{
        width: 60, height: 60, borderRadius: '50%',
        border: '3px solid #2a2a3d', borderTop: '3px solid #7c3aed',
        animation: 'spin 1s linear infinite'
      }} />
      <p style={{ color: '#7c3aed' }}>Loading mind map...</p>
      <style>{`@keyframes spin { to { transform: rotate(360deg); } }`}</style>
    </div>
  );

  if (error) return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '100vh', flexDirection: 'column', gap: '1rem' }}>
      <p style={{ color: '#f87171' }}>⚠️ {error}</p>
      <button onClick={() => navigate('/')} style={{
        background: '#7c3aed', border: 'none', borderRadius: '8px',
        padding: '10px 20px', color: '#fff', cursor: 'pointer'
      }}>Go Home</button>
    </div>
  );

  if (!mindMap) return null;

  const branches = mindMap.tree?.children || [];

  return (
    <div style={{ paddingTop: '64px', minHeight: '100vh', background: '#0a0a0f' }}>
      {/* Header */}
      <div style={{
        borderBottom: '1px solid #2a2a3d', background: 'rgba(10,10,15,0.9)',
        backdropFilter: 'blur(20px)', padding: '1.25rem 2rem',
        display: 'flex', alignItems: 'center', justifyContent: 'space-between',
        flexWrap: 'wrap', gap: '1rem'
      }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '4px' }}>
            <button onClick={() => navigate('/')} style={{
              background: 'none', border: '1px solid #2a2a3d', borderRadius: '6px',
              color: '#64748b', cursor: 'pointer', padding: '4px 10px', fontSize: '0.8rem'
            }}>← Back</button>
            <div style={{
              fontSize: '0.7rem', color: '#475569', fontFamily: 'Space Mono',
              background: '#1c1c28', padding: '3px 10px', borderRadius: '4px'
            }}>AI Generated</div>
          </div>
          <h1 style={{ fontSize: '1.5rem', fontWeight: 800 }}>
            {mindMap.tree?.icon} {mindMap.topic}
          </h1>
          {mindMap.summary && (
            <p style={{ color: '#64748b', fontSize: '0.82rem', marginTop: '4px', maxWidth: 600 }}>
              {mindMap.summary}
            </p>
          )}
        </div>
        <div style={{ display: 'flex', gap: '10px', alignItems: 'center', flexWrap: 'wrap' }}>
          {/* Stats */}
          <div style={{ display: 'flex', gap: '8px' }}>
            {[
              { label: 'Branches', val: branches.length, color: '#7c3aed' },
              { label: 'Topics', val: branches.reduce((a, b) => a + (b.children?.length || 0), 0), color: '#06b6d4' }
            ].map(s => (
              <div key={s.label} style={{
                background: '#13131a', border: '1px solid #2a2a3d', borderRadius: '8px',
                padding: '6px 12px', textAlign: 'center'
              }}>
                <div style={{ fontSize: '1.1rem', fontWeight: 800, color: s.color }}>{s.val}</div>
                <div style={{ fontSize: '0.65rem', color: '#475569' }}>{s.label}</div>
              </div>
            ))}
          </div>
          <button onClick={handlePDF} disabled={exporting} style={{
            background: exporting ? '#2a2a3d' : 'linear-gradient(135deg, #f59e0b, #d97706)',
            border: 'none', borderRadius: '10px', padding: '10px 20px',
            color: '#fff', fontWeight: 700, cursor: exporting ? 'not-allowed' : 'pointer',
            fontSize: '0.875rem', display: 'flex', alignItems: 'center', gap: '6px',
            transition: 'all 0.2s'
          }}>
            {exporting ? '⏳ Exporting...' : '📄 Download PDF'}
          </button>
        </div>
      </div>

      {/* Tabs */}
      <div style={{ borderBottom: '1px solid #1c1c28', padding: '0 2rem', display: 'flex', gap: '0' }}>
        {[['visual', '🗺️ Mind Map'], ['revision', '📝 Revision Notes'], ['overview', '📊 Overview']].map(([key, label]) => (
          <button key={key} onClick={() => setActiveTab(key)} style={{
            background: 'none', border: 'none', borderBottom: activeTab === key ? '2px solid #7c3aed' : '2px solid transparent',
            color: activeTab === key ? '#a78bfa' : '#475569',
            padding: '12px 20px', cursor: 'pointer', fontSize: '0.875rem',
            fontWeight: activeTab === key ? 700 : 400, fontFamily: 'Sora', transition: 'all 0.2s'
          }}>{label}</button>
        ))}
      </div>

      {/* Visual Mind Map Tab */}
      {activeTab === 'visual' && (
        <div style={{ overflow: 'auto', padding: '3rem 2rem', minHeight: '70vh' }}>
          <div ref={mapRef} style={{ display: 'inline-block', minWidth: '100%' }}>
            {/* Root node centered */}
            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
              {mindMap.tree && <MindMapNode node={mindMap.tree} depth={0} />}
            </div>
          </div>
          <p style={{ textAlign: 'center', color: '#2a2a3d', fontSize: '0.75rem', marginTop: '2rem', fontFamily: 'Space Mono' }}>
            Click any node to see details • Click branches to expand/collapse
          </p>
        </div>
      )}

      {/* Revision Notes Tab */}
      {activeTab === 'revision' && (
        <div style={{ maxWidth: 900, margin: '0 auto', padding: '2rem' }}>
          <div style={{
            background: 'rgba(124,58,237,0.08)', border: '1px solid rgba(124,58,237,0.2)',
            borderRadius: '12px', padding: '1rem 1.5rem', marginBottom: '2rem',
            display: 'flex', alignItems: 'flex-start', gap: '12px'
          }}>
            <span style={{ fontSize: '1.5rem' }}>💡</span>
            <div>
              <div style={{ fontWeight: 700, color: '#a78bfa', marginBottom: '4px' }}>Revision Guide</div>
              <div style={{ color: '#64748b', fontSize: '0.85rem', lineHeight: 1.6 }}>
                Click on each section to expand. Study the key points and descriptions to build a comprehensive understanding of {mindMap.topic}.
              </div>
            </div>
          </div>

          {/* Root summary */}
          {mindMap.tree && (
            <div style={{
              background: 'rgba(124,58,237,0.1)', border: '2px solid rgba(124,58,237,0.4)',
              borderRadius: '12px', padding: '1.25rem', marginBottom: '1.5rem'
            }}>
              <h2 style={{ color: '#a78bfa', marginBottom: '12px', fontSize: '1.1rem' }}>
                {mindMap.tree.icon} {mindMap.tree.label} — Core Concept
              </h2>
              {mindMap.tree.description && <p style={{ color: '#94a3b8', fontSize: '0.85rem', lineHeight: 1.6, marginBottom: '12px' }}>{mindMap.tree.description}</p>}
              {mindMap.tree.points && (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
                  {mindMap.tree.points.map((pt, i) => (
                    <div key={i} style={{ display: 'flex', gap: '10px', fontSize: '0.82rem', color: '#e2e8f0' }}>
                      <span style={{ color: '#7c3aed', fontWeight: 700, fontFamily: 'Space Mono' }}>▸</span>
                      {pt}
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {branches.map((branch, i) => (
            <RevisionSection key={branch.id || i} node={branch} depth={0} />
          ))}
        </div>
      )}

      {/* Overview Tab */}
      {activeTab === 'overview' && (
        <div style={{ maxWidth: 1000, margin: '0 auto', padding: '2rem' }}>
          <div style={{
            display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))',
            gap: '1rem', marginBottom: '2rem'
          }}>
            {branches.map((branch, i) => (
              <div key={i} style={{
                background: '#13131a', border: `1px solid ${branch.color || '#2a2a3d'}40`,
                borderRadius: '14px', overflow: 'hidden',
                borderTop: `3px solid ${branch.color || '#7c3aed'}`
              }}>
                <div style={{ padding: '1rem', borderBottom: '1px solid #1c1c28' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
                    <span style={{ fontSize: '1.5rem' }}>{branch.icon}</span>
                    <div>
                      <div style={{ fontWeight: 700, fontSize: '0.9rem', color: branch.color || '#a78bfa' }}>
                        {branch.label}
                      </div>
                      <div style={{ fontSize: '0.7rem', color: '#475569' }}>
                        {branch.children?.length || 0} sub-topics
                      </div>
                    </div>
                  </div>
                  {branch.description && (
                    <p style={{ fontSize: '0.78rem', color: '#64748b', lineHeight: 1.5 }}>
                      {branch.description}
                    </p>
                  )}
                </div>
                <div style={{ padding: '0.75rem 1rem' }}>
                  {branch.children?.slice(0, 4).map((child, j) => (
                    <div key={j} style={{
                      display: 'flex', alignItems: 'center', gap: '8px',
                      padding: '5px 0', borderBottom: j < 3 ? '1px solid #1c1c28' : 'none',
                      fontSize: '0.78rem', color: '#94a3b8'
                    }}>
                      <span style={{ color: child.color || '#10b981', fontSize: '0.9rem' }}>{child.icon}</span>
                      {child.label}
                    </div>
                  ))}
                  {branch.children?.length > 4 && (
                    <div style={{ fontSize: '0.72rem', color: '#475569', marginTop: '6px', textAlign: 'center' }}>
                      +{branch.children.length - 4} more sub-topics
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>

          {/* Key Points Summary */}
          <div style={{
            background: '#13131a', border: '1px solid #2a2a3d', borderRadius: '14px', padding: '1.5rem'
          }}>
            <h3 style={{ color: '#a78bfa', marginBottom: '1rem', fontFamily: 'Space Mono', fontSize: '0.9rem' }}>
              QUICK REVISION BULLETS
            </h3>
            <div style={{ columns: 2, columnGap: '2rem' }}>
              {branches.flatMap(b => (b.points || []).slice(0, 2).map((pt, i) => (
                <div key={`${b.id}-${i}`} style={{
                  display: 'flex', gap: '8px', fontSize: '0.78rem', color: '#cbd5e1',
                  marginBottom: '8px', breakInside: 'avoid'
                }}>
                  <span style={{ color: b.color || '#7c3aed', flexShrink: 0 }}>▸</span>
                  {pt}
                </div>
              )))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
