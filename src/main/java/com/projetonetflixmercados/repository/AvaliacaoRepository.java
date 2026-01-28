package com.projetonetflixmercados.repository;

import com.projetonetflixmercados.entity.Avaliacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para a entidade Avaliacao.
 */
@Repository
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    Page<Avaliacao> findByMercadoId(Long mercadoId, Pageable pageable);

    Page<Avaliacao> findByMercadoIdAndAtivaOrderByCreatedAtDesc(Long mercadoId, Boolean ativa, Pageable pageable);

    List<Avaliacao> findByMercadoIdAndAtivaOrderByCreatedAtDesc(Long mercadoId, Boolean ativa);

    Optional<Avaliacao> findByUserIdAndMercadoId(Long userId, Long mercadoId);

    Boolean existsByUserIdAndMercadoId(Long userId, Long mercadoId);

    Long countByMercadoIdAndAtiva(Long mercadoId, Boolean ativa);

}
