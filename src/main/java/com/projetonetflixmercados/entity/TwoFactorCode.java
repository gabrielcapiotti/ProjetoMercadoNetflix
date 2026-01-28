package com.projetonetflixmercados.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entidade que representa um código de dois fatores (2FA).
 * Armazena códigos temporários para autenticação de segundo fator.
 */
@Entity
@Table(name = "two_factor_codes", indexes = {
        @Index(name = "idx_2fa_usuario", columnList = "user_id")
})
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TwoFactorCode extends BaseEntity {

    @Column(nullable = false, length = 6)
    private String codigo;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}
