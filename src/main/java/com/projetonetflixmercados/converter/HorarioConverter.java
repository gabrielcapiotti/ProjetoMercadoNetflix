package com.projetonetflixmercados.converter;

import com.projetonetflixmercados.entity.Horario;
import com.projetonetflixmercados.dto.HorarioResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Conversor para Horário (Entity ↔ DTO).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HorarioConverter {

    /**
     * Converte entidade Horario para HorarioResponse (com dados completos).
     */
    public HorarioResponse toResponse(Horario horario) {
        if (horario == null) {
            return null;
        }

        return HorarioResponse.builder()
                .id(horario.getId())
                .mercadoId(horario.getMercado().getId())
                .diaSemana(horario.getDiaSemana())
                .horaAbertura(horario.getHoraAbertura())
                .horaFechamento(horario.getHoraFechamento())
                .aberto(horario.getAberto())
                .createdAt(horario.getCreatedAt())
                .updatedAt(horario.getUpdatedAt())
                .createdBy(horario.getCreatedBy() != null ? Long.parseLong(horario.getCreatedBy()) : null)
                .updatedBy(horario.getUpdatedBy() != null ? Long.parseLong(horario.getUpdatedBy()) : null)
                .build();
    }

    /**
     * Converte entidade Horario para HorarioResponse simplificada (sem dados de auditoria).
     */
    public HorarioResponse toResponseSimplified(Horario horario) {
        if (horario == null) {
            return null;
        }

        return HorarioResponse.builder()
                .id(horario.getId())
                .mercadoId(horario.getMercado().getId())
                .diaSemana(horario.getDiaSemana())
                .horaAbertura(horario.getHoraAbertura())
                .horaFechamento(horario.getHoraFechamento())
                .aberto(horario.getAberto())
                .build();
    }
}
