# aiagent

Spring Boot + Spring AI based AI agent server.

## Run

1. Create `.env` in the project root from `.env.example`.
2. Run Gradle with JDK 22.

```powershell
$env:JAVA_HOME='C:\Users\korzip\.jdks\semeru-22.0.2'
.\gradlew.bat bootRun
```

Open `http://localhost:8080/` for the local test UI.

## Test

```powershell
$env:JAVA_HOME='C:\Users\korzip\.jdks\semeru-22.0.2'
.\gradlew.bat test
```

## API

- `POST /api/chat`
- `GET /api/chat/conversations/{conversationId}`
- `DELETE /api/chat/conversations/{conversationId}`

## MCP

- SSE endpoint: `http://localhost:8080/mcp/sse`
- Message endpoint: `http://localhost:8080/mcp/message`
- Exposed tools include utility tools and `getCurrentWeather`

Use `http/chat.http` for quick API calls.
