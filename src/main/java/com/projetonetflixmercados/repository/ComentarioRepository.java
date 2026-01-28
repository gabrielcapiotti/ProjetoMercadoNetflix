package com.projetonetflixmercados.repository;

import com.projetonetflixmercados.entity.Comentario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository para a entidade Comentario.
 */
@Repository
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    // Buscar comentários de uma avaliação
    Page<Comentario> findByAvaliacaoId(Long avaliacaoId, Pageable pageable);

    // Buscar apenas comentários raízes (sem pai) de uma avaliação
    Page<Comentario> findByAvaliacaoIdAndComentarioPaiIsNullAndAtivoOrderByCreatedAtDesc(
            Long avaliacaoId, Boolean ativo, Pageable pageable);

    // Buscar replies (comentários com pai) paginado
    Page<Comentario> findByComentarioPaiId(Long comentarioPaiId, Pageable pageable);

    // Buscar todas as respostas diretas de um comentário (sem paginação)
    List<Comentario> findByComentarioPaiIdAndAtivoOrderByCreatedAtAsc(
            Long comentarioPaiId, Boolean ativo);

    // Buscar todas as respostas diretas de um comentário
    List<Comentario> findByComentarioPaiId(Long comentarioPaiId);

    // Contar total de comentários ativos por avaliação
    Long countByAvaliacaoIdAndAtivo(Long avaliacaoId, Boolean ativo);

    // Contar total de respostas de um comentário
    Long countByComentarioPaiIdAndAtivo(Long comentarioPaiId, Boolean ativo);

}
