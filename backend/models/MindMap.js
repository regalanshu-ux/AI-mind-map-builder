import mongoose from 'mongoose';

const nodeSchema = new mongoose.Schema({
  id: String,
  label: String,
  type: { type: String, enum: ['root', 'branch', 'leaf'] },
  description: String,
  points: [String],
  icon: String,
  color: String,
  children: [{ type: mongoose.Schema.Types.Mixed }]
});

const mindMapSchema = new mongoose.Schema({
  topic: { type: String, required: true },
  summary: String,
  tree: { type: mongoose.Schema.Types.Mixed },
  createdAt: { type: Date, default: Date.now }
});

export default mongoose.model('MindMap', mindMapSchema);
