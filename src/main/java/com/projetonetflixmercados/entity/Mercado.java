package com.projetonetflixmercados.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Entidade que representa um mercado ou mercadinho.
 * Contém informações de localização, contato e geolocalização.
 */
@Entity
@Table(name = "mercados", indexes = {
        @Index(name = "idx_mercado_ativo", columnList = "active"),
        @Index(name = "idx_mercado_usuario", columnList = "user_id"),
        @Index(name = "idx_mercado_latitude", columnList = "latitude"),
        @Index(name = "idx_mercado_longitude", columnList = "longitude")
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mercado extends BaseEntity {

    @Column(nullable = false, length = 255)
    private String nome;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String endereco;

    @Column(length = 100)
    private String bairro;

    @Column(length = 2)
    private String estado;

    @Column(length = 10)
    private String cep;

    @Column(nullable = false)
    private BigDecimal latitude;

    @Column(nullable = false)
    private BigDecimal longitude;

    @Column(length = 20)
    private String phone1;

    @Column(length = 20)
    private String phone2;

    @Column(length = 255)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String website;

    @Column(columnDefinition = "TEXT")
    private String fotoCapa;

    @Column(columnDefinition = "TEXT")
    private String fotoLogo;

    @Column(nullable = false)
    @Builder.Default
    private Double avaliacaoMedia = 0.0;

    @Column(nullable = false)
    private Integer totalAvaliacoes;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean deleted = false;

    @Column(nullable = false)
    @Builder.Default
    private Boolean approved = false;

    @Column(length = 255)
    private String motivoRejeicao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "mercado", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @Builder.Default
    private Set<Avaliacao> avaliacoes = new HashSet<>();

    @OneToMany(mappedBy = "mercado", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @Builder.Default
    private Set<Horario> horarios = new HashSet<>();

    @OneToMany(mappedBy = "mercado", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @Builder.Default
    private Set<DiaEspecial> diasEspeciais = new HashSet<>();

    @OneToMany(mappedBy = "mercado", cascade = CascadeType.REMOVE, orphanRemoval = true)
    @Builder.Default
    private Set<Promocao> promocoes = new HashSet<>();

    public boolean isActive() {
        return active != null && active;
    }

    public boolean isDeleted() {
        return deleted != null && deleted;
    }

    public boolean isApproved() {
        return approved != null && approved;
    }
}
