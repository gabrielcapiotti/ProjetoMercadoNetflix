package com.projetonetflixmercados.repository;

import com.projetonetflixmercados.entity.DiaEspecial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Repository para a entidade DiaEspecial.
 */
@Repository
public interface DiaEspecialRepository extends JpaRepository<DiaEspecial, Long> {

    /**
     * Busca dia especial por ID do mercado e data.
     */
    Optional<DiaEspecial> findByMercadoIdAndData(Long mercadoId, LocalDate data);

    /**
     * Lista dias especiais de um mercado ordenados por data (descendente).
     */
    Page<DiaEspecial> findByMercadoIdOrderByDataDesc(Long mercadoId, Pageable pageable);

    /**
     * Conta dias especiais de um mercado.
     */
    Long countByMercadoId(Long mercadoId);
}
