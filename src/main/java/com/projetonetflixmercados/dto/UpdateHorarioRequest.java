package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

/**
 * DTO para atualizar horário existente (campos opcionais).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para atualizar um horário existente")
public class UpdateHorarioRequest {

    @Schema(description = "Nova hora de abertura (HH:MM)", example = "08:30")
    private LocalTime horaAbertura;

    @Schema(description = "Nova hora de fechamento (HH:MM)", example = "21:00")
    private LocalTime horaFechamento;

    @Schema(description = "Novo status de abertura", example = "true")
    private Boolean aberto;
}
