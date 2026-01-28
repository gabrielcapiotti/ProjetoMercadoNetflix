package com.projetonetflixmercados.service;

import com.projetonetflixmercados.dto.JwtAuthenticationResponse;
import com.projetonetflixmercados.dto.LoginRequest;
import com.projetonetflixmercados.dto.RegisterRequest;
import com.projetonetflixmercados.dto.RefreshTokenRequest;
import com.projetonetflixmercados.entity.User;
import com.projetonetflixmercados.exception.ValidationException;
import com.projetonetflixmercados.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço para autenticação e autorização de usuários.
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * Registra um novo usuário na aplicação.
     */
    public JwtAuthenticationResponse register(RegisterRequest request) {
        User user = userService.createUser(request);

        log.info("Novo usuário registrado: {}", user.getEmail());

        return JwtAuthenticationResponse.builder()
                .userId(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .build();
    }

    /**
     * Autentica um usuário e retorna tokens JWT.
     */
    public JwtAuthenticationResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            String accessToken = jwtTokenProvider.generateToken(authentication);
            User user = userService.getUserByEmail(request.getEmail());
            String refreshToken = refreshTokenService.createRefreshToken(user.getId());

            userService.updateLastLogin(user.getId());

            log.info("Usuário autenticado: {}", user.getEmail());

            return JwtAuthenticationResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .expiresIn(jwtTokenProvider.getJwtExpirationMs())
                    .userId(user.getId())
                    .email(user.getEmail())
                    .username(user.getUsername())
                    .fullName(user.getFullName())
                    .tokenType("Bearer")
                    .build();
        } catch (Exception ex) {
            log.error("Falha na autenticação para email: {} - Erro: {}", request.getEmail(), ex.getMessage());
            ex.printStackTrace();
            throw new ValidationException("Email ou senha incorretos");
        }
    }

    /**
     * Renova o access token usando um refresh token.
     */
    public JwtAuthenticationResponse refreshToken(RefreshTokenRequest request) {
        if (!refreshTokenService.validateRefreshToken(request.getRefreshToken())) {
            throw new ValidationException("Refresh token inválido ou expirado");
        }

        String userId = jwtTokenProvider.getUserIdFromToken(request.getRefreshToken());
        String email = jwtTokenProvider.getEmailFromToken(request.getRefreshToken());

        User user = userService.getUserById(Long.parseLong(userId));
        String accessToken = jwtTokenProvider.generateToken(userId, email);

        log.info("Token renovado para usuário: {}", email);

        return JwtAuthenticationResponse.builder()
                .accessToken(accessToken)
                .refreshToken(request.getRefreshToken())
                .expiresIn(jwtTokenProvider.getJwtExpirationMs())
                .userId(user.getId())
                .email(user.getEmail())
                .tokenType("Bearer")
                .build();
    }

    /**
     * Realiza logout de um usuário.
     */
    public void logout(String refreshToken) {
        try {
            refreshTokenService.revokeRefreshToken(refreshToken);
            log.info("Logout realizado");
        } catch (Exception ex) {
            log.error("Erro ao realizar logout", ex);
        }
    }

}
