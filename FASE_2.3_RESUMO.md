# 📝 FASE 2.3 - SISTEMA DE COMENTÁRIOS (Resumo)

**Status:** ✅ COMPLETO
**Data:** 2024
**Arquivos Criados:** 6
**Linhas de Código:** ~1,070

---

## 📂 Estrutura de Arquivos

```
src/main/java/com/projetonetflixmercados/
├── controller/
│   └── ComentarioController.java          (~320 linhas)
├── service/
│   └── ComentarioService.java             (~300 linhas)
├── converter/
│   └── ComentarioConverter.java           (~70 linhas - fase anterior)
├── validator/
│   └── ComentarioValidator.java           (~80 linhas - fase anterior)
├── dto/
│   ├── CreateComentarioRequest.java       (existente)
│   ├── UpdateComentarioRequest.java       (~15 linhas)
│   └── ComentarioResponse.java            (existente)
└── repository/
    └── ComentarioRepository.java          (~40 linhas - atualizado)

Documentação/
├── COMENTARIO_ENDPOINTS.md                (~400 linhas)
└── FASE_2.3_RESUMO.md                     (este arquivo)
```

---

## 🎯 Funcionalidades Implementadas

### 1. **CRUD Completo**
- ✅ Create: Criar comentários e replies
- ✅ Read: Listar comentários e respostas
- ✅ Update: Editar comentários (proprietário)
- ✅ Delete: Deletar comentários (proprietário, em cascata)

### 2. **Estrutura Hierárquica (Replies)**
- ✅ Suporte a replies (respostas) aninhadas
- ✅ Limite de 10 níveis de profundidade
- ✅ Contador automático de respostas
- ✅ Carregamento recursivo de árvore de comentários

### 3. **Controle de Acesso**
- ✅ Apenas proprietário pode editar/deletar próprio comentário
- ✅ Admin pode moderar (desativar/ativar)
- ✅ Soft delete (comentários mantidos para auditoria)
- ✅ Endpoints públicos para leitura

### 4. **Validações**
- ✅ Texto: 2-1000 caracteres
- ✅ Comentário pai deve estar ativo
- ✅ Comentário pai deve estar na mesma avaliação
- ✅ Nível máximo de aninhamento (10)

### 5. **Endpoints REST**
- ✅ 8 endpoints total (3 públicos, 3 privados, 2 admin)
- ✅ Paginação para comentários raízes
- ✅ Documentação Swagger/OpenAPI
- ✅ Tratamento de erros consistente

---

## 📡 Endpoints Implementados

### 🔓 Públicos (Sem Autenticação)
```
GET  /api/comentarios/avaliacao/{avaliacaoId}     - Listar comentários (paginado)
GET  /api/comentarios/{id}                         - Obter detalhes
GET  /api/comentarios/{id}/respostas               - Listar replies
```

### 🔐 Autenticados (USER)
```
POST   /api/comentarios                             - Criar comentário/reply
PUT    /api/comentarios/{id}                        - Atualizar comentário
DELETE /api/comentarios/{id}                        - Deletar comentário
```

### 👨‍💼 Administrativos (ADMIN)
```
POST /api/comentarios/{id}/desativar   - Desativar (moderar)
POST /api/comentarios/{id}/ativar      - Ativar
```

---

## 💾 Estrutura de Dados

### Entidade Comentario (Entity)
```java
@Entity
@Table(name = "comentarios")
public class Comentario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "avaliacao_id")
    private Avaliacao avaliacao;           // Avaliação comentada
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;                     // Autor do comentário
    
    @Lob
    @Column(columnDefinition = "TEXT")
    private String texto;                  // Conteúdo (2-1000 chars)
    
    @Column(nullable = false)
    private Boolean ativo = true;          // Soft delete flag
    
    @ManyToOne
    @JoinColumn(name = "comentario_pai_id")
    private Comentario comentarioPai;      // Comentário pai (para replies)
    
    @OneToMany(mappedBy = "comentarioPai", cascade = CascadeType.ALL)
    private List<Comentario> respostas;    // Replies para este comentário
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

### Response DTO (ComentarioResponse)
```json
{
  "id": 1,                    // ID único
  "avaliacaoId": 5,           // Avaliação comentada
  "userId": 3,                // ID do autor
  "texto": "Muito bom...",    // Conteúdo
  "user": { ... },            // Dados públicos do autor
  "ativo": true,              // Se está ativo
  "comentarioPaiId": null,    // ID da resposta pai (null se raiz)
  "totalRespostas": 2,        // Número de respostas diretas
  "createdAt": "2024-01-20T14:22:30",
  "updatedAt": "2024-01-20T14:22:30"
}
```

---

## 🔄 Fluxos de Exemplo

### Fluxo 1: Criar Comentário Raiz
```
1. User A faz POST /api/comentarios
2. Body: { avaliacaoId: 5, texto: "Excelente!" }
3. Service valida texto
4. Service cria novo Comentario com comentarioPaiId = null
5. Response retorna comentário com totalRespostas = 0
```

### Fluxo 2: Criar Reply (Resposta)
```
1. User B faz POST /api/comentarios
2. Body: { avaliacaoId: 5, comentarioPaiId: 1, texto: "Concordo!" }
3. Service valida comentário pai existe e está ativo
4. Service valida nível de aninhamento
5. Service cria novo Comentario com comentarioPaiId = 1
6. Response retorna comentário aninhado
```

### Fluxo 3: Listar Estrutura de Comentários
```
1. Client faz GET /api/comentarios/avaliacao/5
2. Service retorna página de comentários raízes (paginado)
3. Para cada comentário, Client pode fazer GET /api/comentarios/{id}/respostas
4. Service retorna lista de replies para aquele comentário
5. Cliente renderiza estrutura em árvore
```

### Fluxo 4: Editar Comentário
```
1. User A (proprietário) faz PUT /api/comentarios/1
2. Body: { texto: "Novo texto!" }
3. Service valida proprietário
4. Service atualiza texto e updatedAt
5. Response retorna comentário atualizado
```

### Fluxo 5: Moderar Comentário (Admin)
```
1. Admin faz POST /api/comentarios/1/desativar?motivo=Spam
2. Service marca ativo = false
3. Admin vê comentário ainda (porque é admin)
4. Usuários normais não veem (query filtra ativo = true)
5. Admin pode fazer POST /api/comentarios/1/ativar para desfazer
```

---

## 🏗️ Camadas de Implementação

### 1. **Controller (ComentarioController.java)**
- Recebe requisições HTTP
- Valida autorização (@PreAuthorize)
- Delega para service
- Retorna responses com status HTTP apropriado
- Documentação Swagger automática

### 2. **Service (ComentarioService.java)**
- Lógica de negócio completa
- Validações via ComentarioValidator
- Transações (@Transactional)
- Operações em cascata (deletar replies)
- Logging detalhado
- Tratamento de exceções

### 3. **Converter (ComentarioConverter.java)**
- Transforma Entity → DTO
- Transforma DTO → Entity
- Constrói UserResponse com dados públicos
- Calcula totalRespostas automaticamente

### 4. **Validator (ComentarioValidator.java)**
- Validação de texto (length)
- Validação de nível de aninhamento
- Validação de proprietário
- Cálculo de profundidade na árvore

### 5. **Repository (ComentarioRepository.java)**
- 8 métodos de consulta
- Busca paginada de raízes
- Busca de replies
- Contagem de comentários

---

## 📊 Métricas

| Métrica | Valor |
|---------|-------|
| Total de Arquivos | 6 |
| Total de Linhas de Código | ~1,070 |
| Endpoints Implementados | 8 |
| Métodos de Service | 11 |
| Métodos de Controller | 8 |
| Métodos de Repository | 8 |
| Métodos de Converter | 4 |
| Métodos de Validator | 8 |

---

## 🧪 Cenários de Teste

### Teste 1: Criar Comentário Simples
```bash
# Criar comentário raiz
POST /api/comentarios
{
  "avaliacaoId": 1,
  "texto": "Muito bom!"
}
→ Status: 201
→ Campo totalRespostas: 0
```

### Teste 2: Criar Reply (Aninhamento)
```bash
# Criar reply ao comentário 1
POST /api/comentarios
{
  "avaliacaoId": 1,
  "comentarioPaiId": 1,
  "texto": "Concordo!"
}
→ Status: 201
→ Campo comentarioPaiId: 1
→ Comentário 1 agora tem totalRespostas: 1
```

### Teste 3: Limite de Aninhamento
```bash
# Criar comentário no nível 10 (máximo)
# Tentar criar nível 11 deve falhar
POST /api/comentarios
{
  "avaliacaoId": 1,
  "comentarioPaiId": 10,
  "texto": "Muito profundo"
}
→ Status: 422 UNPROCESSABLE ENTITY
→ Message: "Aninhamento máximo (10 níveis) atingido"
```

### Teste 4: Listar Respostas
```bash
GET /api/comentarios/1/respostas
→ Status: 200
→ Array de ComentarioResponse com comentarioPaiId = 1
→ Apenas replies diretas (não sub-respostas)
```

### Teste 5: Editar Propriedade
```bash
# User A cria comentário
POST /api/comentarios → id: 1, userId: 5
# User B tenta editar
PUT /api/comentarios/1
→ Status: 403 FORBIDDEN
→ Message: "Apenas proprietário pode atualizar"
```

### Teste 6: Moderar Comentário
```bash
# Admin desativa comentário
POST /api/comentarios/1/desativar?motivo=Spam
→ Status: 200
→ Campo ativo: false

# Usuário normal tenta acessar
GET /api/comentarios/1
→ Status: 404 NOT FOUND

# Admin consegue ver
GET /api/comentarios/1
→ Status: 200 (admin sempre vê)
```

### Teste 7: Paginação
```bash
GET /api/comentarios/avaliacao/1?page=0&size=5
→ Status: 200
→ content: [5 comentários raízes]
→ totalPages: N
→ totalElements: total de comentários
```

### Teste 8: Deletar em Cascata
```bash
# Comentário 1 tem 2 replies (2, 3)
# Comentário 2 tem 1 reply (4)
DELETE /api/comentarios/1
→ Status: 204 NO CONTENT
→ Deleta 1, 2, 3, 4 (cascata)
```

---

## 🔍 Queries SQL Geradas

### Buscar Comentários Raízes
```sql
SELECT * FROM comentarios
WHERE avaliacao_id = ? AND comentario_pai_id IS NULL AND ativo = true
ORDER BY created_at DESC
LIMIT ? OFFSET ?
```

### Buscar Replies
```sql
SELECT * FROM comentarios
WHERE comentario_pai_id = ? AND ativo = true
ORDER BY created_at ASC
```

### Contar Respostas
```sql
SELECT COUNT(*) FROM comentarios
WHERE comentario_pai_id = ? AND ativo = true
```

---

## 🛡️ Tratamento de Exceções

| Exceção | Status | Scenario |
|---------|--------|----------|
| ValidationException | 400 | Texto inválido, aninhamento máximo |
| ResourceNotFoundException | 404 | Comentário/Avaliação não existe |
| AccessDeniedException | 403 | Não é proprietário ou admin |
| DataAccessException | 500 | Erro de banco de dados |
| HttpMessageNotReadableException | 400 | JSON inválido |

---

## 🚀 Próximos Passos

1. **Fase 2.4:** Sistema de Favoritos
   - Marcar mercados como favoritos
   - Listar favoritos do usuário
   - Remover dos favoritos

2. **Fase 2.5:** Sistema de Notificações
   - Notificações em tempo real (WebSocket)
   - Histórico de notificações
   - Marcação como lida

3. **Fase 2.6:** Sistema de Promoções
   - CRUD de promoções
   - Filtros por mercado
   - Validação de data de validade

4. **Fase 2.7:** Sistema de Horários
   - Horários de funcionamento
   - Dias especiais (feriados, folgas)
   - Validação de horário de funcionamento

---

## ✅ Checklist de Conclusão

- ✅ ComentarioValidator.java - Validações completas
- ✅ ComentarioConverter.java - Conversões Entity ↔ DTO
- ✅ ComentarioService.java - Lógica de negócio e transações
- ✅ ComentarioController.java - 8 endpoints REST
- ✅ UpdateComentarioRequest.java - DTO para atualização
- ✅ ComentarioRepository.java - 8 métodos de query
- ✅ COMENTARIO_ENDPOINTS.md - Documentação de API
- ✅ FASE_2.3_RESUMO.md - Este documento

---

## 📖 Documentação Completa

Para documentação detalhada de todos os endpoints, exemplos cURL, e troubleshooting, consulte: [COMENTARIO_ENDPOINTS.md](./COMENTARIO_ENDPOINTS.md)

---

**Fase 2.3 Status: COMPLETO ✅**
**Próxima Fase: 2.4 - Favoritos**
