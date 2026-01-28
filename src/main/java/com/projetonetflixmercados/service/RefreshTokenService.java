package com.projetonetflixmercados.service;

import com.projetonetflixmercados.entity.RefreshToken;
import com.projetonetflixmercados.entity.User;
import com.projetonetflixmercados.exception.ResourceNotFoundException;
import com.projetonetflixmercados.repository.RefreshTokenRepository;
import com.projetonetflixmercados.repository.UserRepository;
import com.projetonetflixmercados.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço para gerenciamento de refresh tokens.
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Cria um novo refresh token para um usuário.
     */
    public String createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        // Revoga tokens antigos
        refreshTokenRepository.deleteByUserId(userId);

        // Gera novo token
        String tokenValue = jwtTokenProvider.generateRefreshToken(userId.toString(), user.getEmail());

        RefreshToken refreshToken = RefreshToken.builder()
                .token(tokenValue)
                .user(user)
                .ativo(true)
                .build();

        refreshTokenRepository.save(refreshToken);

        log.debug("Refresh token criado para usuário: {}", userId);

        return tokenValue;
    }

    /**
     * Valida um refresh token.
     */
    public boolean validateRefreshToken(String token) {
        try {
            RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                    .orElse(null);

            return refreshToken != null && refreshToken.getAtivo() && jwtTokenProvider.validateToken(token);
        } catch (Exception ex) {
            log.error("Erro ao validar refresh token", ex);
            return false;
        }
    }

    /**
     * Obtém um refresh token pelo token string.
     */
    public RefreshToken getRefreshTokenByToken(String token) {
        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Refresh token não encontrado"));
    }

    /**
     * Revoga um refresh token.
     */
    public void revokeRefreshToken(String token) {
        RefreshToken refreshToken = getRefreshTokenByToken(token);
        refreshToken.setAtivo(false);
        refreshTokenRepository.save(refreshToken);
        log.debug("Refresh token revogado");
    }

}
