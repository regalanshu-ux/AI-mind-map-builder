import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import fetch from 'node-fetch';
import mindmapRoutes from './routes/mindmap.js';

dotenv.config();

const app = express();
app.use(cors());
app.use(express.json());

app.use('/api/mindmap', mindmapRoutes);

app.get('/health', (req, res) => res.json({ status: 'ok' }));

app.get('/api/debug', async (req, res) => {
  const ollamaUrl = process.env.OLLAMA_URL || 'http://localhost:11434';
  try {
    const r = await fetch(`${ollamaUrl}/api/tags`);
    const data = await r.json();
    const models = (data.models || []).map(m => m.name);
    res.json({ ollama: 'connected', models, ollamaUrl });
  } catch (e) {
    res.status(500).json({ ollama: 'FAILED', error: e.message, ollamaUrl });
  }
});

const PORT = process.env.PORT || 5000;
app.listen(PORT, () => {
  console.log(`🚀 Server running on http://localhost:${PORT}`);
  console.log(`🔍 Debug: http://localhost:${PORT}/api/debug`);
  console.log(`💾 Using local JSON file storage`);
});