import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import crypto from 'crypto';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const DB_FILE = path.join(__dirname, '..', 'data', 'mindmaps.json');

function ensureDB() {
  const dir = path.dirname(DB_FILE);
  if (!fs.existsSync(dir)) fs.mkdirSync(dir, { recursive: true });
  if (!fs.existsSync(DB_FILE)) fs.writeFileSync(DB_FILE, JSON.stringify([]));
}

function readDB() { ensureDB(); return JSON.parse(fs.readFileSync(DB_FILE, 'utf-8')); }
function writeDB(data) { ensureDB(); fs.writeFileSync(DB_FILE, JSON.stringify(data, null, 2)); }

export function getAll() { return readDB().sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt)).slice(0, 20); }
export function getById(id) { return readDB().find(m => m._id === id) || null; }
export function create(data) {
  const db = readDB();
  const record = { _id: crypto.randomUUID(), ...data, createdAt: new Date().toISOString() };
  db.push(record);
  writeDB(db);
  return record;
}
export function deleteById(id) { writeDB(readDB().filter(m => m._id !== id)); }