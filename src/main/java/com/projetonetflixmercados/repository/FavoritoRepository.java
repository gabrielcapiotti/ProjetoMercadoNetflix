package com.projetonetflixmercados.repository;

import com.projetonetflixmercados.entity.Favorito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository para a entidade Favorito.
 */
@Repository
public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    // Buscar favoritos de um usuário
    Page<Favorito> findByUserId(Long userId, Pageable pageable);

    // Buscar favoritos ativos de um usuário (paginado)
    Page<Favorito> findByUserIdAndAtivoOrderByCreatedAtDesc(Long userId, Boolean ativo, Pageable pageable);

    // Buscar um favorito específico
    Optional<Favorito> findByUserIdAndMercadoId(Long userId, Long mercadoId);

    // Verificar se um mercado está nos favoritos
    Boolean existsByUserIdAndMercadoId(Long userId, Long mercadoId);

    // Deletar um favorito
    void deleteByUserIdAndMercadoId(Long userId, Long mercadoId);

    // Contar favoritos de um usuário
    Long countByUserIdAndAtivo(Long userId, Boolean ativo);

    // Contar quantas vezes um mercado foi favoritado
    Long countByMercadoIdAndAtivo(Long mercadoId, Boolean ativo);

}
