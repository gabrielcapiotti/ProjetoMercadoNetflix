#!/bin/bash

BASE_URL="http://localhost:8080/api"

echo "================================================"
echo "TESTANDO ENDPOINTS DO MERCADO"
echo "================================================"
echo ""

# 1. Login
echo "=== 1. FAZENDO LOGIN ==="
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@mercados.com","senha":"admin123456"}')

echo "$LOGIN_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$LOGIN_RESPONSE"
echo ""

# Extrair token
TOKEN=$(echo "$LOGIN_RESPONSE" | grep -o '"accessToken":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
    echo "❌ Falha ao obter token. Verifique se o servidor está rodando."
    exit 1
fi

echo "✅ Token obtido: ${TOKEN:0:50}..."
echo ""

# 2. Listar mercados (deve estar vazio inicialmente)
echo "=== 2. LISTAR MERCADOS ==="
curl -s -X GET "$BASE_URL/mercados" \
  -H "Authorization: Bearer $TOKEN" | python3 -m json.tool 2>/dev/null || curl -s -X GET "$BASE_URL/mercados" -H "Authorization: Bearer $TOKEN"
echo ""
echo ""

# 3. Criar um mercado
echo "=== 3. CRIAR MERCADO ==="
CREATE_RESPONSE=$(curl -s -X POST "$BASE_URL/mercados" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Mercado Teste Central",
    "endereco": "Rua das Flores, 123",
    "bairro": "Centro",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01234-567",
    "telefone": "(11) 98765-4321",
    "latitude": -23.5505,
    "longitude": -46.6333,
    "descricao": "Mercado de teste localizado no centro da cidade",
    "categorias": ["Alimentos", "Bebidas", "Limpeza"]
  }')

echo "$CREATE_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$CREATE_RESPONSE"
echo ""

# Extrair ID do mercado criado
MERCADO_ID=$(echo "$CREATE_RESPONSE" | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

if [ -z "$MERCADO_ID" ]; then
    echo "⚠️  Não foi possível extrair o ID do mercado criado"
    MERCADO_ID=1
fi

echo "✅ Mercado criado com ID: $MERCADO_ID"
echo ""

# 4. Buscar mercado específico
echo "=== 4. BUSCAR MERCADO POR ID ($MERCADO_ID) ==="
curl -s -X GET "$BASE_URL/mercados/$MERCADO_ID" \
  -H "Authorization: Bearer $TOKEN" | python3 -m json.tool 2>/dev/null || curl -s -X GET "$BASE_URL/mercados/$MERCADO_ID" -H "Authorization: Bearer $TOKEN"
echo ""
echo ""

# 5. Atualizar mercado
echo "=== 5. ATUALIZAR MERCADO ==="
UPDATE_RESPONSE=$(curl -s -X PUT "$BASE_URL/mercados/$MERCADO_ID" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Mercado Teste Central - ATUALIZADO",
    "endereco": "Rua das Flores, 123 - Sala 10",
    "bairro": "Centro",
    "cidade": "São Paulo",
    "estado": "SP",
    "cep": "01234-567",
    "telefone": "(11) 98765-4321",
    "latitude": -23.5505,
    "longitude": -46.6333,
    "descricao": "Mercado de teste ATUALIZADO com novos produtos",
    "categorias": ["Alimentos", "Bebidas", "Limpeza", "Padaria"]
  }')

echo "$UPDATE_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$UPDATE_RESPONSE"
echo ""
echo ""

# 6. Listar mercados novamente
echo "=== 6. LISTAR MERCADOS APÓS CRIAÇÃO ==="
curl -s -X GET "$BASE_URL/mercados" \
  -H "Authorization: Bearer $TOKEN" | python3 -m json.tool 2>/dev/null || curl -s -X GET "$BASE_URL/mercados" -H "Authorization: Bearer $TOKEN"
echo ""
echo ""

# 7. Buscar mercados por proximidade
echo "=== 7. BUSCAR MERCADOS POR PROXIMIDADE ==="
echo "Buscando mercados próximos a lat: -23.5505, lon: -46.6333, raio: 10km"
curl -s -X GET "$BASE_URL/mercados/proximos?latitude=-23.5505&longitude=-46.6333&raioKm=10" \
  -H "Authorization: Bearer $TOKEN" | python3 -m json.tool 2>/dev/null || curl -s -X GET "$BASE_URL/mercados/proximos?latitude=-23.5505&longitude=-46.6333&raioKm=10" -H "Authorization: Bearer $TOKEN"
echo ""
echo ""

# 8. Deletar mercado
echo "=== 8. DELETAR MERCADO ==="
DELETE_RESPONSE=$(curl -s -X DELETE "$BASE_URL/mercados/$MERCADO_ID" \
  -H "Authorization: Bearer $TOKEN")

echo "$DELETE_RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$DELETE_RESPONSE"
echo ""
echo "✅ Mercado deletado"
echo ""

# 9. Verificar se foi deletado
echo "=== 9. VERIFICAR SE MERCADO FOI DELETADO ==="
curl -s -X GET "$BASE_URL/mercados/$MERCADO_ID" \
  -H "Authorization: Bearer $TOKEN" | python3 -m json.tool 2>/dev/null || curl -s -X GET "$BASE_URL/mercados/$MERCADO_ID" -H "Authorization: Bearer $TOKEN"
echo ""
echo ""

echo "================================================"
echo "TESTES CONCLUÍDOS!"
echo "================================================"
