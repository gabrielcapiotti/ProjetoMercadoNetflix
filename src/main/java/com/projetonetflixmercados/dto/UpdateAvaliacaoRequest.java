package com.projetonetflixmercados.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para atualizar uma avaliação.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateAvaliacaoRequest {

    private Integer estrelas;

    private String comentario;
}
