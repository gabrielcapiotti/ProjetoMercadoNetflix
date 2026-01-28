package com.projetonetflixmercados.converter;

import com.projetonetflixmercados.entity.Comentario;
import com.projetonetflixmercados.dto.CreateComentarioRequest;
import com.projetonetflixmercados.dto.UpdateComentarioRequest;
import com.projetonetflixmercados.dto.ComentarioResponse;
import com.projetonetflixmercados.dto.UserResponse;
import org.springframework.stereotype.Component;

/**
 * Conversor de Comentário entre Entity e DTOs.
 * Centraliza a lógica de conversão para evitar duplicação.
 */
@Component
public class ComentarioConverter {

    /**
     * Converte CreateComentarioRequest para Comentario entity.
     */
    public Comentario toEntity(CreateComentarioRequest request) {
        return Comentario.builder()
                .texto(request.getTexto().trim())
                .ativo(true)
                .build();
    }

    /**
     * Atualiza Comentario entity com dados de UpdateComentarioRequest.
     */
    public void updateFromRequest(UpdateComentarioRequest request, Comentario comentario) {
        if (request.getTexto() != null) {
            comentario.setTexto(request.getTexto().trim());
        }
    }

    /**
     * Converte Comentario entity para ComentarioResponse (com dados públicos do usuário).
     */
    public ComentarioResponse toResponse(Comentario comentario) {
        // Dados públicos do usuário
        UserResponse userResponse = UserResponse.builder()
                .id(comentario.getUser().getId())
                .username(comentario.getUser().getUsername())
                .fullName(comentario.getUser().getFullName())
                .profilePicture(comentario.getUser().getProfilePicture())
                .createdAt(comentario.getUser().getCreatedAt())
                .build();

        ComentarioResponse response = ComentarioResponse.builder()
                .id(comentario.getId())
                .avaliacaoId(comentario.getAvaliacao().getId())
                .userId(comentario.getUser().getId())
                .texto(comentario.getTexto())
                .user(userResponse)
                .ativo(comentario.getAtivo())
                .createdAt(comentario.getCreatedAt())
                .updatedAt(comentario.getUpdatedAt())
                .build();

        // Se tem comentário pai, adiciona o ID
        if (comentario.getComentarioPai() != null) {
            response.setComentarioPaiId(comentario.getComentarioPai().getId());
        }

        return response;
    }

    /**
     * Converte Comentario entity para ComentarioResponse com informações de replies.
     */
    public ComentarioResponse toResponseWithReplies(Comentario comentario) {
        ComentarioResponse response = toResponse(comentario);
        
        // Se tem respostas, adiciona quantidade
        if (comentario.getRespostas() != null && !comentario.getRespostas().isEmpty()) {
            response.setTotalRespostas(comentario.getRespostas().size());
        } else {
            response.setTotalRespostas(0);
        }
        
        return response;
    }
}
