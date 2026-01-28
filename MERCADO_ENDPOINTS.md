# 🚀 MERCADO - Endpoints Implementados (Fase 2.1)

## Status: ✅ COMPLETO (11 endpoints)

---

## 📋 Endpoints Públicos (Sem autenticação)

### 1. GET /api/mercados
**Lista todos os mercados aprovados (paginado)**
- **Status**: ✅ Implementado
- **Autenticação**: Não
- **Parâmetros**:
  - `page` (query): Número da página (padrão: 0)
  - `size` (query): Tamanho da página (padrão: 20, máx: 100)
  - `sort` (query): Campo para ordenação (padrão: nome,asc)
- **Resposta**: `Page<MercadoResponsePublic>` com 200 mercados
- **Exemplo**:
  ```bash
  curl -X GET "http://localhost:8080/api/mercados?page=0&size=20&sort=nome,asc"
  ```

### 2. GET /api/mercados/{id}
**Obtém detalhes de um mercado (resposta pública)**
- **Status**: ✅ Implementado
- **Autenticação**: Não
- **Parâmetros**:
  - `id` (path): ID do mercado (required)
- **Resposta**: `MercadoResponsePublic`
- **Exemplos de Resposta**:
  ```json
  {
    "success": true,
    "message": "Mercado obtido com sucesso",
    "data": {
      "id": 1,
      "nome": "Mercado Central",
      "descricao": "Maior mercado da região...",
      "bairro": "Centro",
      "estado": "SP",
      "latitude": -23.5505,
      "longitude": -46.6333,
      "fotoCapa": "url...",
      "fotoLogo": "url...",
      "avaliacaoMedia": 4.5,
      "totalAvaliacoes": 120,
      "phone1": "(11) 98765-4321",
      "email": "contato@mercado.com",
      "website": "https://mercado.com",
      "distancia": null
    }
  }
  ```

### 3. GET /api/mercados/proximos
**Busca mercados próximos por geolocalização (Haversine)**
- **Status**: ✅ Implementado
- **Autenticação**: Não
- **Parâmetros**:
  - `latitude` (query): Latitude do usuário (required, ex: -23.5505)
  - `longitude` (query): Longitude do usuário (required, ex: -46.6333)
  - `distancia` (query): Distância máxima em metros (required, ex: 5000)
  - `limit` (query): Limite de resultados (opcional, máx: 100, padrão: 20)
- **Resposta**: `List<MercadoResponsePublic>` com distância calculada
- **Exemplo**:
  ```bash
  curl -X GET "http://localhost:8080/api/mercados/proximos?latitude=-23.5505&longitude=-46.6333&distancia=5000&limit=10"
  ```
- **Resposta com Distância**:
  ```json
  {
    "success": true,
    "message": "Encontrados 10 mercados próximos",
    "data": [
      {
        "id": 1,
        "nome": "Mercado Central",
        ...
        "distancia": 1234.56
      }
    ]
  }
  ```

---

## 🔐 Endpoints Autenticados (Usuário)

### 4. POST /api/mercados
**Cria novo mercado**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Papel Requerido**: USER, ADMIN
- **Body**: `CreateMercadoRequest`
- **Resposta**: `MercadoResponse` com status 201 CREATED
- **Validações**:
  - Nome: 3-100 caracteres
  - Descrição: 10-1000 caracteres
  - Endereço: 5-200 caracteres
  - Coordenadas: Dentro do Brasil
  - Telefone: Formato (XX) XXXXX-XXXX
  - Email: Formato válido
- **Exemplo**:
  ```bash
  curl -X POST "http://localhost:8080/api/mercados" \
    -H "Authorization: Bearer {token}" \
    -H "Content-Type: application/json" \
    -d '{
      "nome": "Novo Mercado",
      "descricao": "Descrição do novo mercado...",
      "endereco": "Rua Exemplo, 123",
      "bairro": "Bairro",
      "estado": "SP",
      "cep": "01310-100",
      "latitude": -23.5505,
      "longitude": -46.6333,
      "phone1": "(11) 98765-4321",
      "phone2": "(11) 98765-4322",
      "email": "contato@novo.com",
      "website": "https://novo.com"
    }'
  ```

### 5. GET /api/mercados/meus
**Lista mercados do usuário autenticado**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Parâmetros**: Paginação (page, size, sort)
- **Resposta**: `Page<MercadoResponse>`
- **Exemplo**:
  ```bash
  curl -X GET "http://localhost:8080/api/mercados/meus" \
    -H "Authorization: Bearer {token}"
  ```

### 6. PUT /api/mercados/{id}
**Atualiza mercado (apenas proprietário)**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Body**: `UpdateMercadoRequest` (campos opcionais)
- **Resposta**: `MercadoResponse`
- **Validação**: Usuário deve ser proprietário
- **Exemplo**:
  ```bash
  curl -X PUT "http://localhost:8080/api/mercados/1" \
    -H "Authorization: Bearer {token}" \
    -H "Content-Type: application/json" \
    -d '{
      "nome": "Mercado Atualizado",
      "descricao": "Nova descrição...",
      "phone1": "(11) 99999-8888"
    }'
  ```

### 7. DELETE /api/mercados/{id}
**Deleta mercado (soft delete, apenas proprietário)**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Resposta**: Mensagem de sucesso
- **Validação**: Usuário deve ser proprietário
- **Exemplo**:
  ```bash
  curl -X DELETE "http://localhost:8080/api/mercados/1" \
    -H "Authorization: Bearer {token}"
  ```

### 8. POST /api/mercados/{id}/restaurar
**Restaura mercado deletado (apenas proprietário)**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Resposta**: `MercadoResponse`
- **Validação**: Usuário deve ser proprietário e mercado deve estar deletado
- **Exemplo**:
  ```bash
  curl -X POST "http://localhost:8080/api/mercados/1/restaurar" \
    -H "Authorization: Bearer {token}"
  ```

---

## 👑 Endpoints Admin

### 9. POST /api/mercados/{id}/aprovar
**Aprova mercado para aparecer no listado público**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Papel Requerido**: ADMIN
- **Parâmetros**:
  - `motivo` (query): Motivo da aprovação (opcional)
- **Resposta**: `MercadoResponse`
- **Exemplo**:
  ```bash
  curl -X POST "http://localhost:8080/api/mercados/1/aprovar?motivo=Informações+válidas" \
    -H "Authorization: Bearer {token}"
  ```

### 10. POST /api/mercados/{id}/rejeitar
**Rejeita mercado e notifica proprietário**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Papel Requerido**: ADMIN
- **Parâmetros**:
  - `motivo` (query): Motivo da rejeição (required)
- **Resposta**: `MercadoResponse`
- **Exemplo**:
  ```bash
  curl -X POST "http://localhost:8080/api/mercados/1/rejeitar?motivo=Informações+incompletas" \
    -H "Authorization: Bearer {token}"
  ```

### 11. POST /api/mercados/{id}/desativar
**Desativa mercado (remove do listado público)**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Papel Requerido**: ADMIN
- **Resposta**: `MercadoResponse`
- **Exemplo**:
  ```bash
  curl -X POST "http://localhost:8080/api/mercados/1/desativar" \
    -H "Authorization: Bearer {token}"
  ```

### 12. POST /api/mercados/{id}/ativar
**Ativa mercado (inclui no listado público)**
- **Status**: ✅ Implementado
- **Autenticação**: Sim (Bearer Token)
- **Papel Requerido**: ADMIN
- **Resposta**: `MercadoResponse`
- **Exemplo**:
  ```bash
  curl -X POST "http://localhost:8080/api/mercados/1/ativar" \
    -H "Authorization: Bearer {token}"
  ```

---

## 📊 Fluxo Típico

```
1. Usuário faz GET /api/mercados/proximos
   ↓
2. Retorna lista de mercados próximos com distância
   ↓
3. Usuário faz GET /api/mercados/{id} para ver detalhes
   ↓
4. Usuário proprietário faz PUT /api/mercados/{id} para atualizar
   ↓
5. Admin aprova com POST /api/mercados/{id}/aprovar
   ↓
6. Mercado aparece em GET /api/mercados
```

---

## 📝 Classes Criadas

| Classe | Linha | Responsabilidade |
|--------|------|-----------------|
| `MercadoValidator.java` | ~190 | Validações de regras de negócio |
| `MercadoConverter.java` | ~90 | Conversão Entity ↔ DTO |
| `MercadoService.java` | ~380 | Lógica de negócio CRUD + Geolocalização |
| `MercadoController.java` | ~480 | Endpoints REST |

**Total**: ~1140 linhas de código

---

## ✨ Recursos Implementados

- ✅ CRUD completo (Create, Read, Update, Delete)
- ✅ Soft delete com restauração
- ✅ Busca por geolocalização (Haversine algorithm)
- ✅ Paginação inteligente
- ✅ Validações completas
- ✅ Roles/Autorização (USER, ADMIN)
- ✅ Documentação Swagger automática
- ✅ Tratamento centralizado de erros
- ✅ Logging estruturado
- ✅ Transações otimizadas

---

## 🧪 Como Testar

### Usando cURL:

1. **Registre um usuário** (já implementado em AuthController):
   ```bash
   curl -X POST "http://localhost:8080/api/auth/register" \
     -H "Content-Type: application/json" \
     -d '{
       "email": "usuario@teste.com",
       "username": "usuario",
       "fullName": "Usuário Teste",
       "password": "Senha123!",
       "confirmPassword": "Senha123!",
       "phoneNumber": "(11) 98765-4321"
     }'
   ```

2. **Faça login**:
   ```bash
   curl -X POST "http://localhost:8080/api/auth/login" \
     -H "Content-Type: application/json" \
     -d '{
       "email": "usuario@teste.com",
       "password": "Senha123!"
     }'
   ```
   Copie o `accessToken` da resposta.

3. **Crie um mercado**:
   ```bash
   curl -X POST "http://localhost:8080/api/mercados" \
     -H "Authorization: Bearer {token}" \
     -H "Content-Type: application/json" \
     -d '{
       "nome": "Meu Mercado",
       "descricao": "Descrição detalhada do mercado...",
       "endereco": "Rua A, 123",
       "bairro": "Bairro A",
       "estado": "SP",
       "cep": "01310-100",
       "latitude": -23.5505,
       "longitude": -46.6333,
       "phone1": "(11) 98765-4321",
       "email": "mercado@teste.com"
     }'
   ```

4. **Busque mercados próximos**:
   ```bash
   curl -X GET "http://localhost:8080/api/mercados/proximos?latitude=-23.5505&longitude=-46.6333&distancia=10000&limit=5"
   ```

---

## 📚 Próximos Passos

1. Sistema de Avaliações (AvaliacaoController)
2. Sistema de Comentários (ComentarioController)
3. Sistema de Favoritos (FavoritoController)
4. Notificações em tempo real (WebSocket)
5. Testes automatizados

---

Criado em: 27 de janeiro de 2026  
Status: ✅ Fase 2.1 Completa
