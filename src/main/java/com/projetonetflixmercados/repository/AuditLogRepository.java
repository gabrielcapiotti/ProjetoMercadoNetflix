package com.projetonetflixmercados.repository;

import com.projetonetflixmercados.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository para a entidade AuditLog.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Page<AuditLog> findByUserId(Long userId, Pageable pageable);

    Page<AuditLog> findByAcao(String acao, Pageable pageable);

    Page<AuditLog> findByNomeEntidade(String nomeEntidade, Pageable pageable);

}
