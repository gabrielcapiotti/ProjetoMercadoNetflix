package com.projetonetflixmercados.converter;

import com.projetonetflixmercados.entity.Notificacao;
import com.projetonetflixmercados.dto.NotificacaoResponse;
import com.projetonetflixmercados.dto.UserResponse;
import org.springframework.stereotype.Component;

/**
 * Conversor para Notificacao (Entity <-> DTO).
 */
@Component
public class NotificacaoConverter {

    /**
     * Converte Notificacao Entity para NotificacaoResponse DTO.
     */
    public NotificacaoResponse toResponse(Notificacao notificacao) {
        if (notificacao == null) {
            return null;
        }

        UserResponse userResponse = UserResponse.builder()
                .id(notificacao.getUser().getId())
                .username(notificacao.getUser().getUsername())
                .fullName(notificacao.getUser().getFullName())
                .profilePicture(notificacao.getUser().getProfilePicture())
                .createdAt(notificacao.getUser().getCreatedAt())
                .build();

        return NotificacaoResponse.builder()
                .id(notificacao.getId())
                .titulo(notificacao.getTitulo())
                .mensagem(notificacao.getMensagem())
                .tipo(notificacao.getTipo())
                .urlDestino(notificacao.getUrlDestino())
                .lida(notificacao.getLida())
                .ativa(notificacao.getAtiva())
                .user(userResponse)
                .createdAt(notificacao.getCreatedAt())
                .build();
    }
}
