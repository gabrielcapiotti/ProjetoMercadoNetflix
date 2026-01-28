package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO para resposta de Dia Especial.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados do dia especial")
public class DiaEspecialResponse {

    @Schema(description = "ID do dia especial", example = "1")
    private Long id;

    @Schema(description = "ID do mercado", example = "1")
    private Long mercadoId;

    @Schema(description = "Data do dia especial", example = "2024-12-25")
    private LocalDate data;

    @Schema(description = "Descrição (feriado, etc)", example = "Natal")
    private String descricao;

    @Schema(description = "Indica se funciona neste dia", example = "false")
    private Boolean funcionando;

    @Schema(description = "Data de criação", example = "2024-11-15T08:30:00")
    private LocalDateTime createdAt;
}
