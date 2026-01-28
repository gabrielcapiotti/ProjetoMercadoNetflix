package com.projetonetflixmercados.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entidade que representa um favorito do usuário.
 * Relaciona um usuário a um mercado como favorito.
 */
@Entity
@Table(name = "favoritos", indexes = {
        @Index(name = "idx_favorito_usuario", columnList = "user_id"),
        @Index(name = "idx_favorito_mercado", columnList = "mercado_id"),
        @Index(name = "idx_favorito_unica", columnList = "user_id,mercado_id", unique = true)
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Favorito extends BaseEntity {

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mercado_id", nullable = false)
    private Mercado mercado;

}
