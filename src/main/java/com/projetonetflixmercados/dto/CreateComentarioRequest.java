package com.projetonetflixmercados.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para criar um comentário.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateComentarioRequest {

    private Long avaliacaoId;

    private Long comentarioPaiId;

    private String texto;

}
