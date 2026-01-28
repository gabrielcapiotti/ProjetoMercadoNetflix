package com.projetonetflixmercados.controller;

import com.projetonetflixmercados.dto.ApiResponse;
import com.projetonetflixmercados.dto.CreateMercadoRequest;
import com.projetonetflixmercados.dto.UpdateMercadoRequest;
import com.projetonetflixmercados.dto.MercadoResponse;
import com.projetonetflixmercados.dto.MercadoResponsePublic;
import com.projetonetflixmercados.security.UserPrincipal;
import com.projetonetflixmercados.service.MercadoService;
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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * REST Controller para gerenciamento de Mercados.
 * Oferece endpoints para CRUD, buscas geográficas e validações.
 */
@Slf4j
@RestController
@RequestMapping("/api/mercados")
@RequiredArgsConstructor
@Tag(name = "Mercados", description = "Operações de mercados e geolocalização")
public class MercadoController {

    private final MercadoService mercadoService;

    /**
     * GET /api/mercados - Lista todos os mercados aprovados (público).
     */
    @GetMapping
    @Operation(
        summary = "Listar mercados aprovados",
        description = "Retorna lista paginada de mercados aprovados e ativos"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mercados listados com sucesso"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Parâmetros inválidos"
        )
    })
    public ResponseEntity<ApiResponse<Page<MercadoResponsePublic>>> listMercados(
            @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC)
            Pageable pageable) {

        log.info("GET /api/mercados - Listando mercados. Page: {}, Size: {}", 
            pageable.getPageNumber(), pageable.getPageSize());

        Page<MercadoResponsePublic> mercados = mercadoService.listMercados(pageable);

        return ResponseEntity.ok(ApiResponse.<Page<MercadoResponsePublic>>builder()
                .success(true)
                .message("Mercados listados com sucesso")
                .data(mercados)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * GET /api/mercados/{id} - Obter detalhes de um mercado (público).
     */
    @GetMapping("/{id}")
    @Operation(
        summary = "Obter detalhes do mercado",
        description = "Retorna informações detalhadas de um mercado aprovado"
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mercado encontrado"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Mercado não encontrado"
        )
    })
    public ResponseEntity<ApiResponse<MercadoResponsePublic>> getMercado(
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long id) {

        log.info("GET /api/mercados/{} - Obtendo detalhes", id);

        MercadoResponsePublic mercado = mercadoService.getMercadoPublicById(id);

        return ResponseEntity.ok(ApiResponse.<MercadoResponsePublic>builder()
                .success(true)
                .message("Mercado obtido com sucesso")
                .data(mercado)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * POST /api/mercados - Criar novo mercado (autenticado).
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Criar novo mercado",
        description = "Cria novo mercado. Admin precisa aprovar antes de aparecer no listado",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201", 
            description = "Mercado criado com sucesso"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Dados inválidos"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Não autenticado"
        )
    })
    public ResponseEntity<ApiResponse<MercadoResponse>> createMercado(
            @Valid @RequestBody CreateMercadoRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("POST /api/mercados - Criando novo mercado para usuário: {}", principal.getId());

        MercadoResponse mercado = mercadoService.createMercado(request, principal.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<MercadoResponse>builder()
                        .success(true)
                        .message("Mercado criado com sucesso")
                        .data(mercado)
                        .timestamp(LocalDateTime.now().toString())
                        .build());
    }

    /**
     * GET /api/mercados/meus - Listar mercados do usuário autenticado.
     */
    @GetMapping("/meus")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Listar meus mercados",
        description = "Retorna mercados do usuário autenticado",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mercados listados com sucesso"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Não autenticado"
        )
    })
    public ResponseEntity<ApiResponse<Page<MercadoResponse>>> getMeusMercados(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20, sort = "nome", direction = Sort.Direction.ASC)
            Pageable pageable) {

        log.info("GET /api/mercados/meus - Listando mercados do usuário: {}", principal.getId());

        Page<MercadoResponse> mercados = mercadoService.getMercadosDoUsuario(principal.getId(), pageable);

        return ResponseEntity.ok(ApiResponse.<Page<MercadoResponse>>builder()
                .success(true)
                .message("Seus mercados foram listados com sucesso")
                .data(mercados)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * PUT /api/mercados/{id} - Atualizar mercado (apenas proprietário).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Atualizar mercado",
        description = "Atualiza dados do mercado (apenas proprietário)",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mercado atualizado com sucesso"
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
            description = "Mercado não encontrado"
        )
    })
    public ResponseEntity<ApiResponse<MercadoResponse>> updateMercado(
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long id,
            @Valid @RequestBody UpdateMercadoRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("PUT /api/mercados/{} - Atualizando mercado por usuário: {}", id, principal.getId());

        MercadoResponse mercado = mercadoService.updateMercado(id, request, principal.getId());

        return ResponseEntity.ok(ApiResponse.<MercadoResponse>builder()
                .success(true)
                .message("Mercado atualizado com sucesso")
                .data(mercado)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * DELETE /api/mercados/{id} - Deletar mercado (soft delete).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Deletar mercado",
        description = "Deleta mercado (soft delete, pode ser restaurado)",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mercado deletado com sucesso"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Não autorizado"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Mercado não encontrado"
        )
    })
    public ResponseEntity<ApiResponse<String>> deleteMercado(
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("DELETE /api/mercados/{} - Deletando mercado por usuário: {}", id, principal.getId());

        mercadoService.deleteMercado(id, principal.getId());

        return ResponseEntity.ok(ApiResponse.<String>builder()
                .success(true)
                .message("Mercado deletado com sucesso")
                .data(null)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * POST /api/mercados/{id}/restaurar - Restaurar mercado deletado.
     */
    @PostMapping("/{id}/restaurar")
    @PreAuthorize("hasRole('USER')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Restaurar mercado deletado",
        description = "Restaura um mercado que foi deletado",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mercado restaurado com sucesso"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401", 
            description = "Não autorizado"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404", 
            description = "Mercado não encontrado"
        )
    })
    public ResponseEntity<ApiResponse<MercadoResponse>> restoreMercado(
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {

        log.info("POST /api/mercados/{}/restaurar - Restaurando mercado por usuário: {}", 
            id, principal.getId());

        MercadoResponse mercado = mercadoService.restoreMercado(id, principal.getId());

        return ResponseEntity.ok(ApiResponse.<MercadoResponse>builder()
                .success(true)
                .message("Mercado restaurado com sucesso")
                .data(mercado)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * GET /api/mercados/proximos - Buscar mercados próximos (geolocalização).
     * NOTA: Deve ser chamado ANTES do GET /{id} para evitar confusão de rotas.
     */
    @GetMapping("/proximos")
    @Operation(
        summary = "Buscar mercados próximos",
        description = "Retorna mercados próximos baseado em latitude, longitude e distância máxima. Usa algoritmo Haversine para cálculo de distância."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200", 
            description = "Mercados encontrados"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400", 
            description = "Coordenadas ou distância inválidas"
        )
    })
    public ResponseEntity<ApiResponse<List<MercadoResponsePublic>>> findProximos(
            @Parameter(description = "Latitude", required = true, example = "-23.5505")
            @RequestParam BigDecimal latitude,
            @Parameter(description = "Longitude", required = true, example = "-46.6333")
            @RequestParam BigDecimal longitude,
            @Parameter(description = "Distância máxima em metros", required = true, example = "5000")
            @RequestParam Double distancia,
            @Parameter(description = "Limite de resultados (máx: 100)", example = "20")
            @RequestParam(required = false) Integer limit) {

        log.info("GET /api/mercados/proximos - Buscando mercados próximos. Lat: {}, Lon: {}, Dist: {}m", 
            latitude, longitude, distancia);

        List<MercadoResponsePublic> mercados = mercadoService.findProximos(
            latitude, longitude, distancia, limit);

        return ResponseEntity.ok(ApiResponse.<List<MercadoResponsePublic>>builder()
                .success(true)
                .message(String.format("Encontrados %d mercados próximos", mercados.size()))
                .data(mercados)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * POST /api/mercados/{id}/aprovar - Aprovar mercado (admin).
     */
    @PostMapping("/{id}/aprovar")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Aprovar mercado (Admin)",
        description = "Aprova um mercado para aparecer no listado público",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    public ResponseEntity<ApiResponse<MercadoResponse>> approveMercado(
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long id,
            @Parameter(description = "Motivo da aprovação")
            @RequestParam(required = false) String motivo) {

        log.info("POST /api/mercados/{}/aprovar - Aprovando mercado por admin", id);

        MercadoResponse mercado = mercadoService.approveMercado(id, motivo);

        return ResponseEntity.ok(ApiResponse.<MercadoResponse>builder()
                .success(true)
                .message("Mercado aprovado com sucesso")
                .data(mercado)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * POST /api/mercados/{id}/rejeitar - Rejeitar mercado (admin).
     */
    @PostMapping("/{id}/rejeitar")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Rejeitar mercado (Admin)",
        description = "Rejeita um mercado e notifica o proprietário",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    public ResponseEntity<ApiResponse<MercadoResponse>> rejectMercado(
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long id,
            @Parameter(description = "Motivo da rejeição", required = true)
            @RequestParam String motivo) {

        log.info("POST /api/mercados/{}/rejeitar - Rejeitando mercado por admin", id);

        MercadoResponse mercado = mercadoService.rejectMercado(id, motivo);

        return ResponseEntity.ok(ApiResponse.<MercadoResponse>builder()
                .success(true)
                .message("Mercado rejeitado com sucesso")
                .data(mercado)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * POST /api/mercados/{id}/desativar - Desativar mercado (admin).
     */
    @PostMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Desativar mercado (Admin)",
        description = "Desativa um mercado (remove do listado público temporariamente)",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    public ResponseEntity<ApiResponse<MercadoResponse>> deactivateMercado(
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long id) {

        log.info("POST /api/mercados/{}/desativar - Desativando mercado por admin", id);

        MercadoResponse mercado = mercadoService.deactivateMercado(id);

        return ResponseEntity.ok(ApiResponse.<MercadoResponse>builder()
                .success(true)
                .message("Mercado desativado com sucesso")
                .data(mercado)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * POST /api/mercados/{id}/ativar - Ativar mercado (admin).
     */
    @PostMapping("/{id}/ativar")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "Bearer JWT")
    @Operation(
        summary = "Ativar mercado (Admin)",
        description = "Ativa um mercado (inclui no listado público novamente)",
        security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "Bearer JWT")
    )
    public ResponseEntity<ApiResponse<MercadoResponse>> activateMercado(
            @Parameter(description = "ID do mercado", required = true)
            @PathVariable Long id) {

        log.info("POST /api/mercados/{}/ativar - Ativando mercado por admin", id);

        MercadoResponse mercado = mercadoService.activateMercado(id);

        return ResponseEntity.ok(ApiResponse.<MercadoResponse>builder()
                .success(true)
                .message("Mercado ativado com sucesso")
                .data(mercado)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }
}
