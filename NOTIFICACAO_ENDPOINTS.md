# 🔔 Endpoints - Sistema de Notificações

## Overview
Sistema completo de notificações com suporte a WebSocket para tempo real. Usuários recebem notificações e podem gerenciá-las (marcar como lida, deletar).

---

## 🔐 Endpoints REST Autenticados (USER)

### 1. Criar Notificação
```
POST /api/notificacoes
Authorization: Bearer {token}
Content-Type: application/json
```

**Descrição:** Cria uma nova notificação para o usuário autenticado.

**Request Body:**
```json
{
  "titulo": "Nova avaliação no seu mercado favorito",
  "mensagem": "João Silva avaliou o Supermercado Central com 5 estrelas!",
  "tipo": "AVALIACAO",
  "urlDestino": "/mercados/2/avaliacoes"
}
```

**Campos:**
- `titulo` (required): 3-100 caracteres
- `mensagem` (required): 5-5000 caracteres
- `tipo` (optional): AVALIACAO, FAVORITO, etc (max 50 chars)
- `urlDestino` (optional): Caminho relativo ou URL (max 255 chars)

**Response (201 - CREATED):**
```json
{
  "id": 1,
  "titulo": "Nova avaliação no seu mercado favorito",
  "mensagem": "João Silva avaliou o Supermercado Central com 5 estrelas!",
  "tipo": "AVALIACAO",
  "urlDestino": "/mercados/2/avaliacoes",
  "lida": false,
  "ativa": true,
  "user": {
    "id": 5,
    "username": "joao_silva",
    "fullName": "João Silva",
    "profilePicture": "https://...",
    "createdAt": "2024-01-15T10:30:00"
  },
  "createdAt": "2024-01-22T16:45:30"
}
```

**Erros:**
- 400 BAD REQUEST: Dados inválidos
- 401 UNAUTHORIZED: Token expirado/inválido
- 404 NOT FOUND: Usuário não encontrado

**Exemplos cURL:**
```bash
curl -X POST "http://localhost:8080/api/notificacoes" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Ótimo negócio!",
    "mensagem": "Novo desconto de 20% no Supermercado Central",
    "tipo": "PROMOCAO",
    "urlDestino": "/mercados/2/promocoes"
  }'
```

---

### 2. Listar Minhas Notificações
```
GET /api/notificacoes?page=0&size=20&sort=createdAt,desc
Authorization: Bearer {token}
```

**Descrição:** Retorna todas as notificações do usuário autenticado (paginado).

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
      "titulo": "Nova avaliação no seu mercado favorito",
      "mensagem": "João Silva avaliou o Supermercado Central com 5 estrelas!",
      "tipo": "AVALIACAO",
      "urlDestino": "/mercados/2/avaliacoes",
      "lida": false,
      "ativa": true,
      "user": { ... },
      "createdAt": "2024-01-22T16:45:30"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 10,
  "totalPages": 1
}
```

**Exemplos cURL:**
```bash
curl -X GET "http://localhost:8080/api/notificacoes?page=0&size=20" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 3. Listar Notificações Não Lidas
```
GET /api/notificacoes/nao-lidas?page=0&size=20
Authorization: Bearer {token}
```

**Descrição:** Retorna apenas notificações não lidas do usuário.

**Response (200 - OK):**
```json
{
  "content": [ /* notificações não lidas */ ],
  "page": 0,
  "size": 20,
  "totalElements": 3,
  "totalPages": 1
}
```

**Exemplos cURL:**
```bash
curl -X GET "http://localhost:8080/api/notificacoes/nao-lidas?page=0&size=10" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 4. Obter Detalhes de uma Notificação
```
GET /api/notificacoes/{id}
Authorization: Bearer {token}
```

**Descrição:** Retorna os detalhes de uma notificação específica.

**Parâmetros:**
- `id` (path, required): ID da notificação

**Response (200 - OK):**
```json
{
  "id": 1,
  "titulo": "Nova avaliação no seu mercado favorito",
  "mensagem": "João Silva avaliou o Supermercado Central com 5 estrelas!",
  "tipo": "AVALIACAO",
  "urlDestino": "/mercados/2/avaliacoes",
  "lida": false,
  "ativa": true,
  "user": { ... },
  "createdAt": "2024-01-22T16:45:30"
}
```

**Erros:**
- 404 NOT FOUND: Notificação não encontrada

**Exemplos cURL:**
```bash
curl -X GET "http://localhost:8080/api/notificacoes/1" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 5. Marcar Notificação como Lida
```
PUT /api/notificacoes/{id}/marcar-lida
Authorization: Bearer {token}
```

**Descrição:** Marca uma notificação como lida.

**Parâmetros:**
- `id` (path, required): ID da notificação

**Response (200 - OK):**
```json
{
  "id": 1,
  "titulo": "Nova avaliação no seu mercado favorito",
  "mensagem": "João Silva avaliou o Supermercado Central com 5 estrelas!",
  "tipo": "AVALIACAO",
  "urlDestino": "/mercados/2/avaliacoes",
  "lida": true,
  "ativa": true,
  "user": { ... },
  "createdAt": "2024-01-22T16:45:30"
}
```

**Exemplos cURL:**
```bash
curl -X PUT "http://localhost:8080/api/notificacoes/1/marcar-lida" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 6. Marcar Todas as Notificações como Lidas
```
PUT /api/notificacoes/marcar-todas-lidas
Authorization: Bearer {token}
```

**Descrição:** Marca todas as notificações do usuário como lidas.

**Response (204 - NO CONTENT):** Sem corpo de resposta

**Exemplos cURL:**
```bash
curl -X PUT "http://localhost:8080/api/notificacoes/marcar-todas-lidas" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 7. Deletar Notificação
```
DELETE /api/notificacoes/{id}
Authorization: Bearer {token}
```

**Descrição:** Deleta uma notificação (soft delete).

**Parâmetros:**
- `id` (path, required): ID da notificação

**Response (204 - NO CONTENT):** Sem corpo de resposta

**Erros:**
- 403 FORBIDDEN: Notificação não pertence ao usuário
- 404 NOT FOUND: Notificação não encontrada

**Exemplos cURL:**
```bash
curl -X DELETE "http://localhost:8080/api/notificacoes/1" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 8. Deletar Todas as Notificações
```
DELETE /api/notificacoes
Authorization: Bearer {token}
```

**Descrição:** Deleta todas as notificações do usuário autenticado.

**Response (204 - NO CONTENT):** Sem corpo de resposta

**Exemplos cURL:**
```bash
curl -X DELETE "http://localhost:8080/api/notificacoes" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

### 9. Contar Notificações Não Lidas
```
GET /api/notificacoes/contar/nao-lidas
Authorization: Bearer {token}
```

**Descrição:** Retorna o número de notificações não lidas.

**Response (200 - OK):**
```json
3
```

**Exemplos cURL:**
```bash
curl -X GET "http://localhost:8080/api/notificacoes/contar/nao-lidas" \
  -H "Authorization: Bearer eyJhbGc..."
```

---

## 🌐 WebSocket - Notificações em Tempo Real

### Conexão WebSocket
```
ws://localhost:8080/ws/notificacoes
```

**Descrição:** Conexão WebSocket para receber notificações em tempo real.

### Fluxo de Conexão

#### 1. Conectar ao WebSocket
```javascript
const ws = new WebSocket('ws://localhost:8080/ws/notificacoes');

ws.onopen = function() {
  // Enviar mensagem de conectar
  ws.send(JSON.stringify({
    userId: 5,
    action: 'connect'
  }));
};

ws.onmessage = function(event) {
  const notificacao = JSON.parse(event.data);
  console.log('Notificação recebida:', notificacao);
  // Atualizar UI com nova notificação
};

ws.onerror = function(error) {
  console.error('Erro WebSocket:', error);
};

ws.onclose = function() {
  console.log('Desconectado do servidor');
};
```

#### 2. Desconectar (Opcional)
```javascript
ws.send(JSON.stringify({
  userId: 5,
  action: 'disconnect'
}));

ws.close();
```

### Formato de Notificação (WebSocket)
```json
{
  "id": 1,
  "titulo": "Nova avaliação no seu mercado favorito",
  "mensagem": "João Silva avaliou o Supermercado Central com 5 estrelas!",
  "tipo": "AVALIACAO",
  "urlDestino": "/mercados/2/avaliacoes",
  "lida": false,
  "ativa": true,
  "user": { ... },
  "createdAt": "2024-01-22T16:45:30"
}
```

---

## 📊 Estrutura de Resposta (NotificacaoResponse)

```json
{
  "id": 1,
  "titulo": "Nova avaliação no seu mercado favorito",
  "mensagem": "João Silva avaliou o Supermercado Central com 5 estrelas!",
  "tipo": "AVALIACAO",
  "urlDestino": "/mercados/2/avaliacoes",
  "lida": false,
  "ativa": true,
  "user": {
    "id": 5,
    "username": "joao_silva",
    "fullName": "João Silva",
    "profilePicture": "https://...",
    "createdAt": "2024-01-15T10:30:00"
  },
  "createdAt": "2024-01-22T16:45:30"
}
```

**Campos:**
- `id`: ID único da notificação
- `titulo`: Assunto (3-100 caracteres)
- `mensagem`: Corpo da mensagem (5-5000 caracteres)
- `tipo`: Tipo de notificação (AVALIACAO, FAVORITO, etc)
- `urlDestino`: Link para onde navegar ao clicar
- `lida`: Se foi lida ou não
- `ativa`: Se está ativa (não deletada)
- `user`: Dados do usuário que recebeu
- `createdAt`: Data de criação

---

## 🔄 Fluxo de Exemplo - Gerenciar Notificações

### Passo 1: Conectar ao WebSocket
```javascript
const ws = new WebSocket('ws://localhost:8080/ws/notificacoes');
ws.onopen = () => {
  ws.send(JSON.stringify({ userId: 5, action: 'connect' }));
};
```

### Passo 2: Receber notificação em tempo real
```javascript
ws.onmessage = (event) => {
  const notificacao = JSON.parse(event.data);
  console.log('Notificação recebida:', notificacao);
  // Mostrar toast/badge com nova notificação
};
```

### Passo 3: Contar notificações não lidas
```bash
curl -X GET "http://localhost:8080/api/notificacoes/contar/nao-lidas" \
  -H "Authorization: Bearer token"
# Response: 5
```

### Passo 4: Listar notificações não lidas
```bash
curl -X GET "http://localhost:8080/api/notificacoes/nao-lidas?page=0&size=10" \
  -H "Authorization: Bearer token"
```

### Passo 5: Marcar como lida ao clicar
```bash
curl -X PUT "http://localhost:8080/api/notificacoes/1/marcar-lida" \
  -H "Authorization: Bearer token"
```

### Passo 6: Navegar para URL destino
```javascript
notificacao.urlDestino; // "/mercados/2/avaliacoes"
window.location.href = notificacao.urlDestino;
```

---

## ⚠️ Restrições e Validações

### Título
- Mínimo: 3 caracteres
- Máximo: 100 caracteres
- Campo obrigatório

### Mensagem
- Mínimo: 5 caracteres
- Máximo: 5000 caracteres
- Campo obrigatório

### Tipo
- Padrão: UPPERCASE_SNAKE_CASE (AVALIACAO, FAVORITO, etc)
- Máximo: 50 caracteres
- Opcional

### URL Destino
- Deve começar com / (relativa) ou http/https
- Máximo: 255 caracteres
- Opcional

---

## 🛠️ Troubleshooting

**Erro 401 Unauthorized**
- Token expirado ou inválido
- Verifique o header Authorization

**Erro 403 Forbidden**
- Tentativa de modificar notificação de outro usuário
- Verifique se a notificação pertence a você

**Erro 404 Not Found**
- Notificação não existe
- Notificação foi deletada
- Usuário não encontrado

**WebSocket não conecta**
- Verifique se a URL está correta: ws://localhost:8080/ws/notificacoes
- Envie mensagem de connect após onopen
- Verifique logs do servidor

**Notificações não chegam em tempo real**
- Verifique se a conexão WebSocket está aberta
- Mensagens são enviadas apenas para usuários conectados
- Para offline, use a API REST para sincronizar

---

## 📈 Use Cases Principais

### Use Case 1: Sistema notifica quando mercado é avaliado
1. User B avalia Supermercado Central (mercado favorito de User A)
2. Sistema cria notificação para User A
3. WebSocket envia em tempo real se User A está conectado
4. User A vê badge/toast com "Nova avaliação"
5. User A clica, é levado para a página de avaliações

### Use Case 2: Sincronizar notificações offline
1. App estava offline
2. User volta online
3. App faz GET /api/notificacoes/nao-lidas
4. App atualiza local com notificações pendentes
5. User marca como lida ao ver

### Use Case 3: Notificações de promoção (broadcast)
1. Admin cria promoção no mercado
2. Sistema busca todos os usuários que favoritaram
3. Cria notificação para cada um (broadcastNotificacao)
4. WebSocket envia para os que estão online
5. REST API armazena para os que estão offline

---

## 🔍 Queries SQL Geradas

### Buscar Notificações Não Lidas
```sql
SELECT * FROM notificacoes
WHERE user_id = ? AND lida = false AND ativa = true
ORDER BY created_at DESC
LIMIT ? OFFSET ?
```

### Contar Não Lidas
```sql
SELECT COUNT(*) FROM notificacoes
WHERE user_id = ? AND lida = false AND ativa = true
```

### Marcar Todas como Lidas
```sql
UPDATE notificacoes SET lida = true
WHERE user_id = ?
```

---

## 📝 Notas de Implementação

- **WebSocket**: Conexão por usuário para notificações em tempo real
- **Offline**: Notificações armazenadas no banco para sincronização depois
- **Broadcast**: Suporta enviar para múltiplos usuários
- **Soft Delete**: `ativa = false` mantém histórico
- **Índices**: Otimizados para queries por usuário e status lida
- **Performance**: Notificações não lidas sempre retornam primeiro (asc by createdAt)
