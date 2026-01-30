# 📚 DOCUMENTAÇÃO COMPLETA DE FUNCIONALIDADES - Netflix Mercados

**Última atualização:** 30/01/2026  
**Status:** ✅ Completo

---

## 📋 Índice de Funcionalidades

1. [🔐 Autenticação e Autorização](#autenticação-e-autorização)
2. [🏪 Gerenciamento de Mercados](#gerenciamento-de-mercados)
3. [⭐ Sistema de Avaliações](#sistema-de-avaliações)
4. [💬 Sistema de Comentários](#sistema-de-comentários)
5. [❤️ Sistema de Favoritos](#sistema-de-favoritos)
6. [🎁 Sistema de Promoções](#sistema-de-promoções)
7. [⏰ Sistema de Horários](#sistema-de-horários)
8. [🔔 Sistema de Notificações](#sistema-de-notificações)
9. [📊 Auditoria e Logs](#auditoria-e-logs)

---

# 🔐 Autenticação e Autorização

## Visão Geral
Sistema completo de autenticação baseado em **JWT (JSON Web Tokens)** com suporte a refresh tokens, logout e recuperação de dados do usuário.

### Tecnologias Utilizadas
- **JWT (jjwt)**: Geração e validação de tokens
- **BCrypt**: Criptografia de senhas
- **Spring Security**: Framework de segurança
- **UserPrincipal**: Objeto customizado para contexto de usuário

### Fluxo de Autenticação

```
┌─────────────┐
│   Cliente   │
└──────┬──────┘
       │
       ├─ POST /auth/register ──────────────┐
       │                                     │
       ├─ POST /auth/login ─────────────────┤
       │                                     ├─→ Backend
       ├─ POST /auth/refresh ───────────────┤
       │                                     │
       └─ POST /auth/logout ────────────────┘
```

## Endpoints de Autenticação

### 1. **POST /auth/register** - Registrar Novo Usuário
**Público** | Sem autenticação

**Request:**
```json
{
  "fullName": "João Silva",
  "email": "joao@example.com",
  "password": "Senha@123",
  "confirmPassword": "Senha@123",
  "phoneNumber": "+55 11 98765-4321"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Usuário criado com sucesso",
  "data": {
    "userId": 1,
    "email": "joao@example.com",
    "fullName": "João Silva"
  },
  "timestamp": "2026-01-30T14:00:00"
}
```

**Validações:**
- Email único na base de dados
- Senha mínimo 6 caracteres
- Senha e confirmação devem ser iguais
- Email válido (formato RFC 5322)

**Processo Interno:**
1. Validar dados de entrada
2. Verificar se email já existe
3. Hash da senha com BCrypt (10 rounds)
4. Salvar usuário com role padrão "USER"
5. Retornar dados do usuário criado

---

### 2. **POST /auth/login** - Autenticar Usuário
**Público** | Sem autenticação

**Request:**
```json
{
  "email": "joao@example.com",
  "password": "Senha@123"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Login realizado com sucesso",
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400
  },
  "timestamp": "2026-01-30T14:00:00"
}
```

**Configuração de Tokens:**
- **Access Token**: Validade 24 horas
- **Refresh Token**: Validade 30 dias
- **Algoritmo**: HS512 (HMAC SHA-512)
- **Secret**: Configurável em `application.properties`

**Processo Interno:**
1. Validar email e senha
2. Buscar usuário no banco
3. Comparar senha com hash usando BCrypt
4. Gerar JWT access token
5. Gerar refresh token
6. Salvar refresh token no banco
7. Retornar ambos os tokens

---

### 3. **POST /auth/refresh** - Renovar Access Token
**Público** | Sem autenticação necessária no endpoint

**Request:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9..."
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

**Processo Interno:**
1. Validar refresh token
2. Verificar se não está expirado
3. Buscar usuário associado
4. Gerar novo access token
5. Opcionalmente gerar novo refresh token
6. Retornar novos tokens

---

### 4. **POST /auth/logout** - Logout do Usuário
**Protegido** | Requer JWT válido no header `Authorization: Bearer {token}`

**Request:**
```
Headers:
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Logout realizado com sucesso"
}
```

**Processo Interno:**
1. Extrair userId do token JWT
2. Buscar e deletar refresh token no banco
3. Invalidar token no cache (se usar Redis)
4. Retornar sucesso

---

### 5. **GET /auth/me** - Obter Dados do Usuário Autenticado
**Protegido** | Requer JWT válido

**Request:**
```
Headers:
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

**Response (200 OK):**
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
    "criadoEm": "2026-01-30T13:00:00",
    "atualizadoEm": "2026-01-30T14:00:00"
  },
  "timestamp": "2026-01-30T14:00:00"
}
```

---

## Estrutura de JWT

**Header:**
```json
{
  "alg": "HS512",
  "typ": "JWT"
}
```

**Payload:**
```json
{
  "sub": "1",
  "email": "joao@example.com",
  "fullName": "João Silva",
  "roles": ["USER"],
  "iat": 1675000000,
  "exp": 1675086400
}
```

**Verificação:** Assinado com secret configurado no backend

---

## Roles e Permissões

| Role | Permissões |
|------|-----------|
| **USER** | Criar/editar próprios mercados, avaliações, comentários, favoritos |
| **ADMIN** | Aprovar mercados, gerenciar promoções, criar horários especiais, visualizar logs |
| **SUPER_ADMIN** | Todas as permissões, incluindo gerenciamento de usuários e sistema |

---

## Tratamento de Erros de Autenticação

| Código | Mensagem | Causa |
|--------|----------|-------|
| **401** | Não autenticado | Token ausente ou inválido |
| **403** | Acesso negado | Usuário sem permissão para ação |
| **400** | Email já existe | Tentativa de registro com email duplicado |
| **400** | Senhas não coincidem | Confirmação de senha incorreta |
| **404** | Usuário não encontrado | Email não existe no sistema |

---

# 🏪 Gerenciamento de Mercados

## Visão Geral
Sistema completo para gerenciar mercados com suporte a buscas geográficas, aprovação por admin, horários especiais e promoções.

### Modelo de Dados
```
┌─────────────────────────────────┐
│        Mercado Entity            │
├─────────────────────────────────┤
│ • id (PK)                        │
│ • nome                           │
│ • descricao                      │
│ • email                          │
│ • telefone                       │
│ • endereco (completo)            │
│ • latitude / longitude           │
│ • owner (FK → User)              │
│ • aprovado (boolean)             │
│ • ativo (boolean)                │
│ • deletado (soft delete)         │
│ • criadoEm / atualizadoEm        │
│ • avaliacoes (OneToMany)         │
│ • promocoes (OneToMany)          │
│ • horarios (OneToMany)           │
└─────────────────────────────────┘
```

## Endpoints de Mercados

### 1. **GET /api/mercados** - Listar Todos os Mercados
**Público** | Paginado

**Query Parameters:**
```
GET /api/mercados?page=0&size=20&sort=nome,asc
```

**Response (200 OK):**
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
        "endereco": "Rua A, 100",
        "latitude": -23.550520,
        "longitude": -46.633308,
        "telefone": "11 3000-0000",
        "avaliacaoMedia": 4.5,
        "totalAvaliacoes": 25,
        "totalFavoritos": 42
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

**Filtros Suportados:**
- `page`: Número da página (0-based)
- `size`: Quantidade de itens por página
- `sort`: Campo para ordenação (padrão: nome)

---

### 2. **GET /api/mercados/{id}** - Obter Detalhes do Mercado
**Público** | Detalhes completos

**Response:**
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
      "id": 1,
      "fullName": "João Silva",
      "email": "joao@example.com"
    },
    "avaliacaoMedia": 4.5,
    "totalAvaliacoes": 25,
    "totalFavoritos": 42,
    "ativo": true,
    "aprovado": true,
    "promocoes": [],
    "horarios": [],
    "criadoEm": "2026-01-20T10:00:00",
    "atualizadoEm": "2026-01-30T14:00:00"
  }
}
```

---

### 3. **GET /api/mercados/meus** - Listar Meus Mercados
**Protegido** | Apenas do usuário autenticado

**Response:**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "nome": "Meu Mercado",
        "aprovado": true,
        "ativo": true,
        "totalAvaliacoes": 15
      }
    ],
    "pageable": { ... }
  }
}
```

---

### 4. **POST /api/mercados** - Criar Novo Mercado
**Protegido** | Role: USER

**Request:**
```json
{
  "nome": "Novo Mercado",
  "descricao": "Descrição do mercado",
  "endereco": "Rua B, 200",
  "latitude": -23.550520,
  "longitude": -46.633308,
  "telefone": "11 3001-1111",
  "email": "novo@mercado.com"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Mercado criado com sucesso",
  "data": {
    "id": 2,
    "nome": "Novo Mercado",
    "aprovado": false,
    "ativo": true
  }
}
```

**Validações:**
- Nome obrigatório (min 3, max 100 caracteres)
- Coordenadas válidas (latitude -90 a 90, longitude -180 a 180)
- Telefone em formato válido
- Email válido

**Processo Interno:**
1. Validar dados de entrada
2. Extrair userId do token JWT
3. Criar mercado com status `aprovado = false`
4. Salvar no banco
5. Disparar notificação para admins
6. Retornar mercado criado

---

### 5. **PUT /api/mercados/{id}** - Atualizar Mercado
**Protegido** | Owner do mercado ou ADMIN

**Request:**
```json
{
  "nome": "Mercado Atualizado",
  "descricao": "Nova descrição",
  "telefone": "11 3002-2222"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Mercado atualizado com sucesso",
  "data": { ... }
}
```

---

### 6. **DELETE /api/mercados/{id}** - Deletar Mercado (Soft Delete)
**Protegido** | Owner ou ADMIN

**Response (204 No Content)**

**Processo Interno:**
- Marca mercado como deletado sem remover dados
- Cascata: soft delete de promoções e avaliações
- Mantém histórico no banco

---

### 7. **POST /api/mercados/{id}/aprovar** - Aprovar Mercado
**Protegido** | Role: ADMIN

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Mercado aprovado com sucesso",
  "data": {
    "id": 1,
    "aprovado": true,
    "ativo": true
  }
}
```

**Processo Interno:**
1. Verificar role ADMIN
2. Validar mercado existe
3. Marcar como aprovado
4. Disparar notificação para owner
5. Publicar evento para analytics

---

# ⭐ Sistema de Avaliações

## Visão Geral
Sistema de avaliações com notas (1-5 estrelas) e comentários textuais, permitindo que usuários avaliem mercados.

### Modelo de Dados
```
┌─────────────────────────────────┐
│    Avaliacao Entity              │
├─────────────────────────────────┤
│ • id (PK)                        │
│ • mercado (FK → Mercado)         │
│ • usuario (FK → User)            │
│ • nota (1-5)                     │
│ • comentario (texto)             │
│ • totalComentarios               │
│ • uteis (count de úteis)         │
│ • denuncias (count de denúncias) │
│ • aprovado (by admin)            │
│ • criadoEm / atualizadoEm        │
└─────────────────────────────────┘
```

## Endpoints de Avaliações

### 1. **GET /api/avaliacoes/mercado/{mercadoId}** - Listar Avaliações do Mercado
**Público** | Paginado

**Response:**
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
          "id": 1,
          "fullName": "João Silva"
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

### 2. **POST /api/avaliacoes** - Criar Avaliação
**Protegido** | Role: USER

**Request:**
```json
{
  "mercadoId": 1,
  "nota": 4,
  "comentario": "Bom atendimento, preços competitivos"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Avaliação criada com sucesso",
  "data": {
    "id": 5,
    "nota": 4,
    "comentario": "Bom atendimento, preços competitivos"
  }
}
```

**Validações:**
- Nota entre 1 e 5
- Comentário máximo 500 caracteres
- Usuário só pode avaliar uma vez por mercado
- Mercado deve existir e estar aprovado

**Processo Interno:**
1. Validar dados
2. Verificar se já existe avaliação do usuário para este mercado
3. Criar avaliação com status `aprovado = false`
4. Disparar notificação ao owner do mercado
5. Recalcular média de avaliações
6. Registrar na auditoria

---

### 3. **PUT /api/avaliacoes/{id}** - Atualizar Avaliação
**Protegido** | Autor da avaliação

**Request:**
```json
{
  "nota": 5,
  "comentario": "Revisando minha avaliação anterior..."
}
```

**Response (200 OK)**

---

### 4. **DELETE /api/avaliacoes/{id}** - Deletar Avaliação
**Protegido** | Autor ou ADMIN

**Response (204 No Content)**

**Cascata:** Deleta também todos os comentários associados

---

### 5. **PUT /api/avaliacoes/{id}/util** - Marcar como Útil
**Protegido** | Role: USER

**Response (200 OK):**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "uteis": 6
  }
}
```

---

### 6. **POST /api/avaliacoes/{id}/denunciar** - Denunciar Avaliação
**Protegido** | Role: USER

**Request:**
```json
{
  "motivo": "Conteúdo inadequado"
}
```

**Response (200 OK):**
```json
{
  "success": true,
  "message": "Denúncia registrada. Será analisada pela administração"
}
```

---

# 💬 Sistema de Comentários

## Visão Geral
Sistema de comentários em árvore (replies) nas avaliações, permitindo discussões entre usuários.

### Modelo de Dados
```
┌─────────────────────────────────┐
│     Comentario Entity            │
├─────────────────────────────────┤
│ • id (PK)                        │
│ • avaliacao (FK → Avaliacao)     │
│ • usuario (FK → User)            │
│ • texto (comentário)             │
│ • respostaA (FK → Comentario)    │ ← Para replies
│ • totalRespostas (count)         │
│ • aprovado (by admin)            │
│ • criadoEm / atualizadoEm        │
└─────────────────────────────────┘
```

## Endpoints de Comentários

### 1. **GET /api/comentarios/avaliacao/{avaliacaoId}** - Listar Comentários
**Público** | Paginado, em árvore

**Response:**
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
        "respostas": [
          {
            "id": 2,
            "texto": "Também concordo!",
            "usuario": { ... }
          }
        ],
        "criadoEm": "2026-01-30T10:30:00"
      }
    ]
  }
}
```

---

### 2. **POST /api/comentarios** - Criar Comentário
**Protegido** | Role: USER

**Request:**
```json
{
  "avaliacaoId": 1,
  "texto": "Excelente observação!",
  "respostaA": null  // null = comentário principal, ID = resposta
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Comentário criado com sucesso",
  "data": { ... }
}
```

**Validações:**
- Texto obrigatório (1-500 caracteres)
- Avaliação deve existir
- Se respostaA informado, deve ser comentário válido

---

### 3. **PUT /api/comentarios/{id}** - Editar Comentário
**Protegido** | Autor

**Request:**
```json
{
  "texto": "Texto atualizado do comentário"
}
```

---

### 4. **DELETE /api/comentarios/{id}** - Deletar Comentário
**Protegido** | Autor ou ADMIN

**Cascata:** Delete de replies se não houver outras respostas

---

# ❤️ Sistema de Favoritos

## Visão Geral
Permite que usuários salvem seus mercados favoritos para acesso rápido.

### Modelo de Dados
```
┌─────────────────────────────────┐
│     Favorito Entity              │
├─────────────────────────────────┤
│ • id (PK)                        │
│ • usuario (FK → User)            │
│ • mercado (FK → Mercado)         │
│ • criadoEm                       │
│ • UNIQUE (usuario, mercado)      │ ← Uma vez por usuário
└─────────────────────────────────┘
```

## Endpoints de Favoritos

### 1. **GET /api/favoritos** - Listar Meus Favoritos
**Protegido** | Paginado

**Response:**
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

### 2. **POST /api/favoritos/{mercadoId}** - Adicionar aos Favoritos
**Protegido** | Role: USER

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Adicionado aos favoritos",
  "data": { ... }
}
```

**Validações:**
- Mercado deve existir
- Não pode adicionar o mesmo mercado duas vezes

---

### 3. **DELETE /api/favoritos/{mercadoId}** - Remover dos Favoritos
**Protegido** | Role: USER

**Response (204 No Content)**

---

# 🎁 Sistema de Promoções

## Visão Geral
Gerenciamento de promoções e descontos oferecidos pelos mercados.

### Modelo de Dados
```
┌─────────────────────────────────┐
│     Promocao Entity              │
├─────────────────────────────────┤
│ • id (PK)                        │
│ • mercado (FK → Mercado)         │
│ • titulo                         │
│ • descricao                      │
│ • percentualDesconto             │
│ • dataInicio                     │
│ • dataFim                        │
│ • ativo                          │
│ • deletado (soft delete)         │
│ • criadoEm / atualizadoEm        │
└─────────────────────────────────┘
```

## Endpoints de Promoções

### 1. **GET /api/promocoes** - Listar Todas as Promoções
**Público** | Paginado

**Response:**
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
        "mercado": { ... },
        "dataInicio": "2026-02-01T00:00:00",
        "dataFim": "2026-02-28T23:59:59",
        "ativo": true
      }
    ]
  }
}
```

---

### 2. **GET /api/promocoes/{id}** - Obter Detalhes da Promoção
**Público**

---

### 3. **GET /api/promocoes/mercado/{mercadoId}** - Listar Promoções do Mercado
**Público**

---

### 4. **GET /api/promocoes/ativas** - Listar Promoções Ativas
**Público**

**Query:**
```
GET /api/promocoes/ativas?page=0&size=20
```

---

### 5. **POST /api/promocoes/mercado/{mercadoId}** - Criar Promoção
**Protegido** | Role: ADMIN ou Owner

**Request:**
```json
{
  "titulo": "Promoção de Verão",
  "descricao": "30% de desconto em frutas",
  "percentualDesconto": 30,
  "dataInicio": "2026-02-01T00:00:00",
  "dataFim": "2026-02-28T23:59:59"
}
```

**Response (201 Created):**
```json
{
  "success": true,
  "message": "Promoção criada com sucesso",
  "data": { ... }
}
```

---

### 6. **PUT /api/promocoes/{id}** - Atualizar Promoção
**Protegido** | Role: ADMIN ou Owner

---

### 7. **DELETE /api/promocoes/{id}** - Deletar Promoção (Soft Delete)
**Protegido** | Role: ADMIN ou Owner

---

# ⏰ Sistema de Horários

## Visão Geral
Gerenciamento de horários de funcionamento e dias especiais (feriados, fechados).

### Modelo de Dados
```
┌─────────────────────────────────┐
│      Horario Entity              │
├─────────────────────────────────┤
│ • id (PK)                        │
│ • mercado (FK → Mercado)         │
│ • diaSemana (0-6)                │
│ • horaAbertura (HH:mm)           │
│ • horaFechamento (HH:mm)         │
│ • aberto (boolean)               │
│ • criadoEm / atualizadoEm        │
└─────────────────────────────────┘

┌─────────────────────────────────┐
│  DiaEspecial Entity              │
├─────────────────────────────────┤
│ • id (PK)                        │
│ • mercado (FK → Mercado)         │
│ • data                           │
│ • tipo (FERIADO, FECHADO)        │
│ • observacao                     │
│ • horaAbertura / Fechamento      │
└─────────────────────────────────┘
```

## Endpoints de Horários

### 1. **GET /api/horarios/mercado/{mercadoId}** - Obter Horários
**Público**

**Response:**
```json
{
  "success": true,
  "data": {
    "horarios": [
      {
        "diaSemana": 0,
        "nomeDia": "Segunda",
        "horaAbertura": "08:00",
        "horaFechamento": "20:00",
        "aberto": true
      }
    ],
    "diasEspeciais": [
      {
        "data": "2026-12-25",
        "tipo": "FERIADO",
        "observacao": "Natal",
        "horaAbertura": "09:00",
        "horaFechamento": "18:00"
      }
    ]
  }
}
```

---

### 2. **POST /api/horarios/mercado/{mercadoId}** - Definir Horários
**Protegido** | Role: ADMIN ou Owner

**Request:**
```json
{
  "horarios": [
    {
      "diaSemana": 0,
      "horaAbertura": "08:00",
      "horaFechamento": "20:00",
      "aberto": true
    }
  ]
}
```

---

### 3. **POST /api/dias-especiais/mercado/{mercadoId}** - Criar Dia Especial
**Protegido** | Role: ADMIN

**Request:**
```json
{
  "data": "2026-12-25",
  "tipo": "FERIADO",
  "observacao": "Natal",
  "horaAbertura": "09:00",
  "horaFechamento": "18:00"
}
```

---

# 🔔 Sistema de Notificações

## Visão Geral
Sistema de notificações em tempo real para informar usuários sobre atividades relevantes.

### Modelo de Dados
```
┌─────────────────────────────────┐
│   Notificacao Entity             │
├─────────────────────────────────┤
│ • id (PK)                        │
│ • usuario (FK → User)            │
│ • tipo (enum)                    │
│ • titulo                         │
│ • mensagem                       │
│ • lido (boolean)                 │
│ • remetente (FK → User)          │
│ • entidadeId (ID da entidade)    │
│ • entidadeTipo (Mercado, etc)    │
│ • criadoEm                       │
└─────────────────────────────────┘
```

## Tipos de Notificação

| Tipo | Descrição | Gatilho |
|------|-----------|---------|
| MERCADO_CRIADO | Novo mercado registrado | Cadastro |
| MERCADO_APROVADO | Mercado aprovado | Admin aprova |
| AVALIACAO_RECEBIDA | Nova avaliação no mercado | Usuário avalia |
| COMENTARIO_RESPOSTA | Resposta no comentário | Novo comentário |
| PROMOCAO_NOVA | Nova promoção disponível | Admin cria |
| FAVORITO_ADICIONADO | Alguém favoritou seu mercado | User adiciona favoritoo |

## Endpoints de Notificações

### 1. **GET /api/notificacoes** - Listar Notificações
**Protegido** | Paginado

**Response:**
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
        "remetente": { ... },
        "entidadeId": 1,
        "entidadeTipo": "AVALIACAO",
        "criadoEm": "2026-01-30T14:00:00"
      }
    ]
  }
}
```

---

### 2. **GET /api/notificacoes/nao-lidas** - Notificações Não Lidas
**Protegido**

**Response:**
```json
{
  "success": true,
  "data": {
    "total": 5,
    "notificacoes": [ ... ]
  }
}
```

---

### 3. **PUT /api/notificacoes/{id}/lido** - Marcar como Lida
**Protegido**

**Response (200 OK)**

---

### 4. **PUT /api/notificacoes/lidas** - Marcar Todas como Lidas
**Protegido**

**Response (200 OK)**

---

### 5. **DELETE /api/notificacoes/{id}** - Deletar Notificação
**Protegido**

**Response (204 No Content)**

---

### 6. **DELETE /api/notificacoes** - Limpar Todas as Notificações
**Protegido**

---

# 📊 Auditoria e Logs

## Visão Geral
Registro completo de todas as ações realizadas no sistema para fins de auditoria e compliance.

### Modelo de Dados
```
┌─────────────────────────────────┐
│    AuditLog Entity               │
├─────────────────────────────────┤
│ • id (PK)                        │
│ • usuario (FK → User)            │
│ • acao (CREATE, UPDATE, DELETE)  │
│ • entidade (Mercado, Avaliacao)  │
│ • entidadeId                     │
│ • dadosAntigos (JSON)            │
│ • dadosNovos (JSON)              │
│ • endereco IP                    │
│ • userAgent (navegador)          │
│ • criadoEm                       │
└─────────────────────────────────┘
```

## Endpoints de Auditoria

### 1. **GET /api/audit/logs** - Listar Todos os Logs
**Protegido** | Role: ADMIN

**Query:**
```
GET /api/audit/logs?page=0&size=50&acao=CREATE&entidade=Mercado
```

**Response:**
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "usuario": {
          "id": 1,
          "email": "admin@example.com"
        },
        "acao": "CREATE",
        "entidade": "Mercado",
        "entidadeId": 5,
        "dadosNovos": {
          "nome": "Novo Mercado",
          "endereco": "Rua B, 200"
        },
        "enderecoIP": "192.168.1.1",
        "userAgent": "Mozilla/5.0...",
        "criadoEm": "2026-01-30T14:00:00"
      }
    ]
  }
}
```

---

### 2. **GET /api/audit/logs/usuario/{usuarioId}** - Logs por Usuário
**Protegido** | Role: ADMIN

---

### 3. **GET /api/audit/logs/entidade/{tipo}/{id}** - Logs de Uma Entidade
**Protegido** | Role: ADMIN

**Query:**
```
GET /api/audit/logs/entidade/Mercado/5
```

---

### 4. **GET /api/audit/logs/acao/{acao}** - Logs por Ação
**Protegido** | Role: ADMIN

**Valores de Ação:** CREATE, UPDATE, DELETE, APPROVE, REJECT

---

# 🔧 Configuração e Comportamento

## Configurações Globais (application.properties)

```properties
# JWT
app.jwtSecret=sua_chave_secreta_muito_segura_aqui
app.jwtExpirationInMs=86400000
app.jwtRefreshExpirationInMs=2592000000

# CORS
cors.allowed-origins=*
cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS,PATCH
cors.allowed-headers=*
cors.max-age=3600

# Database
spring.datasource.url=jdbc:h2:./data/testdb
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Logging
logging.level.root=INFO
logging.level.com.projetonetflixmercados=DEBUG
```

---

## Fluxo de Erros Padrão

Todos os endpoints seguem o padrão de resposta:

```json
{
  "success": false,
  "message": "Descrição do erro",
  "errorCode": "MERCADO_NOT_FOUND",
  "timestamp": "2026-01-30T14:00:00"
}
```

---

**Fim da Documentação - Netflix Mercados v1.0**
