package com.projetonetflixmercados.converter;

import com.projetonetflixmercados.entity.Favorito;
import com.projetonetflixmercados.dto.FavoritoResponse;
import com.projetonetflixmercados.dto.MercadoResponse;
import com.projetonetflixmercados.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Conversor para Favorito (Entity <-> DTO).
 */
@Component
@RequiredArgsConstructor
public class FavoritoConverter {

    private final MercadoConverter mercadoConverter;

    /**
     * Converte Favorito Entity para FavoritoResponse DTO.
     */
    public FavoritoResponse toResponse(Favorito favorito) {
        if (favorito == null) {
            return null;
        }

        UserResponse userResponse = UserResponse.builder()
                .id(favorito.getUser().getId())
                .username(favorito.getUser().getUsername())
                .fullName(favorito.getUser().getFullName())
                .profilePicture(favorito.getUser().getProfilePicture())
                .createdAt(favorito.getUser().getCreatedAt())
                .build();

        // Owner do mercado (proprietário)
        UserResponse mercadoOwnerResponse = UserResponse.builder()
                .id(favorito.getMercado().getUser().getId())
                .username(favorito.getMercado().getUser().getUsername())
                .fullName(favorito.getMercado().getUser().getFullName())
                .profilePicture(favorito.getMercado().getUser().getProfilePicture())
                .createdAt(favorito.getMercado().getUser().getCreatedAt())
                .build();

        MercadoResponse mercadoResponse = mercadoConverter.toResponse(favorito.getMercado(), mercadoOwnerResponse);

        return FavoritoResponse.builder()
                .id(favorito.getId())
                .user(userResponse)
                .mercado(mercadoResponse)
                .ativo(favorito.getAtivo())
                .createdAt(favorito.getCreatedAt())
                .build();
    }
}
