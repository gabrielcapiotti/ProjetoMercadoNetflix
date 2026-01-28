package com.projetonetflixmercados.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para criar um novo mercado.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMercadoRequest {

    private String nome;

    private String descricao;

    private String endereco;

    private String bairro;

    private String estado;

    private String cep;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String phone1;

    private String phone2;

    private String email;

    private String website;

    private String fotoCapa;

    private String fotoLogo;

}
