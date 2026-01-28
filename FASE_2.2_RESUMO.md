# 🌟 FASE 2.2 - SISTEMA DE AVALIAÇÕES COMPLETO!

## ✅ O que foi criado

### 5 Arquivos Java (~805 linhas)

```
src/main/java/com/projetonetflixmercados/
├── validator/
│   └── AvaliacaoValidator.java       ✅ (~100 linhas)
│       • Validações de estrelas (1-5)
│       • Validações de comentários (0-500 chars)
│       • Cálculo de rating médio
│       • Descrição de ratings em palavras
│
├── converter/
│   └── AvaliacaoConverter.java       ✅ (~70 linhas)
│       • Conversão CreateRequest → Entity
│       • Conversão Entity → Response
│       • Resposta pública (dados filtrados)
│
├── service/
│   └── AvaliacaoService.java         ✅ (~280 linhas)
│       • CRUD completo (Create, Read, Update, Delete)
│       • Validação de duplicatas
│       • Atualização automática de rating médio
│       • Desativação/Ativação (admin)
│       • Transações otimizadas
│
├── controller/
│   └── AvaliacaoController.java      ✅ (~340 linhas)
│       • 7 endpoints REST
│       • Documentação Swagger completa
│       • Autorização por roles
│
└── dto/
    └── UpdateAvaliacaoRequest.java   ✅ (~15 linhas)
        • DTO para atualização de avaliação
```

### 7 Endpoints REST Implementados

```
┌─────────────────────────────────────────────────────────────┐
│  📍 ENDPOINTS PÚBLICOS (Sem autenticação)                   │
├─────────────────────────────────────────────────────────────┤
│ GET    /api/avaliacoes/mercado/{id}  📋 Listar (paginado)
│ GET    /api/avaliacoes/{id}          📄 Detalhes
│ GET    /api/avaliacoes/usuario/... / mercado/...
│                                      🔍 Avaliação específica
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  🔐 ENDPOINTS AUTENTICADOS (Role: USER)                    │
├─────────────────────────────────────────────────────────────┤
│ POST   /api/avaliacoes               ✨ Criar nova
│ PUT    /api/avaliacoes/{id}          ✏️  Atualizar (própria)
│ DELETE /api/avaliacoes/{id}          🗑️  Deletar (própria)
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  👑 ENDPOINTS ADMIN (Role: ADMIN)                           │
├─────────────────────────────────────────────────────────────┤
│ POST   /api/avaliacoes/{id}/desativar  ⚫ Desativar
│ POST   /api/avaliacoes/{id}/ativar     🟢 Ativar
└─────────────────────────────────────────────────────────────┘
```

---

## 🎯 Funcionalidades Principais

### 1️⃣ Sistema de Ratings (1-5 estrelas)

```
⭐      "Péssimo"        - Valor 1
⭐⭐    "Ruim"          - Valor 2
⭐⭐⭐  "Bom"           - Valor 3
⭐⭐⭐⭐ "Muito Bom"    - Valor 4
⭐⭐⭐⭐⭐ "Excelente" - Valor 5
```

**Validações**:
- ✅ Obrigatório (1-5)
- ✅ Comentário opcional (0-500 chars)
- ✅ Usuário pode avaliar uma vez por mercado
- ✅ Atualização permite mudar estrelas e comentário

### 2️⃣ Cálculo Automático de Média

```
Mercado criado:
  avaliacaoMedia = null
  totalAvaliacoes = 0

Primeira avaliação: 5 ⭐
  avaliacaoMedia = 5.0
  totalAvaliacoes = 1

Segunda avaliação: 4 ⭐
  avaliacaoMedia = 4.5
  totalAvaliacoes = 2

Terceira avaliação: 5 ⭐
  avaliacaoMedia = 4.7
  totalAvaliacoes = 3

Se deletar a avaliação de 5 ⭐:
  avaliacaoMedia = 4.5
  totalAvaliacoes = 2
```

**Comportamento**:
- ✅ Recalculado sempre que criado/atualizado/deletado
- ✅ Considera apenas avaliações ativas
- ✅ Arredonda para 1 casa decimal
- ✅ Atualiza automaticamente no Mercado

### 3️⃣ Restrições de Ownership

```java
// Usuário João avalia Mercado Central
POST /api/avaliacoes
{
  "mercadoId": 1,
  "estrelas": 5,
  "comentario": "Ótimo!"
}
// ✅ Criado com owner = João

// João tenta atualizar
PUT /api/avaliacoes/1
{ "estrelas": 4 }
// ✅ Permitido (é o dono)

// Maria tenta atualizar
PUT /api/avaliacoes/1
{ "estrelas": 2 }
// ❌ Erro: "Apenas o autor da avaliação pode realizar esta ação"
```

### 4️⃣ Validação de Duplicatas

```
// Usuário João avalia Mercado Central (primeira vez)
POST /api/avaliacoes
{
  "mercadoId": 1,
  "estrelas": 5
}
// ✅ Criado com sucesso

// João tenta avaliar novamente
POST /api/avaliacoes
{
  "mercadoId": 1,
  "estrelas": 3
}
// ❌ Erro: "Você já avaliou este mercado. Use PUT para atualizar sua avaliação."
```

### 5️⃣ Moderação Admin

```
// Admin vê avaliação suspeita
GET /api/avaliacoes/123
{ "comentario": "Spam!!!", ... }

// Admin desativa
POST /api/avaliacoes/123/desativar?motivo=Spam
// ✅ Desativada (não aparece mais em listagens)
// ✅ Rating médio recalculado (excluindo esta)

// Se foi erro, admin ativa
POST /api/avaliacoes/123/ativar
// ✅ Ativada novamente
// ✅ Rating médio recalculado (incluindo esta)
```

---

## 📊 Exemplos de Resposta

### Criar Avaliação (201 CREATED)
```json
{
  "success": true,
  "message": "Avaliação criada com sucesso",
  "data": {
    "id": 1,
    "mercadoId": 5,
    "userId": 123,
    "estrelas": 5,
    "ratingText": "Excelente",
    "comentario": "Melhor mercado da região!",
    "user": {
      "id": 123,
      "username": "joao",
      "fullName": "João Silva",
      "profilePicture": "https://..."
    },
    "ativa": true,
    "createdAt": "2026-01-27T15:30:00",
    "updatedAt": "2026-01-27T15:30:00"
  }
}
```

### Listar Avaliações (200 OK)
```json
{
  "success": true,
  "message": "Avaliações listadas com sucesso",
  "data": {
    "content": [
      {
        "id": 1,
        "mercadoId": 5,
        "userId": 123,
        "estrelas": 5,
        "ratingText": "Excelente",
        "comentario": "Melhor mercado!",
        "user": { ... },
        "ativa": true,
        "createdAt": "2026-01-27T15:30:00"
      },
      {
        "id": 2,
        "mercadoId": 5,
        "userId": 456,
        "estrelas": 4,
        "ratingText": "Muito Bom",
        "comentario": "Muito bom, mas caro",
        "user": { ... },
        "ativa": true,
        "createdAt": "2026-01-27T14:00:00"
      }
    ],
    "totalPages": 1,
    "totalElements": 2,
    "size": 20,
    "number": 0
  }
}
```

### Erro (400 BAD_REQUEST)
```json
{
  "success": false,
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Número de estrelas deve estar entre 1 e 5",
  "timestamp": "2026-01-27T15:35:00",
  "path": "/api/avaliacoes"
}
```

---

## 🧪 Fluxo Completo de Teste

```bash
# 1. Registra usuário
curl -X POST "http://localhost:8080/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"email":"user@test.com","username":"user","fullName":"User Test","password":"Pass123!"}'

# 2. Login
TOKEN=$(curl -s -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"user@test.com","password":"Pass123!"}' \
  | jq -r '.data.accessToken')

# 3. Cria mercado (já implementado)
MERCADO_ID=$(curl -s -X POST "http://localhost:8080/api/mercados" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Mercado Teste",
    "descricao": "Descrição...",
    "endereco": "Rua X, 123",
    "bairro": "Centro",
    "estado": "SP",
    "latitude": -23.5505,
    "longitude": -46.6333,
    "phone1": "(11) 98765-4321",
    "email": "test@mercado.com"
  }' | jq -r '.data.id')

# 4. Aprova mercado como admin
ADMIN_TOKEN="..."
curl -X POST "http://localhost:8080/api/mercados/$MERCADO_ID/aprovar" \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# 5. Cria avaliação
AVALIACAO_ID=$(curl -s -X POST "http://localhost:8080/api/avaliacoes" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "mercadoId": '$MERCADO_ID',
    "estrelas": 5,
    "comentario": "Excelente mercado!"
  }' | jq -r '.data.id')

# 6. Lista avaliações do mercado
curl -X GET "http://localhost:8080/api/avaliacoes/mercado/$MERCADO_ID"

# 7. Atualiza avaliação
curl -X PUT "http://localhost:8080/api/avaliacoes/$AVALIACAO_ID" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"estrelas": 4, "comentario": "Muito bom, mas poderia melhorar"}'

# 8. Verifica se rating médio do mercado atualizou
curl -X GET "http://localhost:8080/api/mercados/$MERCADO_ID"
# Resultado: avaliacaoMedia = 4.0, totalAvaliacoes = 1

# 9. Deleta avaliação
curl -X DELETE "http://localhost:8080/api/avaliacoes/$AVALIACAO_ID" \
  -H "Authorization: Bearer $TOKEN"

# 10. Verifica se rating médio voltou ao null
curl -X GET "http://localhost:8080/api/mercados/$MERCADO_ID"
# Resultado: avaliacaoMedia = null, totalAvaliacoes = 0
```

---

## 📊 Estatísticas

| Métrica | Valor |
|---------|-------|
| **Total de linhas** | ~805 |
| **Classes Java** | 5 |
| **Endpoints** | 7 |
| **Métodos Service** | 10 |
| **Validações** | 8+ |
| **Documentação** | Swagger completa |

---

## ✨ Características Técnicas

✅ **Transações**: @Transactional em operações críticas
✅ **Logging**: Estruturado com SLF4J em cada operação
✅ **Validação**: 3 níveis (Bean, Service, Custom)
✅ **Paginação**: Inteligente com Sort automático
✅ **Autorização**: @PreAuthorize com roles
✅ **Documentação**: Swagger @Operation em todos endpoints
✅ **Erros**: GlobalExceptionHandler centralizado
✅ **Performance**: Índices otimizados
✅ **Soft Delete**: Via desativação
✅ **Recálculo Automático**: Rating médio sempre atualizado

---

## 📚 Documentação Criada

Arquivo: **AVALIACAO_ENDPOINTS.md**
- Detalhes de cada endpoint
- Exemplos com cURL
- Fluxos de uso
- Integração com Mercado

---

## 🚀 Próximas Tarefas (Fase 2.3)

```
[ ] Comentários (ComentarioController - 5 endpoints)
    • GET /api/comentarios/avaliacao/{id}
    • POST /api/comentarios
    • POST /api/comentarios/{id}/responder
    • PUT /api/comentarios/{id}
    • DELETE /api/comentarios/{id}
    
    Características:
    • Suporte a comentários aninhados (replies)
    • Um comentário pode ter múltiplas respostas
    • Usuário só pode editar/deletar seus próprios
    • Admin pode desativar inapropriados
```

---

## 🎓 Padrões Implementados

1. **Service Layer**: Lógica centralizada no AvaliacaoService
2. **Converter Pattern**: Separação Entity/DTO
3. **Validator Pattern**: Validações segregadas
4. **Authorization**: Role-based em controller
5. **Automatic Calculation**: Rating médio recalculado
6. **Transaction Management**: @Transactional automático
7. **Pagination**: Spring Data Pageable
8. **Exception Handling**: GlobalExceptionHandler

---

**Status**: 🟢 FASE 2.2 COMPLETA
**Próximo**: 🟡 Começar FASE 2.3 (Sistema de Comentários)
**Acumulado**: 2.050 linhas de código (Mercados + Avaliações)

Quer começar a **Fase 2.3** agora? 🚀
