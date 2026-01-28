package com.projetonetflixmercados.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

/**
 * Entidade que representa um comentário sobre uma avaliação.
 * Suporta estrutura de árvore (replies aninhadas).
 */
@Entity
@Table(name = "comentarios", indexes = {
        @Index(name = "idx_comentario_usuario", columnList = "user_id"),
        @Index(name = "idx_comentario_avaliacao", columnList = "avaliacao_id"),
        @Index(name = "idx_comentario_pai", columnList = "comentario_pai_id")
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comentario extends BaseEntity {

    @Column(nullable = false, columnDefinition = "TEXT")
    private String texto;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avaliacao_id", nullable = false)
    private Avaliacao avaliacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comentario_pai_id")
    private Comentario comentarioPai;

    @OneToMany(mappedBy = "comentarioPai", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @Builder.Default
    private Set<Comentario> respostas = new HashSet<>();

}
