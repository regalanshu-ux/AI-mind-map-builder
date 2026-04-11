import fetch from 'node-fetch';
import dotenv from 'dotenv';
dotenv.config();

const OLLAMA_URL = process.env.OLLAMA_URL || 'http://localhost:11434';

// Auto-detect the best available llama3 model
async function getModelName() {
  try {
    const res = await fetch(`${OLLAMA_URL}/api/tags`);
    const data = await res.json();
    const models = data.models || [];
    console.log('Available models:', models.map(m => m.name));

    // Priority order: look for any llama3 variant
    const preferred = [
      'llama3', 'llama3:latest', 'llama3.2', 'llama3.2:latest',
      'llama3.1', 'llama3.1:latest', 'llama3:8b', 'llama3.2:3b',
      'llama3.1:8b', 'llama3.2:1b'
    ];

    for (const name of preferred) {
      if (models.find(m => m.name === name)) {
        console.log(`✅ Using model: ${name}`);
        return name;
      }
    }

    // Fallback: use any llama model found
    const anyLlama = models.find(m => m.name.includes('llama'));
    if (anyLlama) {
      console.log(`✅ Using fallback model: ${anyLlama.name}`);
      return anyLlama.name;
    }

    // Last resort: use first available model
    if (models.length > 0) {
      console.log(`⚠️ No llama model found, using: ${models[0].name}`);
      return models[0].name;
    }

    throw new Error('No models found in Ollama. Run: ollama pull llama3');
  } catch (err) {
    if (err.message.includes('No models')) throw err;
    throw new Error(`Cannot connect to Ollama at ${OLLAMA_URL}. Make sure Ollama is running.`);
  }
}

export async function generateMindMap(topic) {
  const modelName = await getModelName();

  const prompt = `You are an expert educator and mind map creator. Generate a comprehensive, structured mind map for the topic: "${topic}".

Return ONLY valid JSON (no markdown, no explanation, no code blocks) in this exact format:
{
  "topic": "${topic}",
  "summary": "2-3 sentence overview of the topic",
  "tree": {
    "id": "root",
    "label": "${topic}",
    "type": "root",
    "description": "Core concept description",
    "icon": "🧠",
    "color": "#6366f1",
    "points": ["key point 1", "key point 2", "key point 3"],
    "children": [
      {
        "id": "branch1",
        "label": "Main Branch Name",
        "type": "branch",
        "description": "Branch description for revision",
        "icon": "📌",
        "color": "#f59e0b",
        "points": [
          "Important point 1 with detail",
          "Important point 2 with detail",
          "Important point 3 with detail"
        ],
        "children": [
          {
            "id": "leaf1_1",
            "label": "Sub-topic",
            "type": "leaf",
            "description": "Detailed explanation for revision",
            "icon": "💡",
            "color": "#10b981",
            "points": ["Detail 1", "Detail 2", "Detail 3"],
            "children": []
          }
        ]
      }
    ]
  }
}

Requirements:
- Create 5-7 main branches covering all key aspects
- Each branch should have 2-4 leaf nodes
- Use relevant emojis for icons
- Use distinct hex color codes for each branch
- Points should be educational and useful for revision
- IMPORTANT: Return ONLY the JSON object, nothing else`;

  console.log(`🤖 Calling Ollama model: ${modelName}`);

  const response = await fetch(`${OLLAMA_URL}/api/generate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      model: modelName,
      prompt,
      stream: false,
      options: { temperature: 0.7, num_predict: 4096 }
    })
  });

  if (!response.ok) {
    const errText = await response.text();
    throw new Error(`Ollama API error (${response.status}): ${errText}`);
  }

  const data = await response.json();
  const rawText = data.response;

  if (!rawText) throw new Error('Empty response from Ollama');

  // Extract JSON - handle code blocks or raw JSON
  let jsonStr = rawText;

  // Remove markdown code blocks if present
  jsonStr = jsonStr.replace(/```json\s*/gi, '').replace(/```\s*/g, '');

  // Find the JSON object
  const jsonMatch = jsonStr.match(/\{[\s\S]*\}/);
  if (!jsonMatch) {
    console.error('Raw response:', rawText.slice(0, 500));
    throw new Error('Could not extract JSON from Ollama response. Try again.');
  }

  try {
    return JSON.parse(jsonMatch[0]);
  } catch (parseErr) {
    console.error('JSON parse error:', parseErr.message);
    console.error('Attempted to parse:', jsonMatch[0].slice(0, 300));
    throw new Error('Ollama returned malformed JSON. Please try again.');
  }
}
