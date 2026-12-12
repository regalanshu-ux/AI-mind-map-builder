# 🧠 AI Mind Map Builder — Spring Boot + Amazon Ergo

A unified full-stack AI-powered mind map builder built with **Java 21**, **Spring Boot 3**, **Spring Data MongoDB**, and **Amazon Ergo** (via **OpenRouter** / **Amazon Bedrock Converse API** with local **Ollama** fallback), serving the static web UI directly from Spring Boot.

---

## 🚀 Features
- **AI-Generated Mind Maps** powered by **Amazon Ergo** via **OpenRouter** (`amazon/ergo-1.0`) or **Amazon Bedrock Converse API** (`global.amazon.ergo-1.0` / `us.amazon.ergo-1.0`), with **local Ollama** fallback (`llama3` / `llama3.2`)
- **Interactive Visual Mind Map** with expandable nodes and detail popups
- **Revision Notes** panel with structured, accordion-style content
- **Overview Dashboard** with topic cards and quick revision bullets
- **PDF Export** — formatted multi-page PDF with cover page and branch breakdowns
- **History** — persists generated mind maps to MongoDB via Spring Data MongoDB
- **Unified Deployment** — Spring Boot serves both the `/api/**` REST endpoints and the static web UI on port `5000` with zero Node.js runtime or build dependencies

---

## 📋 Prerequisites

| Tool | Version |
|------|---------|
| Java JDK | 21+ |
| Maven | 3.9+ |
| MongoDB | Local (`localhost:27017`) or MongoDB Atlas |
| AI Provider | An **OpenRouter** API key (`amazon/ergo-1.0`), AWS Bedrock IAM credentials, or local **Ollama** |

---

## ⚙️ Configuration

Copy `.env.example` to `.env` (or export environment variables):

```properties
PORT=5000
MONGODB_URI=mongodb://localhost:27017/mindmapai
MONGODB_DATABASE=mindmapai

# Provider: auto (OpenRouter -> AWS Bedrock -> local Ollama) | openrouter | bedrock | ollama
AMAZON_ERGO_PROVIDER=auto
AMAZON_ERGO_MAX_TOKENS=8192
AMAZON_ERGO_TEMPERATURE=0.7

# Option 1: OpenRouter (no AWS account required)
OPENROUTER_API_KEY=your_openrouter_api_key
OPENROUTER_MODEL_ID=amazon/ergo-1.0

# Option 2: Amazon Bedrock (optional)
AWS_REGION=us-east-1
AMAZON_ERGO_MODEL_ID=global.amazon.ergo-1.0

# Option 3: Local Ollama fallback
OLLAMA_URL=http://localhost:11434
OLLAMA_MODEL=
```

- **OpenRouter**: Set `OPENROUTER_API_KEY` in `.env` (with `AMAZON_ERGO_PROVIDER=auto` or `openrouter`).
- **Amazon Bedrock**: Uses the standard AWS SDK v2 `DefaultCredentialsProvider` chain (`AWS_ACCESS_KEY_ID` / `AWS_SECRET_ACCESS_KEY`, `~/.aws/credentials` via `aws configure`, or IAM instance/container role) and invokes Amazon Ergo via cross-region inference profile IDs (`global.amazon.ergo-1.0` or `us.amazon.ergo-1.0`).
- **Local Ollama**: Start `ollama serve` on `http://localhost:11434` (auto-detected when cloud credentials are unset, or force with `AMAZON_ERGO_PROVIDER=ollama`).

---

## 🛠️ Build & Run

### Run the Unified Spring Boot App
```bash
mvn spring-boot:run
```
Then open **http://localhost:5000**.

### Run Tests
```bash
mvn test
```

### Package Executable JAR
```bash
mvn clean package
java -jar target/mindmap-ai-1.0.0.jar
```

---

## 📁 Project Structure
```text
mindmap-ai/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/mindmapai/
│   │   │   ├── MindMapAiApplication.java
│   │   │   ├── config/
│   │   │   │   ├── BedrockConfig.java       # AWS BedrockRuntimeClient bean
│   │   │   │   ├── ErgoProperties.java      # amazon.ergo.* properties
│   │   │   │   └── WebConfig.java           # CORS + SPA fallback routing
│   │   │   ├── controller/
│   │   │   │   ├── HealthController.java    # /health and /api/debug
│   │   │   │   └── MindMapController.java   # /api/mindmap REST endpoints
│   │   │   ├── dto/                         # Request/response records
│   │   │   ├── exception/                   # GlobalExceptionHandler & custom exceptions
│   │   │   ├── model/                       # MindMap MongoDB document & MindMapNode
│   │   │   ├── repository/                  # Spring Data MongoRepository
│   │   │   └── service/
│   │   │       ├── AmazonErgoService.java   # Amazon Bedrock Converse integration
│   │   │       └── MindMapService.java      # Orchestration & persistence
│   │   └── resources/
│   │       ├── application.yml
│   │       └── static/                      # Static web UI served by Spring Boot
│   └── test/java/com/mindmapai/             # Unit & WebMvc tests
```

---

## 🔌 API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/mindmap/generate` | Generate & save a mind map (`{"topic": "..."}`) |
| `GET` | `/api/mindmap` | List up to 20 most recent mind maps |
| `GET` | `/api/mindmap/{id}` | Fetch a single mind map by ID |
| `DELETE` | `/api/mindmap/{id}` | Delete a mind map by ID |
| `GET` | `/health` | Basic liveness check |
| `GET` | `/api/debug` | Amazon Ergo & MongoDB diagnostic status |
