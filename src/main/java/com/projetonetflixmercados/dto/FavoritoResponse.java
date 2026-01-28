package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para respostas de Favorito.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoritoResponse {

    @Schema(description = "ID do favorito", example = "1")
    private Long id;

    @Schema(description = "Dados do usuário que favoritou")
    private UserResponse user;

    @Schema(description = "Dados do mercado favoritado")
    private MercadoResponse mercado;

    @Schema(description = "Se o favorito está ativo", example = "true")
    private Boolean ativo;

    @Schema(description = "Data de criação do favorito")
    private LocalDateTime createdAt;
}
