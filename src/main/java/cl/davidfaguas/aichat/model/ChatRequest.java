package cl.davidfaguas.aichat.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Solicitud de mensaje al asistente de IA")
public class ChatRequest {

    @NotBlank(message = "El sessionId no puede estar vacío")
    @Schema(description = "Identificador único de la sesión de conversación",
            example = "usuario-123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String sessionId;

    @NotBlank(message = "El mensaje no puede estar vacío")
    @Schema(description = "Mensaje que el usuario envía al asistente",
            example = "¿Qué es Spring Boot?", requiredMode = Schema.RequiredMode.REQUIRED)
    private String message;

    @Schema(description = "Instrucción de sistema para personalizar el comportamiento del asistente (opcional)",
            example = "Eres un experto en desarrollo Java backend. Responde de forma concisa.")
    private String systemPrompt;
}
