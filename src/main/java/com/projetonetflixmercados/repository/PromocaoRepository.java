package com.projetonetflixmercados.repository;

import com.projetonetflixmercados.entity.Promocao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository para a entidade Promocao.
 */
@Repository
public interface PromocaoRepository extends JpaRepository<Promocao, Long> {

    Page<Promocao> findByMercadoId(Long mercadoId, Pageable pageable);

    Page<Promocao> findByMercadoIdAndAtiva(Long mercadoId, Boolean ativa, Pageable pageable);

    @Query("SELECT p FROM Promocao p WHERE p.ativa = :ativa ORDER BY p.createdAt DESC")
    Page<Promocao> findByAtivaOrderByCreatedAtDesc(
            @Param("ativa") Boolean ativa,
            Pageable pageable
    );

    @Query("SELECT p FROM Promocao p WHERE p.mercado.id = :mercadoId AND p.ativa = :ativa ORDER BY p.createdAt DESC")
    Page<Promocao> findByMercadoIdAndAtivaOrderByCreatedAtDesc(
            @Param("mercadoId") Long mercadoId,
            @Param("ativa") Boolean ativa,
            Pageable pageable
    );

    @Query("SELECT COUNT(p) FROM Promocao p WHERE p.mercado.id = :mercadoId AND p.ativa = :ativa")
    Long countByMercadoIdAndAtiva(
            @Param("mercadoId") Long mercadoId,
            @Param("ativa") Boolean ativa
    );

    @Query("SELECT p FROM Promocao p WHERE p.codigo = :codigo AND p.ativa = true")
    Optional<Promocao> findByCodigoAndAtiva(
            @Param("codigo") String codigo
    );

}
