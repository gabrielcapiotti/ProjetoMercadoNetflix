# ⭐ Endpoints - Sistema de Favoritos

## Overview
Sistema completo para gerenciar favoritos. Usuários podem marcar mercados como favoritos, listar seus favoritos e verificar se um mercado é favorito.

---

## 🔐 Endpoints Autenticados (USER)

### 1. Adicionar Mercado aos Favoritos
```
POST /api/favoritos?mercadoId={mercadoId}
Authorization: Bearer {token}
```

**Descrição:** Marca um mercado como favorito do usuário autenticado.

**Parâmetros:**
- `mercadoId` (query, required): ID do mercado a favoritar

**Response (201 - CREATED):**
```json
{
  "id": 1,
  "user": {
    "id": 5,
    "username": "joao_silva",
    "fullName": "João Silva",
    "profilePicture": "https://...",
    "createdAt": "2024-01-15T10:30:00"
  },
  "mercado": {
    "id": 2,
    "nome": "Supermercado Central",
    "descricao": "Melhor variedade de produtos",
    "endereco": "Rua Principal, 123",
    "latitude": -23.550520,
    "longitude": -46.633309,
    "telefone": "(11) 3456-7890",
    "website": "https://...",
    "avaliacaoMedia": 4.5,
    "totalAvaliacoes": 120,
    "ativo": true,
    "createdAt": "2024-01-10T08:00:00",
    "updatedAt": "2024-01-20T14:30:00"
  },
  "ativo": true,
  "createdAt": "2024-01-22T16:45:30"
}
```

**Erros:**
- 400 BAD REQUEST: ID do mercado inválido
- 401 UNAUTHORIZED: Token expirado/inválido
- 404 NOT FOUND: Mercado não encontrado
- 409 CONFLICT: Mercado já está nos favoritos

**Exemplos cURL:**
```bash
curl -X POST "http://localhost:8080/api/favoritos?mercadoId=2" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 2. Listar Meus Favoritos
```
GET /api/favoritos/meus-favoritos?page=0&size=10&sort=createdAt,desc
Authorization: Bearer {token}
```

**Descrição:** Retorna todos os mercados favoritados pelo usuário autenticado (paginado).

**Parâmetros:**
- `page` (query, optional): Número da página (default: 0)
- `size` (query, optional): Tamanho da página (default: 20)
- `sort` (query, optional): Campo para ordenação (default: createdAt,desc)

**Response (200 - OK):**
```json
{
  "content": [
    {
      "id": 1,
      "user": {
        "id": 5,
        "username": "joao_silva",
        "fullName": "João Silva",
        "profilePicture": "https://...",
        "createdAt": "2024-01-15T10:30:00"
      },
      "mercado": {
        "id": 2,
        "nome": "Supermercado Central",
        "descricao": "Melhor variedade de produtos",
        "endereco": "Rua Principal, 123",
        "latitude": -23.550520,
        "longitude": -46.633309,
        "telefone": "(11) 3456-7890",
        "website": "https://...",
        "avaliacaoMedia": 4.5,
        "totalAvaliacoes": 120,
        "ativo": true,
        "createdAt": "2024-01-10T08:00:00",
        "updatedAt": "2024-01-20T14:30:00"
      },
      "ativo": true,
      "createdAt": "2024-01-22T16:45:30"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 5,
  "totalPages": 1
}
```

**Exemplos cURL:**
```bash
# Listar primeira página
curl -X GET "http://localhost:8080/api/favoritos/meus-favoritos?page=0&size=10" \
  -H "Authorization: Bearer eyJhbGc..."

# Ordenar por mais recentes
curl -X GET "http://localhost:8080/api/favoritos/meus-favoritos?sort=createdAt,desc" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 3. Remover Mercado dos Favoritos (por ID do favorito)
```
DELETE /api/favoritos/{id}
Authorization: Bearer {token}
```

**Descrição:** Remove um mercado dos favoritos do usuário.

**Parâmetros:**
- `id` (path, required): ID do favorito

**Response (204 - NO CONTENT):** Sem corpo de resposta

**Erros:**
- 401 UNAUTHORIZED: Não autenticado
- 403 FORBIDDEN: Favorito não pertence ao usuário
- 404 NOT FOUND: Favorito não encontrado

**Exemplos cURL:**
```bash
curl -X DELETE "http://localhost:8080/api/favoritos/1" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 4. Remover Mercado dos Favoritos (por ID do mercado)
```
DELETE /api/favoritos/mercado/{mercadoId}
Authorization: Bearer {token}
```

**Descrição:** Remove um mercado dos favoritos do usuário (usando ID do mercado).

**Parâmetros:**
- `mercadoId` (path, required): ID do mercado

**Response (204 - NO CONTENT):** Sem corpo de resposta

**Erros:**
- 401 UNAUTHORIZED: Não autenticado
- 404 NOT FOUND: Mercado não está nos favoritos

**Exemplos cURL:**
```bash
curl -X DELETE "http://localhost:8080/api/favoritos/mercado/2" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 5. Verificar se Mercado é Favorito
```
GET /api/favoritos/verificar/{mercadoId}
Authorization: Bearer {token}
```

**Descrição:** Verifica se um mercado está nos favoritos do usuário autenticado.

**Parâmetros:**
- `mercadoId` (path, required): ID do mercado

**Response (200 - OK):**
```json
true
```
ou
```json
false
```

**Erros:**
- 401 UNAUTHORIZED: Não autenticado

**Exemplos cURL:**
```bash
curl -X GET "http://localhost:8080/api/favoritos/verificar/2" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

## 🔓 Endpoints Públicos (Sem Autenticação)

### 6. Listar Favoritos de um Usuário
```
GET /api/favoritos/usuario/{userId}?page=0&size=10
```

**Descrição:** Retorna todos os mercados favoritados por um usuário específico (paginado).

**Parâmetros:**
- `userId` (path, required): ID do usuário
- `page` (query, optional): Número da página
- `size` (query, optional): Tamanho da página

**Response (200 - OK):**
```json
{
  "content": [
    {
      "id": 1,
      "user": { ... },
      "mercado": { ... },
      "ativo": true,
      "createdAt": "2024-01-22T16:45:30"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 5,
  "totalPages": 1
}
```

**Erros:**
- 404 NOT FOUND: Usuário não encontrado

**Exemplos cURL:**
```bash
curl -X GET "http://localhost:8080/api/favoritos/usuario/5?page=0&size=10"
```

---

### 7. Obter Detalhes de um Favorito
```
GET /api/favoritos/{id}
```

**Descrição:** Retorna os detalhes de um favorito específico.

**Parâmetros:**
- `id` (path, required): ID do favorito

**Response (200 - OK):**
```json
{
  "id": 1,
  "user": {
    "id": 5,
    "username": "joao_silva",
    "fullName": "João Silva",
    "profilePicture": "https://...",
    "createdAt": "2024-01-15T10:30:00"
  },
  "mercado": {
    "id": 2,
    "nome": "Supermercado Central",
    "descricao": "Melhor variedade de produtos",
    "endereco": "Rua Principal, 123",
    "latitude": -23.550520,
    "longitude": -46.633309,
    "telefone": "(11) 3456-7890",
    "website": "https://...",
    "avaliacaoMedia": 4.5,
    "totalAvaliacoes": 120,
    "ativo": true,
    "createdAt": "2024-01-10T08:00:00",
    "updatedAt": "2024-01-20T14:30:00"
  },
  "ativo": true,
  "createdAt": "2024-01-22T16:45:30"
}
```

**Erros:**
- 404 NOT FOUND: Favorito não encontrado

**Exemplos cURL:**
```bash
curl -X GET "http://localhost:8080/api/favoritos/1"
```

---

## 📊 Estrutura de Resposta (FavoritoResponse)

```json
{
  "id": 1,
  "user": {
    "id": 5,
    "username": "joao_silva",
    "fullName": "João Silva",
    "profilePicture": "https://...",
    "createdAt": "2024-01-15T10:30:00"
  },
  "mercado": {
    "id": 2,
    "nome": "Supermercado Central",
    "descricao": "Melhor variedade de produtos",
    "endereco": "Rua Principal, 123",
    "latitude": -23.550520,
    "longitude": -46.633309,
    "telefone": "(11) 3456-7890",
    "website": "https://...",
    "avaliacaoMedia": 4.5,
    "totalAvaliacoes": 120,
    "ativo": true,
    "createdAt": "2024-01-10T08:00:00",
    "updatedAt": "2024-01-20T14:30:00"
  },
  "ativo": true,
  "createdAt": "2024-01-22T16:45:30"
}
```

**Campos:**
- `id`: ID único do favorito
- `user`: Dados públicos do usuário que favoritou
- `mercado`: Dados completos do mercado favoritado
- `ativo`: Se o favorito está ativo
- `createdAt`: Data de criação do favorito

---

## 🔄 Fluxo de Exemplo - Gerenciar Favoritos

### Passo 1: Verificar se mercado é favorito
```bash
curl -X GET "http://localhost:8080/api/favoritos/verificar/2" \
  -H "Authorization: Bearer token_usuario_1"
# Resposta: false
```

### Passo 2: Adicionar mercado aos favoritos
```bash
curl -X POST "http://localhost:8080/api/favoritos?mercadoId=2" \
  -H "Authorization: Bearer token_usuario_1"
# Resposta: FavoritoResponse com id=1
```

### Passo 3: Verificar novamente
```bash
curl -X GET "http://localhost:8080/api/favoritos/verificar/2" \
  -H "Authorization: Bearer token_usuario_1"
# Resposta: true
```

### Passo 4: Listar meus favoritos
```bash
curl -X GET "http://localhost:8080/api/favoritos/meus-favoritos" \
  -H "Authorization: Bearer token_usuario_1"
# Resposta: Page com 1 favorito
```

### Passo 5: Remover dos favoritos
```bash
curl -X DELETE "http://localhost:8080/api/favoritos/mercado/2" \
  -H "Authorization: Bearer token_usuario_1"
# Resposta: 204 NO CONTENT
```

---

## ⚠️ Restrições e Validações

### Regras de Negócio
- Um usuário não pode favoritar o mesmo mercado duas vezes
- Apenas usuários autenticados podem criar/remover favoritos
- Usuário só pode remover seus próprios favoritos
- Mercado deve existir e estar ativo para ser favoritado

### Validação de IDs
- ID do mercado deve ser > 0
- ID do usuário deve ser > 0

---

## 🛠️ Troubleshooting

**Erro 401 Unauthorized**
- Token expirado ou inválido
- Verifique o header: `Authorization: Bearer {token}`

**Erro 409 Conflict**
- Mercado já está nos seus favoritos
- Use DELETE para remover antes de tentar adicionar novamente

**Erro 404 Not Found**
- Mercado não existe ou foi removido
- Usuário não foi encontrado
- Favorito foi removido

**Erro 403 Forbidden**
- Tentativa de remover favorito de outro usuário
- Verifique se o ID do favorito pertence a você

---

## 📈 Use Cases Principais

### Use Case 1: Usuário quer favoritar um mercado
1. User faz POST /api/favoritos?mercadoId=2
2. Sistema verifica se já está nos favoritos
3. Se não existe, cria novo Favorito
4. Retorna dados do favorito criado

### Use Case 2: Usuário quer verificar seus favoritos
1. User faz GET /api/favoritos/meus-favoritos
2. Sistema retorna lista paginada de favoritos
3. User pode percorrer as páginas

### Use Case 3: Remover favorito
1. User faz DELETE /api/favoritos/{id}
2. Sistema valida propriedade
3. Delete do banco de dados
4. Retorna 204 NO CONTENT

### Use Case 4: App mostra se mercado é favorito
1. App já está na página do mercado
2. App faz GET /api/favoritos/verificar/{mercadoId}
3. Se true, mostra ícone ⭐ preenchida
4. Se false, mostra ⭐ vazia e permite adicionar

---

## 🔍 Queries SQL Geradas

### Buscar Favoritos de um Usuário
```sql
SELECT * FROM favoritos
WHERE user_id = ? AND ativo = true
ORDER BY created_at DESC
LIMIT ? OFFSET ?
```

### Verificar se Favorito Existe
```sql
SELECT EXISTS (
  SELECT 1 FROM favoritos
  WHERE user_id = ? AND mercado_id = ? AND ativo = true
)
```

### Contar Favoritos do Usuário
```sql
SELECT COUNT(*) FROM favoritos
WHERE user_id = ? AND ativo = true
```

### Contar Favoritos do Mercado
```sql
SELECT COUNT(*) FROM favoritos
WHERE mercado_id = ? AND ativo = true
```

---

## 📝 Notas de Implementação

- **Índices:** Tabela favoritos tem índice único em (user_id, mercado_id) para evitar duplicatas
- **Soft Delete:** Campo `ativo` permite manter histórico
- **Paginação:** Todos os endpoints de listagem suportam paginação
- **Performance:** Índices garantem queries rápidas mesmo com muitos favoritos
- **Audit Trail:** createdAt rastreia quando o favorito foi criado
