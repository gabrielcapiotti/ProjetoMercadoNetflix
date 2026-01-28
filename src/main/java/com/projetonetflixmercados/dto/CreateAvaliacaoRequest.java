package com.projetonetflixmercados.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para criar uma avaliação.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateAvaliacaoRequest {

    private Long mercadoId;

    private Integer estrelas;

    private String comentario;

}
