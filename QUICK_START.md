# 🚀 QUICK START - Netflix Mercados API

## 📋 Pré-requisitos

Antes de começar, certifique-se de ter instalado:

- **Java 21** (`java -version`)
- **Maven 3.8+** (`mvn -version`)
- **Docker & Docker Compose** (`docker --version`, `docker-compose --version`)
- **Git** (`git --version`)

## 🏃 Execução Rápida com Docker

A forma mais rápida e fácil de executar o projeto é com Docker Compose.

### 1️⃣ Inicie todos os serviços

```bash
cd ProjetoMercadoNetflix
docker-compose up -d
```

Isso iniciará:
- 🐘 PostgreSQL (porta 5432)
- 🔍 Elasticsearch (porta 9200)
- 💾 Redis (porta 6379)
- 🚀 Spring Boot API (porta 8080)

### 2️⃣ Verifique se está rodando

```bash
docker-compose ps
```

Todos os containers devem estar com status **UP**.

### 3️⃣ Acesse a API

- **Swagger/OpenAPI:** http://localhost:8080/api/swagger-ui.html
- **API Docs JSON:** http://localhost:8080/api/v3/api-docs

### 4️⃣ Teste os endpoints

#### Registrar novo usuário
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "username": "user123",
    "fullName": "João Silva",
    "password": "Senha@123",
    "confirmPassword": "Senha@123",
    "phoneNumber": "11999999999"
  }'
```

#### Fazer login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "Senha@123"
  }'
```

**Resposta esperada:**
```json
{
  "success": true,
  "message": "Login realizado com sucesso",
  "data": {
    "accessToken": "eyJ0eXAiOiJKV1QiLCJhbGc...",
    "refreshToken": "eyJ0eXAiOiJKV1QiLCJhbGc...",
    "expiresIn": 900000,
    "userId": 1,
    "email": "user@example.com",
    "username": "user123",
    "tokenType": "Bearer"
  }
}
```

#### Obter dados do usuário autenticado
```bash
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer {ACCESS_TOKEN}"
```

## 🛑 Parar os containers

```bash
docker-compose down
```

Para remover também os volumes (dados):
```bash
docker-compose down -v
```

---

## 💻 Execução Local (Sem Docker)

Se preferir executar localmente sem Docker:

### 1️⃣ Inicie apenas o PostgreSQL

```bash
docker run --name postgres-netflix -p 5432:5432 \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=netflix_mercados_db \
  -d postgres:15-alpine
```

### 2️⃣ Configure as variáveis de ambiente

```bash
# Linux/Mac
export JWT_SECRET="sua-chave-super-segura-aqui-minimo-32-caracteres"
export CORS_ALLOWED_ORIGINS="http://localhost:3000"

# Windows (PowerShell)
$env:JWT_SECRET="sua-chave-super-segura-aqui-minimo-32-caracteres"
$env:CORS_ALLOWED_ORIGINS="http://localhost:3000"
```

### 3️⃣ Compile o projeto

```bash
mvn clean compile
```

### 4️⃣ Execute a aplicação

```bash
mvn spring-boot:run
```

A aplicação iniciará em: **http://localhost:8080**

---

## 🧪 Testes Automatizados

### Executar todos os testes

```bash
mvn test
```

### Executar testes com cobertura

```bash
mvn test jacoco:report
```

Relatório gerado em: `target/site/jacoco/index.html`

### Testes de integração

```bash
mvn verify
```

---

## 🔧 Troubleshooting

### Erro: "Porta 8080 já em uso"

```bash
# Linux/Mac - Encontre e mate o processo
lsof -i :8080
kill -9 <PID>

# Windows - Use o Task Manager ou:
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Erro: "Connection refused" no PostgreSQL

```bash
# Verifique se o container está rodando
docker ps | grep postgres

# Se não estiver, inicie com docker-compose
docker-compose up postgres -d
```

### Erro: "Invalid JWT token"

- Verifique se o token não expirou (15 minutos)
- Use `/api/auth/refresh` para renovar
- Confirme que `jwt.secret` é o mesmo em ambas as partes

### Erro: "CORS blocked"

Verifique o arquivo `application.properties`:
```properties
cors.allowed-origins=http://localhost:3000
cors.allowed-methods=GET,POST,PUT,DELETE,OPTIONS,PATCH
```

---

## 📚 Próximos Passos

Após a estrutura básica estar rodando:

1. **Implementar Controllers adicionais:**
   - `MercadoController.java`
   - `AvaliacaoController.java`
   - `ComentarioController.java`

2. **Desenvolver Services:**
   - `MercadoService.java`
   - `AvaliacaoService.java`
   - `NotificacaoService.java`

3. **Integrar Frontend:**
   - React/Vue/Angular
   - Chamar endpoints da API
   - Usar JWT para autenticação

4. **Deploy:**
   - Configurar CI/CD com GitHub Actions
   - Deploy em servidor (AWS, Azure, DigitalOcean)
   - Configurar HTTPS/SSL

---

## 📖 Documentação Completa

Para documentação detalhada do projeto, consulte:
- [README.md](README.md) - Visão geral e setup
- [DEVELOPMENT_SUMMARY.md](DEVELOPMENT_SUMMARY.md) - Resumo do desenvolvimento
- [Guia Estrutural](GUIA_ESTRUTURAL.md) - Documentação completa

---

## 🔗 URLs Úteis

| URL | Descrição |
|-----|-----------|
| http://localhost:8080/api/swagger-ui.html | Documentação Swagger |
| http://localhost:8080/api/v3/api-docs | OpenAPI JSON |
| http://localhost:5432 | PostgreSQL |
| http://localhost:9200 | Elasticsearch |
| http://localhost:6379 | Redis |

---

## ✨ Comandos Úteis

```bash
# Ver logs da aplicação
docker-compose logs -f app

# Acessar shell do container
docker exec -it netflix-mercados-api bash

# Acessar banco de dados PostgreSQL
docker exec -it netflix-mercados-db psql -U postgres -d netflix_mercados_db

# Rebuild da aplicação
docker-compose up --build -d

# Verificar saúde dos containers
docker-compose ps
docker stats
```

---

**🎉 Pronto para começar! Qualquer dúvida, consulte a documentação acima.**

Desenvolvido em: 27 de janeiro de 2026  
Versão: 1.0.0
