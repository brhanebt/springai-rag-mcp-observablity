# Spring AI RAG + MCP + Observability

A Spring Boot app demonstrating RAG, tool calling, multimodal, and observability with Spring AI.

## Prerequisites

- Java 21
- A [Gemini API key](https://aistudio.google.com/app/apikey) (default provider)

## Run

```bash
export GEMINI_API_KEY=your_key_here
./gradlew bootRun
```

App starts on **http://localhost:9494**

## Key Endpoints

| Endpoint | Description |
|---|---|
| `GET /chat-stream` | Streaming AI response (SSE) |
| `GET /chat` | General chat |
| `GET /rag/models` | RAG-powered models query |
| `GET /tools/jokes` | AI joke via tool call |
| `GET /tools/bills` | Bills management tools |
| `GET /tools/geez-date` | Geez calendar date tool |
| `GET /actuator/prometheus` | Prometheus metrics |
| `GET /actuator/health` | Health check |

## Alternative AI Providers

Swap in `application.properties` (comment out Gemini, uncomment one):

```properties
# OpenAI
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-4o-mini

# Ollama (local)
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=gemma3:latest
```

## Observability (Optional)

Spin up Prometheus + Grafana:

```bash
docker compose up -d
```

- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000
