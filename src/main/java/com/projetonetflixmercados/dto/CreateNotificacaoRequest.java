package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para requisições de criação de Notificação.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateNotificacaoRequest {

    @NotBlank(message = "Título não pode estar vazio")
    @Size(min = 3, max = 100, message = "Título deve ter entre 3 e 100 caracteres")
    @Schema(description = "Título da notificação", example = "Nova avaliação no seu mercado favorito")
    private String titulo;

    @NotBlank(message = "Mensagem não pode estar vazia")
    @Size(min = 5, max = 5000, message = "Mensagem deve ter entre 5 e 5000 caracteres")
    @Schema(description = "Corpo da mensagem", example = "João Silva avaliou o Supermercado Central com 5 estrelas")
    private String mensagem;

    @Size(max = 50, message = "Tipo não pode ter mais de 50 caracteres")
    @Schema(description = "Tipo de notificação (AVALIACAO, FAVORITO, etc)", example = "AVALIACAO")
    private String tipo;

    @Size(max = 255, message = "URL não pode ter mais de 255 caracteres")
    @Schema(description = "URL para onde navegar ao clicar (relativa ou absoluta)", example = "/mercados/2/avaliacoes")
    private String urlDestino;
}
