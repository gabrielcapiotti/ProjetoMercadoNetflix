# ENDPOINTS DE HORÁRIOS - Netflix Mercados API

## Visão Geral
Sistema completo de gerenciamento de horários de funcionamento dos mercados com suporte a horários regulares e dias especiais (feriados).

## Base URL
```
http://localhost:8080/api/horarios
```

---

## 1. CRIAR HORÁRIO
**Endpoint:** `POST /api/horarios/mercado/{mercadoId}`  
**Autenticação:** Requerida (ROLE_ADMIN)  
**Status Code:** 201 Created

### Request
```bash
curl -X POST http://localhost:8080/api/horarios/mercado/1 \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "diaSemana": "MONDAY",
    "horaAbertura": "08:00",
    "horaFechamento": "20:00",
    "aberto": true
  }'
```

### Response (201 Created)
```json
{
  "id": 1,
  "mercadoId": 1,
  "diaSemana": "MONDAY",
  "horaAbertura": "08:00",
  "horaFechamento": "20:00",
  "aberto": true,
  "createdAt": "2024-11-15T08:30:00",
  "updatedAt": "2024-11-15T08:30:00",
  "createdBy": 1,
  "updatedBy": 1
}
```

### Validações
- **Dia Semana**: Obrigatório (MONDAY até SUNDAY)
- **Hora Abertura**: Obrigatória, formato HH:MM (00:00 até 23:59)
- **Hora Fechamento**: Obrigatória, formato HH:MM (00:00 até 23:59)
- **Abertura < Fechamento**: Hora abertura deve ser antes da hora fechamento
- **Horários Distintos**: Não podem ser iguais
- **Mercado**: Deve existir no banco de dados
- **Dia Único**: Não pode haver 2 horários para o mesmo dia

### Erros Possíveis
```json
// 400 - Hora de abertura posterior à de fechamento
{
  "status": 400,
  "message": "Hora de abertura não pode ser posterior à hora de fechamento",
  "timestamp": "2024-11-15T08:30:00"
}

// 409 - Horário já existe para este dia
{
  "status": 409,
  "message": "Horário já existe para MONDAY neste mercado"
}

// 404 - Mercado não encontrado
{
  "status": 404,
  "message": "Mercado não encontrado com ID: 999"
}
```

---

## 2. LISTAR HORÁRIOS DE UM MERCADO
**Endpoint:** `GET /api/horarios/mercado/{mercadoId}`  
**Autenticação:** Não requerida  
**Status Code:** 200 OK

### Request
```bash
curl http://localhost:8080/api/horarios/mercado/1
```

### Response (200 OK)
```json
[
  {
    "id": 1,
    "mercadoId": 1,
    "diaSemana": "MONDAY",
    "horaAbertura": "08:00",
    "horaFechamento": "20:00",
    "aberto": true
  },
  {
    "id": 2,
    "mercadoId": 1,
    "diaSemana": "TUESDAY",
    "horaAbertura": "08:00",
    "horaFechamento": "20:00",
    "aberto": true
  },
  {
    "id": 3,
    "mercadoId": 1,
    "diaSemana": "SATURDAY",
    "horaAbertura": "09:00",
    "horaFechamento": "18:00",
    "aberto": true
  },
  {
    "id": 4,
    "mercadoId": 1,
    "diaSemana": "SUNDAY",
    "horaAbertura": "09:00",
    "horaFechamento": "17:00",
    "aberto": false
  }
]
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

## 3. OBTER HORÁRIO POR DIA
**Endpoint:** `GET /api/horarios/mercado/{mercadoId}/dia/{diaSemana}`  
**Autenticação:** Não requerida  
**Status Code:** 200 OK

### Request
```bash
curl http://localhost:8080/api/horarios/mercado/1/dia/MONDAY
```

### Path Parameters
| Parâmetro | Tipo | Descrição |
|-----------|------|-----------|
| mercadoId | Long | ID do mercado |
| diaSemana | String | Dia (MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY) |

### Response (200 OK)
```json
{
  "id": 1,
  "mercadoId": 1,
  "diaSemana": "MONDAY",
  "horaAbertura": "08:00",
  "horaFechamento": "20:00",
  "aberto": true,
  "createdAt": "2024-11-15T08:30:00",
  "updatedAt": "2024-11-15T08:30:00"
}
```

### Erros Possíveis
```json
// 404 - Horário não encontrado
{
  "status": 404,
  "message": "Horário não encontrado para mercado 1 no dia MONDAY"
}
```

---

## 4. ATUALIZAR HORÁRIO
**Endpoint:** `PUT /api/horarios/{id}/mercado/{mercadoId}`  
**Autenticação:** Requerida (ROLE_ADMIN)  
**Status Code:** 200 OK

### Request
```bash
curl -X PUT http://localhost:8080/api/horarios/1/mercado/1 \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "horaAbertura": "08:30",
    "horaFechamento": "21:00"
  }'
```

### Campos Atualizáveis (todos opcionais)
- `horaAbertura`: Nova hora de abertura
- `horaFechamento`: Nova hora de fechamento
- `aberto`: Novo status

### Response (200 OK)
```json
{
  "id": 1,
  "mercadoId": 1,
  "diaSemana": "MONDAY",
  "horaAbertura": "08:30",
  "horaFechamento": "21:00",
  "aberto": true,
  "updatedAt": "2024-11-15T10:45:00"
}
```

### Erros Possíveis
```json
// 400 - Validação falhou
{
  "status": 400,
  "message": "Hora de abertura não pode ser posterior à hora de fechamento"
}

// 404 - Horário não encontrado
{
  "status": 404,
  "message": "Horário não encontrado com ID: 999"
}
```

---

## 5. DELETAR HORÁRIO
**Endpoint:** `DELETE /api/horarios/{id}/mercado/{mercadoId}`  
**Autenticação:** Requerida (ROLE_ADMIN)  
**Status Code:** 204 No Content

### Request
```bash
curl -X DELETE http://localhost:8080/api/horarios/1/mercado/1 \
  -H "Authorization: Bearer {token}"
```

### Response (204 No Content)
Sem corpo de resposta

### Erros Possíveis
```json
// 404 - Horário não encontrado
{
  "status": 404,
  "message": "Horário não encontrado com ID: 999"
}

// 403 - Sem permissão
{
  "status": 403,
  "message": "Você não tem permissão para deletar horários"
}
```

---

## 6. CRIAR DIA ESPECIAL
**Endpoint:** `POST /api/horarios/{mercadoId}/dias-especiais`  
**Autenticação:** Requerida (ROLE_ADMIN)  
**Status Code:** 201 Created

### Request
```bash
curl -X POST http://localhost:8080/api/horarios/1/dias-especiais \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{
    "data": "2024-12-25",
    "descricao": "Natal",
    "funcionando": false
  }'
```

### Response (201 Created)
```json
{
  "id": 1,
  "mercadoId": 1,
  "data": "2024-12-25",
  "descricao": "Natal",
  "funcionando": false,
  "createdAt": "2024-11-15T08:30:00"
}
```

### Validações
- **Data**: Obrigatória (YYYY-MM-DD)
- **Descrição**: 3-100 caracteres (obrigatório)
- **Funcionando**: Obrigatório (true/false)

### Erros Possíveis
```json
// 400 - Descrição inválida
{
  "status": 400,
  "message": "Descrição do dia especial deve ter entre 3 e 100 caracteres"
}

// 404 - Mercado não encontrado
{
  "status": 404,
  "message": "Mercado não encontrado com ID: 999"
}
```

---

## 7. LISTAR DIAS ESPECIAIS
**Endpoint:** `GET /api/horarios/{mercadoId}/dias-especiais`  
**Autenticação:** Não requerida  
**Status Code:** 200 OK

### Request
```bash
# Básico
curl http://localhost:8080/api/horarios/1/dias-especiais

# Com paginação
curl "http://localhost:8080/api/horarios/1/dias-especiais?page=0&size=10&sort=data,desc"
```

### Query Parameters
| Parâmetro | Tipo | Descrição | Padrão |
|-----------|------|-----------|--------|
| page | int | Número da página | 0 |
| size | int | Quantidade por página | 20 |
| sort | string | Ordenação | data,desc |

### Response (200 OK)
```json
{
  "content": [
    {
      "id": 1,
      "mercadoId": 1,
      "data": "2024-12-25",
      "descricao": "Natal",
      "funcionando": false,
      "createdAt": "2024-11-15T08:30:00"
    },
    {
      "id": 2,
      "mercadoId": 1,
      "data": "2024-12-31",
      "descricao": "Véspera de Ano Novo",
      "funcionando": true,
      "createdAt": "2024-11-15T08:35:00"
    }
  ],
  "totalElements": 2,
  "totalPages": 1,
  "number": 0,
  "size": 20
}
```

---

## 8. DELETAR DIA ESPECIAL
**Endpoint:** `DELETE /api/horarios/{mercadoId}/dias-especiais/{diaEspecialId}`  
**Autenticação:** Requerida (ROLE_ADMIN)  
**Status Code:** 204 No Content

### Request
```bash
curl -X DELETE http://localhost:8080/api/horarios/1/dias-especiais/1 \
  -H "Authorization: Bearer {token}"
```

### Response (204 No Content)
Sem corpo de resposta

### Erros Possíveis
```json
// 404 - Dia especial não encontrado
{
  "status": 404,
  "message": "Dia especial não encontrado com ID: 999"
}
```

---

## CENÁRIOS DE TESTE

### 1. Criar horários para semana completa
```bash
# Segunda a sexta
for day in MONDAY TUESDAY WEDNESDAY THURSDAY FRIDAY; do
  curl -X POST http://localhost:8080/api/horarios/mercado/1 \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d "{
      \"diaSemana\": \"$day\",
      \"horaAbertura\": \"08:00\",
      \"horaFechamento\": \"20:00\",
      \"aberto\": true
    }"
done

# Sábado
curl -X POST http://localhost:8080/api/horarios/mercado/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "diaSemana": "SATURDAY",
    "horaAbertura": "09:00",
    "horaFechamento": "18:00",
    "aberto": true
  }'

# Domingo fechado
curl -X POST http://localhost:8080/api/horarios/mercado/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "diaSemana": "SUNDAY",
    "horaAbertura": "00:00",
    "horaFechamento": "00:00",
    "aberto": false
  }'
```

### 2. Listar horários da semana
```bash
curl http://localhost:8080/api/horarios/mercado/1
```

### 3. Atualizar horário de um dia
```bash
curl -X PUT http://localhost:8080/api/horarios/1/mercado/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "horaAbertura": "08:30",
    "horaFechamento": "21:00"
  }'
```

### 4. Adicionar feriados
```bash
# Natal
curl -X POST http://localhost:8080/api/horarios/1/dias-especiais \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "data": "2024-12-25",
    "descricao": "Natal",
    "funcionando": false
  }'

# Ano Novo (funcionando com horário especial)
curl -X POST http://localhost:8080/api/horarios/1/dias-especiais \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "data": "2024-01-01",
    "descricao": "Ano Novo",
    "funcionando": false
  }'
```

### 5. Listar dias especiais
```bash
curl "http://localhost:8080/api/horarios/1/dias-especiais?page=0&size=10"
```

---

## ESTRUTURA DO BANCO DE DADOS

### Tabela: horario
```sql
CREATE TABLE horario (
  id SERIAL PRIMARY KEY,
  mercado_id BIGINT NOT NULL REFERENCES mercado(id),
  dia_semana VARCHAR(20) NOT NULL,
  hora_abertura TIME NOT NULL,
  hora_fechamento TIME NOT NULL,
  aberto BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  created_by BIGINT,
  updated_by BIGINT,
  UNIQUE KEY uk_mercado_dia (mercado_id, dia_semana),
  INDEX idx_mercado (mercado_id)
);
```

### Tabela: dia_especial
```sql
CREATE TABLE dia_especial (
  id SERIAL PRIMARY KEY,
  mercado_id BIGINT NOT NULL REFERENCES mercado(id),
  data DATE NOT NULL,
  descricao VARCHAR(100) NOT NULL,
  funcionando BOOLEAN DEFAULT false,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_mercado_data (mercado_id, data),
  INDEX idx_mercado_data (mercado_id, data),
  INDEX idx_data_fim (data)
);
```

---

## OBSERVAÇÕES IMPORTANTES

1. **Dias da Semana**: MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY
2. **Formato de Hora**: HH:MM (00:00 até 23:59)
3. **Dia Único**: Cada dia pode ter apenas um horário por mercado
4. **Dias Especiais**: Sobrescrevem os horários regulares
5. **Acesso Público**: Listagens podem ser acessadas sem autenticação
6. **Administração**: Apenas ROLE_ADMIN pode criar/atualizar/deletar
7. **Soft Delete**: Horários não são deletados, apenas marcados como inativos (quando necessário)
