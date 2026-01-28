package com.projetonetflixmercados.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para resposta de avaliação.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AvaliacaoResponse {

    private Long id;

    private Long mercadoId;

    private Long userId;

    private Integer estrelas;

    private String ratingText; // "Péssimo", "Ruim", "Bom", "Muito Bom", "Excelente"

    private String comentario;

    private UserResponse user;

    private Boolean ativa;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
