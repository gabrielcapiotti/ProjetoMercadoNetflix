# 🛠️ GUIA TÉCNICO DE ARQUITETURA - Netflix Mercados

**Versão:** 1.0  
**Data:** 30/01/2026

---

## 📚 Índice

1. [Arquitetura em Camadas](#arquitetura-em-camadas)
2. [Padrões de Design](#padrões-de-design)
3. [Fluxo de Dados](#fluxo-de-dados)
4. [Segurança](#segurança)
5. [Tratamento de Exceções](#tratamento-de-exceções)
6. [Integração Frontend/Backend](#integração-frontendbackend)
7. [Performance e Otimizações](#performance-e-otimizações)

---

# Arquitetura em Camadas

A aplicação segue o padrão **MVC** com **3 camadas principais**:

```
┌────────────────────────────────────────────────────┐
│                  Camada Apresentação                │
│  (Controllers, DTOs, Validações de Input)          │
└────────────────┬─────────────────────────────────┘
                 │ HTTP Request/Response
┌────────────────▼─────────────────────────────────┐
│              Camada de Negócio                     │
│  (Services, Validators, Converters)              │
└────────────────┬─────────────────────────────────┘
                 │ Operações em Entidades
┌────────────────▼─────────────────────────────────┐
│          Camada de Persistência                    │
│  (Repositories, Entities, JPA)                    │
└────────────────┬─────────────────────────────────┘
                 │ SQL
┌────────────────▼─────────────────────────────────┐
│              Database (H2)                         │
│         (Dados Persistentes)                       │
└────────────────────────────────────────────────────┘
```

## Detalhamento de Cada Camada

### 1️⃣ Camada Apresentação (Controllers)

**Responsabilidades:**
- Receber requisições HTTP
- Validar dados de entrada
- Chamar serviços
- Formatar respostas HTTP
- Documentar com Swagger

**Estrutura Típica:**
```java
@RestController
@RequestMapping("/api/recurso")
@RequiredArgsConstructor
@Tag(name = "Recurso", description = "Endpoints do recurso")
public class RecursoController {
    
    private final RecursoService service;
    
    @GetMapping
    @Operation(summary = "Listar")
    public ResponseEntity<ApiResponse<Page<RecursoResponse>>> listar(Pageable pageable) {
        // 1. Log de entrada
        log.info("GET /api/recurso");
        
        // 2. Chamar serviço
        Page<RecursoResponse> data = service.listar(pageable);
        
        // 3. Formatar resposta
        return ResponseEntity.ok(
            ApiResponse.<Page<RecursoResponse>>builder()
                .success(true)
                .message("Listado com sucesso")
                .data(data)
                .timestamp(LocalDateTime.now().toString())
                .build()
        );
    }
}
```

**DTOs (Data Transfer Objects):**
```java
// Request DTO
@Data
@Valid  // Habilita validações automáticas
public class CreateRecursoRequest {
    @NotBlank(message = "Nome obrigatório")
    @Size(min = 3, max = 100)
    private String nome;
    
    @Email(message = "Email inválido")
    private String email;
}

// Response DTO
@Data
@Builder
public class RecursoResponse {
    private Long id;
    private String nome;
    private String email;
    private LocalDateTime criadoEm;
}
```

---

### 2️⃣ Camada de Negócio (Services)

**Responsabilidades:**
- Lógica de negócio
- Validações complexas
- Transações
- Orquestração de operações
- Logging detalhado

**Estrutura Típica:**
```java
@Service
@RequiredArgsConstructor
@Transactional  // Habilita transações
@Slf4j
public class RecursoService {
    
    private final RecursoRepository repository;
    private final RecursoValidator validator;
    private final RecursoConverter converter;
    
    public RecursoResponse criar(CreateRecursoRequest request, Long userId) {
        log.info("Criando recurso para usuário: {}", userId);
        
        // 1. Validar
        validator.validarCriacao(request);
        
        // 2. Verificar duplicatas
        if (repository.existsByNomeAndUserId(request.getNome(), userId)) {
            throw new BusinessException("Recurso com este nome já existe");
        }
        
        // 3. Criar entidade
        Recurso recurso = Recurso.builder()
            .nome(request.getNome())
            .email(request.getEmail())
            .userId(userId)
            .ativo(true)
            .build();
        
        // 4. Salvar (transação automática)
        Recurso saved = repository.save(recurso);
        
        // 5. Log de sucesso
        log.info("Recurso criado com id: {}", saved.getId());
        
        // 6. Converter e retornar
        return converter.toResponse(saved);
    }
    
    @Transactional(readOnly = true)  // Otimiza queries read-only
    public Page<RecursoResponse> listar(Pageable pageable) {
        log.debug("Listando recursos - página: {}", pageable.getPageNumber());
        
        Page<Recurso> page = repository.findAllByAtivo(true, pageable);
        return page.map(converter::toResponse);
    }
}
```

**Validators:**
```java
@Component
@RequiredArgsConstructor
public class RecursoValidator {
    
    private final RecursoRepository repository;
    
    public void validarCriacao(CreateRecursoRequest request) {
        if (request.getNome().length() < 3) {
            throw new ValidationException("Nome muito curto");
        }
        
        if (!isValidEmail(request.getEmail())) {
            throw new ValidationException("Email inválido");
        }
    }
    
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
}
```

**Converters:**
```java
@Component
public class RecursoConverter {
    
    public RecursoResponse toResponse(Recurso entity) {
        if (entity == null) return null;
        
        return RecursoResponse.builder()
            .id(entity.getId())
            .nome(entity.getNome())
            .email(entity.getEmail())
            .criadoEm(entity.getCriadoEm())
            .build();
    }
    
    public Recurso toEntity(CreateRecursoRequest dto) {
        if (dto == null) return null;
        
        return Recurso.builder()
            .nome(dto.getNome())
            .email(dto.getEmail())
            .build();
    }
}
```

---

### 3️⃣ Camada de Persistência (Repositories)

**Responsabilidades:**
- Queries ao banco de dados
- Operações CRUD
- Queries customizadas
- Índices de busca

**Estrutura Típica:**
```java
@Repository
public interface RecursoRepository extends JpaRepository<Recurso, Long> {
    
    // Query simples
    Optional<Recurso> findByIdAndAtivo(Long id, Boolean ativo);
    
    // Query by example
    List<Recurso> findByNomeContainingIgnoreCase(String nome);
    
    // Query paginada
    Page<Recurso> findAllByAtivo(Boolean ativo, Pageable pageable);
    
    // Query customizada com @Query
    @Query("SELECT r FROM Recurso r WHERE r.userId = :userId AND r.ativo = true")
    List<Recurso> findMeuRecurso(@Param("userId") Long userId);
    
    // Verificar existência
    boolean existsByNomeAndUserId(String nome, Long userId);
}
```

---

## Padrões de Design

### 1. **Builder Pattern**
Usado para construir objetos complexos:

```java
// Construindo resposta
return ApiResponse.<RecursoResponse>builder()
    .success(true)
    .message("Sucesso")
    .data(recurso)
    .timestamp(LocalDateTime.now().toString())
    .build();

// Construindo entidade
Recurso recurso = Recurso.builder()
    .nome("Test")
    .email("test@example.com")
    .ativo(true)
    .build();
```

### 2. **Repository Pattern**
Abstrai acesso aos dados:

```java
// Service não sabe como dados são persistidos
public RecursoResponse criar(CreateRecursoRequest request) {
    Recurso recurso = converter.toEntity(request);
    Recurso saved = repository.save(recurso);  // Genérico
    return converter.toResponse(saved);
}
```

### 3. **Service Locator Pattern**
Injeção de dependências com @RequiredArgsConstructor:

```java
@Service
@RequiredArgsConstructor  // Cria construtor com todas as dependências
public class RecursoService {
    private final RecursoRepository repository;
    private final RecursoValidator validator;
    private final RecursoConverter converter;
    // Sem necessidade de @Autowired
}
```

### 4. **Factory Pattern**
Converters atuam como factories:

```java
// Converter é uma factory que cria DTOs a partir de entidades
RecursoResponse response = converter.toResponse(entity);
List<RecursoResponse> responses = entities
    .stream()
    .map(converter::toResponse)
    .collect(Collectors.toList());
```

---

# Fluxo de Dados

## Fluxo Completo: Criar Recurso

```
┌─────────────────────────────────────────────────────────────┐
│ 1. Cliente faz requisição HTTP                              │
│    POST /api/recurso                                        │
│    { "nome": "Test", "email": "test@example.com" }          │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. Controller recebe e valida (validação automática)         │
│    @Valid CreateRecursoRequest                              │
│    if (request.nome.length < 3) → 400 Bad Request           │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. Extrai userId do token JWT                               │
│    @AuthenticationPrincipal UserPrincipal principal          │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. Chama Service.criar()                                     │
│    RecursoService.criar(request, userId)                    │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 5. Valida com Validator                                      │
│    validator.validarCriacao(request)                        │
│    if (invalido) → throw ValidationException                │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 6. Verifica duplicatas com Repository                        │
│    if (repository.exists(...)) → throw BusinessException    │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 7. Converte DTO para Entity com Converter                    │
│    Recurso entity = converter.toEntity(request)             │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 8. Salva no banco (transação automática)                     │
│    Recurso saved = repository.save(entity)                  │
│    BEGIN TRANSACTION                                        │
│    INSERT INTO Recurso (nome, email, userId, ativo) VALUES  │
│    COMMIT TRANSACTION                                       │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 9. Converte Entity para Response com Converter               │
│    RecursoResponse response = converter.toResponse(saved)   │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 10. Formata resposta com ApiResponse                         │
│     return ResponseEntity.status(201).body(ApiResponse...)   │
└────┬────────────────────────────────────────────────────────┘
     │
     ▼
┌─────────────────────────────────────────────────────────────┐
│ 11. Cliente recebe JSON com status 201 Created              │
│     {                                                       │
│       "success": true,                                      │
│       "message": "Recurso criado com sucesso",              │
│       "data": { "id": 1, "nome": "Test", ... }              │
│     }                                                       │
└─────────────────────────────────────────────────────────────┘
```

---

# Segurança

## 1. Autenticação JWT

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        
        // 1. Extrair token do header Authorization
        String token = extractToken(request);
        
        // 2. Validar token
        if (token != null && jwtTokenProvider.validateToken(token)) {
            // 3. Extrair claims do token
            Long userId = jwtTokenProvider.getUserIdFromToken(token);
            String email = jwtTokenProvider.getEmailFromToken(token);
            List<String> roles = jwtTokenProvider.getRolesFromToken(token);
            
            // 4. Criar UserPrincipal
            UserPrincipal userPrincipal = new UserPrincipal(userId, email, roles);
            
            // 5. Criar Authentication
            UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                    userPrincipal, null, userPrincipal.getAuthorities()
                );
            
            // 6. Colocar no SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        
        filterChain.doFilter(request, response);
    }
}
```

## 2. Autorização com Roles

```java
@Component
@RequiredArgsConstructor
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(...)  // CORS para browser
            .csrf(csrf -> csrf.disable())  // Desabilita CSRF (stateless)
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)  // Sem sessões
            )
            .authorizeHttpRequests(authz -> authz
                // Públicos
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/api/mercados").permitAll()
                
                // Requerem autenticação
                .requestMatchers("/api/favoritos/**").authenticated()
                .requestMatchers("/api/avaliacoes/criar").authenticated()
                
                // Requerem role específico
                .requestMatchers("/api/mercados/aprovar").hasRole("ADMIN")
                .requestMatchers("/api/promocoes/criar").hasRole("ADMIN")
                
                // Tudo mais requer autenticação
                .anyRequest().authenticated()
            )
            .addFilterBefore(
                jwtAuthenticationFilter(),
                UsernamePasswordAuthenticationFilter.class
            );
        
        return http.build();
    }
}
```

## 3. Proteção de Senha

```java
@Component
public class PasswordService {
    
    private static final int BCRYPT_ROUNDS = 10;
    
    public String encode(String password) {
        // BCrypt hash com salt aleatório
        return new BCryptPasswordEncoder(BCRYPT_ROUNDS).encode(password);
    }
    
    public boolean matches(String rawPassword, String encodedPassword) {
        // Compara password com hash
        return new BCryptPasswordEncoder().matches(rawPassword, encodedPassword);
    }
}
```

---

# Tratamento de Exceções

## Exceções Customizadas

```java
// Classe base
public abstract class BaseException extends RuntimeException {
    private final String errorCode;
    private final HttpStatus httpStatus;
    
    public BaseException(String message, String errorCode, HttpStatus httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
}

// Exceções específicas
public class ResourceNotFoundException extends BaseException {
    public ResourceNotFoundException(String resource, Long id) {
        super(
            String.format("%s com ID %d não encontrado", resource, id),
            "RESOURCE_NOT_FOUND",
            HttpStatus.NOT_FOUND
        );
    }
}

public class ValidationException extends BaseException {
    public ValidationException(String message) {
        super(message, "VALIDATION_ERROR", HttpStatus.BAD_REQUEST);
    }
}

public class UnauthorizedException extends BaseException {
    public UnauthorizedException(String message) {
        super(message, "UNAUTHORIZED", HttpStatus.FORBIDDEN);
    }
}
```

## Global Exception Handler

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFound(
        ResourceNotFoundException ex
    ) {
        log.warn("Recurso não encontrado: {}", ex.getMessage());
        
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.builder()
                .success(false)
                .message(ex.getMessage())
                .errorCode("RESOURCE_NOT_FOUND")
                .timestamp(LocalDateTime.now().toString())
                .build());
    }
    
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ApiResponse<?>> handleValidation(
        ValidationException ex
    ) {
        log.warn("Erro de validação: {}", ex.getMessage());
        
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiResponse.builder()
                .success(false)
                .message(ex.getMessage())
                .errorCode("VALIDATION_ERROR")
                .timestamp(LocalDateTime.now().toString())
                .build());
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGenericException(
        Exception ex
    ) {
        log.error("Erro não esperado", ex);
        
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.builder()
                .success(false)
                .message("Erro interno do servidor")
                .errorCode("INTERNAL_ERROR")
                .timestamp(LocalDateTime.now().toString())
                .build());
    }
}
```

---

# Integração Frontend/Backend

## API Client (Frontend - Axios)

```typescript
// src/services/api.ts
import axios from 'axios';

const API_URL = import.meta.env.VITE_API_URL as string;

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Interceptor para adicionar token
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Interceptor para renovar token
api.interceptors.response.use(
  response => response,
  async error => {
    if (error.response?.status === 401) {
      const refreshToken = localStorage.getItem('refreshToken');
      
      try {
        const response = await axios.post(
          `${API_URL}/auth/refresh`,
          { refreshToken }
        );
        
        localStorage.setItem('accessToken', response.data.data.accessToken);
        
        // Retry original request
        return api(error.config);
      } catch {
        localStorage.removeItem('accessToken');
        localStorage.removeItem('refreshToken');
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default api;
```

## Chamadas de API

```typescript
// Criar recurso
async function criarRecurso(data: CreateRecursoRequest) {
  try {
    const response = await api.post('/recursos', data);
    return response.data.data;  // Extrai data da resposta
  } catch (error) {
    if (error instanceof AxiosError) {
      throw new Error(error.response?.data?.message || 'Erro ao criar');
    }
    throw error;
  }
}

// Listar recursos
async function listarRecursos(page: number, size: number) {
  const response = await api.get('/recursos', {
    params: { page, size }
  });
  return response.data.data;
}

// Atualizar recurso
async function atualizarRecurso(id: number, data: UpdateRecursoRequest) {
  const response = await api.put(`/recursos/${id}`, data);
  return response.data.data;
}

// Deletar recurso
async function deletarRecurso(id: number) {
  await api.delete(`/recursos/${id}`);
}
```

---

# Performance e Otimizações

## 1. Paginação

```java
// Controller
@GetMapping
public ResponseEntity<ApiResponse<Page<RecursoResponse>>> listar(
    @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC)
    Pageable pageable
) {
    Page<Recurso> page = service.listar(pageable);
    return ResponseEntity.ok(...);
}

// Frontend
const [page, setPage] = useState(0);
const [data, setData] = useState<Recurso[]>([]);

async function loadMore() {
  const newData = await api.get('/recursos', {
    params: { page: page + 1, size: 20 }
  });
  setData([...data, ...newData.data.data.content]);
  setPage(page + 1);
}
```

## 2. N+1 Query Problem

```java
// ❌ Ruim - N+1 queries
List<Mercado> mercados = repository.findAll();  // 1 query
for (Mercado m : mercados) {
    System.out.println(m.getAvaliacoes());  // N queries!
}

// ✅ Bom - Eager loading com fetch join
@Query("SELECT m FROM Mercado m LEFT JOIN FETCH m.avaliacoes WHERE m.aprovado = true")
List<Mercado> findAllApprovedWithAvaliacoes();
```

## 3. Índices no Banco

```java
@Entity
@Table(name = "recursos", indexes = {
    @Index(name = "idx_usuario_id", columnList = "usuario_id"),
    @Index(name = "idx_nome", columnList = "nome"),
    @Index(name = "idx_ativo", columnList = "ativo")
})
public class Recurso {
    // ...
}
```

## 4. Caching

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class RecursoService {
    
    private final RecursoRepository repository;
    private final CacheManager cacheManager;
    
    @Cacheable("recursos")  // Cache automático
    public Recurso getById(Long id) {
        log.info("Buscando recurso {} (não foi cacheado)", id);
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Recurso", id));
    }
    
    @CacheEvict("recursos")  // Invalida cache ao salvar
    public Recurso save(Recurso recurso) {
        return repository.save(recurso);
    }
}
```

---

**Fim do Guia Técnico**
