# 🗺️ MAPA DE ENDPOINTS - Netflix Mercados API

## Estrutura Visual da API

```
API ROOT: /api
│
├── /auth (Autenticação - Public)
│   ├── POST /register          ✅ Registrar novo usuário
│   ├── POST /login             ✅ Fazer login
│   ├── POST /refresh           ✅ Renovar access token
│   ├── POST /logout            ✅ Fazer logout
│   └── GET  /me                ✅ Dados do usuário autenticado
│
├── /mercados (Mercados)
│   ├── GET  /                  ⏳ Listar todos (paginado)
│   ├── GET  /{id}              ⏳ Detalhes de um mercado
│   ├── GET  /proximos          ⏳ Buscar próximos (autenticado)
│   ├── GET  /meus              ⏳ Meus mercados (autenticado)
│   ├── POST /                  ⏳ Criar novo (admin)
│   ├── PUT  /{id}              ⏳ Atualizar (admin)
│   ├── DELETE /{id}            ⏳ Deletar (admin)
│   └── POST /{id}/restaurar    ⏳ Restaurar soft delete (admin)
│
├── /avaliacoes (Avaliações)
│   ├── GET  /mercado/{id}      ⏳ Avaliações de um mercado
│   ├── POST /                  ⏳ Criar nova avaliação (autenticado)
│   ├── PUT  /{id}              ⏳ Atualizar própria (autenticado)
│   └── DELETE /{id}            ⏳ Deletar própria (autenticado)
│
├── /comentarios (Comentários)
│   ├── GET  /avaliacao/{id}    ⏳ Comentários de uma avaliação
│   ├── POST /                  ⏳ Criar novo (autenticado)
│   ├── POST /{id}/responder    ⏳ Responder a comentário (autenticado)
│   ├── PUT  /{id}              ⏳ Atualizar próprio (autenticado)
│   └── DELETE /{id}            ⏳ Deletar próprio (autenticado)
│
├── /favoritos (Favoritos)
│   ├── GET  /                  ⏳ Meus favoritos (autenticado)
│   ├── POST /{mercadoId}       ⏳ Adicionar aos favoritos (autenticado)
│   └── DELETE /{mercadoId}     ⏳ Remover dos favoritos (autenticado)
│
├── /notificacoes (Notificações)
│   ├── GET  /                  ⏳ Minhas notificações (autenticado)
│   ├── GET  /nao-lidas         ⏳ Notificações não lidas (autenticado)
│   ├── PUT  /{id}/lido         ⏳ Marcar como lido (autenticado)
│   └── DELETE /{id}            ⏳ Deletar notificação (autenticado)
│
├── /promocoes (Promoções)
│   ├── GET  /                  ⏳ Listar todas
│   ├── GET  /{id}              ⏳ Detalhes de uma promoção
│   ├── GET  /mercado/{id}      ⏳ Promoções de um mercado
│   ├── POST /                  ⏳ Criar nova (admin)
│   ├── PUT  /{id}              ⏳ Atualizar (admin)
│   └── DELETE /{id}            ⏳ Deletar (admin)
│
├── /horarios (Horários de Funcionamento)
│   ├── GET  /mercado/{id}      ⏳ Horários de um mercado
│   ├── POST /                  ⏳ Criar novo (admin)
│   ├── PUT  /{id}              ⏳ Atualizar (admin)
│   └── DELETE /{id}            ⏳ Deletar (admin)
│
├── /analytics (Análises)
│   ├── GET  /mercados          ⏳ Estatísticas gerais
│   ├── GET  /mercados/{id}     ⏳ Estatísticas de um mercado
│   ├── GET  /usuarios/{id}     ⏳ Atividades de um usuário (admin)
│   └── GET  /dashboard         ⏳ Dashboard geral (admin)
│
├── /audit (Auditoria)
│   ├── GET  /logs              ⏳ Todos os logs (admin)
│   ├── GET  /logs/usuario/{id} ⏳ Logs de um usuário (admin)
│   ├── GET  /logs/acao/{acao}  ⏳ Logs de uma ação (admin)
│   └── GET  /logs/entidade/{nome} ⏳ Logs de uma entidade (admin)
│
└── /ws (WebSocket)
    └── /notificacoes           ⏳ Notificações em tempo real
```

## 📊 Estatísticas de Endpoints

| Categoria | Criado | Pendente | Total |
|-----------|--------|----------|-------|
| **Autenticação** | 5 | 0 | 5 |
| **Mercados** | 0 | 8 | 8 |
| **Avaliações** | 0 | 4 | 4 |
| **Comentários** | 0 | 5 | 5 |
| **Favoritos** | 0 | 3 | 3 |
| **Notificações** | 0 | 4 | 4 |
| **Promoções** | 0 | 6 | 6 |
| **Horários** | 0 | 4 | 4 |
| **Análises** | 0 | 4 | 4 |
| **Auditoria** | 0 | 4 | 4 |
| **WebSocket** | 0 | 1 | 1 |

**TOTAL: 5 criados / 43 pendentes = 48 endpoints**

---

## 🔐 Segurança dos Endpoints

### Public (Sem autenticação)
```
✓ GET    /api/mercados
✓ GET    /api/mercados/{id}
✓ GET    /api/promocoes
✓ POST   /api/auth/register
✓ POST   /api/auth/login
✓ POST   /api/auth/refresh
✓ GET    /api/swagger-ui.html
```

### Autenticado (Requer JWT válido)
```
✓ GET    /api/auth/me
✓ POST   /api/auth/logout
✓ GET    /api/mercados/proximos
✓ GET    /api/mercados/meus
✓ GET    /api/favoritos
✓ POST   /api/favoritos/{id}
✓ DELETE /api/favoritos/{id}
✓ POST   /api/avaliacoes
✓ GET    /api/notificacoes
✓ ws     /ws/notificacoes
```

### Admin (Requer role ADMIN)
```
✓ POST   /api/mercados
✓ PUT    /api/mercados/{id}
✓ DELETE /api/mercados/{id}
✓ GET    /api/analytics/*
✓ GET    /api/audit/*
✓ POST   /api/promocoes
✓ POST   /api/horarios
```

---

## 📝 Exemplos de Requisições

### 1. Registrar Usuário

**Requisição:**
```bash
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "username": "user123",
  "fullName": "João Silva",
  "password": "Senha@123",
  "confirmPassword": "Senha@123",
  "phoneNumber": "11999999999"
}
```

**Resposta:**
```json
{
  "success": true,
  "message": "Usuário registrado com sucesso",
  "data": {
    "userId": 1,
    "email": "user@example.com",
    "username": "user123",
    "fullName": "João Silva"
  }
}
```

### 2. Fazer Login

**Requisição:**
```bash
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "Senha@123",
  "rememberMe": true
}
```

**Resposta:**
```json
{
  "success": true,
  "message": "Login realizado com sucesso",
  "data": {
    "accessToken": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9...",
    "expiresIn": 900000,
    "userId": 1,
    "email": "user@example.com",
    "username": "user123",
    "fullName": "João Silva",
    "tokenType": "Bearer"
  }
}
```

### 3. Obter Dados do Usuário

**Requisição:**
```bash
GET /api/auth/me
Authorization: Bearer {accessToken}
```

**Resposta:**
```json
{
  "success": true,
  "message": "Dados do usuário obtidos com sucesso",
  "data": {
    "id": 1,
    "email": "user@example.com",
    "username": "user123",
    "fullName": "João Silva",
    "phoneNumber": "11999999999",
    "emailVerified": false,
    "twoFactorEnabled": false,
    "active": true,
    "lastLoginAt": "2026-01-27T10:30:00"
  }
}
```

### 4. Renovar Token

**Requisição:**
```bash
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9..."
}
```

**Resposta:**
```json
{
  "success": true,
  "message": "Token renovado com sucesso",
  "data": {
    "accessToken": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9...",
    "expiresIn": 900000
  }
}
```

### 5. Fazer Logout

**Requisição:**
```bash
POST /api/auth/logout
Content-Type: application/json

{
  "refreshToken": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzUxMiJ9..."
}
```

**Resposta:**
```json
{
  "success": true,
  "message": "Logout realizado com sucesso"
}
```

---

## 🚀 Fluxo de Autenticação Recomendado

```
┌─────────────────────────────────────────────────────────┐
│                    CLIENTE (Frontend)                    │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
            ┌────────────────────┐
            │ POST /auth/register │
            └────────┬───────────┘
                     │
                     ▼
            ┌────────────────────┐
            │ POST /auth/login   │
            └────────┬───────────┘
                     │
        ┌────────────┴────────────┐
        │                         │
        ▼                         ▼
    [Access Token]           [Refresh Token]
    (15 minutos)             (7 dias)
        │
        ├─→ Armazenar em variável/estado
        │
        └─→ Usar em Authorization header
                     │
                     ▼
        ┌─────────────────────────────────┐
        │ GET /api/endpoint                │
        │ Authorization: Bearer {token}   │
        └─────────────────────────────────┘
                     │
        ┌────────────┴────────────┐
        │                         │
        ▼                         ▼
    [Token válido]         [Token expirado]
        │                         │
        └─→ Requisição OK         └─→ POST /auth/refresh
                                      │
                                      ▼
                                  [Novo Access Token]
```

---

## 📚 Padrões de Resposta

### Sucesso (2xx)
```json
{
  "success": true,
  "message": "Operação realizada com sucesso",
  "data": { /* dados */ },
  "timestamp": "2026-01-27T10:30:00Z"
}
```

### Erro (4xx/5xx)
```json
{
  "success": false,
  "error": "ERROR_CODE",
  "message": "Descrição do erro",
  "timestamp": "2026-01-27T10:30:00Z",
  "path": "/api/endpoint"
}
```

---

## 🎯 Próximas Implementações

1. **Priority 1:**
   - `GET /api/mercados` - Listar todos
   - `GET /api/mercados/{id}` - Detalhes
   - `POST /api/avaliacoes` - Criar avaliação
   - `GET /api/avaliacoes/mercado/{id}` - Avaliações do mercado

2. **Priority 2:**
   - `GET /api/mercados/proximos` - Busca por proximidade
   - `POST /api/favoritos/{id}` - Adicionar favorito
   - `GET /api/notificacoes` - Listar notificações

3. **Priority 3:**
   - Admin endpoints (mercados, promoções, horários)
   - Analytics e Audit endpoints
   - WebSocket notificações

---

Desenvolvido em: 27 de janeiro de 2026  
Versão: 1.0.0  
Status: 🟢 10% dos endpoints implementados
