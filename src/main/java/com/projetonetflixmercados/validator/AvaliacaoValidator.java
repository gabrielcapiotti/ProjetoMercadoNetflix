package com.projetonetflixmercados.validator;

import com.projetonetflixmercados.exception.ValidationException;
import com.projetonetflixmercados.dto.CreateAvaliacaoRequest;
import com.projetonetflixmercados.dto.UpdateAvaliacaoRequest;
import org.springframework.stereotype.Component;

/**
 * Validador de regras de negócio para Avaliação.
 * Centraliza validações de estrelas, comentários e regras de negócio.
 */
@Component
public class AvaliacaoValidator {

    private static final int MIN_ESTRELAS = 1;
    private static final int MAX_ESTRELAS = 5;
    private static final int MAX_COMENTARIO_LENGTH = 500;

    /**
     * Valida criação de nova avaliação.
     */
    public void validateCreateAvaliacao(CreateAvaliacaoRequest request) {
        validateEstrelas(request.getEstrelas());
        validateComentario(request.getComentario());
        
        if (request.getMercadoId() == null || request.getMercadoId() <= 0) {
            throw new ValidationException("ID do mercado é obrigatório e deve ser positivo");
        }
    }

    /**
     * Valida atualização de avaliação.
     */
    public void validateUpdateAvaliacao(UpdateAvaliacaoRequest request) {
        if (request.getEstrelas() != null) {
            validateEstrelas(request.getEstrelas());
        }
        if (request.getComentario() != null) {
            validateComentario(request.getComentario());
        }
    }

    /**
     * Valida número de estrelas.
     */
    private void validateEstrelas(Integer estrelas) {
        if (estrelas == null) {
            throw new ValidationException("Número de estrelas é obrigatório");
        }
        if (estrelas < MIN_ESTRELAS || estrelas > MAX_ESTRELAS) {
            throw new ValidationException(
                String.format("Número de estrelas deve estar entre %d e %d", 
                    MIN_ESTRELAS, MAX_ESTRELAS));
        }
    }

    /**
     * Valida comentário.
     */
    private void validateComentario(String comentario) {
        if (comentario != null) {
            String trimmed = comentario.trim();
            
            if (trimmed.length() > MAX_COMENTARIO_LENGTH) {
                throw new ValidationException(
                    String.format("Comentário não pode exceder %d caracteres", 
                        MAX_COMENTARIO_LENGTH));
            }
            
            // Se fornecido, deve ter pelo menos alguns caracteres
            if (trimmed.length() > 0 && trimmed.length() < 2) {
                throw new ValidationException("Comentário deve ter pelo menos 2 caracteres");
            }
        }
    }

    /**
     * Calcula rating médio a partir de lista de ratings.
     */
    public Double calculateAverageRating(Integer totalEstrelas, Integer totalAvaliacoes) {
        if (totalAvaliacoes == null || totalAvaliacoes == 0) {
            return null;
        }
        return (double) totalEstrelas / totalAvaliacoes;
    }

    /**
     * Valida que a avaliação pertence ao usuário.
     */
    public void validateOwnership(Long avaliacaoUserId, Long currentUserId) {
        if (!avaliacaoUserId.equals(currentUserId)) {
            throw new ValidationException(
                "Apenas o autor da avaliação pode realizar esta ação");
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
     * Obtém descrição de rating em palavras.
     */
    public String getRatingDescription(Integer estrelas) {
        switch (estrelas) {
            case 1:
                return "Péssimo";
            case 2:
                return "Ruim";
            case 3:
                return "Bom";
            case 4:
                return "Muito Bom";
            case 5:
                return "Excelente";
            default:
                return "Desconhecido";
        }
    }
}
