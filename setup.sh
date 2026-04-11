#!/bin/bash

echo "🧠 AI Mind Map Builder - Startup Script"
echo "========================================"

# Check Ollama
if ! command -v ollama &> /dev/null; then
    echo "❌ Ollama not found. Install it from https://ollama.com"
    exit 1
fi

# Check if llama3 is available
if ! ollama list | grep -q "llama3"; then
    echo "📥 Pulling llama3 model..."
    ollama pull llama3
fi

# Start Ollama in background if not running
if ! curl -s http://localhost:11434 &> /dev/null; then
    echo "🚀 Starting Ollama..."
    ollama serve &
    sleep 3
fi

echo "✅ Ollama ready"

# Install backend deps
echo "📦 Installing backend dependencies..."
cd backend && npm install && cd ..

# Install frontend deps
echo "📦 Installing frontend dependencies..."
cd frontend && npm install && cd ..

echo ""
echo "✅ Setup complete!"
echo ""
echo "Run these in separate terminals:"
echo "  Terminal 1: cd backend && npm run dev"
echo "  Terminal 2: cd frontend && npm start"
echo ""
echo "Then open: http://localhost:3000"
