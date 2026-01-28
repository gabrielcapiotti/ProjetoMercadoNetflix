# 📱 Netflix Mercados API

API RESTful de catálogo de mercados com geolocalização desenvolvida em **Java 21** com **Spring Boot 3.2.0**.

## 🎯 Visão Geral

O **Netflix Mercados** é uma plataforma backend completa que permite:

- ✅ Descobrir mercados próximos via geolocalização GPS
- ✅ Avaliar e comentar sobre mercados
- ✅ Gerenciar favoritos
- ✅ Receber notificações em tempo real
- ✅ Visualizar promoções e horários de funcionamento
- ✅ Análises e auditoria de operações

## 🚀 Quick Start

### Pré-requisitos

- **Java 21** instalado
- **Maven 3.8+** instalado
- **Docker e Docker Compose** (para containerização)
- **PostgreSQL 12+** ou **H2** (desenvolvimento)

### Instalação Local

```bash
# 1. Clone o repositório
git clone https://github.com/seu-usuario/projeto-netflix-mercados.git
cd ProjetoMercadoNetflix

# 2. Configure as variáveis de ambiente
export JWT_SECRET="sua-chave-super-segura"
export CORS_ALLOWED_ORIGINS="http://localhost:3000"

# 3. Compile o projeto
mvn clean compile

# 4. Execute a aplicação
mvn spring-boot:run

# 5. Acesse a documentação
http://localhost:8080/api/swagger-ui.html
```

### Instalação com Docker Compose

```bash
# Inicie todos os containers
docker-compose up -d

# Verificar logs
docker-compose logs -f app

# Parar containers
docker-compose down
```

## 📋 Estrutura do Projeto

```
ProjetoMercadoNetflix/
├── src/main/java/com/projetonetflixmercados/
│   ├── config/           # Configurações (JWT, CORS, Security)
│   ├── controller/       # Endpoints REST
│   ├── dto/              # Data Transfer Objects
│   ├── entity/           # Modelos JPA/Hibernate
│   ├── repository/       # Acesso aos dados
│   ├── service/          # Lógica de negócio
│   ├── security/         # Autenticação/Autorização
│   ├── exception/        # Tratamento de erros
│   ├── util/             # Funções auxiliares
│   └── elasticsearch/    # Integração Elasticsearch
├── src/main/resources/
│   ├── application.properties  # Configurações
│   └── db/migration/           # Migrações Flyway
├── pom.xml              # Dependências Maven
├── Dockerfile           # Containerização
├── docker-compose.yml   # Orquestração
└── README.md           # Este arquivo
```

## 🔌 Endpoints Principais

### Autenticação
```
POST   /api/auth/register       - Registrar novo usuário
POST   /api/auth/login          - Fazer login
POST   /api/auth/refresh        - Renovar access token
POST   /api/auth/logout         - Logout
GET    /api/auth/me             - Dados do usuário
```

### Mercados
```
GET    /api/mercados                  - Listar todos
GET    /api/mercados/{id}             - Detalhe
GET    /api/mercados/proximos         - Buscar próximos (autenticado)
POST   /api/mercados                  - Criar (admin)
PUT    /api/mercados/{id}             - Atualizar (admin)
DELETE /api/mercados/{id}             - Deletar (admin)
```

### Avaliações
```
GET    /api/avaliacoes/mercado/{id}   - Avaliações de um mercado
POST   /api/avaliacoes                - Criar avaliação
PUT    /api/avaliacoes/{id}           - Atualizar própria
DELETE /api/avaliacoes/{id}           - Deletar própria
```

### Favoritos
```
GET    /api/favoritos       - Meus favoritos
POST   /api/favoritos/{id}  - Adicionar aos favoritos
DELETE /api/favoritos/{id}  - Remover dos favoritos
```

## 🔐 Autenticação

A aplicação usa **JWT (JSON Web Tokens)** para autenticação:

1. **Registre-se** em `/api/auth/register`
2. **Faça login** em `/api/auth/login`
3. Receba um `access_token` e `refresh_token`
4. Inclua o token em cada requisição: `Authorization: Bearer {token}`
5. **Renove o token** usando `/api/auth/refresh` antes da expiração

### Segurança
- ✅ Senhas criptografadas com **BCrypt**
- ✅ Tokens JWT com expiração de **15 minutos**
- ✅ Refresh tokens com expiração de **7 dias**
- ✅ Rate limiting implementado
- ✅ CORS configurável

## 📊 Configurações

### application.properties

```properties
# Banco de Dados
spring.datasource.url=jdbc:postgresql://localhost:5432/netflix_mercados_db
spring.datasource.username=postgres
spring.datasource.password=postgres

# JWT
jwt.secret=sua-chave-super-segura
jwt.expiration=900000
jwt.refresh-expiration=604800000

# CORS
cors.allowed-origins=http://localhost:3000

# Elasticsearch
spring.elasticsearch.rest.uris=http://localhost:9200
```

## 🧪 Testes

```bash
# Executar todos os testes
mvn test

# Com cobertura
mvn test jacoco:report

# Testes de integração
mvn verify
```

## 📚 Documentação

- **Swagger/OpenAPI:** http://localhost:8080/api/swagger-ui.html
- **API Docs JSON:** http://localhost:8080/api/v3/api-docs
- **Guia estrutural completo:** Ver arquivo `STRUCTURAL_GUIDE.md`

## 🛠️ Tecnologias

| Stack | Tecnologia | Versão |
|-------|-----------|--------|
| **Linguagem** | Java | 21 |
| **Framework** | Spring Boot | 3.2.0 |
| **Banco de Dados** | PostgreSQL | 15+ |
| **Busca** | Elasticsearch | 8.0+ |
| **Autenticação** | JWT | JJWT 0.12.3 |
| **Documentação** | OpenAPI/Swagger | 2.0.4 |
| **Cache** | Redis | 7+ (opcional) |

## 📈 Performance

- **Índices de banco:** Otimizados para leitura
- **Connection pooling:** HikariCP
- **Batch processing:** Hibernate batch size 20
- **Caching:** Spring Cache + Redis
- **Paginação:** Suportada em todos os endpoints

## 👥 Roles e Permissões

| Role | Permissões |
|------|-----------|
| **USER** | Ler mercados, avaliar, comentar, favoritos |
| **ADMIN** | Gerenciar mercados, usuários, análises |

## 🐛 Troubleshooting

### Erro: "Connection refused"
```bash
# Inicie o PostgreSQL
docker-compose up postgres -d
```

### Erro: "Invalid JWT"
- Verifique se o token não expirou
- Revogue tokens revogando refresh tokens antigos
- Confirme a chave JWT nos secrets

### Porta 8080 já em uso
```bash
# Mude a porta no docker-compose ou application.properties
server.port=8081
```

## 📝 Logs

Os logs são salvos em: `logs/application.log`

Configurar nível de log:
```properties
logging.level.com.projetonetflixmercados=DEBUG
```

## 🤝 Contribuindo

1. **Fork** do repositório
2. **Branch** para sua feature (`git checkout -b feature/amazing`)
3. **Commit** suas mudanças (`git commit -m 'Add amazing'`)
4. **Push** para a branch (`git push origin feature/amazing`)
5. **Pull Request** para `main`

## 📄 Licença

Este projeto está sob a licença **MIT**. Veja [LICENSE](LICENSE) para detalhes.

## 📞 Suporte

- **Issues:** GitHub Issues
- **Email:** projeto.netflix.mercados@gmail.com
- **Documentação:** [Wiki](../../wiki)

---

**Status:** 🟢 Production Ready  
**Versão:** 1.0.0  
**Última atualização:** 27 de janeiro de 2026
