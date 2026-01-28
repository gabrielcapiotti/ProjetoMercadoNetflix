package com.projetonetflixmercados.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Configuração de auditoria JPA.
 * Rastreia quem criou/atualizou cada entidade.
 */
@Configuration
public class JpaAuditingConfig {

    /**
     * Define o provedor de auditor para rastrear criações e atualizações.
     */
    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication != null && authentication.isAuthenticated()) {
                return Optional.of(authentication.getName());
            }
            
            return Optional.of("SISTEMA");
        };
    }

}
