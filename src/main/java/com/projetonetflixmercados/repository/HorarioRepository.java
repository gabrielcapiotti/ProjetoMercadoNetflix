package com.projetonetflixmercados.repository;

import com.projetonetflixmercados.entity.Horario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

/**
 * Repository para a entidade Horario.
 */
@Repository
public interface HorarioRepository extends JpaRepository<Horario, Long> {

    /**
     * Busca horário por ID do mercado ordenado por dia da semana.
     */
    List<Horario> findByMercadoIdOrderByDiaSemana(Long mercadoId);

    /**
     * Busca horário específico por ID do mercado e dia da semana.
     */
    Optional<Horario> findByMercadoIdAndDiaSemana(Long mercadoId, DayOfWeek diaSemana);

    /**
     * Conta horários de um mercado.
     */
    Long countByMercadoId(Long mercadoId);
}
