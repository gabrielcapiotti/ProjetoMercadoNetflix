package com.projetonetflixmercados.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Entidade que representa dias especiais (feriados, datas de funcionamento especial).
 * Permite sobrescrever os horários regulares em determinadas datas.
 */
@Entity
@Table(name = "dias_especiais", indexes = {
        @Index(name = "idx_dia_especial_mercado", columnList = "mercado_id"),
        @Index(name = "idx_dia_especial_data", columnList = "data")
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiaEspecial extends BaseEntity {

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false, length = 255)
    private String descricao;

    @Column(nullable = false)
    private Boolean funcionando;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mercado_id", nullable = false)
    private Mercado mercado;

}
