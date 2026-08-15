package cl.davidfaguas.aichat.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Payload que se envía a la API de Anthropic Messages.
 * Documentación: https://docs.anthropic.com/en/api/messages
 */
@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AnthropicRequest {

    private String model;

    @JsonProperty("max_tokens")
    private int maxTokens;

    private String system;               // System prompt (opcional)
    private List<ChatMessage> messages;  // Historial de mensajes
}
