# 📝 Endpoints - Sistema de Comentários

## Overview
Sistema completo de comentários com suporte a replies aninhadas. Permite que usuários comentem em avaliações e respondam a comentários existentes.

---

## 🔑 Endpoints Públicos (Sem Autenticação)

### 1. Listar Comentários de uma Avaliação
```
GET /api/comentarios/avaliacao/{avaliacaoId}?page=0&size=10&sort=createdAt,desc
```

**Descrição:** Retorna todos os comentários raízes (principais) de uma avaliação, paginado.

**Parâmetros:**
- `avaliacaoId` (path, required): ID da avaliação
- `page` (query, optional): Número da página (default: 0)
- `size` (query, optional): Tamanho da página (default: 20)
- `sort` (query, optional): Campo para ordenação (default: createdAt,desc)

**Response (200 - OK):**
```json
{
  "content": [
    {
      "id": 1,
      "avaliacaoId": 5,
      "userId": 3,
      "texto": "Muito bom mesmo!",
      "user": {
        "id": 3,
        "username": "joao_silva",
        "fullName": "João Silva",
        "profilePicture": "https://...",
        "createdAt": "2024-01-15T10:30:00"
      },
      "ativo": true,
      "comentarioPaiId": null,
      "totalRespostas": 2,
      "createdAt": "2024-01-20T14:22:30",
      "updatedAt": "2024-01-20T14:22:30"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 25,
  "totalPages": 3
}
```

**Exemplos cURL:**
```bash
# Primeira página
curl -X GET "http://localhost:8080/api/comentarios/avaliacao/5?page=0&size=10"

# Ordenar por mais recentes
curl -X GET "http://localhost:8080/api/comentarios/avaliacao/5?sort=createdAt,desc"

# Ordenar por mais antigos
curl -X GET "http://localhost:8080/api/comentarios/avaliacao/5?sort=createdAt,asc"
```

---

### 2. Obter Detalhes de um Comentário
```
GET /api/comentarios/{id}
```

**Descrição:** Retorna os detalhes de um comentário específico (mesmo que desativado, para admin visualizar).

**Parâmetros:**
- `id` (path, required): ID do comentário

**Response (200 - OK):**
```json
{
  "id": 1,
  "avaliacaoId": 5,
  "userId": 3,
  "texto": "Muito bom mesmo!",
  "user": {
    "id": 3,
    "username": "joao_silva",
    "fullName": "João Silva",
    "profilePicture": "https://...",
    "createdAt": "2024-01-15T10:30:00"
  },
  "ativo": true,
  "comentarioPaiId": null,
  "totalRespostas": 2,
  "createdAt": "2024-01-20T14:22:30",
  "updatedAt": "2024-01-20T14:22:30"
}
```

**Erros:**
- 404 NOT FOUND: Comentário não existe ou foi deletado
- 404 NOT FOUND: Comentário foi desativado

**Exemplos cURL:**
```bash
curl -X GET "http://localhost:8080/api/comentarios/1"
```

---

### 3. Listar Respostas de um Comentário
```
GET /api/comentarios/{id}/respostas
```

**Descrição:** Retorna todas as respostas diretas de um comentário específico (replies).

**Parâmetros:**
- `id` (path, required): ID do comentário pai

**Response (200 - OK):**
```json
[
  {
    "id": 10,
    "avaliacaoId": 5,
    "userId": 7,
    "texto": "Concordo totalmente!",
    "user": {
      "id": 7,
      "username": "maria_santos",
      "fullName": "Maria Santos",
      "profilePicture": "https://...",
      "createdAt": "2024-01-10T08:15:00"
    },
    "ativo": true,
    "comentarioPaiId": 1,
    "totalRespostas": 0,
    "createdAt": "2024-01-21T09:45:00",
    "updatedAt": "2024-01-21T09:45:00"
  },
  {
    "id": 11,
    "avaliacaoId": 5,
    "userId": 8,
    "texto": "Verdade, excelente lugar!",
    "user": {
      "id": 8,
      "username": "carlos_oliveira",
      "fullName": "Carlos Oliveira",
      "profilePicture": "https://...",
      "createdAt": "2024-01-12T11:20:00"
    },
    "ativo": true,
    "comentarioPaiId": 1,
    "totalRespostas": 1,
    "createdAt": "2024-01-21T10:30:00",
    "updatedAt": "2024-01-21T10:30:00"
  }
]
```

**Erros:**
- 404 NOT FOUND: Comentário pai não existe

**Exemplos cURL:**
```bash
# Obter todas as respostas ao comentário ID 1
curl -X GET "http://localhost:8080/api/comentarios/1/respostas"
```

---

## 🔐 Endpoints Autenticados (USER)

### 4. Criar Comentário ou Reply
```
POST /api/comentarios
Authorization: Bearer {token}
Content-Type: application/json
```

**Descrição:** Cria um novo comentário em uma avaliação ou uma resposta a um comentário existente.

**Headers Obrigatórios:**
- `Authorization: Bearer {token}` - JWT token do usuário

**Request Body:**
```json
{
  "avaliacaoId": 5,
  "comentarioPaiId": null,
  "texto": "Ótimo lugar, recomendo!"
}
```

**Campos:**
- `avaliacaoId` (required): ID da avaliação onde comentar
- `comentarioPaiId` (optional): ID do comentário pai (se for uma reply)
- `texto` (required): Texto do comentário (2-1000 caracteres)

**Response (201 - CREATED):**
```json
{
  "id": 45,
  "avaliacaoId": 5,
  "userId": 15,
  "texto": "Ótimo lugar, recomendo!",
  "user": {
    "id": 15,
    "username": "ana_costa",
    "fullName": "Ana Costa",
    "profilePicture": "https://...",
    "createdAt": "2024-01-18T07:30:00"
  },
  "ativo": true,
  "comentarioPaiId": null,
  "totalRespostas": 0,
  "createdAt": "2024-01-22T16:45:30",
  "updatedAt": "2024-01-22T16:45:30"
}
```

**Erros:**
- 400 BAD REQUEST: Dados inválidos (texto vazio, muito curto/longo)
- 401 UNAUTHORIZED: Token expirado/inválido
- 404 NOT FOUND: Avaliação não encontrada
- 404 NOT FOUND: Comentário pai não encontrado
- 422 UNPROCESSABLE ENTITY: Comentário pai em avaliação diferente
- 422 UNPROCESSABLE ENTITY: Aninhamento máximo (10 níveis) atingido

**Exemplos cURL:**

```bash
# Criar comentário raiz em uma avaliação
curl -X POST "http://localhost:8080/api/comentarios" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{
    "avaliacaoId": 5,
    "texto": "Ótimo lugar!"
  }'

# Criar reply (resposta) a um comentário
curl -X POST "http://localhost:8080/api/comentarios" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{
    "avaliacaoId": 5,
    "comentarioPaiId": 1,
    "texto": "Concordo com você!"
  }'
```

**Exemplo com jq (parsing JSON):**
```bash
curl -X POST "http://localhost:8080/api/comentarios" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{
    "avaliacaoId": 5,
    "texto": "Excelente!"
  }' | jq '.id'
```

---

### 5. Atualizar Comentário
```
PUT /api/comentarios/{id}
Authorization: Bearer {token}
Content-Type: application/json
```

**Descrição:** Atualiza um comentário existente (apenas o proprietário).

**Parâmetros:**
- `id` (path, required): ID do comentário a atualizar

**Request Body:**
```json
{
  "texto": "Texto atualizado!"
}
```

**Response (200 - OK):**
```json
{
  "id": 45,
  "avaliacaoId": 5,
  "userId": 15,
  "texto": "Texto atualizado!",
  "user": {
    "id": 15,
    "username": "ana_costa",
    "fullName": "Ana Costa",
    "profilePicture": "https://...",
    "createdAt": "2024-01-18T07:30:00"
  },
  "ativo": true,
  "comentarioPaiId": null,
  "totalRespostas": 0,
  "createdAt": "2024-01-22T16:45:30",
  "updatedAt": "2024-01-22T17:10:00"
}
```

**Erros:**
- 400 BAD REQUEST: Dados inválidos
- 401 UNAUTHORIZED: Não autenticado
- 403 FORBIDDEN: Não é proprietário do comentário
- 404 NOT FOUND: Comentário não encontrado

**Exemplos cURL:**
```bash
curl -X PUT "http://localhost:8080/api/comentarios/45" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{
    "texto": "Novo texto atualizado!"
  }'
```

---

### 6. Deletar Comentário
```
DELETE /api/comentarios/{id}
Authorization: Bearer {token}
```

**Descrição:** Deleta um comentário (apenas o proprietário). Deleta também todas as respostas.

**Parâmetros:**
- `id` (path, required): ID do comentário a deletar

**Response (204 - NO CONTENT):** Sem corpo de resposta

**Erros:**
- 401 UNAUTHORIZED: Não autenticado
- 403 FORBIDDEN: Não é proprietário
- 404 NOT FOUND: Comentário não encontrado

**Exemplos cURL:**
```bash
curl -X DELETE "http://localhost:8080/api/comentarios/45" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

## 👨‍💼 Endpoints Administrativos (ADMIN)

### 7. Desativar Comentário (Moderar)
```
POST /api/comentarios/{id}/desativar?motivo={motivo}
Authorization: Bearer {token}
```

**Descrição:** Desativa um comentário (soft delete) para moderação. Comentário fica oculto mas admin consegue visualizar.

**Parâmetros:**
- `id` (path, required): ID do comentário
- `motivo` (query, optional): Motivo da desativação (default: "Conteúdo inapropriado")

**Response (200 - OK):**
```json
{
  "id": 45,
  "avaliacaoId": 5,
  "userId": 15,
  "texto": "Ótimo lugar, recomendo!",
  "user": {
    "id": 15,
    "username": "ana_costa",
    "fullName": "Ana Costa",
    "profilePicture": "https://...",
    "createdAt": "2024-01-18T07:30:00"
  },
  "ativo": false,
  "comentarioPaiId": null,
  "totalRespostas": 0,
  "createdAt": "2024-01-22T16:45:30",
  "updatedAt": "2024-01-22T18:00:00"
}
```

**Erros:**
- 401 UNAUTHORIZED: Não autenticado
- 403 FORBIDDEN: Permissão ADMIN requerida
- 404 NOT FOUND: Comentário não encontrado

**Exemplos cURL:**
```bash
# Desativar com motivo padrão
curl -X POST "http://localhost:8080/api/comentarios/45/desativar" \
  -H "Authorization: Bearer eyJhbGc..."

# Desativar com motivo customizado
curl -X POST "http://localhost:8080/api/comentarios/45/desativar?motivo=Spam%20detectado" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 8. Ativar Comentário (Desfazer Moderação)
```
POST /api/comentarios/{id}/ativar
Authorization: Bearer {token}
```

**Descrição:** Ativa um comentário que foi previamente desativado.

**Parâmetros:**
- `id` (path, required): ID do comentário a ativar

**Response (200 - OK):**
```json
{
  "id": 45,
  "avaliacaoId": 5,
  "userId": 15,
  "texto": "Ótimo lugar, recomendo!",
  "user": {
    "id": 15,
    "username": "ana_costa",
    "fullName": "Ana Costa",
    "profilePicture": "https://...",
    "createdAt": "2024-01-18T07:30:00"
  },
  "ativo": true,
  "comentarioPaiId": null,
  "totalRespostas": 0,
  "createdAt": "2024-01-22T16:45:30",
  "updatedAt": "2024-01-22T18:15:00"
}
```

**Erros:**
- 401 UNAUTHORIZED: Não autenticado
- 403 FORBIDDEN: Permissão ADMIN requerida
- 404 NOT FOUND: Comentário não encontrado

**Exemplos cURL:**
```bash
curl -X POST "http://localhost:8080/api/comentarios/45/ativar" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

## 📊 Estrutura de Resposta (ComentarioResponse)

```json
{
  "id": 1,
  "avaliacaoId": 5,
  "userId": 3,
  "texto": "Muito bom mesmo!",
  "user": {
    "id": 3,
    "username": "joao_silva",
    "fullName": "João Silva",
    "profilePicture": "https://...",
    "createdAt": "2024-01-15T10:30:00"
  },
  "ativo": true,
  "comentarioPaiId": null,
  "totalRespostas": 2,
  "createdAt": "2024-01-20T14:22:30",
  "updatedAt": "2024-01-20T14:22:30"
}
```

**Campos:**
- `id`: ID único do comentário
- `avaliacaoId`: ID da avaliação
- `userId`: ID do autor do comentário
- `texto`: Conteúdo do comentário
- `user`: Dados públicos do autor (sem email, senha, etc)
- `ativo`: Se está ativo (não desativado por moderação)
- `comentarioPaiId`: ID do comentário pai (se for reply), null se for raiz
- `totalRespostas`: Número de respostas diretas
- `createdAt`: Data de criação
- `updatedAt`: Data da última atualização

---

## 🔄 Fluxo de Exemplo - Criar Thread de Comentários

### Passo 1: Criar comentário raiz
```bash
curl -X POST "http://localhost:8080/api/comentarios" \
  -H "Authorization: Bearer token_usuario_1" \
  -H "Content-Type: application/json" \
  -d '{
    "avaliacaoId": 5,
    "texto": "Serviço excelente!"
  }'
# Resposta: comentário com id=1, totalRespostas=0
```

### Passo 2: Criar reply ao comentário raiz
```bash
curl -X POST "http://localhost:8080/api/comentarios" \
  -H "Authorization: Bearer token_usuario_2" \
  -H "Content-Type: application/json" \
  -d '{
    "avaliacaoId": 5,
    "comentarioPaiId": 1,
    "texto": "Concordo!"
  }'
# Resposta: comentário com id=2, comentarioPaiId=1
```

### Passo 3: Criar reply à reply
```bash
curl -X POST "http://localhost:8080/api/comentarios" \
  -H "Authorization: Bearer token_usuario_3" \
  -H "Content-Type: application/json" \
  -d '{
    "avaliacaoId": 5,
    "comentarioPaiId": 2,
    "texto": "Sim, verdade!"
  }'
# Resposta: comentário com id=3, comentarioPaiId=2
```

### Passo 4: Listar estrutura
```bash
# Listar raízes da avaliação
curl -X GET "http://localhost:8080/api/comentarios/avaliacao/5"
# Retorna: [Comentário 1 com totalRespostas=1]

# Listar respostas ao comentário 1
curl -X GET "http://localhost:8080/api/comentarios/1/respostas"
# Retorna: [Comentário 2 com totalRespostas=1]

# Listar respostas ao comentário 2
curl -X GET "http://localhost:8080/api/comentarios/2/respostas"
# Retorna: [Comentário 3 com totalRespostas=0]
```

---

## ⚠️ Restrições e Validações

### Texto do Comentário
- Mínimo: 2 caracteres
- Máximo: 1000 caracteres
- Campo obrigatório

### Aninhamento (Nesting)
- Máximo: 10 níveis de profundidade
- Erro se exceder: `422 UNPROCESSABLE ENTITY`

### Propriedade
- Apenas o proprietário pode editar/deletar
- Admin pode moderar (desativar/ativar)

### Comentário Pai
- Deve pertencer à mesma avaliação
- Deve estar ativo (não desativado)
- Não pode ser deletado se tiver replies ativas

---

## 🛠️ Troubleshooting

**Erro 401 Unauthorized**
- Verifique se o token está no header Authorization
- Valide se o token expirou
- Formato correto: `Authorization: Bearer {token}`

**Erro 403 Forbidden**
- Você não é proprietário do comentário
- Não tem permissão ADMIN
- Verifique seu papel na aplicação

**Erro 404 Not Found**
- Avaliação, comentário ou usuário não existe
- Comentário foi deletado
- Avaliação foi desativada

**Erro 422 Unprocessable Entity**
- Aninhamento máximo atingido
- Comentário pai em avaliação diferente
- Texto com comprimento inválido
