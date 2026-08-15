package cl.davidfaguas.aichat.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI / Swagger UI.
 * Disponible en: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI Chat Backend API")
                        .description("""
                                Backend Spring Boot con integración de IA (Anthropic Claude).
                                
                                ## Funcionalidades
                                - Chatbot conversacional con historial de sesión
                                - Consumo de la API de Anthropic Messages
                                - Gestión de múltiples sesiones simultáneas
                                - Truncado automático del historial (máx. 20 mensajes)
                                
                                ## Autenticación
                                La API key de Anthropic se configura mediante la variable de entorno `ANTHROPIC_API_KEY`.
                                Los endpoints de este backend no requieren autenticación adicional.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("David Faguas Farías")
                                .email("faguasfarias@gmail.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local"),
                        new Server().url("https://api.tudominio.cl").description("Producción")
                ));
    }
}
