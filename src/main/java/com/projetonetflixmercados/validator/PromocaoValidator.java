package com.projetonetflixmercados.validator;

import com.projetonetflixmercados.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Validador para operações de Promoção.
 */
@Component
public class PromocaoValidator {

    /**
     * Valida criação de promoção.
     */
    public void validateCreatePromocao(String titulo, String descricao, Integer desconto) {
        validateTitulo(titulo);
        validateDescricao(descricao);
        validateDesconto(desconto);
    }

    /**
     * Valida atualização de promoção.
     */
    public void validateUpdatePromocao(String titulo, String descricao, Integer desconto) {
        if (titulo != null && !titulo.isBlank()) {
            validateTitulo(titulo);
        }
        if (descricao != null && !descricao.isBlank()) {
            validateDescricao(descricao);
        }
        if (desconto != null) {
            validateDesconto(desconto);
        }
    }

    /**
     * Valida título.
     */
    public void validateTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new ValidationException("Título não pode estar vazio");
        }
        if (titulo.length() > 255) {
            throw new ValidationException("Título não pode ter mais de 255 caracteres");
        }
        if (titulo.length() < 3) {
            throw new ValidationException("Título deve ter no mínimo 3 caracteres");
        }
    }

    /**
     * Valida descrição.
     */
    public void validateDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new ValidationException("Descrição não pode estar vazia");
        }
        if (descricao.length() > 2000) {
            throw new ValidationException("Descrição não pode ter mais de 2000 caracteres");
        }
        if (descricao.length() < 10) {
            throw new ValidationException("Descrição deve ter no mínimo 10 caracteres");
        }
    }

    /**
     * Valida desconto percentual.
     */
    public void validateDesconto(Integer desconto) {
        if (desconto == null) {
            throw new ValidationException("Desconto não pode ser nulo");
        }
        if (desconto < 1 || desconto > 100) {
            throw new ValidationException("Desconto deve estar entre 1 e 100 porcento");
        }
    }

    /**
     * Valida código de promoção.
     */
    public void validateCodigo(String codigo) {
        if (codigo != null && !codigo.isBlank()) {
            if (codigo.length() > 500) {
                throw new ValidationException("Código não pode ter mais de 500 caracteres");
            }
            if (!codigo.matches("^[A-Z0-9]+$")) {
                throw new ValidationException("Código deve conter apenas letras maiúsculas e números");
            }
        }
    }

    /**
     * Valida datas de vigência.
     */
    public void validateDatasVigencia(LocalDateTime dataInicio, LocalDateTime dataFim) {
        if (dataInicio == null || dataFim == null) {
            return; // Pode ser null se não especificado
        }
        
        if (dataInicio.isAfter(dataFim)) {
            throw new ValidationException("Data de início não pode ser após data de término");
        }
        
        if (dataFim.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Data de término não pode ser no passado");
        }
    }

    /**
     * Verifica se promoção está vigente.
     */
    public boolean isPromocaoVigente(LocalDateTime dataInicio, LocalDateTime dataFim) {
        LocalDateTime now = LocalDateTime.now();
        
        if (dataInicio != null && now.isBefore(dataInicio)) {
            return false; // Ainda não começou
        }
        
        if (dataFim != null && now.isAfter(dataFim)) {
            return false; // Já expirou
        }
        
        return true;
    }
}
