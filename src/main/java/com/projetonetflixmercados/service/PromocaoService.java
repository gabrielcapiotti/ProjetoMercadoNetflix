package com.projetonetflixmercados.service;

import com.projetonetflixmercados.entity.Promocao;
import com.projetonetflixmercados.entity.Mercado;
import com.projetonetflixmercados.repository.PromocaoRepository;
import com.projetonetflixmercados.repository.MercadoRepository;
import com.projetonetflixmercados.dto.PromocaoResponse;
import com.projetonetflixmercados.dto.CreatePromocaoRequest;
import com.projetonetflixmercados.dto.UpdatePromocaoRequest;
import com.projetonetflixmercados.converter.PromocaoConverter;
import com.projetonetflixmercados.validator.PromocaoValidator;
import com.projetonetflixmercados.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Serviço para gerenciamento de Promoções.
 * Implementa lógica de negócio para CRUD de promoções com filtros por mercado.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromocaoService {

    private final PromocaoRepository promocaoRepository;
    private final MercadoRepository mercadoRepository;
    private final PromocaoConverter promocaoConverter;
    private final PromocaoValidator promocaoValidator;

    /**
     * Cria nova promoção para um mercado.
     */
    @Transactional
    public PromocaoResponse createPromocao(CreatePromocaoRequest request, Long mercadoId) {
        log.info("Criando promoção para mercado: {}", mercadoId);

        // Validar entrada
        promocaoValidator.validateCreatePromocao(request.getTitulo(), request.getDescricao(), request.getDesconto());
        promocaoValidator.validateCodigo(request.getCodigo());
        promocaoValidator.validateDatasVigencia(request.getDataInicio(), request.getDataFim());

        // Buscar mercado
        Mercado mercado = mercadoRepository.findById(mercadoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", mercadoId)));

        // Criar promoção
        Promocao promocao = Promocao.builder()
                .titulo(request.getTitulo())
                .descricao(request.getDescricao())
                .foto(request.getFoto())
                .desconto(request.getDesconto())
                .codigo(request.getCodigo())
                .ativa(true)
                .mercado(mercado)
                .build();

        Promocao saved = promocaoRepository.save(promocao);
        log.info("Promoção criada com sucesso. ID: {}", saved.getId());

        return promocaoConverter.toResponse(saved);
    }

    /**
     * Lista promoções de um mercado (paginado).
     */
    @Transactional(readOnly = true)
    public Page<PromocaoResponse> getPromocoesByMercado(Long mercadoId, Pageable pageable) {
        log.debug("Buscando promoções do mercado: {}", mercadoId);

        // Se mercadoId for null, listar todas as promoções ativas
        if (mercadoId == null) {
            Page<Promocao> page = promocaoRepository.findByAtivaOrderByCreatedAtDesc(true, pageable);
            return page.map(promocaoConverter::toResponse);
        }

        // Verificar se mercado existe
        if (!mercadoRepository.existsById(mercadoId)) {
            throw new ResourceNotFoundException(
                String.format("Mercado não encontrado com ID: %d", mercadoId));
        }

        return promocaoRepository.findByMercadoIdAndAtivaOrderByCreatedAtDesc(
                mercadoId, true, pageable)
                .map(promocaoConverter::toResponse);
    }

    /**
     * Lista promoções ativas de um mercado.
     */
    @Transactional(readOnly = true)
    public Page<PromocaoResponse> getPromocoesAtivasByMercado(Long mercadoId, Pageable pageable) {
        log.debug("Buscando promoções ativas do mercado: {}", mercadoId);

        return promocaoRepository.findByMercadoIdAndAtiva(mercadoId, true, pageable)
                .map(promocaoConverter::toResponseSimplified);
    }

    /**
     * Obtém promoção por ID.
     */
    @Transactional(readOnly = true)
    public PromocaoResponse getPromocaoById(Long id) {
        log.debug("Buscando promoção com ID: {}", id);

        Promocao promocao = promocaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Promoção não encontrada com ID: %d", id)));

        return promocaoConverter.toResponse(promocao);
    }

    /**
     * Atualiza promoção.
     */
    @Transactional
    public PromocaoResponse updatePromocao(Long id, UpdatePromocaoRequest request, Long mercadoId) {
        log.info("Atualizando promoção ID: {} do mercado: {}", id, mercadoId);

        // Validar entrada
        promocaoValidator.validateUpdatePromocao(request.getTitulo(), request.getDescricao(), request.getDesconto());
        if (request.getCodigo() != null) {
            promocaoValidator.validateCodigo(request.getCodigo());
        }

        Promocao promocao = promocaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Promoção não encontrada com ID: %d", id)));

        // Verificar se pertence ao mercado correto
        if (!promocao.getMercado().getId().equals(mercadoId)) {
            throw new IllegalArgumentException("Esta promoção não pertence ao mercado especificado");
        }

        // Atualizar campos
        if (request.getTitulo() != null && !request.getTitulo().isBlank()) {
            promocao.setTitulo(request.getTitulo());
        }
        if (request.getDescricao() != null && !request.getDescricao().isBlank()) {
            promocao.setDescricao(request.getDescricao());
        }
        if (request.getFoto() != null) {
            promocao.setFoto(request.getFoto());
        }
        if (request.getDesconto() != null) {
            promocao.setDesconto(request.getDesconto());
        }
        if (request.getCodigo() != null) {
            promocao.setCodigo(request.getCodigo());
        }

        promocao.setUpdatedAt(LocalDateTime.now());
        Promocao updated = promocaoRepository.save(promocao);

        log.info("Promoção atualizada com sucesso. ID: {}", id);
        return promocaoConverter.toResponse(updated);
    }

    /**
     * Deleta promoção (soft delete).
     */
    @Transactional
    public void deletePromocao(Long id, Long mercadoId) {
        log.info("Deletando promoção ID: {} do mercado: {}", id, mercadoId);

        Promocao promocao = promocaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Promoção não encontrada com ID: %d", id)));

        // Verificar se pertence ao mercado correto
        if (!promocao.getMercado().getId().equals(mercadoId)) {
            throw new IllegalArgumentException("Esta promoção não pertence ao mercado especificado");
        }

        promocao.setAtiva(false);
        promocao.setUpdatedAt(LocalDateTime.now());
        promocaoRepository.save(promocao);

        log.info("Promoção deletada. ID: {}", id);
    }

    /**
     * Conta promoções ativas de um mercado.
     */
    @Transactional(readOnly = true)
    public Long countPromocoesByMercado(Long mercadoId) {
        return promocaoRepository.countByMercadoIdAndAtiva(mercadoId, true);
    }

    /**
     * Busca promoção por código.
     */
    @Transactional(readOnly = true)
    public PromocaoResponse getPromocaoByCodigo(String codigo) {
        log.debug("Buscando promoção com código: {}", codigo);

        Promocao promocao = promocaoRepository.findByCodigoAndAtiva(codigo)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Código de promoção inválido ou expirado"));

        return promocaoConverter.toResponse(promocao);
    }
}
