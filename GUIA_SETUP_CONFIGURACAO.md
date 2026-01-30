# 🔧 GUIA DE SETUP E CONFIGURAÇÃO - Netflix Mercados

**Versão:** 1.0  
**Público:** DevOps, Desenvolvedores Backend, Administradores

---

## 📋 Índice

1. [Pré-requisitos](#pré-requisitos)
2. [Configuração Local](#configuração-local)
3. [Configuração em Produção](#configuração-em-produção)
4. [Variáveis de Ambiente](#variáveis-de-ambiente)
5. [Docker e Docker Compose](#docker-e-docker-compose)
6. [CI/CD com GitHub Actions](#cicd-com-github-actions)
7. [Monitoramento e Logs](#monitoramento-e-logs)
8. [Troubleshooting](#troubleshooting)

---

# Pré-requisitos

## Sistema Operacional
- **Linux** (Ubuntu 20.04 LTS ou superior)
- **macOS** (10.15 ou superior)
- **Windows** (com WSL2)

## Software Necessário

| Software | Versão | Propósito |
|----------|--------|----------|
| Java JDK | 17+ | Compilar e rodar backend |
| Maven | 3.9+ | Build e dependências Java |
| Git | 2.30+ | Controle de versão |
| Docker | 20.10+ | Containerização |
| Docker Compose | 2.0+ | Orquestração de containers |
| Node.js | 18+ | Frontend (npm/yarn) |

## Verificar Versões Instaladas

```bash
# Java
java -version
# Esperado: openjdk version "17.x.x"

# Maven
mvn -v
# Esperado: Apache Maven 3.9.x

# Git
git --version
# Esperado: git version 2.30.x

# Docker
docker --version
# Esperado: Docker version 20.10.x

# Node
node --version
# Esperado: v18.x.x
```

---

# Configuração Local

## Passo 1: Clonar o Repositório

```bash
git clone https://github.com/gabrielcapiotti/ProjetoMercadoNetflix.git
cd ProjetoMercadoNetflix
```

## Passo 2: Configurar Variáveis de Ambiente

Criar arquivo `.env` na raiz do projeto:

```bash
# Backend Configuration
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
MAVEN_HOME=/usr/local/maven

# Database
DB_URL=jdbc:h2:./data/testdb
DB_USERNAME=sa
DB_PASSWORD=

# JWT
JWT_SECRET=sua_chave_secreta_super_longa_e_segura_aqui_min_32_caracteres
JWT_EXPIRATION_MS=86400000
JWT_REFRESH_EXPIRATION_MS=2592000000

# CORS
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:3001,http://localhost:3002
CORS_ALLOWED_METHODS=GET,POST,PUT,DELETE,OPTIONS,PATCH
CORS_MAX_AGE=3600

# Logging
LOG_LEVEL=DEBUG
```

## Passo 3: Configurar application.properties

Editar `src/main/resources/application.properties`:

```properties
# Aplicação
spring.application.name=netflix-mercados-api
server.port=8080
server.servlet.context-path=/api

# Database (H2 local)
spring.datasource.url=jdbc:h2:./data/testdb;MODE=PostgreSQL
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.use_sql_comments=true

# H2 Console (apenas desenvolvimento)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Logging
logging.level.root=INFO
logging.level.com.projetonetflixmercados=DEBUG
logging.level.org.springframework.security=DEBUG
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} - %logger{36} - %msg%n

# JWT
app.jwt.secret=${JWT_SECRET:sua_chave_padrao_aqui}
app.jwt.expiration=${JWT_EXPIRATION_MS:86400000}
app.jwt.refresh.expiration=${JWT_REFRESH_EXPIRATION_MS:2592000000}

# CORS
cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:3000,http://localhost:3001,http://localhost:3002}
cors.allowed-methods=${CORS_ALLOWED_METHODS:GET,POST,PUT,DELETE,OPTIONS,PATCH}
cors.allowed-headers=Origin,Accept,X-Requested-With,Content-Type,Access-Control-Request-Method,Access-Control-Request-Headers,Authorization
cors.max-age=${CORS_MAX_AGE:3600}

# Outros
spring.jpa.open-in-view=true
management.endpoints.web.exposure.include=health,metrics,info
```

## Passo 4: Instalar Dependências

```bash
# Backend
mvn clean install -DskipTests

# Frontend
cd frontend
npm install
cd ..
```

## Passo 5: Iniciar Aplicação

### Terminal 1 - Backend

```bash
# Opção 1: Com Maven
mvn spring-boot:run

# Opção 2: Com Java
java -jar target/netflix-mercados-api-1.0.0.jar

# Esperado:
# Tomcat started on port 8080 (http) with context path '/api'
# Started NetflixMercadosApplication in 7.036 seconds
```

### Terminal 2 - Frontend

```bash
cd frontend
npm run dev

# Esperado:
# ➜  Local:   http://localhost:3000/
# ➜  Network: use --host to expose
```

## Passo 6: Verificar Setup

```bash
# Backend Health
curl http://localhost:8080/api/actuator/health

# Esperado:
# {"status":"UP"}

# Frontend
# Acesse http://localhost:3000
# Esperado: Página de registro/login
```

---

# Configuração em Produção

## Passo 1: Preparar Servidor

### AWS EC2 (Exemplo)

```bash
# Conectar ao servidor
ssh -i sua-chave.pem ubuntu@seu-ip

# Atualizar pacotes
sudo apt update && sudo apt upgrade -y

# Instalar Java 17
sudo apt install openjdk-17-jdk-headless -y

# Instalar Maven
sudo apt install maven -y

# Instalar Git
sudo apt install git -y

# Instalar Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Instalar Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

## Passo 2: Configurar HTTPS/SSL

### Usando Let's Encrypt com Certbot

```bash
# Instalar Certbot
sudo apt install certbot python3-certbot-nginx -y

# Gerar certificado
sudo certbot certonly --standalone -d api.netflix-mercados.com

# Certificados em: /etc/letsencrypt/live/api.netflix-mercados.com/
```

### Configurar Spring Boot com HTTPS

Editar `application-prod.properties`:

```properties
# Server HTTPS
server.ssl.key-store=/etc/letsencrypt/live/api.netflix-mercados.com/keystore.p12
server.ssl.key-store-password=${SSL_PASSWORD}
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=tomcat
server.port=443
```

## Passo 3: Deploy com Docker

### Build Docker Image

```bash
# Criar Dockerfile se não existir
docker build -t netflix-mercados-api:1.0.0 .

# Tag para registry
docker tag netflix-mercados-api:1.0.0 seu-registry/netflix-mercados-api:1.0.0

# Push para registry
docker push seu-registry/netflix-mercados-api:1.0.0
```

### Docker Compose Production

Criar `docker-compose-prod.yml`:

```yaml
version: '3.8'

services:
  api:
    image: seu-registry/netflix-mercados-api:1.0.0
    container_name: netflix-mercados-api
    ports:
      - "443:8443"
      - "80:8080"
    environment:
      JAVA_OPTS: "-Xmx1024m -Xms512m"
      SPRING_PROFILES_ACTIVE: prod
      DB_URL: jdbc:postgresql://postgres:5432/netflix_mercados
      DB_USERNAME: ${DB_USERNAME}
      DB_PASSWORD: ${DB_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
    volumes:
      - /etc/letsencrypt/live/api.netflix-mercados.com:/etc/letsencrypt
      - ./logs:/app/logs
    networks:
      - netflix-network
    depends_on:
      - postgres
    restart: unless-stopped

  postgres:
    image: postgres:15-alpine
    container_name: netflix-mercados-db
    environment:
      POSTGRES_DB: netflix_mercados
      POSTGRES_USER: ${DB_USERNAME}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres-data:/var/lib/postgresql/data
    networks:
      - netflix-network
    restart: unless-stopped

  nginx:
    image: nginx:alpine
    container_name: netflix-mercados-nginx
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf:ro
      - /etc/letsencrypt:/etc/letsencrypt:ro
    networks:
      - netflix-network
    depends_on:
      - api
    restart: unless-stopped

volumes:
  postgres-data:

networks:
  netflix-network:
    driver: bridge
```

### Iniciar em Produção

```bash
# Carregar variáveis de ambiente
export $(cat .env.prod | xargs)

# Iniciar serviços
docker-compose -f docker-compose-prod.yml up -d

# Ver logs
docker-compose -f docker-compose-prod.yml logs -f api

# Parar serviços
docker-compose -f docker-compose-prod.yml down
```

---

# Variáveis de Ambiente

## Backend (application.properties)

```properties
# Aplicação
SPRING_APPLICATION_NAME=netflix-mercados-api
SERVER_PORT=8080
SERVER_SERVLET_CONTEXT_PATH=/api

# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/netflix_mercados
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver

# JPA
SPRING_JPA_DATABASE_PLATFORM=org.hibernate.dialect.PostgreSQLDialect
SPRING_JPA_HIBERNATE_DDL_AUTO=update
SPRING_JPA_SHOW_SQL=false

# JWT
APP_JWT_SECRET=sua_chave_super_secreta_min_32_caracteres_aleatoria
APP_JWT_EXPIRATION_IN_MS=86400000
APP_JWT_REFRESH_EXPIRATION_IN_MS=2592000000

# CORS
CORS_ALLOWED_ORIGINS=*
CORS_ALLOWED_METHODS=GET,POST,PUT,DELETE,OPTIONS,PATCH
CORS_ALLOWED_HEADERS=*
CORS_MAX_AGE=3600

# Logging
LOGGING_LEVEL_ROOT=INFO
LOGGING_LEVEL_COM_PROJETONETFLIXMERCADOS=DEBUG

# Email (Opcional)
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=seu-email@gmail.com
MAIL_PASSWORD=sua-senha-app

# Redis (Opcional)
SPRING_REDIS_HOST=localhost
SPRING_REDIS_PORT=6379
SPRING_REDIS_PASSWORD=
```

## Frontend (.env)

```
# Development
VITE_API_URL=http://localhost:8080/api
VITE_ENV=development

# Production
VITE_API_URL=https://api.netflix-mercados.com
VITE_ENV=production
```

---

# Docker e Docker Compose

## Dockerfile

```dockerfile
# Build stage
FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Criar usuário não-root
RUN addgroup -S spring && adduser -S spring -G spring

# Copiar JAR do build stage
COPY --from=builder /app/target/*.jar app.jar

# Mudar propriedade
RUN chown -R spring:spring /app
USER spring

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8080/api/actuator/health || exit 1

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## docker-compose.yml (Desenvolvimento)

```yaml
version: '3.8'

services:
  api:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: netflix-mercados-api
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: dev
      DB_URL: jdbc:h2:./data/testdb
      DB_USERNAME: sa
      DB_PASSWORD: ""
    volumes:
      - .:/app
      - /app/target  # Evita sincronização do target
    networks:
      - netflix-network

  # Exemplo com PostgreSQL
  postgres:
    image: postgres:15-alpine
    container_name: netflix-mercados-db
    environment:
      POSTGRES_DB: netflix_mercados_dev
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres-dev-data:/var/lib/postgresql/data
    networks:
      - netflix-network

volumes:
  postgres-dev-data:

networks:
  netflix-network:
    driver: bridge
```

## Comandos Docker Úteis

```bash
# Build image
docker build -t netflix-mercados:latest .

# Executar container
docker run -d -p 8080:8080 netflix-mercados:latest

# Ver logs
docker logs -f container_id

# Parar container
docker stop container_id

# Remove container
docker rm container_id

# Docker Compose up
docker-compose up -d

# Ver status
docker-compose ps

# Rebuild
docker-compose up --build
```

---

# CI/CD com GitHub Actions

## Arquivo: `.github/workflows/deploy.yml`

```yaml
name: Build and Deploy

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
    - name: Checkout code
      uses: actions/checkout@v3

    - name: Set up Java
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'eclipse-temurin'

    - name: Build with Maven
      run: mvn clean package -DskipTests

    - name: Run tests
      run: mvn test

    - name: Build Docker image
      if: github.ref == 'refs/heads/main'
      run: |
        docker build -t netflix-mercados:${{ github.sha }} .
        docker tag netflix-mercados:${{ github.sha }} netflix-mercados:latest

    - name: Push to Docker Hub
      if: github.ref == 'refs/heads/main'
      env:
        DOCKER_USERNAME: ${{ secrets.DOCKER_USERNAME }}
        DOCKER_PASSWORD: ${{ secrets.DOCKER_PASSWORD }}
      run: |
        echo $DOCKER_PASSWORD | docker login -u $DOCKER_USERNAME --password-stdin
        docker push netflix-mercados:${{ github.sha }}

    - name: Deploy to production
      if: github.ref == 'refs/heads/main'
      run: |
        ssh -i ${{ secrets.DEPLOY_KEY }} ubuntu@${{ secrets.SERVER_IP }} \
          "cd /app && docker-compose pull && docker-compose up -d"
```

---

# Monitoramento e Logs

## Configurar Logging

Criar `logback-spring.xml`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<configuration>
    <property name="LOG_FILE" value="${LOG_FILE:-${LOG_PATH:-${LOG_TEMP:-${java.io.tmpdir:-/tmp}}/}spring.log}"/>

    <!-- Console Appender -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>

    <!-- File Appender -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_FILE}</file>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
        <rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
            <fileNamePattern>${LOG_FILE}.%d{yyyy-MM-dd}.%i.gz</fileNamePattern>
            <maxFileSize>10MB</maxFileSize>
            <maxHistory>10</maxHistory>
        </rollingPolicy>
    </appender>

    <!-- Logger Configuration -->
    <logger name="com.projetonetflixmercados" level="DEBUG"/>
    <logger name="org.springframework" level="INFO"/>
    <logger name="org.springframework.security" level="DEBUG"/>

    <!-- Root Logger -->
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>

    <!-- Profiles -->
    <springProfile name="dev">
        <root level="DEBUG"/>
    </springProfile>

    <springProfile name="prod">
        <root level="INFO"/>
    </springProfile>
</configuration>
```

## Monitoramento com Actuator

Adicionar ao `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

Configurar em `application.properties`:

```properties
# Actuator
management.endpoints.web.exposure.include=health,metrics,info,prometheus
management.endpoint.health.show-details=always
management.metrics.export.prometheus.enabled=true
```

Acessar:
- Health: http://localhost:8080/api/actuator/health
- Metrics: http://localhost:8080/api/actuator/metrics
- Prometheus: http://localhost:8080/api/actuator/prometheus

---

# Troubleshooting

## Problema: Port já em uso

```bash
# Encontrar processo usando porta
lsof -i :8080

# Matar processo
kill -9 <PID>

# Ou mudar porta em application.properties
server.port=8081
```

## Problema: Erro de conexão ao banco H2

```bash
# Verificar se arquivo existe
ls -la data/testdb.mv.db

# Deletar e deixar recriar
rm data/testdb.*

# Reiniciar aplicação
mvn spring-boot:run
```

## Problema: Token JWT inválido

```bash
# Gerar nova chave secreta forte
openssl rand -base64 32

# Adicionar em application.properties
app.jwt.secret=sua_chave_aqui
```

## Problema: CORS bloqueando requisições

```
Erro: "No 'Access-Control-Allow-Origin' header is present"

Solução:
1. Verificar CORS em application.properties
2. Recarregar frontend
3. Limpar cache do navegador
4. Verificar URL exata (http vs https, localhost vs IP)
```

## Problema: Maven build falha

```bash
# Limpar cache Maven
rm -rf ~/.m2/repository

# Rebuild
mvn clean install -DskipTests

# Se ainda falhar, verificar conectividade
mvn help:describe -Dplugin=org.apache.maven.plugins:maven-compiler-plugin
```

## Problema: Docker não inicia

```bash
# Ver erro
docker-compose logs api

# Rebuild tudo
docker-compose down -v
docker-compose build --no-cache
docker-compose up
```

---

**Fim do Guia de Setup e Configuração**
