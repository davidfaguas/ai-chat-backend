# ai-chat-backend

Backend Spring Boot con integración de IA (Anthropic Claude) — chatbot con historial de conversación por sesión.

## Stack

- **Java 17** + **Spring Boot 3.2**
- **API Anthropic (Claude)** — integración via HTTP REST
- **JUnit 5 + Mockito** — pruebas unitarias
- **Maven**

## Arquitectura

```
┌─────────────────────────────────────────────────────────────┐
│                        Cliente (Frontend / Postman)          │
└─────────────────────────┬───────────────────────────────────┘
                          │ POST /api/chat
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                    ChatController (REST)                      │
│  POST /api/chat  │  GET /api/chat/{sessionId}  │  DELETE     │
└─────────────────────────┬───────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────┐
│                       ChatService                            │
│  - Gestión de historial por sessionId (ConcurrentHashMap)   │
│  - Construcción del payload para Anthropic Messages API      │
│  - Truncado automático del historial (max 20 mensajes)       │
└─────────────────────────┬───────────────────────────────────┘
                          │ HTTP POST
                          ▼
┌─────────────────────────────────────────────────────────────┐
│              API Anthropic — /v1/messages                    │
│  Modelo: claude-sonnet-4-6                                   │
└─────────────────────────────────────────────────────────────┘
```

## Requisitos

- Java 17+
- Maven 3.8+
- API Key de Anthropic ([console.anthropic.com](https://console.anthropic.com))

## Configuración

### 1. Clonar el repositorio

```bash
git clone https://github.com/davidfaguas/ai-chat-backend.git
cd ai-chat-backend
```

### 2. Configurar la API Key

**Windows:**
```cmd
set ANTHROPIC_API_KEY=sk-ant-...
```

**Linux / macOS:**
```bash
export ANTHROPIC_API_KEY=sk-ant-...
```

### 3. Ejecutar

```bash
mvn spring-boot:run
```

El servidor levanta en `http://localhost:8080`.

## Endpoints

### POST /api/chat — Enviar mensaje

```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "sessionId": "usuario-123",
    "message": "Hola, ¿qué es Spring Boot?",
    "systemPrompt": "Eres un experto en desarrollo Java."
  }'
```

**Respuesta:**
```json
{
  "sessionId": "usuario-123",
  "reply": "Spring Boot es un framework de Java que simplifica...",
  "history": [
    { "role": "user", "content": "Hola, ¿qué es Spring Boot?" },
    { "role": "assistant", "content": "Spring Boot es un framework..." }
  ],
  "totalMessages": 2,
  "model": "claude-sonnet-4-6"
}
```

### GET /api/chat/{sessionId} — Obtener historial

```bash
curl http://localhost:8080/api/chat/usuario-123
```

### DELETE /api/chat/{sessionId} — Limpiar historial

```bash
curl -X DELETE http://localhost:8080/api/chat/usuario-123
```

### GET /api/chat/health — Health check

```bash
curl http://localhost:8080/api/chat/health
```

## Tests

```bash
mvn test
```

Los tests unitarios mockean el `RestTemplate` — no requieren API key real para ejecutarse.

## Conceptos demostrados

- Consumo de API de IA externa desde backend Java (Anthropic Messages API)
- Gestión de historial de conversación con contexto acumulado por sesión
- Manejo seguro de credenciales via variables de entorno
- Configuración de timeouts en llamadas HTTP a servicios externos
- Tests unitarios con JUnit 5 y Mockito (sin llamadas reales a la API)
- Manejo global de errores con `@RestControllerAdvice`
- Validación de entrada con `@Valid` y Bean Validation

## Extensiones posibles

- Persistir historial en PostgreSQL o Redis (en vez de memoria)
- Agregar autenticación JWT para proteger los endpoints
- Implementar streaming de respuestas (SSE)
- Integrar con Azure OpenAI o Google Vertex AI cambiando el servicio HTTP
