package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * DTO para resposta de Horário.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados do horário de funcionamento")
public class HorarioResponse {

    @Schema(description = "ID do horário", example = "1")
    private Long id;

    @Schema(description = "ID do mercado", example = "1")
    private Long mercadoId;

    @Schema(description = "Dia da semana", example = "MONDAY")
    private DayOfWeek diaSemana;

    @Schema(description = "Hora de abertura", example = "08:00")
    private LocalTime horaAbertura;

    @Schema(description = "Hora de fechamento", example = "20:00")
    private LocalTime horaFechamento;

    @Schema(description = "Indica se está aberto", example = "true")
    private Boolean aberto;

    @Schema(description = "Data de criação", example = "2024-11-15T08:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Data da última atualização", example = "2024-11-20T14:15:00")
    private LocalDateTime updatedAt;

    @Schema(description = "ID do usuário que criou", example = "1")
    private Long createdBy;

    @Schema(description = "ID do usuário que atualizou por último", example = "2")
    private Long updatedBy;
}
