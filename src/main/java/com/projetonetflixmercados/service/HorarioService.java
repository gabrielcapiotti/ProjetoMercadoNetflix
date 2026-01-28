package com.projetonetflixmercados.service;

import com.projetonetflixmercados.entity.Horario;
import com.projetonetflixmercados.entity.DiaEspecial;
import com.projetonetflixmercados.entity.Mercado;
import com.projetonetflixmercados.repository.HorarioRepository;
import com.projetonetflixmercados.repository.DiaEspecialRepository;
import com.projetonetflixmercados.repository.MercadoRepository;
import com.projetonetflixmercados.dto.HorarioResponse;
import com.projetonetflixmercados.dto.DiaEspecialResponse;
import com.projetonetflixmercados.dto.CreateHorarioRequest;
import com.projetonetflixmercados.dto.UpdateHorarioRequest;
import com.projetonetflixmercados.dto.CreateDiaEspecialRequest;
import com.projetonetflixmercados.converter.HorarioConverter;
import com.projetonetflixmercados.validator.HorarioValidator;
import com.projetonetflixmercados.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço para gerenciamento de Horários de funcionamento.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HorarioService {

    private final HorarioRepository horarioRepository;
    private final DiaEspecialRepository diaEspecialRepository;
    private final MercadoRepository mercadoRepository;
    private final HorarioConverter horarioConverter;
    private final HorarioValidator horarioValidator;

    /**
     * Cria horário para um dia da semana específico de um mercado.
     */
    @Transactional
    public HorarioResponse createHorario(CreateHorarioRequest request, Long mercadoId) {
        log.info("Criando horário para mercado: {} no dia: {}", mercadoId, request.getDiaSemana());

        // Validar entrada
        horarioValidator.validateCreateHorario(
                request.getDiaSemana(),
                request.getHoraAbertura(),
                request.getHoraFechamento(),
                request.getAberto()
        );

        // Buscar mercado
        Mercado mercado = mercadoRepository.findById(mercadoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", mercadoId)));

        // Verificar se já existe horário para esse dia
        horarioRepository.findByMercadoIdAndDiaSemana(mercadoId, request.getDiaSemana())
                .ifPresent(h -> {
                    throw new IllegalArgumentException(
                        String.format("Horário já existe para %s neste mercado", request.getDiaSemana()));
                });

        // Criar horário
        Horario horario = Horario.builder()
                .diaSemana(request.getDiaSemana())
                .horaAbertura(request.getHoraAbertura())
                .horaFechamento(request.getHoraFechamento())
                .aberto(request.getAberto() != null ? request.getAberto() : true)
                .mercado(mercado)
                .build();

        Horario saved = horarioRepository.save(horario);
        log.info("Horário criado com sucesso. ID: {}", saved.getId());

        return horarioConverter.toResponse(saved);
    }

    /**
     * Obtém horário por ID.
     */
    @Transactional(readOnly = true)
    public HorarioResponse getHorarioById(Long id) {
        log.debug("Buscando horário com ID: {}", id);

        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Horário não encontrado com ID: %d", id)));

        return horarioConverter.toResponse(horario);
    }

    /**
     * Lista horários de um mercado.
     */
    @Transactional(readOnly = true)
    public List<HorarioResponse> getHorariosByMercado(Long mercadoId) {
        log.debug("Buscando horários do mercado: {}", mercadoId);

        // Verificar se mercado existe
        if (!mercadoRepository.existsById(mercadoId)) {
            throw new ResourceNotFoundException(
                String.format("Mercado não encontrado com ID: %d", mercadoId));
        }

        return horarioRepository.findByMercadoIdOrderByDiaSemana(mercadoId)
                .stream()
                .map(horarioConverter::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Obtém horário de um mercado para um dia específico da semana.
     */
    @Transactional(readOnly = true)
    public HorarioResponse getHorarioByMercadoAndDia(Long mercadoId, DayOfWeek diaSemana) {
        log.debug("Buscando horário do mercado: {} para dia: {}", mercadoId, diaSemana);

        Horario horario = horarioRepository.findByMercadoIdAndDiaSemana(mercadoId, diaSemana)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Horário não encontrado para mercado %d no dia %s", mercadoId, diaSemana)));

        return horarioConverter.toResponse(horario);
    }

    /**
     * Atualiza horário.
     */
    @Transactional
    public HorarioResponse updateHorario(Long id, UpdateHorarioRequest request, Long mercadoId) {
        log.info("Atualizando horário ID: {} do mercado: {}", id, mercadoId);

        // Validar entrada
        horarioValidator.validateUpdateHorario(request.getHoraAbertura(), request.getHoraFechamento());

        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Horário não encontrado com ID: %d", id)));

        // Verificar se pertence ao mercado correto
        if (!horario.getMercado().getId().equals(mercadoId)) {
            throw new IllegalArgumentException("Este horário não pertence ao mercado especificado");
        }

        // Atualizar campos
        if (request.getHoraAbertura() != null) {
            horario.setHoraAbertura(request.getHoraAbertura());
        }
        if (request.getHoraFechamento() != null) {
            horario.setHoraFechamento(request.getHoraFechamento());
        }
        if (request.getAberto() != null) {
            horario.setAberto(request.getAberto());
        }

        horario.setUpdatedAt(java.time.LocalDateTime.now());
        Horario updated = horarioRepository.save(horario);

        log.info("Horário atualizado com sucesso. ID: {}", id);
        return horarioConverter.toResponse(updated);
    }

    /**
     * Deleta horário.
     */
    @Transactional
    public void deleteHorario(Long id, Long mercadoId) {
        log.info("Deletando horário ID: {} do mercado: {}", id, mercadoId);

        Horario horario = horarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Horário não encontrado com ID: %d", id)));

        // Verificar se pertence ao mercado correto
        if (!horario.getMercado().getId().equals(mercadoId)) {
            throw new IllegalArgumentException("Este horário não pertence ao mercado especificado");
        }

        horarioRepository.delete(horario);
        log.info("Horário deletado. ID: {}", id);
    }

    /**
     * Verifica se mercado está aberto em um dia e horário específico.
     */
    @Transactional(readOnly = true)
    public boolean isMercadoAberto(Long mercadoId, DayOfWeek diaSemana, LocalTime horaAtual) {
        log.debug("Verificando se mercado {} está aberto no dia {} às {}", mercadoId, diaSemana, horaAtual);

        // Verificar dia especial primeiro
        LocalDate hoje = LocalDate.now();
        diaEspecialRepository.findByMercadoIdAndData(mercadoId, hoje)
                .ifPresent(diaEspecial -> {
                    if (!diaEspecial.getFuncionando()) {
                        throw new RuntimeException("Mercado fechado neste dia especial");
                    }
                });

        // Verificar horário regular
        return horarioRepository.findByMercadoIdAndDiaSemana(mercadoId, diaSemana)
                .map(horario -> horarioValidator.isMercadoAberto(
                        horario.getHoraAbertura(),
                        horario.getHoraFechamento(),
                        horaAtual
                ))
                .orElse(false);
    }

    /**
     * Cria dia especial (feriado, etc).
     */
    @Transactional
    public DiaEspecialResponse createDiaEspecial(CreateDiaEspecialRequest request, Long mercadoId) {
        log.info("Criando dia especial para mercado: {}", mercadoId);

        horarioValidator.validateDiaEspecial(request.getDescricao(), request.getFuncionando());

        Mercado mercado = mercadoRepository.findById(mercadoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", mercadoId)));

        DiaEspecial diaEspecial = DiaEspecial.builder()
                .data(request.getData())
                .descricao(request.getDescricao())
                .funcionando(request.getFuncionando())
                .mercado(mercado)
                .build();

        DiaEspecial saved = diaEspecialRepository.save(diaEspecial);
        log.info("Dia especial criado com sucesso. ID: {}", saved.getId());

        return convertToDiaEspecialResponse(saved);
    }

    /**
     * Lista dias especiais de um mercado.
     */
    @Transactional(readOnly = true)
    public Page<DiaEspecialResponse> getDiasEspeciais(Long mercadoId, Pageable pageable) {
        log.debug("Buscando dias especiais do mercado: {}", mercadoId);

        if (!mercadoRepository.existsById(mercadoId)) {
            throw new ResourceNotFoundException(
                String.format("Mercado não encontrado com ID: %d", mercadoId));
        }

        return diaEspecialRepository.findByMercadoIdOrderByDataDesc(mercadoId, pageable)
                .map(this::convertToDiaEspecialResponse);
    }

    /**
     * Deleta dia especial.
     */
    @Transactional
    public void deleteDiaEspecial(Long id, Long mercadoId) {
        log.info("Deletando dia especial ID: {} do mercado: {}", id, mercadoId);

        DiaEspecial diaEspecial = diaEspecialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Dia especial não encontrado com ID: %d", id)));

        if (!diaEspecial.getMercado().getId().equals(mercadoId)) {
            throw new IllegalArgumentException("Este dia especial não pertence ao mercado especificado");
        }

        diaEspecialRepository.delete(diaEspecial);
        log.info("Dia especial deletado. ID: {}", id);
    }

    /**
     * Converte DiaEspecial para Response.
     */
    private DiaEspecialResponse convertToDiaEspecialResponse(DiaEspecial diaEspecial) {
        return DiaEspecialResponse.builder()
                .id(diaEspecial.getId())
                .mercadoId(diaEspecial.getMercado().getId())
                .data(diaEspecial.getData())
                .descricao(diaEspecial.getDescricao())
                .funcionando(diaEspecial.getFuncionando())
                .createdAt(diaEspecial.getCreatedAt())
                .build();
    }
}
