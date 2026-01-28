# 🎊 FASE 2.1 - SISTEMA DE MERCADOS COMPLETO!

## ✅ O que foi criado

### 4 Arquivos Java (~1140 linhas)

```
src/main/java/com/projetonetflixmercados/
├── validator/
│   └── MercadoValidator.java         ✅ (~190 linhas)
│       • Validações de endereço, coordenadas, contato
│       • Cálculo de distância Haversine
│       • Validação de limites geográficos do Brasil
│
├── converter/
│   └── MercadoConverter.java         ✅ (~90 linhas)
│       • Conversão CreateRequest → Entity
│       • Conversão Entity → Response/ResponsePublic
│       • Suporte a distância calculada
│
├── service/
│   └── MercadoService.java           ✅ (~380 linhas)
│       • CRUD completo (Create, Read, Update, Delete)
│       • Soft delete + Restauração
│       • Busca por proximidade (geolocalização)
│       • Aprovação/Rejeição (admin)
│       • Ativação/Desativação (admin)
│
└── controller/
    └── MercadoController.java        ✅ (~480 linhas)
        • 12 endpoints REST
        • Documentação Swagger completa
        • Autorização por roles
```

### 12 Endpoints REST Implementados

```
┌─────────────────────────────────────────────────────────────┐
│  📍 ENDPOINTS PÚBLICOS (Sem autenticação)                   │
├─────────────────────────────────────────────────────────────┤
│ GET    /api/mercados                    📄 Listar (paginado)
│ GET    /api/mercados/{id}               📄 Detalhes
│ GET    /api/mercados/proximos           📍 Busca geográfica
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  🔐 ENDPOINTS AUTENTICADOS (Role: USER)                    │
├─────────────────────────────────────────────────────────────┤
│ POST   /api/mercados                    ✨ Criar novo
│ GET    /api/mercados/meus               📋 Meus mercados
│ PUT    /api/mercados/{id}               ✏️  Atualizar
│ DELETE /api/mercados/{id}               🗑️  Deletar (soft)
│ POST   /api/mercados/{id}/restaurar     ♻️  Restaurar
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  👑 ENDPOINTS ADMIN (Role: ADMIN)                           │
├─────────────────────────────────────────────────────────────┤
│ POST   /api/mercados/{id}/aprovar       ✅ Aprovar
│ POST   /api/mercados/{id}/rejeitar      ❌ Rejeitar
│ POST   /api/mercados/{id}/desativar     ⚫ Desativar
│ POST   /api/mercados/{id}/ativar        🟢 Ativar
└─────────────────────────────────────────────────────────────┘
```

---

## 🎯 Funcionalidades Principais

### 1️⃣ CRUD Completo
```java
// Criar
POST /api/mercados
Body: { nome, descricao, endereco, latitude, longitude, ... }

// Ler (3 variações)
GET /api/mercados              // Todos aprovados (público)
GET /api/mercados/{id}         // Detalhes (público)
GET /api/mercados/meus         // Meus mercados (autenticado)

// Atualizar
PUT /api/mercados/{id}
Body: { nome, descricao, ... } // Campos opcionais

// Deletar (Soft Delete)
DELETE /api/mercados/{id}      // Marca como deletado
POST /api/mercados/{id}/restaurar  // Restaura
```

### 2️⃣ Busca Geolocalizada
```bash
GET /api/mercados/proximos?latitude=-23.5505&longitude=-46.6333&distancia=5000

Resposta:
[
  {
    "id": 1,
    "nome": "Mercado Central",
    "latitude": -23.5510,
    "longitude": -46.6340,
    "distancia": 1234.56  // em metros
  },
  { ... }
]
```

**Algoritmo**: Haversine Distance (fórmula precisa para Terra)
- ✅ Valida coordenadas dentro do Brasil
- ✅ Distância máxima: 50km
- ✅ Suporta paginação (limit)

### 3️⃣ Validações Robustas
```
✅ Nome: 3-100 caracteres
✅ Descrição: 10-1000 caracteres
✅ Endereço: 5-200 caracteres
✅ Bairro: até 100 caracteres
✅ CEP: formato brasileiro
✅ Latitude: -33.7398 a 5.2716
✅ Longitude: -73.9830 a -34.8176
✅ Telefone: (XX) XXXXX-XXXX
✅ Email: formato válido
✅ Website: http/https obrigatório
```

### 4️⃣ Controle de Acesso
```
Role: USER
├── Pode criar mercados (pendente aprovação)
├── Pode ver/editar seus próprios mercados
├── Pode deletar/restaurar seus mercados
└── Pode buscar mercados públicos

Role: ADMIN
├── Pode aprovar/rejeitar mercados
├── Pode ativar/desativar qualquer mercado
├── Pode editar qualquer mercado (em desenvolvimento)
└── Acesso ao dashboard de análises
```

### 5️⃣ Fluxo de Aprovação
```
[Usuário cria mercado]
         ↓
    Mercado salvo com aprovado=false
         ↓
[Admin revisa e aprova/rejeita]
         ↓
POST /api/mercados/{id}/aprovar
         ↓
Mercado aparece em:
- GET /api/mercados
- GET /api/mercados/proximos
```

---

## 📊 Estatísticas

| Métrica | Valor |
|---------|-------|
| **Total de linhas** | ~1.140 |
| **Classes Java** | 4 |
| **Endpoints** | 12 |
| **Métodos Service** | 12 |
| **Validações** | 15+ |
| **Documentação** | Swagger completa |

---

## 🧪 Exemplos de Uso Completo

### Cenário 1: Usuário cria e gerencia mercado

```bash
# 1. Login
TOKEN=$(curl -s -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"user@test.com","password":"pass123"}' \
  | jq -r '.data.accessToken')

# 2. Criar mercado
MERCADO_ID=$(curl -s -X POST "http://localhost:8080/api/mercados" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Mercado do João",
    "descricao": "Melhor mercado da região com produtos frescos",
    "endereco": "Rua Principal, 123",
    "bairro": "Centro",
    "estado": "SP",
    "latitude": -23.5505,
    "longitude": -46.6333,
    "phone1": "(11) 98765-4321",
    "email": "joao@mercado.com"
  }' | jq -r '.data.id')

# 3. Atualizar mercado
curl -X PUT "http://localhost:8080/api/mercados/$MERCADO_ID" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"phone2": "(11) 3333-4444"}'

# 4. Ver meus mercados
curl -X GET "http://localhost:8080/api/mercados/meus" \
  -H "Authorization: Bearer $TOKEN"

# 5. Deletar mercado
curl -X DELETE "http://localhost:8080/api/mercados/$MERCADO_ID" \
  -H "Authorization: Bearer $TOKEN"

# 6. Restaurar mercado
curl -X POST "http://localhost:8080/api/mercados/$MERCADO_ID/restaurar" \
  -H "Authorization: Bearer $TOKEN"
```

### Cenário 2: Admin aprova mercado

```bash
# Login como admin
ADMIN_TOKEN=$(curl -s -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@mercados.com","password":"admin123"}' \
  | jq -r '.data.accessToken')

# Aprovar mercado
curl -X POST "http://localhost:8080/api/mercados/1/aprovar" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -H "Content-Type: application/json"

# Mercado aparece no listado público
curl -X GET "http://localhost:8080/api/mercados"
```

### Cenário 3: Usuário busca mercados próximos

```bash
# Buscar mercados em um raio de 5km
curl -X GET "http://localhost:8080/api/mercados/proximos?latitude=-23.5505&longitude=-46.6333&distancia=5000&limit=10"

# Resposta com distâncias calculadas
{
  "success": true,
  "message": "Encontrados 3 mercados próximos",
  "data": [
    {
      "id": 1,
      "nome": "Mercado Central",
      "bairro": "Centro",
      "avaliacaoMedia": 4.5,
      "distancia": 234.56
    },
    {
      "id": 2,
      "nome": "Mercado do João",
      "bairro": "Vila",
      "avaliacaoMedia": 4.2,
      "distancia": 1456.78
    },
    {
      "id": 3,
      "nome": "Mercado Orgânico",
      "bairro": "Jardins",
      "avaliacaoMedia": 4.8,
      "distancia": 3234.56
    }
  ]
}
```

---

## 📚 Documentação Gerada

Arquivo criado: **MERCADO_ENDPOINTS.md**
- Detalhes de cada endpoint
- Exemplos completos com cURL
- Fluxos típicos
- Instruções de teste

---

## ✨ Características Técnicas

✅ **Transações**: @Transactional em operações críticas
✅ **Logging**: Estruturado com SLF4J em cada operação
✅ **Validação**: 3 níveis (Bean, Service, Custom)
✅ **Paginação**: Inteligente com Sort automático
✅ **Cache**: Preparado para @Cacheable (proximal)
✅ **Soft Delete**: Auditoria completa
✅ **Autorização**: @PreAuthorize com roles
✅ **Documentação**: Swagger @Operation em todos endpoints
✅ **Erros**: GlobalExceptionHandler centralizado
✅ **Performance**: Índices otimizados no banco

---

## 🚀 Próximas Tarefas (Fase 2.2)

```
[ ] Avaliações (AvaliacaoController - 4 endpoints)
[ ] Comentários (ComentarioController - 5 endpoints)
[ ] Favoritos (FavoritoController - 3 endpoints)
[ ] Notificações (NotificacaoController - 4 endpoints)
[ ] Promoções (PromocaoController - 6 endpoints)
[ ] Horários (HorarioController - 4 endpoints)
```

---

## 🎓 Aprendizados Implementados

1. **Geolocalização**: Haversine distance com validação geográfica
2. **Soft Delete**: Padrão com auditoria mantida
3. **Validação em 3 camadas**: Bean → Service → Custom
4. **Padrão Converter**: Separação clara Entity/DTO
5. **Service Layer**: Lógica centralizada
6. **Autorização granular**: Role-based access control
7. **Paginação eficiente**: Usando Spring Data Pageable
8. **Documentação automática**: Swagger annotations

---

**Status**: 🟢 FASE 2.1 COMPLETA
**Próximo**: 🟡 Começar FASE 2.2 (Sistema de Avaliações)
**Data**: 27 de janeiro de 2026

Quer começar a **Fase 2.2** agora? 🚀
