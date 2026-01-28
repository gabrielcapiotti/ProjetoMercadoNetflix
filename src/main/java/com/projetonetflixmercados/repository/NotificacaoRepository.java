package com.projetonetflixmercados.repository;

import com.projetonetflixmercados.entity.Notificacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Repository para a entidade Notificacao.
 */
@Repository
public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    // Buscar notificações por usuário
    Page<Notificacao> findByUserId(Long userId, Pageable pageable);

    // Buscar notificações ativas de um usuário
    Page<Notificacao> findByUserIdAndAtivaOrderByCreatedAtDesc(Long userId, Boolean ativa, Pageable pageable);

    // Buscar notificações não lidas
    Page<Notificacao> findByUserIdAndLida(Long userId, Boolean lida, Pageable pageable);

    // Buscar notificações não lidas e ativas
    Page<Notificacao> findByUserIdAndLidaAndAtivaOrderByCreatedAtDesc(
            Long userId, Boolean lida, Boolean ativa, Pageable pageable);

    // Contar notificações não lidas
    Long countByUserIdAndLidaAndAtiva(Long userId, Boolean lida, Boolean ativa);

    // Contar notificações ativas
    Long countByUserIdAndAtiva(Long userId, Boolean ativa);

    // Marcar todas as notificações como lidas
    @Modifying
    @Query("UPDATE Notificacao n SET n.lida = true WHERE n.user.id = :userId")
    void markAllAsRead(Long userId);

    // Deletar todas as notificações (soft delete)
    @Modifying
    @Query("UPDATE Notificacao n SET n.ativa = false WHERE n.user.id = :userId")
    void deleteAllByUserId(Long userId);

}
