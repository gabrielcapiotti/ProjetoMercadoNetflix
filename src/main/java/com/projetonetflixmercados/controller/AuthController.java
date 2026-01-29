package com.projetonetflixmercados.controller;

import com.projetonetflixmercados.dto.*;
import com.projetonetflixmercados.security.UserPrincipal;
import com.projetonetflixmercados.service.AuthService;
import com.projetonetflixmercados.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Controller para endpoints de autenticação.
 * 
 * Gerencia registro, login, refresh token e logout.
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints de autenticação e autorização")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    /**
     * POST /api/auth/register
     * Registra um novo usuário na aplicação.
     */
    @PostMapping("/register")
    @Operation(summary = "Registrar novo usuário", description = "Cria uma nova conta de usuário")
    public ResponseEntity<ApiResponse<Object>> register(@RequestBody RegisterRequest request) {
        log.info("Requisição de registro para email: {}", request.getEmail());

        JwtAuthenticationResponse response = authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.builder()
                        .success(true)
                        .message("Usuário registrado com sucesso")
                        .data(response)
                        .build());
    }

    /**
     * POST /api/auth/login
     * Autentica um usuário e retorna tokens JWT.
     */
    @PostMapping("/login")
    @Operation(summary = "Realizar login", description = "Autentica usuário e retorna tokens JWT")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> login(@RequestBody LoginRequest request) {
        log.info("Requisição de login para email: {}", request.getEmail());

        JwtAuthenticationResponse response = authService.login(request);

        return ResponseEntity
                .ok(ApiResponse.<JwtAuthenticationResponse>builder()
                        .success(true)
                        .message("Login realizado com sucesso")
                        .data(response)
                        .build());
    }

    /**
     * POST /api/auth/refresh
     * Renova o access token usando um refresh token.
     */
    @PostMapping("/refresh")
    @Operation(summary = "Renovar token", description = "Renova o access token usando refresh token")
    public ResponseEntity<ApiResponse<JwtAuthenticationResponse>> refreshToken(
            @RequestBody RefreshTokenRequest request) {

        JwtAuthenticationResponse response = authService.refreshToken(request);

        return ResponseEntity
                .ok(ApiResponse.<JwtAuthenticationResponse>builder()
                        .success(true)
                        .message("Token renovado com sucesso")
                        .data(response)
                        .build());
    }

    /**
     * POST /api/auth/logout
     * Realiza logout revogando o refresh token.
     */
    @PostMapping("/logout")
    @Operation(summary = "Realizar logout", description = "Encerra a sessão do usuário")
    public ResponseEntity<ApiResponse<Object>> logout(
            @RequestBody RefreshTokenRequest request) {

        authService.logout(request.getRefreshToken());

        return ResponseEntity
                .ok(ApiResponse.builder()
                        .success(true)
                        .message("Logout realizado com sucesso")
                        .build());
    }

    /**
     * GET /api/auth/me
     * Obtém os dados do usuário autenticado.
     */
    @GetMapping("/me")
    @Operation(summary = "Obter dados do usuário", description = "Retorna os dados do usuário autenticado")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(Authentication authentication) {
        
        if (authentication == null || authentication.getPrincipal() == null) {
            return ResponseEntity.status(401).body(ApiResponse.<UserResponse>builder()
                    .success(false)
                    .message("Usuário não autenticado")
                    .build());
        }
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        var user = userService.getUserById(userPrincipal.getId());
        UserResponse response = userService.convertToResponse(user);

        return ResponseEntity
                .ok(ApiResponse.<UserResponse>builder()
                        .success(true)
                        .message("Dados do usuário obtidos com sucesso")
                        .data(response)
                        .build());
    }

}
