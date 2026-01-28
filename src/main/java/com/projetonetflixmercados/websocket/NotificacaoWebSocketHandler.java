package com.projetonetflixmercados.websocket;

import com.projetonetflixmercados.dto.NotificacaoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handler para WebSocket de notificações em tempo real.
 * Gerencia conexões WebSocket e broadcasting de notificações.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacaoWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;
    
    // Armazena sessões ativas: userId -> WebSocketSession
    private static final Map<Long, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("Nova conexão WebSocket estabelecida. ID: {}", session.getId());
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            String payload = message.getPayload();
            log.debug("Mensagem recebida: {}", payload);

            // Parse da mensagem: {"userId": 1, "action": "connect"}
            Map<String, Object> data = objectMapper.readValue(payload, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {});
            Long userId = ((Number) data.get("userId")).longValue();
            String action = (String) data.get("action");

            if ("connect".equals(action)) {
                sessions.put(userId, session);
                log.info("Usuário {} conectado. Conexões ativas: {}", userId, sessions.size());
            } else if ("disconnect".equals(action)) {
                sessions.remove(userId);
                log.info("Usuário {} desconectado. Conexões ativas: {}", userId, sessions.size());
            }
        } catch (Exception e) {
            log.error("Erro ao processar mensagem WebSocket", e);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) throws Exception {
        // Limpar sessão quando desconectar
        sessions.values().remove(session);
        log.info("Conexão WebSocket fechada. ID: {}", session.getId());
    }

    /**
     * Envia notificação para um usuário específico em tempo real.
     */
    public void enviarNotificacao(Long userId, NotificacaoResponse notificacao) {
        WebSocketSession session = sessions.get(userId);
        
        if (session != null && session.isOpen()) {
            try {
                String json = objectMapper.writeValueAsString(notificacao);
                session.sendMessage(new TextMessage(json));
                log.debug("Notificação enviada para usuário: {}", userId);
            } catch (IOException e) {
                log.error("Erro ao enviar notificação WebSocket para usuário: {}", userId, e);
                sessions.remove(userId);
            }
        }
    }

    /**
     * Envia notificação para múltiplos usuários.
     */
    public void enviarNotificacaoBroadcast(NotificacaoResponse notificacao, Iterable<Long> userIds) {
        userIds.forEach(userId -> enviarNotificacao(userId, notificacao));
    }

    /**
     * Retorna número de conexões ativas.
     */
    public int getConexoesAtivas() {
        return sessions.size();
    }

    /**
     * Verifica se um usuário está conectado.
     */
    public boolean isUserConnected(Long userId) {
        WebSocketSession session = sessions.get(userId);
        return session != null && session.isOpen();
    }
}
