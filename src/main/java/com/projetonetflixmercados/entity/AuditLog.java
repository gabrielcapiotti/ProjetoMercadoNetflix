package com.projetonetflixmercados.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entidade que representa um log de auditoria.
 * Rastreia todas as operações críticas do sistema.
 */
@Entity
@Table(name = "audit_logs", indexes = {
        @Index(name = "idx_audit_usuario", columnList = "user_id"),
        @Index(name = "idx_audit_acao", columnList = "acao"),
        @Index(name = "idx_audit_entidade", columnList = "nome_entidade")
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String acao;

    @Column(nullable = false, length = 100)
    private String nomeEntidade;

    @Column(nullable = false)
    private Long idEntidade;

    @Column(columnDefinition = "TEXT")
    private String alteracoesAntes;

    @Column(columnDefinition = "TEXT")
    private String alteracoesDepois;

    @Column(nullable = false, length = 50)
    private String statusOperacao;

    @Column(length = 500)
    private String observacoes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

}
