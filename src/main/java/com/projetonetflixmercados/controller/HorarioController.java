package com.projetonetflixmercados.controller;

import com.projetonetflixmercados.dto.HorarioResponse;
import com.projetonetflixmercados.dto.DiaEspecialResponse;
import com.projetonetflixmercados.dto.CreateHorarioRequest;
import com.projetonetflixmercados.dto.UpdateHorarioRequest;
import com.projetonetflixmercados.dto.CreateDiaEspecialRequest;
import com.projetonetflixmercados.service.HorarioService;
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
import java.time.DayOfWeek;
import java.util.List;

/**
 * Controller para gerenciamento de Horários de funcionamento.
 */
@Slf4j
@RestController
@RequestMapping("/api/horarios")
@RequiredArgsConstructor
@Tag(name = "Horários", description = "Gerenciamento de horários de funcionamento dos mercados")
public class HorarioController {

    private final HorarioService horarioService;

    /**
     * Cria horário para um dia da semana em um mercado.
     * Requer autorização de ADMIN.
     */
    @PostMapping("/mercado/{mercadoId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Criar horário",
        description = "Cria um novo horário para um dia da semana em um mercado",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Horário criado com sucesso",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = HorarioResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos ou horário já existe"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Sem permissão"),
        @ApiResponse(responseCode = "404", description = "Mercado não encontrado")
    })
    public ResponseEntity<HorarioResponse> createHorario(
            @PathVariable Long mercadoId,
            @Valid @RequestBody CreateHorarioRequest request) {
        log.info("POST /api/horarios/mercado/{} - Criando horário", mercadoId);

        HorarioResponse response = horarioService.createHorario(request, mercadoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lista horários de um mercado.
     * Endpoint público (sem autenticação).
     */
    @GetMapping("/mercado/{mercadoId}")
    @Operation(
        summary = "Listar horários de um mercado",
        description = "Lista todos os horários de funcionamento de um mercado para cada dia da semana"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Horários listados com sucesso",
                content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Mercado não encontrado")
    })
    public ResponseEntity<List<HorarioResponse>> getHorariosByMercado(@PathVariable Long mercadoId) {
        log.info("GET /api/horarios/mercado/{} - Listando horários", mercadoId);

        List<HorarioResponse> response = horarioService.getHorariosByMercado(mercadoId);
        return ResponseEntity.ok(response);
    }

    /**
     * Obtém horário de um mercado para um dia específico.
     * Endpoint público (sem autenticação).
     */
    @GetMapping("/mercado/{mercadoId}/dia/{diaSemana}")
    @Operation(
        summary = "Obter horário por dia",
        description = "Obtém o horário de um mercado para um dia específico da semana"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Horário encontrado",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = HorarioResponse.class))),
        @ApiResponse(responseCode = "404", description = "Horário não encontrado")
    })
    public ResponseEntity<HorarioResponse> getHorarioByDia(
            @PathVariable Long mercadoId,
            @PathVariable DayOfWeek diaSemana) {
        log.info("GET /api/horarios/mercado/{}/dia/{} - Obtendo horário", mercadoId, diaSemana);

        HorarioResponse response = horarioService.getHorarioByMercadoAndDia(mercadoId, diaSemana);
        return ResponseEntity.ok(response);
    }

    /**
     * Atualiza horário.
     * Requer autorização de ADMIN.
     */
    @PutMapping("/{id}/mercado/{mercadoId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Atualizar horário",
        description = "Atualiza os horários de abertura e fechamento de um dia",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Horário atualizado com sucesso",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = HorarioResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Sem permissão"),
        @ApiResponse(responseCode = "404", description = "Horário ou mercado não encontrado")
    })
    public ResponseEntity<HorarioResponse> updateHorario(
            @PathVariable Long id,
            @PathVariable Long mercadoId,
            @Valid @RequestBody UpdateHorarioRequest request) {
        log.info("PUT /api/horarios/{}/mercado/{} - Atualizando horário", id, mercadoId);

        HorarioResponse response = horarioService.updateHorario(id, request, mercadoId);
        return ResponseEntity.ok(response);
    }

    /**
     * Deleta horário.
     * Requer autorização de ADMIN.
     */
    @DeleteMapping("/{id}/mercado/{mercadoId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Deletar horário",
        description = "Deleta o horário de um dia da semana",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Horário deletado com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Sem permissão"),
        @ApiResponse(responseCode = "404", description = "Horário ou mercado não encontrado")
    })
    public ResponseEntity<Void> deleteHorario(
            @PathVariable Long id,
            @PathVariable Long mercadoId) {
        log.info("DELETE /api/horarios/{}/mercado/{} - Deletando horário", id, mercadoId);

        horarioService.deleteHorario(id, mercadoId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Cria dia especial (feriado, etc).
     * Requer autorização de ADMIN.
     */
    @PostMapping("/{mercadoId}/dias-especiais")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Criar dia especial",
        description = "Cria um dia especial (feriado) para um mercado",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Dia especial criado com sucesso",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = DiaEspecialResponse.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Sem permissão"),
        @ApiResponse(responseCode = "404", description = "Mercado não encontrado")
    })
    public ResponseEntity<DiaEspecialResponse> createDiaEspecial(
            @PathVariable Long mercadoId,
            @Valid @RequestBody CreateDiaEspecialRequest request) {
        log.info("POST /api/horarios/{}/dias-especiais - Criando dia especial", mercadoId);

        DiaEspecialResponse response = horarioService.createDiaEspecial(request, mercadoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Lista dias especiais de um mercado.
     * Endpoint público (sem autenticação).
     */
    @GetMapping("/{mercadoId}/dias-especiais")
    @Operation(
        summary = "Listar dias especiais",
        description = "Lista todos os dias especiais (feriados) de um mercado"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Dias especiais listados com sucesso",
                content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Mercado não encontrado")
    })
    public ResponseEntity<Page<DiaEspecialResponse>> getDiasEspeciais(
            @PathVariable Long mercadoId,
            Pageable pageable) {
        log.info("GET /api/horarios/{}/dias-especiais - Listando dias especiais", mercadoId);

        Page<DiaEspecialResponse> response = horarioService.getDiasEspeciais(mercadoId, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * Deleta dia especial.
     * Requer autorização de ADMIN.
     */
    @DeleteMapping("/{mercadoId}/dias-especiais/{diaEspecialId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Deletar dia especial",
        description = "Deleta um dia especial",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Dia especial deletado com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autenticado"),
        @ApiResponse(responseCode = "403", description = "Sem permissão"),
        @ApiResponse(responseCode = "404", description = "Dia especial ou mercado não encontrado")
    })
    public ResponseEntity<Void> deleteDiaEspecial(
            @PathVariable Long mercadoId,
            @PathVariable Long diaEspecialId) {
        log.info("DELETE /api/horarios/{}/dias-especiais/{} - Deletando dia especial", mercadoId, diaEspecialId);

        horarioService.deleteDiaEspecial(diaEspecialId, mercadoId);
        return ResponseEntity.noContent().build();
    }
}
