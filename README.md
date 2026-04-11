# 🧠 AI Mind Map Builder — MERN Stack

A full-stack AI-powered mind map builder using **Llama 3 via Ollama**, **React**, **Node.js/Express**, and **MongoDB**.

---

## 🚀 Features
- **AI-Generated Mind Maps** using Llama 3 locally via Ollama
- **Interactive Visual Mind Map** with expandable nodes and detail popups
- **Revision Notes** panel with structured, accordion-style content
- **Overview Dashboard** with topic cards and quick revision bullets
- **PDF Export** — beautifully formatted multi-page PDF with cover page
- **History** — saves all generated maps to MongoDB
- **Responsive & Dark UI** with polished design

---

## 📋 Prerequisites

| Tool | Version |
|------|---------|
| Node.js | v18+ |
| MongoDB | Running locally (port 27017) |
| Ollama | Installed with `llama3` model |

### Verify Ollama
```bash
ollama list        # should show llama3
ollama serve       # should be running on port 11434
```

---

## 🛠️ Setup

### 1. Backend
```bash
cd backend
npm install
npm run dev     # starts on port 5000
```

### 2. Frontend
```bash
cd frontend
npm install
npm start       # starts on port 3000
```

### 3. Open App
Visit: **http://localhost:3000**

---

## 📁 Project Structure
```
mindmap-ai/
├── backend/
│   ├── models/
│   │   └── MindMap.js          # Mongoose schema
│   ├── routes/
│   │   └── mindmap.js          # API routes
│   ├── services/
│   │   └── ollamaService.js    # Ollama/Llama 3 integration
│   ├── server.js               # Express server
│   └── .env                    # Config
│
└── frontend/
    └── src/
        ├── components/
        │   ├── Navbar.js
        │   ├── MindMapNode.js   # Recursive visual node
        │   └── RevisionPanel.js # Accordion revision notes
        ├── pages/
        │   ├── Home.js          # Landing + topic input
        │   ├── MindMapView.js   # Main view with 3 tabs
        │   └── History.js       # Saved mind maps
        ├── utils/
        │   └── pdfExport.js    # jsPDF export logic
        └── App.js
```

---

## 🎨 UI Overview

### Home Page
- Gradient hero with glowing blob effects
- Topic input with suggestion chips
- Feature cards

### Mind Map View (3 Tabs)
1. **🗺️ Mind Map** — Interactive visual tree, click nodes for detail popups
2. **📝 Revision Notes** — Accordion-style organized notes with descriptions + bullet points  
3. **📊 Overview** — Card grid of all branches + quick revision bullets

### PDF Export
- Cover page with topic, stats, and summary
- One page per main branch with styled sections
- Quick revision summary page at end

---

## ⚙️ Configuration

Edit `backend/.env`:
```
PORT=5000
MONGO_URI=mongodb://localhost:27017/mindmapai
OLLAMA_URL=http://localhost:11434
```

---

## 🐛 Troubleshooting

**"Failed to generate"** → Make sure `ollama serve` is running and `llama3` is installed:
```bash
ollama pull llama3
ollama serve
```

**MongoDB connection error** → Start MongoDB:
```bash
mongod --dbpath ./data   # or use MongoDB service
```

**Slow generation** → Llama 3 can take 30-90 seconds depending on hardware. Be patient!
