package com.projetonetflixmercados.service;

import com.projetonetflixmercados.dto.RegisterRequest;
import com.projetonetflixmercados.dto.UserResponse;
import com.projetonetflixmercados.entity.Role;
import com.projetonetflixmercados.entity.User;
import com.projetonetflixmercados.exception.ResourceAlreadyExistsException;
import com.projetonetflixmercados.exception.ResourceNotFoundException;
import com.projetonetflixmercados.exception.ValidationException;
import com.projetonetflixmercados.repository.RoleRepository;
import com.projetonetflixmercados.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Serviço para gerenciamento de usuários.
 */
@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Cria um novo usuário a partir de uma requisição de registro.
     */
    public User createUser(RegisterRequest request) {
        // Validações
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new ValidationException("Senhas não coincidem");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResourceAlreadyExistsException("Já existe usuário com este email");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResourceAlreadyExistsException("Já existe usuário com este username");
        }

        // Obter role padrão (USER)
        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() -> new ResourceNotFoundException("Role 'USER' não encontrada"));

        // Criar novo usuário
        User user = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .fullName(request.getFullName())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .active(true)
                .emailVerified(false)
                .twoFactorEnabled(false)
                .lastLoginAt(LocalDateTime.now())
                .roles(new HashSet<>(Set.of(userRole)))
                .build();

        user = userRepository.save(user);

        log.info("Novo usuário criado: {} (ID: {})", user.getUsername(), user.getId());

        return user;
    }

    /**
     * Obtém um usuário pelo ID.
     */
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + userId));
    }

    /**
     * Obtém um usuário pelo email.
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com email: " + email));
    }

    /**
     * Atualiza a data do último login de um usuário.
     */
    public void updateLastLogin(Long userId) {
        User user = getUserById(userId);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        log.debug("Último login atualizado para usuário: {}", userId);
    }

    /**
     * Converte uma entidade User para UserResponse DTO.
     */
    public UserResponse convertToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .profilePicture(user.getProfilePicture())
                .bio(user.getBio())
                .emailVerified(user.getEmailVerified())
                .twoFactorEnabled(user.getTwoFactorEnabled())
                .active(user.getActive())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .build();
    }

}
