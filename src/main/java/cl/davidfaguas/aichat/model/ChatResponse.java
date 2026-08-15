package cl.davidfaguas.aichat.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@Schema(description = "Respuesta del asistente de IA con historial de conversación")
public class ChatResponse {

    @Schema(description = "Identificador de la sesión", example = "usuario-123")
    private String sessionId;

    @Schema(description = "Respuesta generada por el asistente de IA",
            example = "Spring Boot es un framework que simplifica la configuración de aplicaciones Java...")
    private String reply;

    @Schema(description = "Historial completo de la conversación (mensajes de usuario y asistente)")
    private List<ChatMessage> history;

    @Schema(description = "Total de mensajes en el historial actual", example = "4")
    private int totalMessages;

    @Schema(description = "Modelo de IA utilizado", example = "claude-sonnet-4-6")
    private String model;
}
