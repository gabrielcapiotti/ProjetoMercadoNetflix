package com.projetonetflixmercados.controller;

import com.projetonetflixmercados.dto.CreateComentarioRequest;
import com.projetonetflixmercados.dto.UpdateComentarioRequest;
import com.projetonetflixmercados.dto.ComentarioResponse;
import com.projetonetflixmercados.service.ComentarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * REST Controller para gerenciamento de Comentários.
 * Endpoints para criar, ler, atualizar e deletar comentários com suporte a replies.
 */
@RestController
@RequestMapping("/api/comentarios")
@RequiredArgsConstructor
@Tag(name = "Comentários", description = "Endpoints para gerenciar comentários em avaliações")
public class ComentarioController {

    private final ComentarioService comentarioService;

    /**
     * Cria novo comentário ou reply em uma avaliação.
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Criar novo comentário",
        description = "Cria um novo comentário ou reply em uma avaliação existente"
    )
    public ResponseEntity<ComentarioResponse> createComentario(
            @Valid @RequestBody CreateComentarioRequest request,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        ComentarioResponse response = comentarioService.createComentario(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lista comentários de uma avaliação (apenas raízes).
     */
    @GetMapping("/avaliacao/{avaliacaoId}")
    @Operation(
        summary = "Listar comentários de uma avaliação",
        description = "Retorna todos os comentários raízes de uma avaliação, paginado"
    )
    public ResponseEntity<Page<ComentarioResponse>> getComentariosByAvaliacao(
            @Parameter(description = "ID da avaliação")
            @PathVariable Long avaliacaoId,
            Pageable pageable) {

        Page<ComentarioResponse> response = comentarioService.getComentariosByAvaliacao(avaliacaoId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtém detalhes de um comentário específico com suas respostas.
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Obter detalhes de um comentário",
        description = "Retorna os detalhes de um comentário específico"
    )
    public ResponseEntity<ComentarioResponse> getComentarioById(
            @Parameter(description = "ID do comentário")
            @PathVariable Long id) {

        ComentarioResponse response = comentarioService.getComentarioById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista respostas (replies) de um comentário.
     */
    @GetMapping("/{id}/respostas")
    @Operation(
        summary = "Listar respostas de um comentário",
        description = "Retorna todas as respostas diretas de um comentário específico"
    )
    public ResponseEntity<List<ComentarioResponse>> getRespostasComentario(
            @Parameter(description = "ID do comentário pai")
            @PathVariable Long id) {

        List<ComentarioResponse> response = comentarioService.getRespostasComentario(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Atualiza um comentário (apenas o proprietário).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Atualizar comentário",
        description = "Atualiza um comentário existente (apenas o proprietário pode atualizar)"
    )
    public ResponseEntity<ComentarioResponse> updateComentario(
            @Parameter(description = "ID do comentário")
            @PathVariable Long id,
            @Valid @RequestBody UpdateComentarioRequest request,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        ComentarioResponse response = comentarioService.updateComentario(id, request, userId);
        return ResponseEntity.ok(response);
    }

    /**
     * Deleta um comentário (apenas o proprietário).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Deletar comentário",
        description = "Deleta um comentário e todas as suas respostas (apenas o proprietário pode deletar)"
    )
    public ResponseEntity<Void> deleteComentario(
            @Parameter(description = "ID do comentário")
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        comentarioService.deleteComentario(id, userId);
        return ResponseEntity.noContent().build();
    }

    // ==================== ADMIN ENDPOINTS ====================

    /**
     * Desativa um comentário (admin).
     */
    @PostMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Desativar comentário (ADMIN)",
        description = "Desativa um comentário para moderar conteúdo inapropriado"
    )
    public ResponseEntity<ComentarioResponse> deactivateComentario(
            @Parameter(description = "ID do comentário")
            @PathVariable Long id,
            @RequestParam(defaultValue = "Conteúdo inapropriado") String motivo) {

        ComentarioResponse response = comentarioService.deactivateComentario(id, motivo);
        return ResponseEntity.ok(response);
    }

    /**
     * Ativa um comentário desativado (admin).
     */
    @PostMapping("/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Ativar comentário (ADMIN)",
        description = "Ativa um comentário que foi previamente desativado"
    )
    public ResponseEntity<ComentarioResponse> activateComentario(
            @Parameter(description = "ID do comentário")
            @PathVariable Long id) {

        ComentarioResponse response = comentarioService.activateComentario(id);
        return ResponseEntity.ok(response);
    }
}
