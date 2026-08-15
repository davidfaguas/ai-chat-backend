package cl.davidfaguas.aichat.service;

import cl.davidfaguas.aichat.model.AnthropicResponse;
import cl.davidfaguas.aichat.model.ChatMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios del ChatService.
 * Se mockea el RestTemplate para no realizar llamadas reales a la API.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ChatService — Tests unitarios")
class ChatServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ChatService chatService;

    @BeforeEach
    void setUp() {
        // Inyectar valores de @Value mediante ReflectionTestUtils
        ReflectionTestUtils.setField(chatService, "apiKey", "test-api-key");
        ReflectionTestUtils.setField(chatService, "apiUrl", "https://api.anthropic.com/v1/messages");
        ReflectionTestUtils.setField(chatService, "model", "claude-sonnet-4-6");
        ReflectionTestUtils.setField(chatService, "maxTokens", 1024);
        ReflectionTestUtils.setField(chatService, "apiVersion", "2023-06-01");
        ReflectionTestUtils.setField(chatService, "maxMessages", 20);
    }

    @Test
    @DisplayName("sendMessage — debe retornar la respuesta del asistente y guardar el historial")
    void sendMessage_debeRetornarRespuestaYGuardarHistorial() {
        // Arrange
        AnthropicResponse mockResponse = buildMockResponse("Hola, ¿en qué te puedo ayudar?");
        when(restTemplate.postForEntity(any(String.class), any(), eq(AnthropicResponse.class)))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        // Act
        String reply = chatService.sendMessage("session-001", "Hola", null);

        // Assert
        assertThat(reply).isEqualTo("Hola, ¿en qué te puedo ayudar?");

        List<ChatMessage> history = chatService.getHistory("session-001");
        assertThat(history).hasSize(2);
        assertThat(history.get(0).getRole()).isEqualTo("user");
        assertThat(history.get(0).getContent()).isEqualTo("Hola");
        assertThat(history.get(1).getRole()).isEqualTo("assistant");
        assertThat(history.get(1).getContent()).isEqualTo("Hola, ¿en qué te puedo ayudar?");
    }

    @Test
    @DisplayName("sendMessage — debe mantener historial acumulado entre llamadas")
    void sendMessage_debeAcumularHistorialEntreCalladas() {
        // Arrange
        when(restTemplate.postForEntity(any(String.class), any(), eq(AnthropicResponse.class)))
                .thenReturn(new ResponseEntity<>(buildMockResponse("Respuesta 1"), HttpStatus.OK))
                .thenReturn(new ResponseEntity<>(buildMockResponse("Respuesta 2"), HttpStatus.OK));

        // Act
        chatService.sendMessage("session-002", "Mensaje 1", null);
        chatService.sendMessage("session-002", "Mensaje 2", null);

        // Assert
        List<ChatMessage> history = chatService.getHistory("session-002");
        assertThat(history).hasSize(4); // 2 user + 2 assistant
    }

    @Test
    @DisplayName("sendMessage — sesiones distintas deben tener historiales independientes")
    void sendMessage_sesionesDiferentesDebenTenerHistorialesIndependientes() {
        // Arrange
        when(restTemplate.postForEntity(any(String.class), any(), eq(AnthropicResponse.class)))
                .thenReturn(new ResponseEntity<>(buildMockResponse("Respuesta A"), HttpStatus.OK))
                .thenReturn(new ResponseEntity<>(buildMockResponse("Respuesta B"), HttpStatus.OK));

        // Act
        chatService.sendMessage("session-A", "Mensaje A", null);
        chatService.sendMessage("session-B", "Mensaje B", null);

        // Assert
        assertThat(chatService.getHistory("session-A")).hasSize(2);
        assertThat(chatService.getHistory("session-B")).hasSize(2);
        assertThat(chatService.getHistory("session-A").get(0).getContent()).isEqualTo("Mensaje A");
        assertThat(chatService.getHistory("session-B").get(0).getContent()).isEqualTo("Mensaje B");
    }

    @Test
    @DisplayName("clearHistory — debe eliminar el historial de la sesión")
    void clearHistory_debeEliminarHistorial() {
        // Arrange
        when(restTemplate.postForEntity(any(String.class), any(), eq(AnthropicResponse.class)))
                .thenReturn(new ResponseEntity<>(buildMockResponse("OK"), HttpStatus.OK));
        chatService.sendMessage("session-003", "Mensaje", null);

        // Act
        chatService.clearHistory("session-003");

        // Assert
        assertThat(chatService.getHistory("session-003")).isEmpty();
    }

    @Test
    @DisplayName("getHistory — sesión inexistente debe retornar lista vacía")
    void getHistory_sesionInexistenteDebeRetornarListaVacia() {
        assertThat(chatService.getHistory("session-inexistente")).isEmpty();
    }

    @Test
    @DisplayName("sendMessage — debe lanzar excepción cuando la API falla")
    void sendMessage_debeLanzarExcepcionCuandoApiFalla() {
        // Arrange
        when(restTemplate.postForEntity(any(String.class), any(), eq(AnthropicResponse.class)))
                .thenThrow(new RuntimeException("Error de conexión"));

        // Act & Assert
        assertThatThrownBy(() -> chatService.sendMessage("session-004", "Hola", null))
                .isInstanceOf(RuntimeException.class);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private AnthropicResponse buildMockResponse(String text) {
        AnthropicResponse response = new AnthropicResponse();
        AnthropicResponse.ContentBlock block = new AnthropicResponse.ContentBlock();
        // Usamos reflexión para setear campos privados del inner class
        org.springframework.test.util.ReflectionTestUtils.setField(block, "type", "text");
        org.springframework.test.util.ReflectionTestUtils.setField(block, "text", text);
        org.springframework.test.util.ReflectionTestUtils.setField(response, "content", List.of(block));
        return response;
    }
}
