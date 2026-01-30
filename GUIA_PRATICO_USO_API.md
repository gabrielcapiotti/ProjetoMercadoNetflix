# 📖 GUIA PRÁTICO - Como Usar a Netflix Mercados API

**Versão:** 1.0  
**Público:** Desenvolvedores de Frontend/Mobile/3ª parte

---

## 🚀 Início Rápido

### URLs Base

```
Desenvolvimento Local:
  http://localhost:8080/api

Codespaces:
  https://verbose-barnacle-7gw5xw6vxprhwx76-8080.app.github.dev/api

Produção:
  https://api.netflix-mercados.com
```

### Headers Padrão

```http
Content-Type: application/json
Accept: application/json
Authorization: Bearer {token}  # Para endpoints protegidos
```

---

## 🔐 Passo 1: Autenticação

### 1.1 Registrar Novo Usuário

```bash
POST /auth/register
Content-Type: application/json

{
  "fullName": "João Silva",
  "email": "joao@example.com",
  "password": "Senha@123456",
  "confirmPassword": "Senha@123456",
  "phoneNumber": "+55 11 98765-4321"
}
```

**Resposta (201 Created):**
```json
{
  "success": true,
  "message": "Usuário criado com sucesso",
  "data": {
    "userId": 1,
    "email": "joao@example.com",
    "fullName": "João Silva",
    "phoneNumber": "+55 11 98765-4321"
  },
  "timestamp": "2026-01-30T14:00:00"
}
```

---

### 1.2 Fazer Login

```bash
POST /auth/login
Content-Type: application/json

{
  "email": "joao@example.com",
  "password": "Senha@123456"
}
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "message": "Login realizado com sucesso",
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400
  },
  "timestamp": "2026-01-30T14:00:00"
}
```

**⚠️ Importante:**
- Access Token válido por 24 horas
- Refresh Token válido por 30 dias
- Armazene ambos no localStorage (ou preferir sessionStorage)
- Adicione `Authorization: Bearer {accessToken}` a todas as requisições posteriores

---

### 1.3 Renovar Token (Quando Expirar)

```bash
POST /auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9..."
}
```

**Resposta (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

---

### 1.4 Obter Dados do Usuário Atual

```bash
GET /auth/me
Authorization: Bearer {accessToken}
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "message": "Dados do usuário obtidos com sucesso",
  "data": {
    "id": 1,
    "email": "joao@example.com",
    "fullName": "João Silva",
    "phoneNumber": "+55 11 98765-4321",
    "roles": ["USER"],
    "ativo": true,
    "criadoEm": "2026-01-30T10:00:00",
    "atualizadoEm": "2026-01-30T14:00:00"
  }
}
```

---

### 1.5 Fazer Logout

```bash
POST /auth/logout
Authorization: Bearer {accessToken}
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "message": "Logout realizado com sucesso"
}
```

**Depois do logout:**
- Remova os tokens do localStorage
- Redirecione para página de login

---

## 🏪 Passo 2: Trabalhar com Mercados

### 2.1 Listar Todos os Mercados

```bash
GET /api/mercados?page=0&size=20&sort=nome,asc
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "message": "Mercados listados com sucesso",
  "data": {
    "content": [
      {
        "id": 1,
        "nome": "Mercado Central",
        "descricao": "Maior mercado da região",
        "endereco": "Rua A, 100 - São Paulo, SP",
        "latitude": -23.550520,
        "longitude": -46.633308,
        "telefone": "11 3000-0000",
        "email": "central@mercado.com",
        "avaliacaoMedia": 4.5,
        "totalAvaliacoes": 25,
        "totalFavoritos": 42,
        "ativo": true,
        "aprovado": true
      }
    ],
    "pageable": {
      "pageNumber": 0,
      "pageSize": 20,
      "totalElements": 150,
      "totalPages": 8
    }
  }
}
```

**Query Parameters:**
```
page=0              # Página (0-based)
size=20             # Itens por página
sort=nome,asc       # Campo,direção (asc/desc)
sort=avaliacaoMedia,desc  # Ordenar por avaliação
```

---

### 2.2 Buscar Mercado por ID

```bash
GET /api/mercados/1
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "nome": "Mercado Central",
    "descricao": "Maior mercado da região",
    "endereco": "Rua A, 100",
    "latitude": -23.550520,
    "longitude": -46.633308,
    "telefone": "11 3000-0000",
    "email": "contato@mercadocentral.com",
    "owner": {
      "id": 10,
      "fullName": "João Silva",
      "email": "joao@example.com"
    },
    "avaliacaoMedia": 4.5,
    "totalAvaliacoes": 25,
    "totalFavoritos": 42,
    "ativo": true,
    "aprovado": true,
    "criadoEm": "2026-01-20T10:00:00",
    "atualizadoEm": "2026-01-30T14:00:00",
    "promocoes": [
      {
        "id": 5,
        "titulo": "Black Friday",
        "percentualDesconto": 50,
        "dataInicio": "2026-02-01T00:00:00",
        "dataFim": "2026-02-28T23:59:59"
      }
    ],
    "horarios": [
      {
        "diaSemana": 0,
        "horaAbertura": "08:00",
        "horaFechamento": "20:00",
        "aberto": true
      }
    ]
  }
}
```

---

### 2.3 Criar Novo Mercado (Protegido)

```bash
POST /api/mercados
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "nome": "Meu Novo Mercado",
  "descricao": "Descrição do meu mercado",
  "endereco": "Rua B, 200, São Paulo, SP",
  "latitude": -23.550520,
  "longitude": -46.633308,
  "telefone": "11 3001-1111",
  "email": "novo@mercado.com"
}
```

**Resposta (201 Created):**
```json
{
  "success": true,
  "message": "Mercado criado com sucesso",
  "data": {
    "id": 2,
    "nome": "Meu Novo Mercado",
    "descricao": "Descrição do meu mercado",
    "aprovado": false,
    "ativo": true,
    "criadoEm": "2026-01-30T14:00:00"
  }
}
```

**⚠️ Nota:** Mercado criado com `aprovado = false`. Admins devem aprovalo para aparecer na listagem pública.

---

### 2.4 Atualizar Mercado

```bash
PUT /api/mercados/2
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "nome": "Mercado Atualizado",
  "descricao": "Nova descrição",
  "telefone": "11 3002-2222"
}
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "message": "Mercado atualizado com sucesso",
  "data": { ... }
}
```

---

### 2.5 Listar Meus Mercados

```bash
GET /api/mercados/meus?page=0&size=20
Authorization: Bearer {accessToken}
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 2,
        "nome": "Meu Novo Mercado",
        "aprovado": false,
        "ativo": true,
        "totalAvaliacoes": 3,
        "avaliacaoMedia": 4.0
      }
    ],
    "pageable": { ... }
  }
}
```

---

## ⭐ Passo 3: Avaliações

### 3.1 Listar Avaliações de um Mercado

```bash
GET /api/avaliacoes/mercado/1?page=0&size=10
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "nota": 5,
        "comentario": "Excelente atendimento!",
        "usuario": {
          "id": 5,
          "fullName": "Maria Santos"
        },
        "totalComentarios": 2,
        "uteis": 5,
        "denuncias": 0,
        "criadoEm": "2026-01-30T10:00:00"
      }
    ],
    "pageable": { ... }
  }
}
```

---

### 3.2 Criar Avaliação

```bash
POST /api/avaliacoes
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "mercadoId": 1,
  "nota": 4,
  "comentario": "Bom atendimento, preços competitivos"
}
```

**Resposta (201 Created):**
```json
{
  "success": true,
  "message": "Avaliação criada com sucesso",
  "data": {
    "id": 5,
    "nota": 4,
    "comentario": "Bom atendimento, preços competitivos",
    "criadoEm": "2026-01-30T14:00:00"
  }
}
```

**Validações:**
- `nota`: Número entre 1 e 5
- `comentario`: Máximo 500 caracteres
- Não pode avaliar o mesmo mercado duas vezes

---

### 3.3 Atualizar Avaliação

```bash
PUT /api/avaliacoes/5
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "nota": 5,
  "comentario": "Revisando minha avaliação - foi excelente!"
}
```

---

### 3.4 Deletar Avaliação

```bash
DELETE /api/avaliacoes/5
Authorization: Bearer {accessToken}
```

**Resposta (204 No Content)**

---

### 3.5 Marcar Avaliação como Útil

```bash
PUT /api/avaliacoes/5/util
Authorization: Bearer {accessToken}
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 5,
    "uteis": 6
  }
}
```

---

## 💬 Passo 4: Comentários

### 4.1 Listar Comentários de uma Avaliação

```bash
GET /api/comentarios/avaliacao/1?page=0&size=10
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "texto": "Concordo totalmente!",
        "usuario": {
          "id": 2,
          "fullName": "Maria Santos"
        },
        "totalRespostas": 1,
        "criadoEm": "2026-01-30T10:30:00",
        "respostas": [
          {
            "id": 2,
            "texto": "Também concordo!"
          }
        ]
      }
    ]
  }
}
```

---

### 4.2 Criar Comentário

```bash
POST /api/comentarios
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "avaliacaoId": 1,
  "texto": "Excelente observação!",
  "respostaA": null
}
```

**Para responder a um comentário:**
```json
{
  "avaliacaoId": 1,
  "texto": "Ótimo apontamento!",
  "respostaA": 1
}
```

---

## ❤️ Passo 5: Favoritos

### 5.1 Listar Meus Favoritos

```bash
GET /api/favoritos?page=0&size=20
Authorization: Bearer {accessToken}
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "mercado": {
          "id": 1,
          "nome": "Mercado Central",
          "avaliacaoMedia": 4.5
        },
        "adicionadoEm": "2026-01-30T10:00:00"
      }
    ],
    "pageable": { ... }
  }
}
```

---

### 5.2 Adicionar aos Favoritos

```bash
POST /api/favoritos/1
Authorization: Bearer {accessToken}
```

**Resposta (201 Created):**
```json
{
  "success": true,
  "message": "Adicionado aos favoritos",
  "data": { ... }
}
```

---

### 5.3 Remover dos Favoritos

```bash
DELETE /api/favoritos/1
Authorization: Bearer {accessToken}
```

**Resposta (204 No Content)**

---

## 🎁 Passo 6: Promoções

### 6.1 Listar Promoções Ativas

```bash
GET /api/promocoes/ativas?page=0&size=20
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "titulo": "Black Friday",
        "descricao": "50% de desconto em tudo",
        "percentualDesconto": 50,
        "mercado": {
          "id": 1,
          "nome": "Mercado Central"
        },
        "dataInicio": "2026-02-01T00:00:00",
        "dataFim": "2026-02-28T23:59:59"
      }
    ]
  }
}
```

---

### 6.2 Listar Promoções de um Mercado

```bash
GET /api/promocoes/mercado/1
```

---

## 🔔 Passo 7: Notificações

### 7.1 Listar Notificações

```bash
GET /api/notificacoes?page=0&size=20
Authorization: Bearer {accessToken}
```

**Resposta (200 OK):**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "tipo": "AVALIACAO_RECEBIDA",
        "titulo": "Nova avaliação",
        "mensagem": "João Silva avaliou seu mercado com 5 estrelas",
        "lido": false,
        "criadoEm": "2026-01-30T14:00:00"
      }
    ],
    "pageable": { ... }
  }
}
```

---

### 7.2 Marcar Notificação como Lida

```bash
PUT /api/notificacoes/1/lido
Authorization: Bearer {accessToken}
```

---

### 7.3 Marcar Todas Como Lidas

```bash
PUT /api/notificacoes/lidas
Authorization: Bearer {accessToken}
```

---

## 🧪 Testando com cURL

### Registrar:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "João",
    "email": "joao@test.com",
    "password": "Test@123",
    "confirmPassword": "Test@123"
  }'
```

### Login:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "joao@test.com",
    "password": "Test@123"
  }'
```

### Listar Mercados:
```bash
curl -X GET http://localhost:8080/api/mercados
```

### Criar Avaliação (com token):
```bash
curl -X POST http://localhost:8080/api/avaliacoes \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {seu_token}" \
  -d '{
    "mercadoId": 1,
    "nota": 5,
    "comentario": "Excelente!"
  }'
```

---

## ⚠️ Tratamento de Erros

Todos os erros seguem este padrão:

```json
{
  "success": false,
  "message": "Descrição do erro",
  "errorCode": "ERROR_CODE",
  "timestamp": "2026-01-30T14:00:00"
}
```

### Códigos de Erro Comuns

| Código | Status | Significado |
|--------|--------|-----------|
| 400 | Bad Request | Dados inválidos ou incompletos |
| 401 | Unauthorized | Token ausente ou expirado |
| 403 | Forbidden | Sem permissão para ação |
| 404 | Not Found | Recurso não encontrado |
| 409 | Conflict | Duplicata (ex: email já existe) |
| 500 | Server Error | Erro no servidor |

---

## 💡 Boas Práticas

### 1. **Sempre trate erros no frontend**
```javascript
try {
  const data = await api.post('/avaliacoes', { ... });
  console.log('Sucesso:', data);
} catch (error) {
  console.error('Erro:', error.response?.data?.message);
  // Mostrar mensagem ao usuário
}
```

### 2. **Armazene tokens com segurança**
```javascript
// ✅ Melhor: sessionStorage (limpa ao fechar aba)
sessionStorage.setItem('accessToken', token);

// Alternativa: localStorage (persiste)
localStorage.setItem('refreshToken', refreshToken);
```

### 3. **Implemente retry com refresh token**
```javascript
if (error.response.status === 401) {
  // Tentar renovar token
  const newToken = await refreshAccessToken();
  // Retry da requisição original
  return api(originalRequest);
}
```

### 4. **Use paginação para grandes listas**
```javascript
GET /api/avaliacoes/mercado/1?page=0&size=20
// Não carregue tudo de uma vez!
```

### 5. **Valide dados no frontend antes de enviar**
```javascript
if (nota < 1 || nota > 5) {
  alert('Nota deve estar entre 1 e 5');
  return;
}
```

---

**Fim do Guia Prático**
