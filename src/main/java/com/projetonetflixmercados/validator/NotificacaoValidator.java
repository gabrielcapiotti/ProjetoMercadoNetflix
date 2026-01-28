package com.projetonetflixmercados.validator;

import com.projetonetflixmercados.exception.ValidationException;
import org.springframework.stereotype.Component;

/**
 * Validador para operações de Notificação.
 */
@Component
public class NotificacaoValidator {

    /**
     * Valida criação de notificação.
     */
    public void validateCreateNotificacao(String titulo, String mensagem) {
        validateTitulo(titulo);
        validateMensagem(mensagem);
    }

    /**
     * Valida título.
     */
    public void validateTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new ValidationException("Título não pode estar vazio");
        }
        if (titulo.length() > 100) {
            throw new ValidationException("Título não pode ter mais de 100 caracteres");
        }
        if (titulo.length() < 3) {
            throw new ValidationException("Título deve ter no mínimo 3 caracteres");
        }
    }

    /**
     * Valida mensagem.
     */
    public void validateMensagem(String mensagem) {
        if (mensagem == null || mensagem.isBlank()) {
            throw new ValidationException("Mensagem não pode estar vazia");
        }
        if (mensagem.length() > 5000) {
            throw new ValidationException("Mensagem não pode ter mais de 5000 caracteres");
        }
        if (mensagem.length() < 5) {
            throw new ValidationException("Mensagem deve ter no mínimo 5 caracteres");
        }
    }

    /**
     * Valida tipo de notificação.
     */
    public void validateTipo(String tipo) {
        if (tipo != null && !tipo.isBlank()) {
            if (!tipo.matches("^[A-Z_]+$")) {
                throw new ValidationException("Tipo deve estar em UPPERCASE_SNAKE_CASE");
            }
            if (tipo.length() > 50) {
                throw new ValidationException("Tipo não pode ter mais de 50 caracteres");
            }
        }
    }

    /**
     * Valida URL destino.
     */
    public void validateUrlDestino(String url) {
        if (url != null && !url.isBlank()) {
            if (!url.startsWith("/") && !url.startsWith("http")) {
                throw new ValidationException("URL deve ser relativa (/) ou começar com http");
            }
            if (url.length() > 255) {
                throw new ValidationException("URL não pode ter mais de 255 caracteres");
            }
        }
    }
}
