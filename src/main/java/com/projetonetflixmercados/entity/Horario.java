package com.projetonetflixmercados.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Entidade que representa os horários regulares de funcionamento de um mercado.
 * Armazena os horários para cada dia da semana.
 */
@Entity
@Table(name = "horarios", indexes = {
        @Index(name = "idx_horario_mercado", columnList = "mercado_id"),
        @Index(name = "idx_horario_dia_semana", columnList = "dia_semana")
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Horario extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DayOfWeek diaSemana;

    @Column(nullable = false)
    private LocalTime horaAbertura;

    @Column(nullable = false)
    private LocalTime horaFechamento;

    @Column(nullable = false)
    @Builder.Default
    private Boolean aberto = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mercado_id", nullable = false)
    private Mercado mercado;

}
