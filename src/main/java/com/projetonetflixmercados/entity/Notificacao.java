package com.projetonetflixmercados.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entidade que representa uma notificação de usuário.
 * Rastreia notificações de eventos do sistema.
 */
@Entity
@Table(name = "notificacoes", indexes = {
        @Index(name = "idx_notificacao_usuario", columnList = "user_id"),
        @Index(name = "idx_notificacao_lida", columnList = "lida")
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notificacao extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensagem;

    @Column(length = 50)
    private String tipo;

    @Column(length = 255)
    private String urlDestino;

    @Column(nullable = false)
    @Builder.Default
    private Boolean lida = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativa = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}
