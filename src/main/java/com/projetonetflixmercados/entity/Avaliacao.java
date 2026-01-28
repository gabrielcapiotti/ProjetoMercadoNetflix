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
 * Entidade que representa uma avaliação de um mercado.
 * Contém a nota (estrelas) e comentário do usuário.
 */
@Entity
@Table(name = "avaliacoes", indexes = {
        @Index(name = "idx_avaliacao_usuario", columnList = "user_id"),
        @Index(name = "idx_avaliacao_mercado", columnList = "mercado_id"),
        @Index(name = "idx_avaliacao_unica", columnList = "user_id,mercado_id", unique = true)
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Avaliacao extends BaseEntity {

    @Column(nullable = false)
    private Integer estrelas;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String comentario;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativa = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mercado_id", nullable = false)
    private Mercado mercado;

    @OneToMany(mappedBy = "avaliacao", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @Builder.Default
    private Set<Comentario> comentarios = new HashSet<>();

}
