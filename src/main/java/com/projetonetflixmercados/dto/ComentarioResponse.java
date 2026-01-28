package com.projetonetflixmercados.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para resposta de comentário.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ComentarioResponse {

    private Long id;

    private String texto;

    private Boolean ativo;

    private Long userId;

    private Long avaliacaoId;

    private Long comentarioPaiId;

    private Integer totalRespostas;

    private UserResponse user;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

}
