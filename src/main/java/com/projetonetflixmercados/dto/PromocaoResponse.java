package com.projetonetflixmercados.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para resposta de Promoção.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Dados da promoção")
public class PromocaoResponse {

    @Schema(description = "ID da promoção", example = "1")
    private Long id;

    @Schema(description = "Título da promoção", example = "Desconto em Frutas")
    private String titulo;

    @Schema(description = "Descrição detalhada", example = "Frutas frescas com até 30% de desconto")
    private String descricao;

    @Schema(description = "URL da foto", example = "https://exemplo.com/foto.jpg")
    private String foto;

    @Schema(description = "Percentual de desconto", example = "30")
    private Integer desconto;

    @Schema(description = "Código único da promoção", example = "PROMO30")
    private String codigo;

    @Schema(description = "Indica se a promoção está ativa", example = "true")
    private Boolean ativa;

    @Schema(description = "Data de início da vigência", example = "2024-12-01T10:00:00")
    private LocalDateTime dataInicio;

    @Schema(description = "Data de fim da vigência", example = "2024-12-31T23:59:59")
    private LocalDateTime dataFim;

    @Schema(description = "Dados do mercado (pode ser null em respostas simplificadas)")
    private MercadoResponse mercado;

    @Schema(description = "Data de criação", example = "2024-11-15T08:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Data da última atualização", example = "2024-11-20T14:15:00")
    private LocalDateTime updatedAt;

    @Schema(description = "ID do usuário que criou", example = "1")
    private Long createdBy;

    @Schema(description = "ID do usuário que atualizou por último", example = "2")
    private Long updatedBy;
}
