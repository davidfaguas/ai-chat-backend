package cl.davidfaguas.aichat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * Configuración del RestTemplate usado para llamadas a la API de Anthropic.
 * Timeouts definidos explícitamente para evitar bloqueos indefinidos.
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);   // 5 segundos para conectar
        factory.setReadTimeout(60_000);     // 60 segundos para leer (respuestas de IA pueden tardar)
        return new RestTemplate(factory);
    }
}
