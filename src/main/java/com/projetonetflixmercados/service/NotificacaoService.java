package com.projetonetflixmercados.service;

import com.projetonetflixmercados.entity.Notificacao;
import com.projetonetflixmercados.entity.User;
import com.projetonetflixmercados.repository.NotificacaoRepository;
import com.projetonetflixmercados.repository.UserRepository;
import com.projetonetflixmercados.dto.NotificacaoResponse;
import com.projetonetflixmercados.dto.CreateNotificacaoRequest;
import com.projetonetflixmercados.converter.NotificacaoConverter;
import com.projetonetflixmercados.validator.NotificacaoValidator;
import com.projetonetflixmercados.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Serviço para gerenciamento de Notificações.
 * Implementa lógica de negócio para criar, listar e gerenciar notificações.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final UserRepository userRepository;
    private final NotificacaoConverter notificacaoConverter;
    private final NotificacaoValidator notificacaoValidator;

    /**
     * Cria uma nova notificação para um usuário.
     */
    @Transactional
    public NotificacaoResponse createNotificacao(CreateNotificacaoRequest request, Long userId) {
        log.info("Criando notificação para usuário: {}", userId);

        // Validar entrada
        notificacaoValidator.validateCreateNotificacao(request.getTitulo(), request.getMensagem());
        notificacaoValidator.validateTipo(request.getTipo());
        notificacaoValidator.validateUrlDestino(request.getUrlDestino());

        // Buscar usuário
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Usuário não encontrado com ID: %d", userId)));

        // Criar notificação
        Notificacao notificacao = Notificacao.builder()
                .titulo(request.getTitulo())
                .mensagem(request.getMensagem())
                .tipo(request.getTipo())
                .urlDestino(request.getUrlDestino())
                .lida(false)
                .ativa(true)
                .user(user)
                .build();

        Notificacao saved = notificacaoRepository.save(notificacao);
        log.info("Notificação criada com sucesso. ID: {}", saved.getId());

        return notificacaoConverter.toResponse(saved);
    }

    /**
     * Cria notificação para múltiplos usuários (broadcast).
     */
    @Transactional
    public void broadcastNotificacao(CreateNotificacaoRequest request, Iterable<User> usuarios) {
        log.info("Enviando notificação broadcast para múltiplos usuários");

        // Validar entrada
        notificacaoValidator.validateCreateNotificacao(request.getTitulo(), request.getMensagem());

        usuarios.forEach(user -> {
            Notificacao notificacao = Notificacao.builder()
                    .titulo(request.getTitulo())
                    .mensagem(request.getMensagem())
                    .tipo(request.getTipo())
                    .urlDestino(request.getUrlDestino())
                    .lida(false)
                    .ativa(true)
                    .user(user)
                    .build();
            notificacaoRepository.save(notificacao);
        });

        log.info("Broadcast enviado com sucesso");
    }

    /**
     * Lista notificações do usuário (paginado).
     */
    @Transactional(readOnly = true)
    public Page<NotificacaoResponse> getNotificacoesByUser(Long userId, Pageable pageable) {
        log.debug("Buscando notificações do usuário: {}", userId);

        // Verificar se usuário existe
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                String.format("Usuário não encontrado com ID: %d", userId));
        }

        return notificacaoRepository.findByUserIdAndAtivaOrderByCreatedAtDesc(userId, true, pageable)
                .map(notificacaoConverter::toResponse);
    }

    /**
     * Lista notificações não lidas do usuário.
     */
    @Transactional(readOnly = true)
    public Page<NotificacaoResponse> getNotificacoesNaoLidas(Long userId, Pageable pageable) {
        log.debug("Buscando notificações não lidas do usuário: {}", userId);

        // Verificar se usuário existe
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                String.format("Usuário não encontrado com ID: %d", userId));
        }

        return notificacaoRepository.findByUserIdAndLidaAndAtivaOrderByCreatedAtDesc(
                userId, false, true, pageable)
                .map(notificacaoConverter::toResponse);
    }

    /**
     * Obtém notificação por ID.
     */
    @Transactional(readOnly = true)
    public NotificacaoResponse getNotificacaoById(Long id) {
        log.debug("Buscando notificação com ID: {}", id);

        Notificacao notificacao = notificacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Notificação não encontrada com ID: %d", id)));

        return notificacaoConverter.toResponse(notificacao);
    }

    /**
     * Marca notificação como lida.
     */
    @Transactional
    public NotificacaoResponse marcarComoLida(Long id, Long userId) {
        log.info("Marcando notificação {} como lida para usuário {}", id, userId);

        Notificacao notificacao = notificacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Notificação não encontrada com ID: %d", id)));

        // Verificar se pertence ao usuário
        if (!notificacao.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Esta notificação não pertence ao usuário");
        }

        notificacao.setLida(true);
        notificacao.setUpdatedAt(LocalDateTime.now());
        Notificacao updated = notificacaoRepository.save(notificacao);

        log.info("Notificação marcada como lida. ID: {}", id);
        return notificacaoConverter.toResponse(updated);
    }

    /**
     * Marca todas as notificações como lidas.
     */
    @Transactional
    public void marcarTodasComoLidas(Long userId) {
        log.info("Marcando todas as notificações como lidas para usuário: {}", userId);

        notificacaoRepository.markAllAsRead(userId);
        log.info("Todas as notificações marcadas como lidas");
    }

    /**
     * Deleta notificação (soft delete).
     */
    @Transactional
    public void deleteNotificacao(Long id, Long userId) {
        log.info("Deletando notificação {} para usuário: {}", id, userId);

        Notificacao notificacao = notificacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Notificação não encontrada com ID: %d", id)));

        // Verificar se pertence ao usuário
        if (!notificacao.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Esta notificação não pertence ao usuário");
        }

        notificacao.setAtiva(false);
        notificacao.setUpdatedAt(LocalDateTime.now());
        notificacaoRepository.save(notificacao);

        log.info("Notificação deletada. ID: {}", id);
    }

    /**
     * Deleta todas as notificações de um usuário.
     */
    @Transactional
    public void deleteAllNotificacoes(Long userId) {
        log.info("Deletando todas as notificações do usuário: {}", userId);

        notificacaoRepository.deleteAllByUserId(userId);
        log.info("Todas as notificações deletadas");
    }

    /**
     * Conta notificações não lidas.
     */
    @Transactional(readOnly = true)
    public Long countNotificacoesNaoLidas(Long userId) {
        return notificacaoRepository.countByUserIdAndLidaAndAtiva(userId, false, true);
    }

    /**
     * Conta total de notificações.
     */
    @Transactional(readOnly = true)
    public Long countNotificacoes(Long userId) {
        return notificacaoRepository.countByUserIdAndAtiva(userId, true);
    }
}
