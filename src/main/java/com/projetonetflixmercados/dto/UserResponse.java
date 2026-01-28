package com.projetonetflixmercados.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para resposta de usuário.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserResponse {

    private Long id;

    private String email;

    private String username;

    private String fullName;

    private String phoneNumber;

    private String profilePicture;

    private String bio;

    private Boolean emailVerified;

    private Boolean twoFactorEnabled;

    private Boolean active;

    private LocalDateTime lastLoginAt;

    private LocalDateTime createdAt;

}
