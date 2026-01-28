package com.projetonetflixmercados.controller;

import com.projetonetflixmercados.dto.FavoritoResponse;
import com.projetonetflixmercados.service.FavoritoService;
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

/**
 * REST Controller para gerenciamento de Favoritos.
 * Endpoints para adicionar, listar e remover mercados dos favoritos do usuário.
 */
@RestController
@RequestMapping("/api/favoritos")
@RequiredArgsConstructor
@Tag(name = "Favoritos", description = "Endpoints para gerenciar favoritos do usuário")
public class FavoritoController {

    private final FavoritoService favoritoService;

    /**
     * Adiciona um mercado aos favoritos do usuário.
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Adicionar mercado aos favoritos",
        description = "Marca um mercado como favorito do usuário autenticado"
    )
    public ResponseEntity<FavoritoResponse> addFavorito(
            @Parameter(description = "ID do mercado a favoritar")
            @RequestParam Long mercadoId,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        FavoritoResponse response = favoritoService.addFavorito(mercadoId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lista todos os favoritos do usuário autenticado (paginado).
     */
    @GetMapping("/meus-favoritos")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Listar meus favoritos",
        description = "Retorna todos os mercados favoritados pelo usuário autenticado"
    )
    public ResponseEntity<Page<FavoritoResponse>> getMeusFavoritos(
            Authentication authentication,
            Pageable pageable) {

        Long userId = Long.valueOf(authentication.getName());
        Page<FavoritoResponse> response = favoritoService.getFavoritosByUser(userId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista todos os favoritos de um usuário específico (paginado).
     */
    @GetMapping("/usuario/{userId}")
    @Operation(
        summary = "Listar favoritos de um usuário",
        description = "Retorna todos os mercados favoritados por um usuário específico"
    )
    public ResponseEntity<Page<FavoritoResponse>> getFavoritosByUser(
            @Parameter(description = "ID do usuário")
            @PathVariable Long userId,
            Pageable pageable) {

        Page<FavoritoResponse> response = favoritoService.getFavoritosByUser(userId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtém detalhes de um favorito específico.
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Obter detalhes de um favorito",
        description = "Retorna os detalhes de um favorito específico"
    )
    public ResponseEntity<FavoritoResponse> getFavoritoById(
            @Parameter(description = "ID do favorito")
            @PathVariable Long id) {

        FavoritoResponse response = favoritoService.getFavoritoById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Remove um mercado dos favoritos do usuário.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Remover dos favoritos",
        description = "Remove um mercado dos favoritos do usuário autenticado"
    )
    public ResponseEntity<Void> removeFavorito(
            @Parameter(description = "ID do favorito")
            @PathVariable Long id,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        favoritoService.removeFavorito(id, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Remove um mercado dos favoritos (por ID do mercado).
     */
    @DeleteMapping("/mercado/{mercadoId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Remover mercado dos favoritos",
        description = "Remove um mercado dos favoritos usando o ID do mercado"
    )
    public ResponseEntity<Void> removeFavoritoByMercado(
            @Parameter(description = "ID do mercado")
            @PathVariable Long mercadoId,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        favoritoService.removeFavoritoByUserAndMercado(userId, mercadoId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Verifica se um mercado está nos favoritos do usuário.
     */
    @GetMapping("/verificar/{mercadoId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(
        summary = "Verificar se mercado é favorito",
        description = "Verifica se um mercado está nos favoritos do usuário autenticado"
    )
    public ResponseEntity<Boolean> isFavorite(
            @Parameter(description = "ID do mercado")
            @PathVariable Long mercadoId,
            Authentication authentication) {

        Long userId = Long.valueOf(authentication.getName());
        Boolean isFavorite = favoritoService.isFavorite(userId, mercadoId);
        return ResponseEntity.ok(isFavorite);
    }
}
