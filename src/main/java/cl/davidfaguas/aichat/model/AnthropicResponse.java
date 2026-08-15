package cl.davidfaguas.aichat.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * Respuesta de la API de Anthropic Messages.
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AnthropicResponse {

    private String id;
    private String type;
    private String role;
    private List<ContentBlock> content;
    private String model;

    @JsonProperty("stop_reason")
    private String stopReason;

    private Usage usage;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ContentBlock {
        private String type;   // "text"
        private String text;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Usage {
        @JsonProperty("input_tokens")
        private int inputTokens;

        @JsonProperty("output_tokens")
        private int outputTokens;
    }

    /**
     * Extrae el texto de la respuesta del primer bloque de contenido.
     */
    public String extractText() {
        if (content != null && !content.isEmpty()) {
            return content.stream()
                    .filter(block -> "text".equals(block.getType()))
                    .map(ContentBlock::getText)
                    .findFirst()
                    .orElse("");
        }
        return "";
    }
}
