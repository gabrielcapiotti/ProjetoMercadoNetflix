package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * DTO para criar novo horário de funcionamento.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para criar um novo horário de funcionamento")
public class CreateHorarioRequest {

    @NotNull(message = "Dia da semana é obrigatório")
    @Schema(description = "Dia da semana (MONDAY, TUESDAY, etc)", example = "MONDAY")
    private DayOfWeek diaSemana;

    @NotNull(message = "Hora de abertura é obrigatória")
    @Schema(description = "Hora de abertura (HH:MM)", example = "08:00")
    private LocalTime horaAbertura;

    @NotNull(message = "Hora de fechamento é obrigatória")
    @Schema(description = "Hora de fechamento (HH:MM)", example = "20:00")
    private LocalTime horaFechamento;

    @Schema(description = "Indica se o mercado está aberto neste dia", example = "true")
    private Boolean aberto;
}
