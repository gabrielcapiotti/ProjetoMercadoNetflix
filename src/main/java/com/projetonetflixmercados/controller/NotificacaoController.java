package com.projetonetflixmercados.controller;

import com.projetonetflixmercados.dto.NotificacaoResponse;
import com.projetonetflixmercados.dto.CreateNotificacaoRequest;
import com.projetonetflixmercados.service.NotificacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * REST Controller para gerenciamento de Notificações.
 * Endpoints para criar, listar, marcar como lida e deletar notificações.
 */
@RestController
@RequestMapping("/api/notificacoes")
@RequiredArgsConstructor
@Tag(name = "Notificações", description = "Endpoints para gerenciar notificações do usuário")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    /**
     * Cria uma nova notificação para o usuário autenticado.
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Criar notificação",
        description = "Cria uma nova notificação para o usuário autenticado"
    )
    public ResponseEntity<NotificacaoResponse> createNotificacao(
            @Valid @RequestBody CreateNotificacaoRequest request,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        NotificacaoResponse response = notificacaoService.createNotificacao(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lista todas as notificações do usuário (paginado).
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Listar minhas notificações",
        description = "Retorna todas as notificações do usuário autenticado (paginado)"
    )
    public ResponseEntity<Page<NotificacaoResponse>> getMinhasNotificacoes(
            Authentication authentication,
            Pageable pageable) {

        Long userId = Long.valueOf(authentication.getName());
        Page<NotificacaoResponse> response = notificacaoService.getNotificacoesByUser(userId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista notificações não lidas do usuário.
     */
    @GetMapping("/nao-lidas")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Listar notificações não lidas",
        description = "Retorna todas as notificações não lidas do usuário autenticado"
    )
    public ResponseEntity<Page<NotificacaoResponse>> getNotificacoesNaoLidas(
            Authentication authentication,
            Pageable pageable) {

        Long userId = Long.valueOf(authentication.getName());
        Page<NotificacaoResponse> response = notificacaoService.getNotificacoesNaoLidas(userId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtém detalhes de uma notificação.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Obter detalhes de uma notificação",
        description = "Retorna os detalhes de uma notificação específica"
    )
    public ResponseEntity<NotificacaoResponse> getNotificacaoById(
            @Parameter(description = "ID da notificação")
            @PathVariable Long id) {

        NotificacaoResponse response = notificacaoService.getNotificacaoById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Marca uma notificação como lida.
     */
    @PutMapping("/{id}/marcar-lida")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Marcar notificação como lida",
        description = "Marca uma notificação como lida"
    )
    public ResponseEntity<NotificacaoResponse> marcarComoLida(
            @Parameter(description = "ID da notificação")
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        NotificacaoResponse response = notificacaoService.marcarComoLida(id, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * Marca todas as notificações como lidas.
     */
    @PutMapping("/marcar-todas-lidas")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Marcar todas as notificações como lidas",
        description = "Marca todas as notificações do usuário como lidas"
    )
    public ResponseEntity<Void> marcarTodasComoLidas(Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        notificacaoService.marcarTodasComoLidas(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deleta uma notificação.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Deletar notificação",
        description = "Deleta uma notificação (soft delete)"
    )
    public ResponseEntity<Void> deleteNotificacao(
            @Parameter(description = "ID da notificação")
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        notificacaoService.deleteNotificacao(id, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Deleta todas as notificações do usuário.
     */
    @DeleteMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Deletar todas as notificações",
        description = "Deleta todas as notificações do usuário autenticado"
    )
    public ResponseEntity<Void> deleteAllNotificacoes(Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        notificacaoService.deleteAllNotificacoes(userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Conta notificações não lidas.
     */
    @GetMapping("/contar/nao-lidas")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Contar notificações não lidas",
        description = "Retorna o número de notificações não lidas do usuário"
    )
    public ResponseEntity<Long> countNotificacoesNaoLidas(Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        Long count = notificacaoService.countNotificacoesNaoLidas(userId);
        return ResponseEntity.ok(count);
    }
}
