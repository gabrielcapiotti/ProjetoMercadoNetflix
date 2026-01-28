package com.projetonetflixmercados.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para resposta de autenticação JWT.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JwtAuthenticationResponse {

    private String accessToken;

    private String refreshToken;

    private Long expiresIn;

    private Long userId;

    private String email;

    private String username;

    private String fullName;

    @Builder.Default
    private String tokenType = "Bearer";

}
