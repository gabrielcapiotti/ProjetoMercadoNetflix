# 🌟 AVALIAÇÕES - Endpoints Implementados (Fase 2.2)

## Status: ✅ COMPLETO (7 endpoints)

---

## 📋 Endpoints Públicos (Sem autenticação)

### 1. GET /api/avaliacoes/mercado/{mercadoId}
**Lista avaliações de um mercado (paginado, apenas ativas)**
- **Status**: ✅ Implementado
- **Autenticação**: Não
- **Parâmetros**:
  - `mercadoId` (path): ID do mercado (required)
  - `page` (query): Número da página (padrão: 0)
  - `size` (query): Tamanho da página (padrão: 20, máx: 100)
- **Resposta**: `Page<AvaliacaoResponse>` ordenada por data decrescente
- **Exemplo**:
  ```bash
  curl -X GET "http://localhost:8080/api/avaliacoes/mercado/1?page=0&size=20"
  ```
- **Resposta**:
  ```json
  {
    "success": true,
    "message": "Avaliações listadas com sucesso",
    "data": {
      "content": [
        {
          "id": 1,
          "mercadoId": 1,
          "userId": 5,
          "estrelas": 5,
          "ratingText": "Excelente",
          "comentario": "Melhor mercado da região!",
          "user": {
            "id": 5,
            "username": "joao",
            "fullName": "João Silva",
            "profilePicture": "url..."
          },
          "ativa": true,
          "createdAt": "2026-01-27T10:30:00",
          "updatedAt": "2026-01-27T10:30:00"
        }
      ],
      "totalPages": 5,
      "totalElements": 100,
      "size": 20,
      "number": 0
    }
  }
  ```

### 2. GET /api/avaliacoes/{id}
**Obtém detalhes de uma avaliação**
- **Status**: ✅ Implementado
- **Autenticação**: Não
- **Parâmetros**:
  - `id` (path): ID da avaliação (required)
- **Resposta**: `AvaliacaoResponse`
- **Exemplo**:
  ```bash
  curl -X GET "http://localhost:8080/api/avaliacoes/1"
  ```

### 3. GET /api/avaliacoes/usuario/{userId}/mercado/{mercadoId}
**Obtém a avaliação de um usuário para um mercado específico**
- **Status**: ✅ Implementado
- **Autenticação**: Não
- **Parâmetros**:
  - `userId` (path): ID do usuário (required)
  - `mercadoId` (path): ID do mercado (required)
- **Resposta**: `AvaliacaoResponse`
- **Erro se não existe**: 404 "Você ainda não avaliou este mercado"
- **Exemplo**:
  ```bash
  curl -X GET "http://localhost:8080/api/avaliacoes/usuario/5/mercado/1"
  ```

---

## 🔐 Endpoints Autenticados (Usuário)

### 4. POST /api/avaliacoes
**Cria nova avaliação**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Papel Requerido**: USER, ADMIN
- **Body**: `CreateAvaliacaoRequest`
- **Resposta**: `AvaliacaoResponse` com status 201 CREATED
- **Validações**:
  - Estrelas: 1-5
  - Comentário: 0-500 caracteres
  - Usuário não pode avaliar o mesmo mercado duas vezes
- **Exemplo**:
  ```bash
  curl -X POST "http://localhost:8080/api/avaliacoes" \
    -H "Authorization: Bearer {token}" \
    -H "Content-Type: application/json" \
    -d '{
      "mercadoId": 1,
      "estrelas": 5,
      "comentario": "Melhor mercado da região! Produtos frescos e atendimento excelente."
    }'
  ```

### 5. PUT /api/avaliacoes/{id}
**Atualiza avaliação (apenas proprietário)**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Body**: `UpdateAvaliacaoRequest` (campos opcionais)
- **Resposta**: `AvaliacaoResponse`
- **Validação**: Usuário deve ser proprietário da avaliação
- **Comportamento**: Se mudar as estrelas, atualiza rating médio do mercado
- **Exemplo**:
  ```bash
  curl -X PUT "http://localhost:8080/api/avaliacoes/1" \
    -H "Authorization: Bearer {token}" \
    -H "Content-Type: application/json" \
    -d '{
      "estrelas": 4,
      "comentario": "Muito bom, mas poderia melhorar a variedade"
    }'
  ```

### 6. DELETE /api/avaliacoes/{id}
**Deleta avaliação (apenas proprietário)**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Resposta**: Mensagem de sucesso
- **Validação**: Usuário deve ser proprietário
- **Comportamento**: Atualiza rating médio do mercado automaticamente
- **Exemplo**:
  ```bash
  curl -X DELETE "http://localhost:8080/api/avaliacoes/1" \
    -H "Authorization: Bearer {token}"
  ```

---

## 👑 Endpoints Admin

### 7. POST /api/avaliacoes/{id}/desativar
**Desativa avaliação (não aparece em listagens)**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Papel Requerido**: ADMIN
- **Parâmetros**:
  - `motivo` (query): Motivo da desativação (opcional)
- **Resposta**: `AvaliacaoResponse`
- **Comportamento**: Atualiza rating médio do mercado
- **Exemplo**:
  ```bash
  curl -X POST "http://localhost:8080/api/avaliacoes/1/desativar?motivo=Conteúdo+inapropriado" \
    -H "Authorization: Bearer {token}"
  ```

### 8. POST /api/avaliacoes/{id}/ativar
**Ativa avaliação desativada**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Papel Requerido**: ADMIN
- **Resposta**: `AvaliacaoResponse`
- **Comportamento**: Atualiza rating médio do mercado
- **Exemplo**:
  ```bash
  curl -X POST "http://localhost:8080/api/avaliacoes/1/ativar" \
    -H "Authorization: Bearer {token}"
  ```

---

## 🌟 Sistema de Ratings

### Descrição dos Ratings:
```
1 ⭐  → "Péssimo"
2 ⭐⭐ → "Ruim"
3 ⭐⭐⭐ → "Bom"
4 ⭐⭐⭐⭐ → "Muito Bom"
5 ⭐⭐⭐⭐⭐ → "Excelente"
```

### Cálculo de Média:
- Só conta avaliações ativas (`ativa=true`)
- Arredondada para 1 casa decimal
- Exemplo: Se mercado tem avaliações [5, 4, 5, 4], média = 4.5
- Atualizada automaticamente ao criar/atualizar/deletar avaliações

---

## 📊 Fluxo Típico

```
1. Usuário cria avaliação
   POST /api/avaliacoes
   ↓
2. Mercado rating médio atualiza automaticamente
   ↓
3. Usuário consulta avaliações do mercado
   GET /api/avaliacoes/mercado/{id}
   ↓
4. Usuário atualiza sua avaliação
   PUT /api/avaliacoes/{id}
   ↓
5. Admin pode desativar se necessário
   POST /api/avaliacoes/{id}/desativar
```

---

## 📝 Classes Criadas

| Classe | Linhas | Responsabilidade |
|--------|--------|-----------------|
| `AvaliacaoValidator.java` | ~100 | Validações de ratings |
| `AvaliacaoConverter.java` | ~70 | Conversão Entity ↔ DTO |
| `AvaliacaoService.java` | ~280 | Lógica CRUD + atualização de médias |
| `AvaliacaoController.java` | ~340 | 7 endpoints REST |
| `UpdateAvaliacaoRequest.java` | ~15 | DTO para atualização |

**Total**: ~805 linhas de código

**DTOs atualizados**:
- `AvaliacaoResponse.java` - Adicionado mercadoId, userId, ratingText

---

## ✨ Características Implementadas

✅ **CRUD Completo**: Create, Read, Update, Delete
✅ **Restrição de Ownership**: Usuário só pode editar/deletar suas próprias avaliações
✅ **Validações Robustas**: Estrelas, comentários, duplicatas
✅ **Rating Médio Automático**: Recalculado sempre que avaliação muda
✅ **Soft Delete (Desativação)**: Admin pode desativar avaliações inapropriadas
✅ **Paginação**: Listagens paginadas e ordenadas por data
✅ **Documentação Swagger**: Todos endpoints documentados
✅ **Transações**: Operações críticas com @Transactional
✅ **Logging**: Estruturado em cada operação
✅ **Trata Erros**: GlobalExceptionHandler centralizado

---

## 🧪 Exemplos de Uso Completo

### Cenário 1: Usuário avalia mercado

```bash
# 1. Cria avaliação
curl -X POST "http://localhost:8080/api/avaliacoes" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "mercadoId": 1,
    "estrelas": 5,
    "comentario": "Excelente mercado! Recomendo!"
  }'

# Resposta: AvaliacaoResponse com id=1

# 2. Lista avaliações do mercado
curl -X GET "http://localhost:8080/api/avaliacoes/mercado/1"

# 3. Obtém sua avaliação específica
curl -X GET "http://localhost:8080/api/avaliacoes/usuario/123/mercado/1"

# 4. Atualiza sua avaliação (muda nota de 5 para 4)
curl -X PUT "http://localhost:8080/api/avaliacoes/1" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "estrelas": 4
  }'

# 5. Deleta sua avaliação
curl -X DELETE "http://localhost:8080/api/avaliacoes/1" \
  -H "Authorization: Bearer $TOKEN"
```

### Cenário 2: Admin moderação

```bash
# Admin vê avaliação suspeita
curl -X GET "http://localhost:8080/api/avaliacoes/123"

# Admin desativa avaliação
curl -X POST "http://localhost:8080/api/avaliacoes/123/desativar?motivo=Spam" \
  -H "Authorization: Bearer $ADMIN_TOKEN"

# Admin reativa se foi erro
curl -X POST "http://localhost:8080/api/avaliacoes/123/ativar" \
  -H "Authorization: Bearer $ADMIN_TOKEN"
```

---

## 🔄 Integração com Mercado

O AvaliacaoResponse é automaticamente:
- Criado quando usuário avalia um mercado
- Atualiza `mercado.avaliacaoMedia` automaticamente
- Atualiza `mercado.totalAvaliacoes` automaticamente
- Deletado quando usuário deleta sua avaliação (atualiza médias)

Exemplo de resposta do Mercado após avaliações:
```json
{
  "id": 1,
  "nome": "Mercado Central",
  "avaliacaoMedia": 4.5,
  "totalAvaliacoes": 120,
  ...
}
```

---

## 📚 Próximas Tarefas

1. ✅ Avaliações (Fase 2.2 - CONCLUÍDO)
2. ⏳ Comentários (Fase 2.3)
3. ⏳ Favoritos (Fase 2.4)
4. ⏳ Notificações (Fase 2.5)

---

**Status**: 🟢 FASE 2.2 COMPLETA
**Próximo**: 🟡 Começar FASE 2.3 (Sistema de Comentários)
**Data**: 27 de janeiro de 2026

Quer começar a **Fase 2.3** agora? 🚀
