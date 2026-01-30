package com.projetonetflixmercados.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuração CORS para permitir requisições de origens diferentes.
 */
@Configuration
public class CorsConfig {

    @Value("${cors.allowed-origins:*}")
    private String allowedOrigins;

    @Value("${cors.allowed-methods:GET,POST,PUT,DELETE,OPTIONS,PATCH}")
    private String allowedMethods;

    @Value("${cors.allowed-headers:Origin,Accept,X-Requested-With,Content-Type,Access-Control-Request-Method,Access-Control-Request-Headers,Authorization}")
    private String allowedHeaders;

    @Value("${cors.max-age:3600}")
    private Long maxAge;

    /**
     * Define a configuração de CORS.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Se é wildcard, usar padrão regex para aceitar qualquer origem
        if ("*".equals(allowedOrigins.trim())) {
            // Aceita qualquer origem em desenvolvimento
            // Padrão regex: .*
            configuration.setAllowedOriginPatterns(Arrays.asList(".*"));
            configuration.setAllowCredentials(false);
        } else {
            // Para produção, usar lista específica
            List<String> origins = Arrays.asList(allowedOrigins.split("\\s*,\\s*"));
            configuration.setAllowedOrigins(origins);
            configuration.setAllowCredentials(true);
        }
        
        List<String> methods = Arrays.asList(allowedMethods.split("\\s*,\\s*"));
        configuration.setAllowedMethods(methods);
        
        List<String> headers = Arrays.asList(allowedHeaders.split("\\s*,\\s*"));
        configuration.setAllowedHeaders(headers);
        
        configuration.setMaxAge(maxAge);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }

}
