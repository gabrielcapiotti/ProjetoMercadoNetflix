package com.projetonetflixmercados.service;

import com.projetonetflixmercados.entity.Comentario;
import com.projetonetflixmercados.entity.Avaliacao;
import com.projetonetflixmercados.entity.User;
import com.projetonetflixmercados.repository.ComentarioRepository;
import com.projetonetflixmercados.repository.AvaliacaoRepository;
import com.projetonetflixmercados.repository.UserRepository;
import com.projetonetflixmercados.dto.CreateComentarioRequest;
import com.projetonetflixmercados.dto.UpdateComentarioRequest;
import com.projetonetflixmercados.dto.ComentarioResponse;
import com.projetonetflixmercados.converter.ComentarioConverter;
import com.projetonetflixmercados.validator.ComentarioValidator;
import com.projetonetflixmercados.exception.ResourceNotFoundException;
import com.projetonetflixmercados.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço para gerenciamento de Comentários.
 * Implementa lógica de negócio para CRUD de comentários com suporte a replies aninhadas.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final AvaliacaoRepository avaliacaoRepository;
    private final UserRepository userRepository;
    private final ComentarioConverter comentarioConverter;
    private final ComentarioValidator comentarioValidator;

    /**
     * Cria novo comentário ou reply.
     */
    @Transactional
    public ComentarioResponse createComentario(CreateComentarioRequest request, Long userId) {
        log.info("Criando novo comentário para avaliação: {} por usuário: {}", 
            request.getAvaliacaoId(), userId);

        // Validar entrada
        comentarioValidator.validateCreateComentario(request);

        // Buscar avaliação
        Avaliacao avaliacao = avaliacaoRepository.findById(request.getAvaliacaoId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Avaliação não encontrada com ID: %d", request.getAvaliacaoId())));

        // Buscar usuário
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Usuário não encontrado com ID: %d", userId)));

        // Converter para entidade
        Comentario comentario = comentarioConverter.toEntity(request);
        comentario.setUser(user);
        comentario.setAvaliacao(avaliacao);

        // Se é uma reply, validar comentário pai
        if (request.getComentarioPaiId() != null) {
            Comentario comentarioPai = comentarioRepository.findById(request.getComentarioPaiId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Comentário pai não encontrado com ID: %d", request.getComentarioPaiId())));

            // Validar que o comentário pai pertence à mesma avaliação
            if (!comentarioPai.getAvaliacao().getId().equals(request.getAvaliacaoId())) {
                throw new ValidationException("Comentário pai não pertence à mesma avaliação");
            }

            // Validar nível de aninhamento
            comentarioValidator.validateNestingLevel(getNestingLevel(comentarioPai));

            comentario.setComentarioPai(comentarioPai);
        }

        // Salvar
        Comentario saved = comentarioRepository.save(comentario);
        log.info("Comentário criado com sucesso. ID: {}", saved.getId());

        return comentarioConverter.toResponse(saved);
    }

    /**
     * Obtém comentário por ID.
     */
    @Transactional(readOnly = true)
    public ComentarioResponse getComentarioById(Long id) {
        log.debug("Buscando comentário com ID: {}", id);

        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Comentário não encontrado com ID: %d", id)));

        if (!comentario.getAtivo()) {
            throw new ResourceNotFoundException(
                String.format("Comentário com ID %d foi desativado", id));
        }

        return comentarioConverter.toResponseWithReplies(comentario);
    }

    /**
     * Lista comentários de uma avaliação (apenas raízes, paginado).
     */
    @Transactional(readOnly = true)
    public Page<ComentarioResponse> getComentariosByAvaliacao(Long avaliacaoId, Pageable pageable) {
        log.debug("Buscando comentários da avaliação: {}", avaliacaoId);

        // Verificar se avaliação existe
        if (!avaliacaoRepository.existsById(avaliacaoId)) {
            throw new ResourceNotFoundException(
                String.format("Avaliação não encontrada com ID: %d", avaliacaoId));
        }

        return comentarioRepository.findByAvaliacaoIdAndComentarioPaiIsNullAndAtivoOrderByCreatedAtDesc(
                avaliacaoId, true, pageable)
                .map(comentarioConverter::toResponseWithReplies);
    }

    /**
     * Lista respostas de um comentário (replies).
     */
    @Transactional(readOnly = true)
    public List<ComentarioResponse> getRespostasComentario(Long comentarioPaiId) {
        log.debug("Buscando respostas do comentário: {}", comentarioPaiId);

        // Verificar se comentário pai existe
        Comentario comentarioPai = comentarioRepository.findById(comentarioPaiId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Comentário não encontrado com ID: %d", comentarioPaiId)));

        if (!comentarioPai.getAtivo()) {
            throw new ResourceNotFoundException(
                String.format("Comentário com ID %d foi desativado", comentarioPaiId));
        }

        return comentarioRepository.findByComentarioPaiIdAndAtivoOrderByCreatedAtAsc(
                comentarioPaiId, true)
                .stream()
                .map(comentarioConverter::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Atualiza comentário (apenas proprietário).
     */
    @Transactional
    public ComentarioResponse updateComentario(Long id, UpdateComentarioRequest request, Long userId) {
        log.info("Atualizando comentário ID: {} por usuário: {}", id, userId);

        // Validar entrada
        comentarioValidator.validateUpdateComentario(request);

        // Buscar comentário
        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Comentário não encontrado com ID: %d", id)));

        // Verificar autorização
        comentarioValidator.validateOwnership(comentario.getUser().getId(), userId);

        // Atualizar
        comentarioConverter.updateFromRequest(request, comentario);
        comentario.setUpdatedAt(LocalDateTime.now());

        Comentario updated = comentarioRepository.save(comentario);
        log.info("Comentário atualizado com sucesso. ID: {}", id);

        return comentarioConverter.toResponse(updated);
    }

    /**
     * Deleta comentário (apenas proprietário).
     * Também deleta todas as respostas (replies) em cascata.
     */
    @Transactional
    public void deleteComentario(Long id, Long userId) {
        log.info("Deletando comentário ID: {} por usuário: {}", id, userId);

        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Comentário não encontrado com ID: %d", id)));

        // Verificar autorização
        comentarioValidator.validateOwnership(comentario.getUser().getId(), userId);

        // Deletar em cascata: primeiro as respostas
        deletarRespostasRecursivo(comentario);

        // Deletar o comentário
        comentarioRepository.delete(comentario);
        log.info("Comentário deletado. ID: {}", id);
    }

    /**
     * Desativa comentário (admin).
     * Não deleta do banco, apenas marca como inativo.
     */
    @Transactional
    public ComentarioResponse deactivateComentario(Long id, String motivo) {
        log.info("Desativando comentário ID: {} motivo: {}", id, motivo);

        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Comentário não encontrado com ID: %d", id)));

        comentario.setAtivo(false);
        comentario.setUpdatedAt(LocalDateTime.now());
        Comentario deactivated = comentarioRepository.save(comentario);

        // Desativa também todas as respostas
        desativarRespostasRecursivo(comentario);

        return comentarioConverter.toResponse(deactivated);
    }

    /**
     * Ativa comentário (admin).
     */
    @Transactional
    public ComentarioResponse activateComentario(Long id) {
        log.info("Ativando comentário ID: {}", id);

        Comentario comentario = comentarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Comentário não encontrado com ID: %d", id)));

        comentario.setAtivo(true);
        comentario.setUpdatedAt(LocalDateTime.now());
        Comentario activated = comentarioRepository.save(comentario);

        // Ativa também todas as respostas
        ativarRespostasRecursivo(comentario);

        return comentarioConverter.toResponse(activated);
    }

    /**
     * Obtém nível de aninhamento de um comentário.
     */
    private Integer getNestingLevel(Comentario comentario) {
        if (comentario.getComentarioPai() == null) {
            return 0;
        }
        return 1 + getNestingLevel(comentario.getComentarioPai());
    }

    /**
     * Deleta recursivamente todas as respostas de um comentário.
     */
    private void deletarRespostasRecursivo(Comentario comentario) {
        List<Comentario> respostas = comentarioRepository.findByComentarioPaiId(comentario.getId());
        for (Comentario resposta : respostas) {
            deletarRespostasRecursivo(resposta);
            comentarioRepository.delete(resposta);
        }
    }

    /**
     * Desativa recursivamente todas as respostas de um comentário.
     */
    private void desativarRespostasRecursivo(Comentario comentario) {
        List<Comentario> respostas = comentarioRepository.findByComentarioPaiId(comentario.getId());
        for (Comentario resposta : respostas) {
            resposta.setAtivo(false);
            resposta.setUpdatedAt(LocalDateTime.now());
            comentarioRepository.save(resposta);
            desativarRespostasRecursivo(resposta);
        }
    }

    /**
     * Ativa recursivamente todas as respostas de um comentário.
     */
    private void ativarRespostasRecursivo(Comentario comentario) {
        List<Comentario> respostas = comentarioRepository.findByComentarioPaiId(comentario.getId());
        for (Comentario resposta : respostas) {
            resposta.setAtivo(true);
            resposta.setUpdatedAt(LocalDateTime.now());
            comentarioRepository.save(resposta);
            ativarRespostasRecursivo(resposta);
        }
    }

    /**
     * Conta total de comentários ativos de uma avaliação.
     */
    @Transactional(readOnly = true)
    public Long countComentariosByAvaliacao(Long avaliacaoId) {
        return comentarioRepository.countByAvaliacaoIdAndAtivo(avaliacaoId, true);
    }
}
