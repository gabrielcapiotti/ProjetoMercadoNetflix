package com.projetonetflixmercados.converter;

import com.projetonetflixmercados.entity.Mercado;
import com.projetonetflixmercados.dto.CreateMercadoRequest;
import com.projetonetflixmercados.dto.UpdateMercadoRequest;
import com.projetonetflixmercados.dto.MercadoResponse;
import com.projetonetflixmercados.dto.MercadoResponsePublic;
import com.projetonetflixmercados.dto.UserResponse;
import org.springframework.stereotype.Component;

/**
 * Conversor de Mercado entre Entity e DTOs.
 * Centraliza a lógica de conversão para evitar duplicação.
 */
@Component
public class MercadoConverter {

    /**
     * Converte CreateMercadoRequest para Mercado entity.
     */
    public Mercado toEntity(CreateMercadoRequest request) {
        return Mercado.builder()
                .nome(request.getNome().trim())
                .descricao(request.getDescricao().trim())
                .endereco(request.getEndereco().trim())
                .bairro(request.getBairro().trim())
                .estado(request.getEstado().trim().toUpperCase())
                .cep(request.getCep() != null ? request.getCep().trim() : null)
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .phone1(request.getPhone1())
                .phone2(request.getPhone2())
                .email(request.getEmail().trim())
                .website(request.getWebsite() != null ? request.getWebsite().trim() : null)
                .active(true)
                .deleted(false)
                .approved(false) // Requer aprovação do admin
                .build();
    }

    /**
     * Atualiza Mercado entity com dados de UpdateMercadoRequest.
     */
    public void updateFromRequest(UpdateMercadoRequest request, Mercado mercado) {
        if (request.getNome() != null) {
            mercado.setNome(request.getNome().trim());
        }
        if (request.getDescricao() != null) {
            mercado.setDescricao(request.getDescricao().trim());
        }
        if (request.getEndereco() != null) {
            mercado.setEndereco(request.getEndereco().trim());
        }
        if (request.getBairro() != null) {
            mercado.setBairro(request.getBairro().trim());
        }
        if (request.getEstado() != null) {
            mercado.setEstado(request.getEstado().trim().toUpperCase());
        }
        if (request.getCep() != null) {
            mercado.setCep(request.getCep().trim());
        }
        if (request.getLatitude() != null) {
            mercado.setLatitude(request.getLatitude());
        }
        if (request.getLongitude() != null) {
            mercado.setLongitude(request.getLongitude());
        }
        if (request.getPhone1() != null) {
            mercado.setPhone1(request.getPhone1());
        }
        if (request.getPhone2() != null) {
            mercado.setPhone2(request.getPhone2());
        }
        if (request.getEmail() != null) {
            mercado.setEmail(request.getEmail().trim());
        }
        if (request.getWebsite() != null) {
            mercado.setWebsite(request.getWebsite().trim());
        }
    }

    /**
     * Converte Mercado entity para MercadoResponse (com detalhes completos).
     */
    public MercadoResponse toResponse(Mercado mercado, UserResponse owner) {
        return MercadoResponse.builder()
                .id(mercado.getId())
                .nome(mercado.getNome())
                .descricao(mercado.getDescricao())
                .endereco(mercado.getEndereco())
                .bairro(mercado.getBairro())
                .estado(mercado.getEstado())
                .cep(mercado.getCep())
                .latitude(mercado.getLatitude())
                .longitude(mercado.getLongitude())
                .phone1(mercado.getPhone1())
                .phone2(mercado.getPhone2())
                .email(mercado.getEmail())
                .website(mercado.getWebsite())
                .fotoCapa(mercado.getFotoCapa())
                .fotoLogo(mercado.getFotoLogo())
                .avaliacaoMedia(mercado.getAvaliacaoMedia())
                .totalAvaliacoes(mercado.getTotalAvaliacoes())
                .active(mercado.isActive())
                .approved(mercado.isApproved())
                .owner(owner)
                .createdAt(mercado.getCreatedAt())
                .updatedAt(mercado.getUpdatedAt())
                .build();
    }

    /**
     * Converte Mercado entity para MercadoResponsePublic (dados públicos).
     */
    public MercadoResponsePublic toResponsePublic(Mercado mercado) {
        return MercadoResponsePublic.builder()
                .id(mercado.getId())
                .nome(mercado.getNome())
                .descricao(mercado.getDescricao())
                .bairro(mercado.getBairro())
                .estado(mercado.getEstado())
                .latitude(mercado.getLatitude())
                .longitude(mercado.getLongitude())
                .fotoCapa(mercado.getFotoCapa())
                .fotoLogo(mercado.getFotoLogo())
                .avaliacaoMedia(mercado.getAvaliacaoMedia())
                .totalAvaliacoes(mercado.getTotalAvaliacoes())
                .active(mercado.isActive())
                .phone1(mercado.getPhone1())
                .email(mercado.getEmail())
                .website(mercado.getWebsite())
                .build();
    }

    /**
     * Converte Mercado entity para MercadoResponsePublic com distância calculada.
     */
    public MercadoResponsePublic toResponsePublicWithDistance(Mercado mercado, Double distancia) {
        MercadoResponsePublic response = toResponsePublic(mercado);
        response.setDistancia(distancia);
        return response;
    }
}
