package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para criar nova promoção.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para criar uma nova promoção")
public class CreatePromocaoRequest {

    @NotBlank(message = "Título da promoção é obrigatório")
    @Size(min = 3, max = 255, message = "Título deve ter entre 3 e 255 caracteres")
    @Schema(description = "Título da promoção", example = "Desconto em Frutas")
    private String titulo;

    @NotBlank(message = "Descrição da promoção é obrigatória")
    @Size(min = 10, max = 2000, message = "Descrição deve ter entre 10 e 2000 caracteres")
    @Schema(description = "Descrição detalhada da promoção", example = "Frutas frescas com até 30% de desconto")
    private String descricao;

    @Schema(description = "URL da foto da promoção (opcional)", example = "https://exemplo.com/foto.jpg")
    private String foto;

    @NotNull(message = "Percentual de desconto é obrigatório")
    @Min(value = 1, message = "Desconto deve ser no mínimo 1%")
    @Max(value = 100, message = "Desconto não pode ser maior que 100%")
    @Schema(description = "Percentual de desconto", example = "30")
    private Integer desconto;

    @NotBlank(message = "Código de promoção é obrigatório")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "Código deve conter apenas letras maiúsculas e números")
    @Schema(description = "Código único da promoção em letras maiúsculas", example = "PROMO30")
    private String codigo;

    @Schema(description = "Data de início da vigência da promoção (opcional)", example = "2024-12-01T10:00:00")
    private LocalDateTime dataInicio;

    @Schema(description = "Data de fim da vigência da promoção (opcional)", example = "2024-12-31T23:59:59")
    private LocalDateTime dataFim;
}
