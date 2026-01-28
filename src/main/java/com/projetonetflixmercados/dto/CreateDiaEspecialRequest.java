package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO para criar dia especial (feriado, etc).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para criar um dia especial")
public class CreateDiaEspecialRequest {

    @NotNull(message = "Data é obrigatória")
    @Schema(description = "Data do dia especial (YYYY-MM-DD)", example = "2024-12-25")
    private LocalDate data;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 3, max = 100, message = "Descrição deve ter entre 3 e 100 caracteres")
    @Schema(description = "Descrição do dia especial", example = "Natal")
    private String descricao;

    @NotNull(message = "Indicativo de funcionamento é obrigatório")
    @Schema(description = "Indica se o mercado funciona neste dia", example = "false")
    private Boolean funcionando;
}
