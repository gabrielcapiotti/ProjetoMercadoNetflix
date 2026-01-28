package com.projetonetflixmercados.service;

import com.projetonetflixmercados.entity.Favorito;
import com.projetonetflixmercados.entity.User;
import com.projetonetflixmercados.entity.Mercado;
import com.projetonetflixmercados.repository.FavoritoRepository;
import com.projetonetflixmercados.repository.UserRepository;
import com.projetonetflixmercados.repository.MercadoRepository;
import com.projetonetflixmercados.dto.FavoritoResponse;
import com.projetonetflixmercados.converter.FavoritoConverter;
import com.projetonetflixmercados.validator.FavoritoValidator;
import com.projetonetflixmercados.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço para gerenciamento de Favoritos.
 * Permite que usuários marquem mercados como favoritos.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final UserRepository userRepository;
    private final MercadoRepository mercadoRepository;
    private final FavoritoConverter favoritoConverter;
    private final FavoritoValidator favoritoValidator;

    /**
     * Adiciona um mercado aos favoritos do usuário.
     */
    @Transactional
    public FavoritoResponse addFavorito(Long mercadoId, Long userId) {
        log.info("Adicionando mercado {} aos favoritos do usuário {}", mercadoId, userId);

        // Validar IDs
        favoritoValidator.validateIds(mercadoId, userId);

        // Verificar se já está nos favoritos
        Boolean jaExiste = favoritoRepository.existsByUserIdAndMercadoId(userId, mercadoId);
        favoritoValidator.validateNotDuplicate(jaExiste);

        // Buscar usuário
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Usuário não encontrado com ID: %d", userId)));

        // Buscar mercado
        Mercado mercado = mercadoRepository.findById(mercadoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Mercado não encontrado com ID: %d", mercadoId)));

        // Criar favorito
        Favorito favorito = Favorito.builder()
                .user(user)
                .mercado(mercado)
                .ativo(true)
                .build();

        Favorito saved = favoritoRepository.save(favorito);
        log.info("Favorito adicionado com sucesso. ID: {}", saved.getId());

        return favoritoConverter.toResponse(saved);
    }

    /**
     * Lista os favoritos do usuário (paginado).
     */
    @Transactional(readOnly = true)
    public Page<FavoritoResponse> getFavoritosByUser(Long userId, Pageable pageable) {
        log.debug("Buscando favoritos do usuário: {}", userId);

        // Verificar se usuário existe
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                String.format("Usuário não encontrado com ID: %d", userId));
        }

        return favoritoRepository.findByUserIdAndAtivoOrderByCreatedAtDesc(userId, true, pageable)
                .map(favoritoConverter::toResponse);
    }

    /**
     * Obtém detalhes de um favorito específico.
     */
    @Transactional(readOnly = true)
    public FavoritoResponse getFavoritoById(Long id) {
        log.debug("Buscando favorito com ID: {}", id);

        Favorito favorito = favoritoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Favorito não encontrado com ID: %d", id)));

        return favoritoConverter.toResponse(favorito);
    }

    /**
     * Remove um mercado dos favoritos do usuário.
     */
    @Transactional
    public void removeFavorito(Long id, Long userId) {
        log.info("Removendo favorito ID: {} do usuário: {}", id, userId);

        Favorito favorito = favoritoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    String.format("Favorito não encontrado com ID: %d", id)));

        // Verificar se pertence ao usuário
        if (!favorito.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Este favorito não pertence ao usuário");
        }

        favoritoRepository.delete(favorito);
        log.info("Favorito removido com sucesso. ID: {}", id);
    }

    /**
     * Remove um mercado dos favoritos (por IDs de usuário e mercado).
     */
    @Transactional
    public void removeFavoritoByUserAndMercado(Long userId, Long mercadoId) {
        log.info("Removendo mercado {} dos favoritos do usuário {}", mercadoId, userId);

        Favorito favorito = favoritoRepository.findByUserIdAndMercadoId(userId, mercadoId)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Este mercado não está nos seus favoritos"));

        favoritoRepository.delete(favorito);
        log.info("Favorito removido com sucesso. Usuário: {}, Mercado: {}", userId, mercadoId);
    }

    /**
     * Verifica se um mercado está nos favoritos do usuário.
     */
    @Transactional(readOnly = true)
    public Boolean isFavorite(Long userId, Long mercadoId) {
        log.debug("Verificando se mercado {} está nos favoritos do usuário {}", mercadoId, userId);
        return favoritoRepository.existsByUserIdAndMercadoId(userId, mercadoId);
    }

    /**
     * Conta total de favoritos do usuário.
     */
    @Transactional(readOnly = true)
    public Long countFavoritosByUser(Long userId) {
        return favoritoRepository.countByUserIdAndAtivo(userId, true);
    }

    /**
     * Conta total de usuários que favoritaram um mercado.
     */
    @Transactional(readOnly = true)
    public Long countFavoritosByMercado(Long mercadoId) {
        return favoritoRepository.countByMercadoIdAndAtivo(mercadoId, true);
    }
}
