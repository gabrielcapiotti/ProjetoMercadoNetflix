package com.projetonetflixmercados.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para resposta de mercado pública (sem informações sensíveis).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MercadoResponsePublic {

    private Long id;

    private String nome;

    private String descricao;

    private String endereco;

    private String bairro;

    private String estado;

    private String cep;

    private BigDecimal latitude;

    private BigDecimal longitude;

    private String phone1;

    private String email;

    private String website;

    private String fotoCapa;

    private String fotoLogo;

    private Double avaliacaoMedia;

    private Integer totalAvaliacoes;

    private Boolean active;

    private Double distancia;

}
