import express from 'express';
import { getAll, getById, create, deleteById } from '../services/jsonDb.js';
import { generateMindMap } from '../services/ollamaService.js';

const router = express.Router();

router.post('/generate', async (req, res) => {
  try {
    const { topic } = req.body;
    if (!topic) return res.status(400).json({ error: 'Topic is required' });
    console.log(`🧠 Generating mind map for: ${topic}`);
    const mapData = await generateMindMap(topic);
    const mindMap = create({
      topic: mapData.topic || topic,
      summary: mapData.summary,
      tree: mapData.tree
    });
    res.json({ success: true, mindMap });
  } catch (err) {
    console.error('Generate error:', err.message);
    res.status(500).json({ error: err.message });
  }
});

router.get('/', (req, res) => {
  try { res.json(getAll()); }
  catch (err) { res.status(500).json({ error: err.message }); }
});

router.get('/:id', (req, res) => {
  try {
    const map = getById(req.params.id);
    if (!map) return res.status(404).json({ error: 'Not found' });
    res.json(map);
  } catch (err) { res.status(500).json({ error: err.message }); }
});

router.delete('/:id', (req, res) => {
  try { deleteById(req.params.id); res.json({ success: true }); }
  catch (err) { res.status(500).json({ error: err.message }); }
});

export default router;