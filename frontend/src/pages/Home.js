import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';

const suggestions = [
  'Machine Learning', 'Photosynthesis', 'World War II',
  'React.js', 'Human Anatomy', 'Quantum Physics',
  'French Revolution', 'Data Structures', 'Climate Change'
];

export default function Home() {
  const [topic, setTopic] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const generate = async (t) => {
    const q = t || topic;
    if (!q.trim()) return;
    setLoading(true);
    setError('');
    try {
      const res = await axios.post('/api/mindmap/generate', { topic: q });
      navigate(`/map/${res.data.mindMap._id}`);
    } catch (e) {
      setError(e.response?.data?.error || 'Failed to generate. Make sure Ollama is running with llama3.');
      setLoading(false);
    }
  };

  return (
    <div style={{
      minHeight: '100vh', display: 'flex', flexDirection: 'column',
      alignItems: 'center', justifyContent: 'center',
      padding: '6rem 2rem 4rem', position: 'relative'
    }}>
      {/* Glow blobs */}
      <div style={{
        position: 'absolute', top: '20%', left: '10%',
        width: 400, height: 400, borderRadius: '50%',
        background: 'radial-gradient(circle, rgba(124,58,237,0.15) 0%, transparent 70%)',
        filter: 'blur(60px)', pointerEvents: 'none'
      }} />
      <div style={{
        position: 'absolute', bottom: '20%', right: '10%',
        width: 300, height: 300, borderRadius: '50%',
        background: 'radial-gradient(circle, rgba(6,182,212,0.12) 0%, transparent 70%)',
        filter: 'blur(60px)', pointerEvents: 'none'
      }} />

      <div style={{ textAlign: 'center', maxWidth: 700, position: 'relative', zIndex: 1 }}>
        <div style={{
          display: 'inline-block', background: 'rgba(124,58,237,0.15)',
          border: '1px solid rgba(124,58,237,0.4)', borderRadius: '50px',
          padding: '6px 18px', marginBottom: '2rem',
          fontSize: '0.8rem', color: '#a78bfa', fontFamily: 'Space Mono'
        }}>
          ✦ Powered by Llama 3 via Ollama
        </div>

        <h1 style={{
          fontSize: 'clamp(2.5rem, 6vw, 4.5rem)', fontWeight: 800,
          lineHeight: 1.1, marginBottom: '1.5rem',
          background: 'linear-gradient(135deg, #e2e8f0 0%, #a78bfa 50%, #06b6d4 100%)',
          WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent',
          backgroundClip: 'text'
        }}>
          Transform Any Topic Into a Visual Mind Map
        </h1>

        <p style={{ color: '#64748b', fontSize: '1.1rem', marginBottom: '3rem', lineHeight: 1.7 }}>
          Enter any subject and our AI will create a comprehensive, revision-ready mind map
          with structured information, diagrams, and key points — downloadable as PDF.
        </p>

        <div style={{
          display: 'flex', gap: '12px', marginBottom: '1.5rem',
          background: 'rgba(19,19,26,0.8)', border: '1px solid #2a2a3d',
          borderRadius: '16px', padding: '8px 8px 8px 20px',
          backdropFilter: 'blur(10px)'
        }}>
          <input
            value={topic}
            onChange={e => setTopic(e.target.value)}
            onKeyDown={e => e.key === 'Enter' && generate()}
            placeholder="Enter a topic (e.g. Machine Learning, Photosynthesis...)"
            style={{
              flex: 1, background: 'transparent', border: 'none', outline: 'none',
              color: '#e2e8f0', fontSize: '1rem', fontFamily: 'Sora',
            }}
          />
          <button
            onClick={() => generate()}
            disabled={loading || !topic.trim()}
            style={{
              background: loading ? '#2a2a3d' : 'linear-gradient(135deg, #7c3aed, #4f46e5)',
              border: 'none', borderRadius: '10px', padding: '12px 28px',
              color: '#fff', fontSize: '0.95rem', fontWeight: 600,
              cursor: loading ? 'not-allowed' : 'pointer', fontFamily: 'Sora',
              transition: 'all 0.2s', whiteSpace: 'nowrap',
              opacity: loading ? 0.7 : 1
            }}
          >
            {loading ? '⏳ Generating...' : '✨ Generate Map'}
          </button>
        </div>

        {error && (
          <div style={{
            background: 'rgba(239,68,68,0.1)', border: '1px solid rgba(239,68,68,0.3)',
            borderRadius: '10px', padding: '12px 16px', marginBottom: '1.5rem',
            color: '#f87171', fontSize: '0.875rem'
          }}>⚠️ {error}</div>
        )}

        <div style={{ marginBottom: '1.5rem' }}>
          <p style={{ color: '#475569', fontSize: '0.8rem', marginBottom: '12px', fontFamily: 'Space Mono' }}>
            Try these topics →
          </p>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px', justifyContent: 'center' }}>
            {suggestions.map(s => (
              <button key={s} onClick={() => { setTopic(s); generate(s); }}
                style={{
                  background: 'rgba(28,28,40,0.8)', border: '1px solid #2a2a3d',
                  borderRadius: '50px', padding: '6px 16px', color: '#94a3b8',
                  fontSize: '0.8rem', cursor: 'pointer', fontFamily: 'Sora',
                  transition: 'all 0.2s'
                }}
                onMouseEnter={e => { e.target.style.borderColor = '#7c3aed'; e.target.style.color = '#a78bfa'; }}
                onMouseLeave={e => { e.target.style.borderColor = '#2a2a3d'; e.target.style.color = '#94a3b8'; }}
              >{s}</button>
            ))}
          </div>
        </div>

        {loading && (
          <div style={{
            background: 'rgba(19,19,26,0.9)', border: '1px solid #2a2a3d',
            borderRadius: '16px', padding: '2rem', textAlign: 'center'
          }}>
            <div style={{ marginBottom: '1rem' }}>
              <div style={{
                width: 60, height: 60, margin: '0 auto 1rem',
                borderRadius: '50%',
                border: '3px solid #2a2a3d',
                borderTop: '3px solid #7c3aed',
                animation: 'spin 1s linear infinite'
              }} />
            </div>
            <p style={{ color: '#a78bfa', fontWeight: 600 }}>🧠 AI is building your mind map...</p>
            <p style={{ color: '#475569', fontSize: '0.85rem', marginTop: '6px' }}>
              Llama 3 is analyzing the topic and generating structured content
            </p>
          </div>
        )}
      </div>

      <style>{`@keyframes spin { to { transform: rotate(360deg); } }`}</style>

      {/* Feature cards */}
      <div style={{
        display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
        gap: '16px', maxWidth: 800, width: '100%', marginTop: '4rem', position: 'relative', zIndex: 1
      }}>
        {[
          { icon: '🤖', title: 'AI-Powered', desc: 'Llama 3 generates comprehensive, accurate content' },
          { icon: '📊', title: 'Visual Maps', desc: 'Interactive mind maps with hierarchy & connections' },
          { icon: '📝', title: 'Revision Ready', desc: 'Structured points for effective studying' },
          { icon: '📄', title: 'PDF Export', desc: 'Download your mind map as a formatted PDF' }
        ].map(f => (
          <div key={f.title} style={{
            background: 'rgba(19,19,26,0.6)', border: '1px solid #1c1c28',
            borderRadius: '12px', padding: '1.25rem', textAlign: 'center'
          }}>
            <div style={{ fontSize: '2rem', marginBottom: '8px' }}>{f.icon}</div>
            <div style={{ fontWeight: 600, fontSize: '0.9rem', marginBottom: '4px' }}>{f.title}</div>
            <div style={{ color: '#475569', fontSize: '0.8rem' }}>{f.desc}</div>
          </div>
        ))}
      </div>
    </div>
  );
}
