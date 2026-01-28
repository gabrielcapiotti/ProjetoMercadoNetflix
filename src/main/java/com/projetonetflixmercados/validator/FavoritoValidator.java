package com.projetonetflixmercados.validator;

import com.projetonetflixmercados.exception.ValidationException;
import org.springframework.stereotype.Component;

/**
 * Validador para operações de Favorito.
 */
@Component
public class FavoritoValidator {

    /**
     * Valida se um favorito já existe (prevenção de duplicatas).
     */
    public void validateNotDuplicate(Boolean existe) {
        if (existe) {
            throw new ValidationException("Este mercado já está nos seus favoritos");
        }
    }

    /**
     * Valida se um favorito existe antes de deletar.
     */
    public void validateExists(Boolean existe) {
        if (!existe) {
            throw new ValidationException("Este mercado não está nos seus favoritos");
        }
    }

    /**
     * Valida IDs de entrada.
     */
    public void validateIds(Long mercadoId, Long userId) {
        if (mercadoId == null || mercadoId <= 0) {
            throw new ValidationException("ID do mercado inválido");
        }
        if (userId == null || userId <= 0) {
            throw new ValidationException("ID do usuário inválido");
        }
    }
}
