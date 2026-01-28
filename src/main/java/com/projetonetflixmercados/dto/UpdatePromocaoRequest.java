package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para atualizar promoção existente (todos os campos são opcionais).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para atualizar uma promoção existente")
public class UpdatePromocaoRequest {

    @Size(min = 3, max = 255, message = "Título deve ter entre 3 e 255 caracteres")
    @Schema(description = "Novo título da promoção (opcional)", example = "Desconto em Frutas Frescas")
    private String titulo;

    @Size(min = 10, max = 2000, message = "Descrição deve ter entre 10 e 2000 caracteres")
    @Schema(description = "Nova descrição da promoção (opcional)", example = "Maçãs, uvas e melancia com até 30% de desconto")
    private String descricao;

    @Schema(description = "Nova URL da foto (opcional)", example = "https://exemplo.com/nova-foto.jpg")
    private String foto;

    @Min(value = 1, message = "Desconto deve ser no mínimo 1%")
    @Max(value = 100, message = "Desconto não pode ser maior que 100%")
    @Schema(description = "Novo percentual de desconto (opcional)", example = "35")
    private Integer desconto;

    @Pattern(regexp = "^[A-Z0-9]+$", message = "Código deve conter apenas letras maiúsculas e números")
    @Schema(description = "Novo código de promoção (opcional)", example = "PROMO35")
    private String codigo;

    @Schema(description = "Nova data de início da vigência (opcional)", example = "2024-12-05T10:00:00")
    private LocalDateTime dataInicio;

    @Schema(description = "Nova data de fim da vigência (opcional)", example = "2024-12-25T23:59:59")
    private LocalDateTime dataFim;
}
