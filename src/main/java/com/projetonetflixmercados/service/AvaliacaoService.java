package com.projetonetflixmercados.service;

import com.projetonetflixmercados.entity.Avaliacao;
import com.projetonetflixmercados.entity.Mercado;
import com.projetonetflixmercados.entity.User;
import com.projetonetflixmercados.repository.AvaliacaoRepository;
import com.projetonetflixmercados.repository.MercadoRepository;
import com.projetonetflixmercados.repository.UserRepository;
import com.projetonetflixmercados.dto.CreateAvaliacaoRequest;
import com.projetonetflixmercados.dto.UpdateAvaliacaoRequest;
import com.projetonetflixmercados.dto.AvaliacaoResponse;
import com.projetonetflixmercados.dto.UserResponse;
import com.projetonetflixmercados.converter.AvaliacaoConverter;
import com.projetonetflixmercados.validator.AvaliacaoValidator;
import com.projetonetflixmercados.exception.ResourceNotFoundException;
import com.projetonetflixmercados.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Serviço para gerenciamento de Avaliações.
 * Implementa lógica de negócio para ratings, atualização de médias e validações.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;
    private final MercadoRepository mercadoRepository;
    private final UserRepository userRepository;
    private final AvaliacaoConverter avaliacaoConverter;
    private final AvaliacaoValidator avaliacaoValidator;
    private final UserService userService;

    /**
     * Cria nova avaliação.
     * Valida que o usuário não avaliou o mercado antes.
     */
    @Transactional
    public AvaliacaoResponse createAvaliacao(CreateAvaliacaoRequest request, Long userId) {
        log.info("Criando nova avaliação para mercado: {} por usuário: {}", 
            request.getMercadoId(), userId);

        // Validar entrada
        avaliacaoValidator.validateCreateAvaliacao(request);

        // Buscar mercado
        Mercado mercado = mercadoRepository.findById(request.getMercadoId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", request.getMercadoId())));

        // Buscar usuário
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Usuário não encontrado com ID: %d", userId)));

        // Verificar se usuário já avaliou este mercado
        if (avaliacaoRepository.existsByUserIdAndMercadoId(userId, request.getMercadoId())) {
            log.warn("Usuário {} tentou avaliar mercado {} mais de uma vez", userId, request.getMercadoId());
            throw new ValidationException(
                "Você já avaliou este mercado. Use PUT para atualizar sua avaliação.");
        }

        // Converter para entidade
        Avaliacao avaliacao = avaliacaoConverter.toEntity(request);
        avaliacao.setUser(user);
        avaliacao.setMercado(mercado);

        // Salvar
        Avaliacao saved = avaliacaoRepository.save(avaliacao);
        log.info("Avaliação criada com sucesso. ID: {}", saved.getId());

        // Atualizar rating médio do mercado
        updateMercadoRating(mercado);

        UserResponse userResponse = userService.convertToResponse(user);
        return avaliacaoConverter.toResponse(saved, userResponse);
    }

    /**
     * Obtém avaliação por ID.
     */
    @Transactional(readOnly = true)
    public AvaliacaoResponse getAvaliacaoById(Long id) {
        log.debug("Buscando avaliação com ID: {}", id);

        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Avaliação não encontrada com ID: %d", id)));

        UserResponse userResponse = userService.convertToResponse(avaliacao.getUser());
        return avaliacaoConverter.toResponse(avaliacao, userResponse);
    }

    /**
     * Lista avaliações de um mercado (paginado).
     */
    @Transactional(readOnly = true)
    public Page<AvaliacaoResponse> getAvaliacoesByMercado(Long mercadoId, Pageable pageable) {
        log.debug("Buscando avaliações do mercado: {}", mercadoId);

        // Verificar se mercado existe
        if (!mercadoRepository.existsById(mercadoId)) {
            throw new ResourceNotFoundException(
                String.format("Mercado não encontrado com ID: %d", mercadoId));
        }

        return avaliacaoRepository.findByMercadoIdAndAtivaOrderByCreatedAtDesc(
                mercadoId, true, pageable)
                .map(avaliacao -> avaliacaoConverter.toResponsePublic(avaliacao));
    }

    /**
     * Atualiza avaliação (apenas proprietário).
     */
    @Transactional
    public AvaliacaoResponse updateAvaliacao(Long id, UpdateAvaliacaoRequest request, Long userId) {
        log.info("Atualizando avaliação ID: {} por usuário: {}", id, userId);

        // Validar entrada
        avaliacaoValidator.validateUpdateAvaliacao(request);

        // Buscar avaliação
        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Avaliação não encontrada com ID: %d", id)));

        // Verificar autorização
        avaliacaoValidator.validateOwnership(avaliacao.getUser().getId(), userId);

        // Armazenar estrelas antigas para recalcular depois
        Integer oldEstrelas = avaliacao.getEstrelas();

        // Atualizar
        avaliacaoConverter.updateFromRequest(request, avaliacao);
        avaliacao.setUpdatedAt(LocalDateTime.now());

        Avaliacao updated = avaliacaoRepository.save(avaliacao);
        log.info("Avaliação atualizada com sucesso. ID: {}", id);

        // Atualizar rating médio do mercado se estrelas mudaram
        if (!oldEstrelas.equals(updated.getEstrelas())) {
            updateMercadoRating(updated.getMercado());
        }

        UserResponse userResponse = userService.convertToResponse(avaliacao.getUser());
        return avaliacaoConverter.toResponse(updated, userResponse);
    }

    /**
     * Deleta avaliação (apenas proprietário).
     */
    @Transactional
    public void deleteAvaliacao(Long id, Long userId) {
        log.info("Deletando avaliação ID: {} por usuário: {}", id, userId);

        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Avaliação não encontrada com ID: %d", id)));

        // Verificar autorização
        avaliacaoValidator.validateOwnership(avaliacao.getUser().getId(), userId);

        // Deletar
        avaliacaoRepository.delete(avaliacao);
        log.info("Avaliação deletada. ID: {}", id);

        // Atualizar rating médio do mercado
        updateMercadoRating(avaliacao.getMercado());
    }

    /**
     * Desativa avaliação (admin).
     */
    @Transactional
    public AvaliacaoResponse deactivateAvaliacao(Long id, String motivo) {
        log.info("Desativando avaliação ID: {} motivo: {}", id, motivo);

        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Avaliação não encontrada com ID: %d", id)));

        avaliacao.setAtiva(false);
        avaliacao.setUpdatedAt(LocalDateTime.now());
        Avaliacao deactivated = avaliacaoRepository.save(avaliacao);

        // Atualizar rating médio
        updateMercadoRating(deactivated.getMercado());

        UserResponse userResponse = userService.convertToResponse(avaliacao.getUser());
        return avaliacaoConverter.toResponse(deactivated, userResponse);
    }

    /**
     * Ativa avaliação (admin).
     */
    @Transactional
    public AvaliacaoResponse activateAvaliacao(Long id) {
        log.info("Ativando avaliação ID: {}", id);

        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Avaliação não encontrada com ID: %d", id)));

        avaliacao.setAtiva(true);
        avaliacao.setUpdatedAt(LocalDateTime.now());
        Avaliacao activated = avaliacaoRepository.save(avaliacao);

        // Atualizar rating médio
        updateMercadoRating(activated.getMercado());

        UserResponse userResponse = userService.convertToResponse(avaliacao.getUser());
        return avaliacaoConverter.toResponse(activated, userResponse);
    }

    /**
     * Atualiza rating médio do mercado com base em suas avaliações.
     */
    private void updateMercadoRating(Mercado mercado) {
        log.debug("Atualizando rating do mercado ID: {}", mercado.getId());

        // Contar avaliações ativas
        long totalAvaliacoes = avaliacaoRepository.countByMercadoIdAndAtiva(
            mercado.getId(), true);

        if (totalAvaliacoes == 0) {
            mercado.setAvaliacaoMedia(null);
            mercado.setTotalAvaliacoes(0);
        } else {
            // Somar todas as estrelas de avaliações ativas
            java.util.List<Avaliacao> avaliacoes = avaliacaoRepository
                    .findByMercadoIdAndAtivaOrderByCreatedAtDesc(mercado.getId(), true);
            
            Integer totalEstrelas = avaliacoes.stream()
                    .mapToInt(Avaliacao::getEstrelas)
                    .sum();

            double media = (double) totalEstrelas / avaliacoes.size();
            mercado.setAvaliacaoMedia(Math.round(media * 10.0) / 10.0); // Arredondar para 1 casa decimal
            mercado.setTotalAvaliacoes((int) totalAvaliacoes);
        }

        mercadoRepository.save(mercado);
        log.debug("Rating do mercado atualizado. Média: {}, Total: {}", 
            mercado.getAvaliacaoMedia(), mercado.getTotalAvaliacoes());
    }

    /**
     * Obtém avaliação do usuário para um mercado específico.
     */
    @Transactional(readOnly = true)
    public AvaliacaoResponse getAvaliacaoByUserAndMercado(Long userId, Long mercadoId) {
        log.debug("Buscando avaliação do usuário {} para mercado {}", userId, mercadoId);

        Avaliacao avaliacao = avaliacaoRepository.findByUserIdAndMercadoId(userId, mercadoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Você ainda não avaliou este mercado"));

        UserResponse userResponse = userService.convertToResponse(avaliacao.getUser());
        return avaliacaoConverter.toResponse(avaliacao, userResponse);
    }

    /**
     * Conta total de avaliações ativas de um mercado.
     */
    @Transactional(readOnly = true)
    public Long countAvaliacoesByMercado(Long mercadoId) {
        return avaliacaoRepository.countByMercadoIdAndAtiva(mercadoId, true);
    }
}
