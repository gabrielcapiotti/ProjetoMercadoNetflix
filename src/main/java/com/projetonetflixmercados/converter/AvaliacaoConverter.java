package com.projetonetflixmercados.converter;

import com.projetonetflixmercados.entity.Avaliacao;
import com.projetonetflixmercados.dto.CreateAvaliacaoRequest;
import com.projetonetflixmercados.dto.UpdateAvaliacaoRequest;
import com.projetonetflixmercados.dto.AvaliacaoResponse;
import com.projetonetflixmercados.dto.UserResponse;
import com.projetonetflixmercados.validator.AvaliacaoValidator;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

/**
 * Conversor de Avaliação entre Entity e DTOs.
 * Centraliza a lógica de conversão para evitar duplicação.
 */
@Component
@RequiredArgsConstructor
public class AvaliacaoConverter {

    private final AvaliacaoValidator avaliacaoValidator;

    /**
     * Converte CreateAvaliacaoRequest para Avaliacao entity.
     */
    public Avaliacao toEntity(CreateAvaliacaoRequest request) {
        return Avaliacao.builder()
                .estrelas(request.getEstrelas())
                .comentario(request.getComentario() != null ? request.getComentario().trim() : null)
                .ativa(true)
                .build();
    }

    /**
     * Atualiza Avaliacao entity com dados de UpdateAvaliacaoRequest.
     */
    public void updateFromRequest(UpdateAvaliacaoRequest request, Avaliacao avaliacao) {
        if (request.getEstrelas() != null) {
            avaliacao.setEstrelas(request.getEstrelas());
        }
        if (request.getComentario() != null) {
            avaliacao.setComentario(request.getComentario().trim());
        }
    }

    /**
     * Converte Avaliacao entity para AvaliacaoResponse.
     */
    public AvaliacaoResponse toResponse(Avaliacao avaliacao, UserResponse user) {
        return AvaliacaoResponse.builder()
                .id(avaliacao.getId())
                .mercadoId(avaliacao.getMercado().getId())
                .userId(avaliacao.getUser().getId())
                .estrelas(avaliacao.getEstrelas())
                .ratingText(avaliacaoValidator.getRatingDescription(avaliacao.getEstrelas()))
                .comentario(avaliacao.getComentario())
                .user(user)
                .ativa(avaliacao.getAtiva())
                .createdAt(avaliacao.getCreatedAt())
                .updatedAt(avaliacao.getUpdatedAt())
                .build();
    }

    /**
     * Converte Avaliacao entity para AvaliacaoResponse com resposta pública.
     */
    public AvaliacaoResponse toResponsePublic(Avaliacao avaliacao) {
        UserResponse publicUser = UserResponse.builder()
                .id(avaliacao.getUser().getId())
                .username(avaliacao.getUser().getUsername())
                .fullName(avaliacao.getUser().getFullName())
                .profilePicture(avaliacao.getUser().getProfilePicture())
                .createdAt(avaliacao.getUser().getCreatedAt())
                .build();

        return AvaliacaoResponse.builder()
                .id(avaliacao.getId())
                .mercadoId(avaliacao.getMercado().getId())
                .userId(avaliacao.getUser().getId())
                .estrelas(avaliacao.getEstrelas())
                .ratingText(avaliacaoValidator.getRatingDescription(avaliacao.getEstrelas()))
                .comentario(avaliacao.getComentario())
                .user(publicUser)
                .ativa(avaliacao.getAtiva())
                .createdAt(avaliacao.getCreatedAt())
                .updatedAt(avaliacao.getUpdatedAt())
                .build();
    }
}
