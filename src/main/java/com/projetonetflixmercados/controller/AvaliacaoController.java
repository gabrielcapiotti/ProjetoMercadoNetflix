package com.projetonetflixmercados.controller;

import com.projetonetflixmercados.dto.ApiResponse;
import com.projetonetflixmercados.dto.CreateAvaliacaoRequest;
import com.projetonetflixmercados.dto.UpdateAvaliacaoRequest;
import com.projetonetflixmercados.dto.AvaliacaoResponse;
import com.projetonetflixmercados.security.UserPrincipal;
import com.projetonetflixmercados.service.AvaliacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * REST Controller para gerenciamento de Avaliações.
 * Oferece endpoints para criar, ler, atualizar e deletar avaliações de mercados.
 */
@Slf4j
@RestController
@RequestMapping("/api/avaliacoes")
@RequiredArgsConstructor
@Tag(name = "Avaliações", description = "Operações de avaliações e ratings de mercados")
public class AvaliacaoController {

    private final AvaliacaoService avaliacaoService;

    /**
     * GET /api/avaliacoes/mercado/{mercadoId} - Listar avaliações de um mercado (paginado).
     */
    @GetMapping("/mercado/{mercadoId}")
    @Operation(
        summary = "Listar avaliações de um mercado",
        description = "Retorna lista paginada de avaliações ativas de um mercado, ordenadas por data decrescente"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Avaliações listadas com sucesso"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Mercado não encontrado"
        )
    })
    public ResponseEntity<ApiResponse<Page<AvaliacaoResponse>>> getAvaliacoesByMercado(
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long mercadoId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {

        log.info("GET /api/avaliacoes/mercado/{} - Listando avaliações. Page: {}, Size: {}", 
            mercadoId, pageable.getPageNumber(), pageable.getPageSize());

        Page<AvaliacaoResponse> avaliacoes = avaliacaoService.getAvaliacoesByMercado(mercadoId, pageable);

        return ResponseEntity.ok(ApiResponse.<Page<AvaliacaoResponse>>builder()
                .success(true)
                .message("Avaliações listadas com sucesso")
                .data(avaliacoes)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build());
    }

    /**
     * POST /api/avaliacoes - Criar nova avaliação (autenticado).
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Criar nova avaliação",
        description = "Cria nova avaliação para um mercado. Um usuário só pode avaliar cada mercado uma vez",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Avaliação criada com sucesso"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Dados inválidos ou já avaliou este mercado"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Não autenticado"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Mercado não encontrado"
        )
    })
    public ResponseEntity<ApiResponse<AvaliacaoResponse>> createAvaliacao(
            @Valid @RequestBody CreateAvaliacaoRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("POST /api/avaliacoes - Criando avaliação para mercado: {} por usuário: {}", 
            request.getMercadoId(), principal.getId());

        AvaliacaoResponse avaliacao = avaliacaoService.createAvaliacao(request, principal.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<AvaliacaoResponse>builder()
                        .success(true)
                        .message("Avaliação criada com sucesso")
                        .data(avaliacao)
                        .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                        .build());
    }

    /**
     * GET /api/avaliacoes/{id} - Obter avaliação por ID.
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Obter avaliação por ID",
        description = "Retorna detalhes de uma avaliação específica"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Avaliação encontrada"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Avaliação não encontrada"
        )
    })
    public ResponseEntity<ApiResponse<AvaliacaoResponse>> getAvaliacao(
            @Parameter(description = "ID da avaliação", required = true)
            @PathVariable Long id) {

        log.info("GET /api/avaliacoes/{} - Obtendo avaliação", id);

        AvaliacaoResponse avaliacao = avaliacaoService.getAvaliacaoById(id);

        return ResponseEntity.ok(ApiResponse.<AvaliacaoResponse>builder()
                .success(true)
                .message("Avaliação obtida com sucesso")
                .data(avaliacao)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build());
    }

    /**
     * PUT /api/avaliacoes/{id} - Atualizar avaliação (apenas proprietário).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Atualizar avaliação",
        description = "Atualiza uma avaliação existente (apenas o autor pode atualizar)",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Avaliação atualizada com sucesso"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Dados inválidos"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Não autorizado"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Avaliação não encontrada"
        )
    })
    public ResponseEntity<ApiResponse<AvaliacaoResponse>> updateAvaliacao(
            @Parameter(description = "ID da avaliação", required = true)
            @PathVariable Long id,
            @Valid @RequestBody UpdateAvaliacaoRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("PUT /api/avaliacoes/{} - Atualizando avaliação por usuário: {}", 
            id, principal.getId());

        AvaliacaoResponse avaliacao = avaliacaoService.updateAvaliacao(id, request, principal.getId());

        return ResponseEntity.ok(ApiResponse.<AvaliacaoResponse>builder()
                .success(true)
                .message("Avaliação atualizada com sucesso")
                .data(avaliacao)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build());
    }

    /**
     * DELETE /api/avaliacoes/{id} - Deletar avaliação (apenas proprietário).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Deletar avaliação",
        description = "Deleta uma avaliação (apenas o autor pode deletar)",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Avaliação deletada com sucesso"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Não autorizado"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Avaliação não encontrada"
        )
    })
    public ResponseEntity<ApiResponse<String>> deleteAvaliacao(
            @Parameter(description = "ID da avaliação", required = true)
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("DELETE /api/avaliacoes/{} - Deletando avaliação por usuário: {}", 
            id, principal.getId());

        avaliacaoService.deleteAvaliacao(id, principal.getId());

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Avaliação deletada com sucesso")
                .data(null)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build());
    }

    /**
     * GET /api/avaliacoes/usuario/{userId}/mercado/{mercadoId} - Obter avaliação do usuário para um mercado.
     */
    @GetMapping("/usuario/{userId}/mercado/{mercadoId}")
    @Operation(
        summary = "Obter avaliação do usuário para um mercado",
        description = "Retorna a avaliação que um usuário fez para um mercado específico"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Avaliação encontrada"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Avaliação não encontrada"
        )
    })
    public ResponseEntity<ApiResponse<AvaliacaoResponse>> getAvaliacaoByUserAndMercado(
            @Parameter(description = "ID do usuário", required = true)
            @PathVariable Long userId,
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long mercadoId) {

        log.info("GET /api/avaliacoes/usuario/{}/mercado/{} - Obtendo avaliação", userId, mercadoId);

        AvaliacaoResponse avaliacao = avaliacaoService.getAvaliacaoByUserAndMercado(userId, mercadoId);

        return ResponseEntity.ok(ApiResponse.<AvaliacaoResponse>builder()
                .success(true)
                .message("Avaliação obtida com sucesso")
                .data(avaliacao)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build());
    }

    /**
     * POST /api/avaliacoes/{id}/desativar - Desativar avaliação (admin).
     */
    @PostMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Desativar avaliação (Admin)",
        description = "Desativa uma avaliação (não apareça em listagens)",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    public ResponseEntity<ApiResponse<AvaliacaoResponse>> deactivateAvaliacao(
            @Parameter(description = "ID da avaliação", required = true)
            @PathVariable Long id,
            @Parameter(description = "Motivo da desativação")
            @RequestParam(required = false) String motivo) {

        log.info("POST /api/avaliacoes/{}/desativar - Desativando avaliação por admin", id);

        AvaliacaoResponse avaliacao = avaliacaoService.deactivateAvaliacao(id, motivo);

        return ResponseEntity.ok(ApiResponse.<AvaliacaoResponse>builder()
                .success(true)
                .message("Avaliação desativada com sucesso")
                .data(avaliacao)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build());
    }

    /**
     * POST /api/avaliacoes/{id}/ativar - Ativar avaliação (admin).
     */
    @PostMapping("/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Ativar avaliação (Admin)",
        description = "Ativa uma avaliação desativada",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    public ResponseEntity<ApiResponse<AvaliacaoResponse>> activateAvaliacao(
            @Parameter(description = "ID da avaliação", required = true)
            @PathVariable Long id) {

        log.info("POST /api/avaliacoes/{}/ativar - Ativando avaliação por admin", id);

        AvaliacaoResponse avaliacao = avaliacaoService.activateAvaliacao(id);

        return ResponseEntity.ok(ApiResponse.<AvaliacaoResponse>builder()
                .success(true)
                .message("Avaliação ativada com sucesso")
                .data(avaliacao)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .build());
    }
}
