package cl.davidfaguas.aichat.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Mensaje individual dentro del historial de conversación")
public class ChatMessage {

    @Schema(description = "Rol del emisor del mensaje", example = "user",
            allowableValues = {"user", "assistant"})
    private String role;

    @Schema(description = "Contenido del mensaje",
            example = "¿Qué es Spring Boot?")
    private String content;
}
