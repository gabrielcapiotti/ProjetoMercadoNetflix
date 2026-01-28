package com.projetonetflixmercados.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entidade que representa uma promoção de um mercado.
 * Contém informações sobre descontos e ofertas.
 */
@Entity
@Table(name = "promocoes", indexes = {
        @Index(name = "idx_promocao_mercado", columnList = "mercado_id"),
        @Index(name = "idx_promocao_ativa", columnList = "ativa")
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Promocao extends BaseEntity {

    @Column(nullable = false, length = 255)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(columnDefinition = "TEXT")
    private String foto;

    @Column(nullable = false)
    private Integer desconto;

    @Column(length = 500)
    private String codigo;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativa = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mercado_id", nullable = false)
    private Mercado mercado;

}
