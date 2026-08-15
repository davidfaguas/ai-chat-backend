package cl.davidfaguas.aichat.service;

import cl.davidfaguas.aichat.model.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servicio de integración con la API de Anthropic (Claude).
 *
 * Responsabilidades:
 * - Mantener el historial de conversación por sessionId (ConcurrentHashMap en memoria)
 * - Construir el payload correcto para la API de Anthropic Messages
 * - Enviar la solicitud HTTP y procesar la respuesta
 * - Truncar el historial cuando supera el máximo configurado
 *
 * En producción, el historial podría persistirse en Redis o PostgreSQL.
 */
@Slf4j
@Service
public class ChatService {

    private final RestTemplate restTemplate;

    @Value("${anthropic.api.key}")
    private String apiKey;

    @Value("${anthropic.api.url}")
    private String apiUrl;

    @Value("${anthropic.api.model}")
    private String model;

    @Value("${anthropic.api.max-tokens}")
    private int maxTokens;

    @Value("${anthropic.api.version}")
    private String apiVersion;

    @Value("${chat.history.max-messages}")
    private int maxMessages;

    // Historial en memoria: sessionId -> lista de mensajes
    // ConcurrentHashMap para seguridad en entornos multi-hilo
    private final Map<String, List<ChatMessage>> sessionHistories = new ConcurrentHashMap<>();

    public ChatService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Procesa un mensaje del usuario y retorna la respuesta del asistente.
     * Mantiene el historial de la sesión automáticamente.
     *
     * @param sessionId    Identificador único de la conversación
     * @param userMessage  Mensaje enviado por el usuario
     * @param systemPrompt Instrucción de sistema (opcional)
     * @return Respuesta del asistente de IA
     */
    public String sendMessage(String sessionId, String userMessage, String systemPrompt) {
        log.debug("Procesando mensaje para sesión [{}]: {}", sessionId, userMessage);

        // 1. Obtener o crear historial para la sesión
        List<ChatMessage> history = sessionHistories
                .computeIfAbsent(sessionId, k -> new ArrayList<>());

        // 2. Agregar mensaje del usuario al historial
        history.add(ChatMessage.builder()
                .role("user")
                .content(userMessage)
                .build());

        // 3. Construir payload para Anthropic
        AnthropicRequest request = AnthropicRequest.builder()
                .model(model)
                .maxTokens(maxTokens)
                .system(systemPrompt != null ? systemPrompt : getDefaultSystemPrompt())
                .messages(new ArrayList<>(history))  // copia defensiva
                .build();

        // 4. Llamar a la API de Anthropic
        String assistantReply = callAnthropicApi(request);

        // 5. Agregar respuesta del asistente al historial
        history.add(ChatMessage.builder()
                .role("assistant")
                .content(assistantReply)
                .build());

        // 6. Truncar historial si supera el límite configurado
        truncateHistoryIfNeeded(history);

        log.debug("Respuesta del asistente para sesión [{}]: {}", sessionId, assistantReply);
        return assistantReply;
    }

    /**
     * Retorna el historial completo de una sesión.
     */
    public List<ChatMessage> getHistory(String sessionId) {
        return sessionHistories.getOrDefault(sessionId, Collections.emptyList());
    }

    /**
     * Elimina el historial de una sesión (útil para reset de conversación).
     */
    public void clearHistory(String sessionId) {
        sessionHistories.remove(sessionId);
        log.info("Historial eliminado para sesión [{}]", sessionId);
    }

    /**
     * Retorna el modelo actualmente configurado.
     */
    public String getModel() {
        return model;
    }

    // ── Métodos privados ──────────────────────────────────────────────────────

    /**
     * Realiza la llamada HTTP a la API de Anthropic Messages.
     */
    private String callAnthropicApi(AnthropicRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", apiKey);
        headers.set("anthropic-version", apiVersion);

        HttpEntity<AnthropicRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<AnthropicResponse> response = restTemplate.postForEntity(
                    apiUrl, entity, AnthropicResponse.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String text = response.getBody().extractText();
                log.info("API Anthropic respondió. Tokens usados: input={}, output={}",
                        response.getBody().getUsage() != null ? response.getBody().getUsage().getInputTokens() : "?",
                        response.getBody().getUsage() != null ? response.getBody().getUsage().getOutputTokens() : "?");
                return text;
            }

            throw new RuntimeException("Respuesta vacía o inesperada de la API de Anthropic");

        } catch (HttpClientErrorException e) {
            log.error("Error HTTP al llamar a Anthropic: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Error al comunicarse con la API de IA: " + e.getMessage(), e);
        }
    }

    /**
     * Trunca el historial manteniendo solo los últimos N mensajes.
     * Siempre mantiene pares user/assistant para consistencia.
     */
    private void truncateHistoryIfNeeded(List<ChatMessage> history) {
        if (history.size() > maxMessages) {
            int removeCount = history.size() - maxMessages;
            // Remover en pares para mantener alternancia user/assistant
            if (removeCount % 2 != 0) removeCount++;
            history.subList(0, removeCount).clear();
            log.debug("Historial truncado. Mensajes actuales: {}", history.size());
        }
    }

    private String getDefaultSystemPrompt() {
        return "Eres un asistente útil y preciso. Responde siempre en el mismo idioma que el usuario.";
    }
}
