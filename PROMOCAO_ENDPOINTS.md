# ENDPOINTS DE PROMOÇÕES - Netflix Mercados API

## Visão Geral
Sistema completo de gerenciamento de promoções para mercados, com suporte a períodos de vigência, códigos promocionais e filtros avançados.

## Base URL
```
http://localhost:8080/api/promocoes
```

---

## 1. CRIAR PROMOÇÃO
**Endpoint:** `POST /api/promocoes/mercado/{mercadoId}`  
**Autenticação:** Requerida (ROLE_ADMIN)  
**Status Code:** 201 Created

### Request
```bash
curl -X POST http://localhost:8080/api/promocoes/mercado/1 \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Desconto em Frutas",
    "descricao": "Frutas frescas importadas com até 30% de desconto",
    "foto": "https://cdn.exemplo.com/frutas.jpg",
    "desconto": 30,
    "codigo": "FRUTAS30",
    "dataInicio": "2024-12-01T10:00:00",
    "dataFim": "2024-12-31T23:59:59"
  }'
```

### Response (201 Created)
```json
{
  "id": 1,
  "titulo": "Desconto em Frutas",
  "descricao": "Frutas frescas importadas com até 30% de desconto",
  "foto": "https://cdn.exemplo.com/frutas.jpg",
  "desconto": 30,
  "codigo": "FRUTAS30",
  "ativa": true,
  "dataInicio": "2024-12-01T10:00:00",
  "dataFim": "2024-12-31T23:59:59",
  "mercado": {
    "id": 1,
    "nome": "Mercado Central",
    "endereco": "Rua Principal 100",
    "cidade": "São Paulo",
    "estado": "SP"
  },
  "createdAt": "2024-11-15T08:30:00",
  "updatedAt": "2024-11-15T08:30:00",
  "createdBy": 1,
  "updatedBy": 1
}
```

### Validações
- **Título**: 3-255 caracteres (obrigatório)
- **Descrição**: 10-2000 caracteres (obrigatório)
- **Desconto**: 1-100% (obrigatório)
- **Código**: Apenas letras maiúsculas e números (obrigatório)
- **Data Início**: Deve ser antes da data fim
- **Data Fim**: Não pode estar no passado
- **Mercado**: Deve existir no banco de dados

### Erros Possíveis
```json
// 400 - Dados inválidos
{
  "status": 400,
  "message": "Título deve ter entre 3 e 255 caracteres",
  "timestamp": "2024-11-15T08:30:00"
}

// 401 - Não autenticado
{
  "status": 401,
  "message": "Token JWT inválido ou expirado"
}

// 403 - Sem permissão
{
  "status": 403,
  "message": "Você não tem permissão para realizar essa ação"
}

// 404 - Mercado não encontrado
{
  "status": 404,
  "message": "Mercado não encontrado com ID: 999"
}
```

---

## 2. LISTAR TODAS AS PROMOÇÕES
**Endpoint:** `GET /api/promocoes`  
**Autenticação:** Não requerida  
**Status Code:** 200 OK

### Request
```bash
# Básico
curl http://localhost:8080/api/promocoes

# Com paginação
curl "http://localhost:8080/api/promocoes?page=0&size=10&sort=createdAt,desc"
```

### Query Parameters
| Parâmetro | Tipo | Descrição | Padrão |
|-----------|------|-----------|--------|
| page | int | Número da página (0-indexed) | 0 |
| size | int | Quantidade de registros por página | 20 |
| sort | string | Ordenação (campo,direção) | createdAt,desc |

### Response (200 OK)
```json
{
  "content": [
    {
      "id": 1,
      "titulo": "Desconto em Frutas",
      "descricao": "Frutas frescas com até 30% de desconto",
      "desconto": 30,
      "codigo": "FRUTAS30",
      "ativa": true,
      "dataInicio": "2024-12-01T10:00:00",
      "dataFim": "2024-12-31T23:59:59",
      "mercado": {
        "id": 1,
        "nome": "Mercado Central"
      },
      "createdAt": "2024-11-15T08:30:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20,
    "sort": {
      "empty": false,
      "sorted": true,
      "unsorted": false
    },
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "totalElements": 45,
  "totalPages": 3,
  "last": false,
  "size": 20,
  "number": 0,
  "sort": {
    "empty": false,
    "sorted": true,
    "unsorted": false
  },
  "numberOfElements": 20,
  "first": true,
  "empty": false
}
```

---

## 3. OBTER DETALHES DA PROMOÇÃO
**Endpoint:** `GET /api/promocoes/{id}`  
**Autenticação:** Não requerida  
**Status Code:** 200 OK

### Request
```bash
curl http://localhost:8080/api/promocoes/1
```

### Response (200 OK)
```json
{
  "id": 1,
  "titulo": "Desconto em Frutas",
  "descricao": "Frutas frescas importadas com até 30% de desconto",
  "foto": "https://cdn.exemplo.com/frutas.jpg",
  "desconto": 30,
  "codigo": "FRUTAS30",
  "ativa": true,
  "dataInicio": "2024-12-01T10:00:00",
  "dataFim": "2024-12-31T23:59:59",
  "mercado": {
    "id": 1,
    "nome": "Mercado Central",
    "endereco": "Rua Principal 100",
    "cidade": "São Paulo",
    "estado": "SP",
    "latitude": -23.550520,
    "longitude": -46.633309
  },
  "createdAt": "2024-11-15T08:30:00",
  "updatedAt": "2024-11-15T08:30:00"
}
```

### Erros Possíveis
```json
// 404 - Promoção não encontrada
{
  "status": 404,
  "message": "Promoção não encontrada com ID: 999"
}
```

---

## 4. LISTAR PROMOÇÕES POR MERCADO
**Endpoint:** `GET /api/promocoes/mercado/{mercadoId}`  
**Autenticação:** Não requerida  
**Status Code:** 200 OK

### Request
```bash
# Básico
curl http://localhost:8080/api/promocoes/mercado/1

# Com paginação
curl "http://localhost:8080/api/promocoes/mercado/1?page=0&size=10"
```

### Query Parameters
| Parâmetro | Tipo | Descrição | Padrão |
|-----------|------|-----------|--------|
| page | int | Número da página | 0 |
| size | int | Quantidade por página | 20 |
| sort | string | Ordenação | createdAt,desc |

### Response (200 OK)
```json
{
  "content": [
    {
      "id": 1,
      "titulo": "Desconto em Frutas",
      "desconto": 30,
      "codigo": "FRUTAS30",
      "ativa": true,
      "dataFim": "2024-12-31T23:59:59"
    },
    {
      "id": 2,
      "titulo": "Super Desconto em Vegetais",
      "desconto": 25,
      "codigo": "VEGET25",
      "ativa": true,
      "dataFim": "2024-12-20T23:59:59"
    }
  ],
  "totalElements": 2,
  "totalPages": 1,
  "number": 0,
  "size": 20
}
```

### Erros Possíveis
```json
// 404 - Mercado não encontrado
{
  "status": 404,
  "message": "Mercado não encontrado com ID: 999"
}
```

---

## 5. ATUALIZAR PROMOÇÃO
**Endpoint:** `PUT /api/promocoes/{id}/mercado/{mercadoId}`  
**Autenticação:** Requerida (ROLE_ADMIN)  
**Status Code:** 200 OK

### Request
```bash
curl -X PUT http://localhost:8080/api/promocoes/1/mercado/1 \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Super Desconto em Frutas",
    "desconto": 40
  }'
```

### Campos Atualizáveis (todos opcionais)
- `titulo`: Novo título
- `descricao`: Nova descrição
- `foto`: Nova URL de foto
- `desconto`: Novo percentual
- `codigo`: Novo código
- `dataInicio`: Nova data de início
- `dataFim`: Nova data de fim

### Response (200 OK)
```json
{
  "id": 1,
  "titulo": "Super Desconto em Frutas",
  "descricao": "Frutas frescas com até 40% de desconto",
  "desconto": 40,
  "codigo": "FRUTAS40",
  "ativa": true,
  "updatedAt": "2024-11-15T10:45:00"
}
```

### Erros Possíveis
```json
// 400 - Validação falhou
{
  "status": 400,
  "message": "Desconto não pode ser maior que 100%"
}

// 404 - Promoção não encontrada
{
  "status": 404,
  "message": "Promoção não encontrada com ID: 999"
}

// 400 - Promoção não pertence ao mercado
{
  "status": 400,
  "message": "Esta promoção não pertence ao mercado especificado"
}
```

---

## 6. DELETAR PROMOÇÃO
**Endpoint:** `DELETE /api/promocoes/{id}/mercado/{mercadoId}`  
**Autenticação:** Requerida (ROLE_ADMIN)  
**Status Code:** 204 No Content

### Request
```bash
curl -X DELETE http://localhost:8080/api/promocoes/1/mercado/1 \
  -H "Authorization: Bearer {token}"
```

### Response (204 No Content)
Sem corpo de resposta

### Erros Possíveis
```json
// 404 - Promoção não encontrada
{
  "status": 404,
  "message": "Promoção não encontrada com ID: 999"
}

// 403 - Sem permissão
{
  "status": 403,
  "message": "Você não tem permissão para deletar promoções"
}
```

---

## 7. VALIDAR CÓDIGO DE PROMOÇÃO
**Endpoint:** `GET /api/promocoes/codigo/{codigo}`  
**Autenticação:** Não requerida  
**Status Code:** 200 OK

### Request
```bash
curl http://localhost:8080/api/promocoes/codigo/FRUTAS30
```

### Response (200 OK)
```json
{
  "id": 1,
  "titulo": "Desconto em Frutas",
  "descricao": "Frutas frescas com até 30% de desconto",
  "desconto": 30,
  "codigo": "FRUTAS30",
  "ativa": true,
  "dataInicio": "2024-12-01T10:00:00",
  "dataFim": "2024-12-31T23:59:59",
  "mercado": {
    "id": 1,
    "nome": "Mercado Central"
  }
}
```

### Erros Possíveis
```json
// 404 - Código inválido ou expirado
{
  "status": 404,
  "message": "Código de promoção inválido ou expirado"
}
```

---

## CENÁRIOS DE TESTE

### 1. Criar promoção com vigência futura
```bash
curl -X POST http://localhost:8080/api/promocoes/mercado/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "titulo": "Black Friday 2024",
    "descricao": "Maior desconto do ano",
    "desconto": 50,
    "codigo": "BLACKFRI50",
    "dataInicio": "2024-12-20T00:00:00",
    "dataFim": "2024-12-22T23:59:59"
  }'
```

### 2. Filtrar promoções vigentes de um mercado
```bash
# Obtém apenas promoções ativas do mercado 1
curl "http://localhost:8080/api/promocoes/mercado/1?page=0&size=10&sort=createdAt,desc"
```

### 3. Atualizar desconto de promoção
```bash
curl -X PUT http://localhost:8080/api/promocoes/1/mercado/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "desconto": 35,
    "dataFim": "2024-12-25T23:59:59"
  }'
```

### 4. Validar código antes de aplicar
```bash
# Verifica se código é válido e está vigente
curl http://localhost:8080/api/promocoes/codigo/FRUTAS30
```

### 5. Deletar promoção expirada
```bash
curl -X DELETE http://localhost:8080/api/promocoes/1/mercado/1 \
  -H "Authorization: Bearer $TOKEN"
```

---

## ESTRUTURA DO BANCO DE DADOS

### Tabela: promocao
```sql
CREATE TABLE promocao (
  id SERIAL PRIMARY KEY,
  mercado_id BIGINT NOT NULL REFERENCES mercado(id),
  titulo VARCHAR(255) NOT NULL,
  descricao VARCHAR(2000) NOT NULL,
  foto VARCHAR(500),
  desconto INTEGER NOT NULL CHECK (desconto >= 1 AND desconto <= 100),
  codigo VARCHAR(50) NOT NULL UNIQUE,
  ativa BOOLEAN DEFAULT true,
  data_inicio TIMESTAMP,
  data_fim TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  created_by BIGINT,
  updated_by BIGINT,
  INDEX idx_mercado_ativa (mercado_id, ativa),
  INDEX idx_codigo_ativa (codigo, ativa),
  INDEX idx_data_fim (data_fim)
);
```

---

## OBSERVAÇÕES IMPORTANTES

1. **Soft Delete**: Promoções são marcadas como inativas (ativa=false) e não aparecem em listagens públicas
2. **Vigência**: A data de fim determina automaticamente se a promoção está "vigente"
3. **Código Único**: Cada promoção deve ter um código único em letras maiúsculas
4. **Acesso Público**: Listagens e detalhes podem ser acessados sem autenticação
5. **Administração**: Apenas usuários com ROLE_ADMIN podem criar, atualizar ou deletar promoções
