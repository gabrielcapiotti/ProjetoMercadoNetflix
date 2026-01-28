package com.projetonetflixmercados.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para resposta de notificação.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NotificacaoResponse {

    @Schema(description = "ID da notificação", example = "1")
    private Long id;

    @Schema(description = "Título da notificação")
    private String titulo;

    @Schema(description = "Corpo da mensagem")
    private String mensagem;

    @Schema(description = "Tipo de notificação")
    private String tipo;

    @Schema(description = "URL de destino")
    private String urlDestino;

    @Schema(description = "Se a notificação foi lida", example = "false")
    private Boolean lida;

    @Schema(description = "Se a notificação está ativa", example = "true")
    private Boolean ativa;

    @Schema(description = "Dados do usuário que recebeu a notificação")
    private UserResponse user;

    @Schema(description = "Data de criação da notificação")
    private LocalDateTime createdAt;

}
