package com.projetonetflixmercados.config;

import com.projetonetflixmercados.entity.Role;
import com.projetonetflixmercados.entity.User;
import com.projetonetflixmercados.repository.RoleRepository;
import com.projetonetflixmercados.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

/**
 * Inicializa dados padrão no banco de dados.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Criar roles
        if (roleRepository.count() == 0) {
            log.info("Criando roles padrão...");
            
            Role adminRole = Role.builder()
                    .name("ADMIN")
                    .description("Administrador do sistema")
                    .active(true)
                    .build();
            
            Role userRole = Role.builder()
                    .name("USER")
                    .description("Usuário padrão")
                    .active(true)
                    .build();
            
            adminRole = roleRepository.save(adminRole);
            userRole = roleRepository.save(userRole);
            
            log.info("Roles criadas com sucesso!");
            
            // Criar usuário admin
            if (userRepository.count() == 0) {
                log.info("Criando usuário admin...");
                
                User admin = User.builder()
                        .email("admin@mercados.com")
                        .username("admin")
                        .fullName("Administrador do Sistema")
                        .password(passwordEncoder.encode("admin123456"))
                        .phoneNumber("+55 11 99999-9999")
                        .emailVerified(true)
                        .active(true)
                        .deleted(false)
                        .deletedAt(null)
                        .twoFactorEnabled(false)
                        .build();
                
                admin.getRoles().add(adminRole);
                userRepository.save(admin);
                
                log.info("✅ Usuário admin criado com sucesso!");
                log.info("📧 Email: admin@mercados.com");
                log.info("🔑 Senha: admin123456");
            }
        }
    }
}
