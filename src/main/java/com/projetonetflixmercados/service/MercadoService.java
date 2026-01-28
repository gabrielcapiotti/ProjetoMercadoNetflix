package com.projetonetflixmercados.service;

import com.projetonetflixmercados.entity.Mercado;
import com.projetonetflixmercados.entity.User;
import com.projetonetflixmercados.repository.MercadoRepository;
import com.projetonetflixmercados.repository.UserRepository;
import com.projetonetflixmercados.dto.CreateMercadoRequest;
import com.projetonetflixmercados.dto.UpdateMercadoRequest;
import com.projetonetflixmercados.dto.MercadoResponse;
import com.projetonetflixmercados.dto.MercadoResponsePublic;
import com.projetonetflixmercados.dto.UserResponse;
import com.projetonetflixmercados.converter.MercadoConverter;
import com.projetonetflixmercados.validator.MercadoValidator;
import com.projetonetflixmercados.exception.ResourceNotFoundException;
import com.projetonetflixmercados.exception.UnauthorizedException;
import com.projetonetflixmercados.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço para gerenciamento de Mercados.
 * Implementa lógica de negócio para CRUD, buscas geográficas e validações.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MercadoService {

    private final MercadoRepository mercadoRepository;
    private final UserRepository userRepository;
    private final MercadoConverter mercadoConverter;
    private final MercadoValidator mercadoValidator;
    private final UserService userService;

    /**
     * Cria novo mercado.
     */
    @Transactional
    public MercadoResponse createMercado(CreateMercadoRequest request, Long userId) {
        log.info("Criando novo mercado para usuário: {}", userId);

        // Validar entrada
        mercadoValidator.validateCreateMercado(request);

        // Buscar usuário
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Usuário não encontrado com ID: %d", userId)));

        // Converter para entidade
        Mercado mercado = mercadoConverter.toEntity(request);
        mercado.setUser(user);

        // Salvar
        Mercado saved = mercadoRepository.save(mercado);
        log.info("Mercado criado com sucesso. ID: {}, Nome: {}", saved.getId(), saved.getNome());

        // Converter resposta
        UserResponse userResponse = userService.convertToResponse(user);
        return mercadoConverter.toResponse(saved, userResponse);
    }

    /**
     * Obtém mercado por ID (detalhes completos).
     */
    @Transactional(readOnly = true)
    public MercadoResponse getMercadoById(Long id) {
        log.debug("Buscando mercado com ID: {}", id);

        Mercado mercado = mercadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", id)));

        if (mercado.isDeleted()) {
            throw new ResourceNotFoundException(
                String.format("Mercado com ID %d foi deletado", id));
        }

        UserResponse userResponse = userService.convertToResponse(mercado.getUser());
        return mercadoConverter.toResponse(mercado, userResponse);
    }

    /**
     * Obtém mercado por ID (resposta pública).
     */
    @Transactional(readOnly = true)
    public MercadoResponsePublic getMercadoPublicById(Long id) {
        log.debug("Buscando mercado público com ID: {}", id);

        Mercado mercado = mercadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", id)));

        if (mercado.isDeleted() || !mercado.isApproved()) {
            throw new ResourceNotFoundException(
                String.format("Mercado com ID %d não está disponível", id));
        }

        return mercadoConverter.toResponsePublic(mercado);
    }

    /**
     * Lista todos os mercados aprovados e ativos (paginado).
     */
    @Transactional(readOnly = true)
    public Page<MercadoResponsePublic> listMercados(Pageable pageable) {
        log.debug("Listando mercados. Page: {}, Size: {}", 
            pageable.getPageNumber(), pageable.getPageSize());

        mercadoValidator.validateLimit(pageable.getPageSize());

        return mercadoRepository.findByActiveAndApprovedAndDeleted(true, true, false, pageable)
                .map(mercadoConverter::toResponsePublic);
    }

    /**
     * Lista mercados do usuário autenticado.
     */
    @Transactional(readOnly = true)
    public Page<MercadoResponse> getMercadosDoUsuario(Long userId, Pageable pageable) {
        log.debug("Listando mercados do usuário: {}", userId);

        mercadoValidator.validateLimit(pageable.getPageSize());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Usuário não encontrado com ID: %d", userId)));

        return mercadoRepository.findByUserIdAndDeleted(user.getId(), false, pageable)
                .map(m -> mercadoConverter.toResponse(m, userService.convertToResponse(user)));
    }

    /**
     * Busca mercados próximos usando geolocalização.
     * Usa algoritmo Haversine para calcular distância em metros.
     */
    @Transactional(readOnly = true)
    public List<MercadoResponsePublic> findProximos(
            BigDecimal latitude, 
            BigDecimal longitude, 
            Double distancia, 
            Integer limit) {
        
        log.info("Buscando mercados próximos. Lat: {}, Lon: {}, Distância: {}m", 
            latitude, longitude, distancia);

        // Validar coordenadas e distância
        mercadoValidator.validateCoordenadas(latitude, longitude);
        mercadoValidator.validateDistancia(distancia);
        mercadoValidator.validateLimit(limit);

        // Usar valor padrão se limit não informado
        if (limit == null) {
            limit = 20;
        }

        // Buscar todos os mercados aprovados
        List<Mercado> todosMercados = mercadoRepository
                .findByActiveAndApprovedAndDeleted(true, true, false);

        // Filtrar por distância e converter
        return todosMercados.stream()
                .map(m -> {
                    double dist = mercadoValidator.calculateDistance(
                        latitude, longitude, m.getLatitude(), m.getLongitude());
                    return new MercadoResponsePublicWithDistance(
                        mercadoConverter.toResponsePublic(m), dist);
                })
                .filter(m -> m.getDistancia() <= distancia)
                .sorted((a, b) -> Double.compare(a.getDistancia(), b.getDistancia()))
                .limit(limit)
                .map(MercadoResponsePublicWithDistance::getResponse)
                .collect(Collectors.toList());
    }

    /**
     * Atualiza mercado (apenas proprietário ou admin).
     */
    @Transactional
    public MercadoResponse updateMercado(Long id, UpdateMercadoRequest request, Long userId) {
        log.info("Atualizando mercado ID: {} por usuário: {}", id, userId);

        // Validar entrada
        mercadoValidator.validateUpdateMercado(request);

        // Buscar mercado
        Mercado mercado = mercadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", id)));

        // Verificar autorização
        if (!mercado.getUser().getId().equals(userId)) {
            log.warn("Tentativa não autorizada de atualizar mercado. Mercado: {}, Usuário: {}", 
                id, userId);
            throw new UnauthorizedException(
                "Apenas o proprietário pode atualizar este mercado");
        }

        // Atualizar
        mercadoConverter.updateFromRequest(request, mercado);
        mercado.setUpdatedAt(LocalDateTime.now());

        Mercado updated = mercadoRepository.save(mercado);
        log.info("Mercado atualizado com sucesso. ID: {}", id);

        UserResponse userResponse = userService.convertToResponse(mercado.getUser());
        return mercadoConverter.toResponse(updated, userResponse);
    }

    /**
     * Deleta mercado (soft delete).
     */
    @Transactional
    public void deleteMercado(Long id, Long userId) {
        log.info("Deletando mercado ID: {} por usuário: {}", id, userId);

        Mercado mercado = mercadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", id)));

        // Verificar autorização
        if (!mercado.getUser().getId().equals(userId)) {
            log.warn("Tentativa não autorizada de deletar mercado. Mercado: {}, Usuário: {}", 
                id, userId);
            throw new UnauthorizedException(
                "Apenas o proprietário pode deletar este mercado");
        }

        // Soft delete
        mercado.setDeleted(true);
        mercado.setUpdatedAt(LocalDateTime.now());
        mercadoRepository.save(mercado);
        log.info("Mercado deletado (soft delete). ID: {}", id);
    }

    /**
     * Restaura mercado deletado.
     */
    @Transactional
    public MercadoResponse restoreMercado(Long id, Long userId) {
        log.info("Restaurando mercado ID: {} por usuário: {}", id, userId);

        Mercado mercado = mercadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", id)));

        // Verificar autorização
        if (!mercado.getUser().getId().equals(userId)) {
            throw new UnauthorizedException(
                "Apenas o proprietário pode restaurar este mercado");
        }

        if (!mercado.isDeleted()) {
            throw new ValidationException("Mercado não foi deletado");
        }

        // Restaurar
        mercado.setDeleted(false);
        mercado.setUpdatedAt(LocalDateTime.now());
        Mercado restored = mercadoRepository.save(mercado);
        log.info("Mercado restaurado com sucesso. ID: {}", id);

        UserResponse userResponse = userService.convertToResponse(mercado.getUser());
        return mercadoConverter.toResponse(restored, userResponse);
    }

    /**
     * Aprova mercado (admin apenas).
     */
    @Transactional
    public MercadoResponse approveMercado(Long id, String motivoAprovacao) {
        log.info("Aprovando mercado ID: {} com motivo: {}", id, motivoAprovacao);

        Mercado mercado = mercadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", id)));

        mercado.setApproved(true);
        mercado.setMotivoRejeicao(null);
        mercado.setUpdatedAt(LocalDateTime.now());
        Mercado approved = mercadoRepository.save(mercado);
        log.info("Mercado aprovado. ID: {}", id);

        UserResponse userResponse = userService.convertToResponse(mercado.getUser());
        return mercadoConverter.toResponse(approved, userResponse);
    }

    /**
     * Rejeita mercado (admin apenas).
     */
    @Transactional
    public MercadoResponse rejectMercado(Long id, String motivo) {
        log.info("Rejeitando mercado ID: {} com motivo: {}", id, motivo);

        if (motivo == null || motivo.trim().isEmpty()) {
            throw new ValidationException("Motivo da rejeição é obrigatório");
        }

        Mercado mercado = mercadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", id)));

        mercado.setApproved(false);
        mercado.setMotivoRejeicao(motivo);
        mercado.setUpdatedAt(LocalDateTime.now());
        Mercado rejected = mercadoRepository.save(mercado);
        log.info("Mercado rejeitado. ID: {}", id);

        UserResponse userResponse = userService.convertToResponse(mercado.getUser());
        return mercadoConverter.toResponse(rejected, userResponse);
    }

    /**
     * Desativa mercado (admin apenas).
     */
    @Transactional
    public MercadoResponse deactivateMercado(Long id) {
        log.info("Desativando mercado ID: {}", id);

        Mercado mercado = mercadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", id)));

        mercado.setActive(false);
        mercado.setUpdatedAt(LocalDateTime.now());
        Mercado deactivated = mercadoRepository.save(mercado);
        log.info("Mercado desativado. ID: {}", id);

        UserResponse userResponse = userService.convertToResponse(mercado.getUser());
        return mercadoConverter.toResponse(deactivated, userResponse);
    }

    /**
     * Ativa mercado (admin apenas).
     */
    @Transactional
    public MercadoResponse activateMercado(Long id) {
        log.info("Ativando mercado ID: {}", id);

        Mercado mercado = mercadoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", id)));

        mercado.setActive(true);
        mercado.setUpdatedAt(LocalDateTime.now());
        Mercado activated = mercadoRepository.save(mercado);
        log.info("Mercado ativado. ID: {}", id);

        UserResponse userResponse = userService.convertToResponse(mercado.getUser());
        return mercadoConverter.toResponse(activated, userResponse);
    }

    /**
     * Classe auxiliar para transportar resposta com distância.
     */
    private static class MercadoResponsePublicWithDistance {
        private final MercadoResponsePublic response;
        private final Double distancia;

        public MercadoResponsePublicWithDistance(MercadoResponsePublic response, Double distancia) {
            this.response = response;
            this.distancia = distancia;
            response.setDistancia(distancia);
        }

        public MercadoResponsePublic getResponse() {
            return response;
        }

        public Double getDistancia() {
            return distancia;
        }
    }
}

