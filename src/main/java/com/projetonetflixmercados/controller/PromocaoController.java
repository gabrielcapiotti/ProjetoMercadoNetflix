package com.projetonetflixmercados.controller;

import com.projetonetflixmercados.dto.PromocaoResponse;
import com.projetonetflixmercados.dto.CreatePromocaoRequest;
import com.projetonetflixmercados.dto.UpdatePromocaoRequest;
import com.projetonetflixmercados.service.PromocaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * Controller para gerenciamento de Promoções.
 * Endpoints públicos para listar promoções e operações administrativas para criar/atualizar/deletar.
 */
@Slf4j
@RestController
@RequestMapping("/api/promocoes")
@RequiredArgsConstructor
@Tag(name = "Promoções", description = "Gerenciamento de promoções dos mercados")
public class PromocaoController {

    private final PromocaoService promocaoService;

    /**
     * Cria nova promoção para um mercado.
     * Requer autorização de ADMIN.
     */
    @PostMapping("/mercado/{mercadoId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Criar promoção",
        description = "Cria uma nova promoção para um mercado específico",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Promoção criada com sucesso",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PromocaoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Sem permissão"),
        @ApiResponse(responseCode = "404", description = "Mercado não encontrado")
    })
    public ResponseEntity<PromocaoResponse> createPromocao(
            @PathVariable Long mercadoId,
            @Valid @RequestBody CreatePromocaoRequest request) {
        log.info("POST /api/promocoes/mercado/{} - Criando promoção", mercadoId);

        PromocaoResponse response = promocaoService.createPromocao(request, mercadoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lista todas as promoções ativas.
     * Endpoint público (sem autenticação).
     */
    @GetMapping
    @Operation(
        summary = "Listar promoções",
        description = "Lista todas as promoções ativas com paginação"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Promoções listadas com sucesso",
                content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Parâmetros de paginação inválidos")
    })
    public ResponseEntity<Page<PromocaoResponse>> getAllPromocoes(Pageable pageable) {
        log.info("GET /api/promocoes - Listando promoções");

        Page<PromocaoResponse> promotions = promocaoService.getPromocoesByMercado(null, pageable);
        return ResponseEntity.ok(promotions);
    }

    /**
     * Obtém detalhes de uma promoção específica.
     * Endpoint público (sem autenticação).
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Obter promoção",
        description = "Obtém os detalhes de uma promoção específica"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Promoção encontrada",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PromocaoResponse.class))),
        @ApiResponse(responseCode = "404", description = "Promoção não encontrada")
    })
    public ResponseEntity<PromocaoResponse> getPromocaoById(@PathVariable Long id) {
        log.info("GET /api/promocoes/{} - Obtendo detalhes", id);

        PromocaoResponse response = promocaoService.getPromocaoById(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista promoções de um mercado específico.
     * Endpoint público (sem autenticação).
     */
    @GetMapping("/mercado/{mercadoId}")
    @Operation(
        summary = "Listar promoções por mercado",
        description = "Lista todas as promoções ativas de um mercado específico"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Promoções do mercado listadas",
                content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Mercado não encontrado"),
        @ApiResponse(responseCode = "400", description = "Parâmetros de paginação inválidos")
    })
    public ResponseEntity<Page<PromocaoResponse>> getPromocoesByMercado(
            @PathVariable Long mercadoId,
            Pageable pageable) {
        log.info("GET /api/promocoes/mercado/{} - Listando promoções", mercadoId);

        Page<PromocaoResponse> promotions = promocaoService.getPromocoesByMercado(mercadoId, pageable);
        return ResponseEntity.ok(promotions);
    }

    /**
     * Atualiza uma promoção existente.
     * Requer autorização de ADMIN.
     */
    @PutMapping("/{id}/mercado/{mercadoId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Atualizar promoção",
        description = "Atualiza os dados de uma promoção existente",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Promoção atualizada com sucesso",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PromocaoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Sem permissão"),
        @ApiResponse(responseCode = "404", description = "Promoção ou mercado não encontrado")
    })
    public ResponseEntity<PromocaoResponse> updatePromocao(
            @PathVariable Long id,
            @PathVariable Long mercadoId,
            @Valid @RequestBody UpdatePromocaoRequest request) {
        log.info("PUT /api/promocoes/{}/mercado/{} - Atualizando promoção", id, mercadoId);

        PromocaoResponse response = promocaoService.updatePromocao(id, request, mercadoId);
        return ResponseEntity.ok(response);
    }

    /**
     * Deleta uma promoção (soft delete).
     * Requer autorização de ADMIN.
     */
    @DeleteMapping("/{id}/mercado/{mercadoId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Deletar promoção",
        description = "Deleta uma promoção (soft delete)",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Promoção deletada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Sem permissão"),
        @ApiResponse(responseCode = "404", description = "Promoção ou mercado não encontrado")
    })
    public ResponseEntity<Void> deletePromocao(
            @PathVariable Long id,
            @PathVariable Long mercadoId) {
        log.info("DELETE /api/promocoes/{}/mercado/{} - Deletando promoção", id, mercadoId);

        promocaoService.deletePromocao(id, mercadoId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Valida um código de promoção.
     * Endpoint público (sem autenticação).
     */
    @GetMapping("/codigo/{codigo}")
    @Operation(
        summary = "Validar código de promoção",
        description = "Valida um código de promoção e retorna seus detalhes"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Código válido",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = PromocaoResponse.class))),
        @ApiResponse(responseCode = "404", description = "Código de promoção inválido ou expirado")
    })
    public ResponseEntity<PromocaoResponse> getPromocaoByCodigo(@PathVariable String codigo) {
        log.info("GET /api/promocoes/codigo/{} - Validando código", codigo);

        PromocaoResponse response = promocaoService.getPromocaoByCodigo(codigo);
        return ResponseEntity.ok(response);
    }
}
