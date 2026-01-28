package com.projetonetflixmercados.validator;

import com.projetonetflixmercados.exception.ValidationException;
import com.projetonetflixmercados.dto.CreateComentarioRequest;
import com.projetonetflixmercados.dto.UpdateComentarioRequest;
import org.springframework.stereotype.Component;

/**
 * Validador de regras de negócio para Comentário.
 * Centraliza validações de texto, replies e estrutura de árvore.
 */
@Component
public class ComentarioValidator {

    private static final int MIN_TEXTO_LENGTH = 2;
    private static final int MAX_TEXTO_LENGTH = 1000;
    private static final int MAX_NESTING_LEVEL = 10; // Limite de profundidade de replies

    /**
     * Valida criação de novo comentário.
     */
    public void validateCreateComentario(CreateComentarioRequest request) {
        validateTexto(request.getTexto());
        
        if (request.getAvaliacaoId() == null || request.getAvaliacaoId() <= 0) {
            throw new ValidationException("ID da avaliação é obrigatório e deve ser positivo");
        }
        
        // comentarioPaiId é opcional (null = comentário raiz)
        // Será validado no service para garantir que existe
    }

    /**
     * Valida atualização de comentário.
     */
    public void validateUpdateComentario(UpdateComentarioRequest request) {
        if (request.getTexto() != null) {
            validateTexto(request.getTexto());
        }
    }

    /**
     * Valida texto do comentário.
     */
    private void validateTexto(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidationException("Texto do comentário é obrigatório");
        }
        
        String trimmed = texto.trim();
        
        if (trimmed.length() < MIN_TEXTO_LENGTH) {
            throw new ValidationException(
                String.format("Comentário deve ter no mínimo %d caracteres", MIN_TEXTO_LENGTH));
        }
        
        if (trimmed.length() > MAX_TEXTO_LENGTH) {
            throw new ValidationException(
                String.format("Comentário não pode exceder %d caracteres", MAX_TEXTO_LENGTH));
        }
    }

    /**
     * Valida que o comentário pertence ao usuário.
     */
    public void validateOwnership(Long comentarioUserId, Long currentUserId) {
        if (!comentarioUserId.equals(currentUserId)) {
            throw new ValidationException(
                "Apenas o autor do comentário pode realizar esta ação");
        }
    }

    /**
     * Valida nível de aninhamento (profundidade de replies).
     */
    public void validateNestingLevel(Integer currentLevel) {
        if (currentLevel != null && currentLevel >= MAX_NESTING_LEVEL) {
            throw new ValidationException(
                String.format("Limite máximo de respostas aninhadas (%d) atingido", 
                    MAX_NESTING_LEVEL));
        }
    }

    /**
     * Valida limite de resultados para paginação.
     */
    public void validateLimit(Integer limit) {
        if (limit != null) {
            if (limit < 1) {
                throw new ValidationException("Limite deve ser maior que 0");
            }
            if (limit > 100) {
                throw new ValidationException("Limite máximo é 100 resultados");
            }
        }
    }

    /**
     * Calcula o nível de aninhamento de um comentário na árvore.
     */
    public Integer calculateNestingLevel(Integer parentLevel) {
        if (parentLevel == null) {
            return 0; // Comentário raiz
        }
        return parentLevel + 1;
    }
}
