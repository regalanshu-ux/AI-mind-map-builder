#!/bin/bash
set -e

echo "🧠 AI Mind Map Builder — Spring Boot + Amazon Ergo"
echo "=================================================="

if ! command -v java &> /dev/null; then
    echo "❌ Java 21+ not found. Please install JDK 21+."
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    echo "❌ Maven not found. Please install Maven 3.9+."
    exit 1
fi

echo "🧪 Running Spring Boot tests and packaging..."
mvn clean package

echo ""
echo "✅ Setup complete!"
echo "Run the application with:"
echo "  java -jar target/mindmap-ai-1.0.0.jar"
echo ""
echo "Then open: http://localhost:5000"
