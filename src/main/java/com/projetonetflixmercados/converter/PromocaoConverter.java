package com.projetonetflixmercados.converter;

import com.projetonetflixmercados.entity.Promocao;
import com.projetonetflixmercados.dto.PromocaoResponse;
import com.projetonetflixmercados.dto.MercadoResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Conversor para Promocao (Entity <-> DTO).
 */
@Component
@RequiredArgsConstructor
public class PromocaoConverter {

    private final MercadoConverter mercadoConverter;

    /**
     * Converte Promocao Entity para PromocaoResponse DTO.
     */
    public PromocaoResponse toResponse(Promocao promocao) {
        if (promocao == null) {
            return null;
        }

        MercadoResponse mercadoResponse = mercadoConverter.toResponse(promocao.getMercado(), null);

        return PromocaoResponse.builder()
                .id(promocao.getId())
                .titulo(promocao.getTitulo())
                .descricao(promocao.getDescricao())
                .foto(promocao.getFoto())
                .desconto(promocao.getDesconto())
                .codigo(promocao.getCodigo())
                .ativa(promocao.getAtiva())
                .mercado(mercadoResponse)
                .createdAt(promocao.getCreatedAt())
                .updatedAt(promocao.getUpdatedAt())
                .build();
    }

    /**
     * Converte Promocao Entity para PromocaoResponse DTO (resumido, sem mercado).
     */
    public PromocaoResponse toResponseSimplified(Promocao promocao) {
        if (promocao == null) {
            return null;
        }

        return PromocaoResponse.builder()
                .id(promocao.getId())
                .titulo(promocao.getTitulo())
                .descricao(promocao.getDescricao())
                .foto(promocao.getFoto())
                .desconto(promocao.getDesconto())
                .codigo(promocao.getCodigo())
                .ativa(promocao.getAtiva())
                .createdAt(promocao.getCreatedAt())
                .updatedAt(promocao.getUpdatedAt())
                .build();
    }
}
