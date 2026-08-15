package cl.davidfaguas.aichat.controller;

import cl.davidfaguas.aichat.model.ChatRequest;
import cl.davidfaguas.aichat.model.ChatResponse;
import cl.davidfaguas.aichat.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller REST para el chatbot con IA.
 *
 * Endpoints:
 *   POST   /api/chat               → Enviar mensaje y obtener respuesta
 *   GET    /api/chat/{sessionId}   → Obtener historial de una sesión
 *   DELETE /api/chat/{sessionId}   → Limpiar historial de una sesión
 *   GET    /api/chat/health        → Health check
 */
@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Tag(name = "Chat IA", description = "Endpoints para interactuar con el asistente de Inteligencia Artificial (Anthropic Claude). Mantiene historial de conversación por sesión.")
public class ChatController {

    private final ChatService chatService;

    // ── POST /api/chat ────────────────────────────────────────────────────────

    @Operation(
        summary = "Enviar mensaje al asistente de IA",
        description = """
            Envía un mensaje al asistente y recibe su respuesta.
            El historial de la conversación se mantiene automáticamente por `sessionId`.
            
            - Si el `sessionId` no existe, se crea una nueva sesión.
            - El historial se trunca automáticamente al superar 20 mensajes.
            - El `systemPrompt` es opcional: permite personalizar el comportamiento del asistente.
            """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Respuesta del asistente generada correctamente",
            content = @Content(schema = @Schema(implementation = ChatResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos (sessionId o message vacíos)",
            content = @Content),
        @ApiResponse(responseCode = "500", description = "Error al comunicarse con la API de Anthropic",
            content = @Content)
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Mensaje del usuario con identificador de sesión",
        required = true,
        content = @Content(
            mediaType = "application/json",
            examples = @ExampleObject(
                name = "Ejemplo básico",
                value = """
                    {
                      "sessionId": "usuario-123",
                      "message": "¿Qué es Spring Boot y para qué sirve?",
                      "systemPrompt": "Eres un experto en desarrollo Java backend."
                    }
                    """
            )
        )
    )
    @PostMapping
    public ResponseEntity<ChatResponse> sendMessage(@Valid @RequestBody ChatRequest request) {
        log.info("POST /api/chat - sesión: [{}]", request.getSessionId());

        String reply = chatService.sendMessage(
                request.getSessionId(),
                request.getMessage(),
                request.getSystemPrompt()
        );

        ChatResponse response = ChatResponse.builder()
                .sessionId(request.getSessionId())
                .reply(reply)
                .history(chatService.getHistory(request.getSessionId()))
                .totalMessages(chatService.getHistory(request.getSessionId()).size())
                .model(chatService.getModel())
                .build();

        return ResponseEntity.ok(response);
    }

    // ── GET /api/chat/{sessionId} ─────────────────────────────────────────────

    @Operation(
        summary = "Obtener historial de una sesión",
        description = "Retorna todos los mensajes (usuario y asistente) de una sesión de conversación."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Historial retornado correctamente"),
        @ApiResponse(responseCode = "200", description = "Sesión no encontrada — retorna historial vacío")
    })
    @GetMapping("/{sessionId}")
    public ResponseEntity<ChatResponse> getHistory(
            @Parameter(description = "Identificador único de la sesión", example = "usuario-123")
            @PathVariable String sessionId) {
        log.info("GET /api/chat/{}", sessionId);

        var history = chatService.getHistory(sessionId);

        ChatResponse response = ChatResponse.builder()
                .sessionId(sessionId)
                .history(history)
                .totalMessages(history.size())
                .model(chatService.getModel())
                .build();

        return ResponseEntity.ok(response);
    }

    // ── DELETE /api/chat/{sessionId} ──────────────────────────────────────────

    @Operation(
        summary = "Limpiar historial de una sesión",
        description = "Elimina todos los mensajes del historial de la sesión indicada. El asistente perderá el contexto previo."
    )
    @ApiResponse(responseCode = "200", description = "Historial eliminado correctamente")
    @DeleteMapping("/{sessionId}")
    public ResponseEntity<Map<String, String>> clearHistory(
            @Parameter(description = "Identificador único de la sesión", example = "usuario-123")
            @PathVariable String sessionId) {
        log.info("DELETE /api/chat/{}", sessionId);
        chatService.clearHistory(sessionId);
        return ResponseEntity.ok(Map.of(
                "sessionId", sessionId,
                "message", "Historial eliminado correctamente"
        ));
    }

    // ── GET /api/chat/health ──────────────────────────────────────────────────

    @Operation(
        summary = "Health check del servicio",
        description = "Verifica que el servicio está activo e indica el modelo de IA configurado."
    )
    @ApiResponse(responseCode = "200", description = "Servicio operativo")
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "ai-chat-backend",
                "model", chatService.getModel()
        ));
    }
}
