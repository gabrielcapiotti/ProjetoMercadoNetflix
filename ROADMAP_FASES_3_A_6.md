# ROADMAP - FASES 3, 4, 5 e 6

## 📋 Visão Geral do Projeto

O Netflix Mercados API é um sistema completo de gerenciamento de mercados online com suporte a busca, avaliações, comentários, favoritos, notificações, promoções e horários.

**Status Atual:**
- ✅ Fase 1: Infraestrutura (COMPLETA)
- ✅ Fase 2: Sistema de Mercados (COMPLETA) - 7 subsistemas, 67+ endpoints
- ⏳ Fase 3: Funcionalidades Avançadas (PRÓXIMA)
- ⏳ Fase 4: Integração & Pagamento (PRÓXIMA)
- ⏳ Fase 5: DevOps & Deploy (PRÓXIMA)
- ⏳ Fase 6: Testes (PRÓXIMA)

---

# FASE 3 - FUNCIONALIDADES AVANÇADAS

## 🎯 Objetivos

Implementar capacidades avançadas de busca, análise de dados e visualização com Elasticsearch e criação de um dashboard administrativo.

## 📊 3.1 - Elasticsearch & Busca Full-Text

### Componentes a Criar

#### 1. **ElasticsearchConfig.java**
Configuração do cliente Elasticsearch e índices
```
- RestClient configuration
- ElasticsearchTemplate setup
- Index mappings para Mercado, Promocao, Comentario
```

#### 2. **SearchService.java** (~300 linhas)
Serviço centralizado de busca
```
- searchMercados(String query, Pageable)
- searchPromocoes(String query, Long mercadoId)
- searchComentarios(String query, Long mercadoId)
- advancedSearch(SearchCriteria)
- getSuggestions(String prefix)
- getTrending() - Mercados mais populares
```

#### 3. **SearchRepository interfaces**
```
- ElasticsearchRepository<Mercado, Long>
- ElasticsearchRepository<Promocao, Long>
- ElasticsearchRepository<Comentario, Long>
```

#### 4. **SearchController.java** (~250 linhas)
Endpoints de busca
```
- GET /api/search/mercados?q={query}&page=0
- GET /api/search/promocoes?q={query}&mercado={id}
- GET /api/search/comentarios?q={query}&mercado={id}
- GET /api/search/advanced?filters={...}
- GET /api/search/suggestions?prefix={prefix}
- GET /api/search/trending
```

#### 5. **DTOs de Busca**
```
- SearchQuery.java
- SearchResult.java
- SearchFilters.java
- SearchSuggestion.java
```

#### 6. **IndexManager.java**
Gerenciamento de índices
```
- createIndex(entityType)
- deleteIndex(entityType)
- reindexAll(entityType)
- updateIndexMapping(entityType)
```

### Dependências Maven
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
</dependency>
<dependency>
    <groupId>org.elasticsearch.client</groupId>
    <artifactId>elasticsearch-rest-high-level-client</artifactId>
</dependency>
```

### Índices Elasticsearch
```json
{
  "settings": {
    "number_of_shards": 3,
    "number_of_replicas": 1,
    "analysis": {
      "analyzer": {
        "default": {
          "type": "standard",
          "stopwords": "_portuguese_"
        }
      }
    }
  },
  "mappings": {
    "properties": {
      "id": {"type": "keyword"},
      "nome": {"type": "text", "analyzer": "default"},
      "descricao": {"type": "text", "analyzer": "default"},
      "cidade": {"type": "keyword"},
      "avaliacaoMedia": {"type": "float"},
      "createdAt": {"type": "date"}
    }
  }
}
```

### Endpoints (6 endpoints)
```
GET  /api/search/mercados              - Buscar mercados
GET  /api/search/promocoes             - Buscar promoções
GET  /api/search/comentarios           - Buscar comentários
GET  /api/search/advanced              - Busca avançada com filtros
GET  /api/search/suggestions           - Autocomplete
GET  /api/search/trending              - Tendências
```

---

## 📈 3.2 - Analytics & Estatísticas

### Componentes a Criar

#### 1. **AnalyticsService.java** (~350 linhas)
Coleta e processamento de métricas
```
- getMercadoStats(Long mercadoId)
  - Total avaliações, comentários, favoritos
  - Avaliação média
  - Número de promoções ativas
  - Horário de pico
  
- getPromocaoStats(Long promocaoId)
  - Visualizações (impressões)
  - Cliques (uso de código)
  - Taxa de conversão
  
- getUserStats(Long userId)
  - Compras realizadas
  - Avaliações dadas
  - Favoritos marcados
  
- getGlobalStats()
  - Mercados totais
  - Usuários ativos
  - Transações/dia
  - Cidade com mais busca
```

#### 2. **AnalyticsEvent.java** (Entity)
Tabela para rastrear eventos
```
- id: Long
- userId: Long (FK)
- eventType: String (VIEW, CLICK, SEARCH, FAVORITE, etc)
- entityType: String (MERCADO, PROMOCAO, COMENTARIO)
- entityId: Long
- metadata: JSON
- timestamp: LocalDateTime
```

#### 3. **AnalyticsRepository.java**
```
- findByEntityTypeAndEntityId(String, Long, LocalDate)
- countByEventTypeAndDateBetween(String, LocalDate, LocalDate)
- findTopEntitiesByEventCount(String, int)
```

#### 4. **AnalyticsEventListener.java**
Listener para rastrear eventos automaticamente
```
- @EventListener para operações de CRUD
- Registra eventos de visualização, busca, favorito
```

#### 5. **DashboardController.java** (~300 linhas)
Endpoints para dashboard
```
- GET /api/admin/dashboard/overview       - Visão geral
- GET /api/admin/dashboard/mercados       - Estatísticas de mercados
- GET /api/admin/dashboard/usuarios       - Estatísticas de usuários
- GET /api/admin/dashboard/vendas         - Estatísticas de vendas
- GET /api/admin/dashboard/top-mercados   - Top 10 mercados
- GET /api/admin/dashboard/trending       - Tendências
```

#### 6. **DTOs de Analytics**
```
- MercadoStatsResponse.java
- PromocaoStatsResponse.java
- UserStatsResponse.java
- DashboardOverview.java
- AnalyticsChart.java
```

### Endpoints (6 endpoints)
```
GET  /api/admin/dashboard/overview       - Visão geral do sistema
GET  /api/admin/dashboard/mercados       - Estatísticas de mercados
GET  /api/admin/dashboard/usuarios       - Estatísticas de usuários
GET  /api/admin/dashboard/vendas         - Dados de vendas/promoções
GET  /api/admin/dashboard/top-mercados   - Top 10 mercados
GET  /api/admin/dashboard/trending       - Tendências (busca, mercados, promoções)
```

### Estimativa de Linhas
- ElasticsearchConfig: 80 linhas
- SearchService: 300 linhas
- SearchController: 250 linhas
- AnalyticsService: 350 linhas
- DashboardController: 300 linhas
- DTOs e Repositories: 250 linhas
- **Total Fase 3.2: ~1,530 linhas**

---

## 📊 Resumo Fase 3

### Componentes Totais
- SearchService + Controller (busca)
- AnalyticsService + DashboardController (análise)
- Elasticsearch configuration
- 12+ endpoints de busca e analytics
- 5+ DTOs de busca/analytics

### Endpoints Totais Fase 3: 12+
```
6 endpoints de busca
6 endpoints de analytics/dashboard
```

### Linhas de Código: ~2,000+

---

---

# FASE 4 - INTEGRAÇÃO & PAGAMENTO

## 🎯 Objetivos

Implementar sistema completo de carrinho de compras, checkout e integração com gateway de pagamento (Stripe/PayPal).

## 💳 4.1 - Stripe Integration

### Componentes a Criar

#### 1. **StripeConfig.java**
Configuração do cliente Stripe
```java
@Configuration
public class StripeConfig {
    @Bean
    public Stripe stripeClient() {
        Stripe.apiKey = environment.getProperty("stripe.api.key");
    }
}
```

#### 2. **StripeService.java** (~350 linhas)
Serviço de integração Stripe
```
- createPaymentIntent(amount, currency, metadata)
- processPayment(paymentIntentId, amount)
- refundPayment(paymentIntentId, amount)
- createCustomer(User)
- attachPaymentMethod(customerId, paymentMethodId)
- listPaymentMethods(customerId)
- handleWebhook(event)
```

#### 3. **StripeWebhookHandler.java** (~200 linhas)
Handler para eventos do Stripe
```
- payment_intent.succeeded
- payment_intent.payment_failed
- charge.refunded
- invoice.payment_succeeded
```

#### 4. **StripeController.java** (~250 linhas)
Endpoints de pagamento
```
- POST /api/payments/intent                - Criar payment intent
- POST /api/payments/process               - Processar pagamento
- POST /api/payments/refund                - Reembolsar
- POST /api/payments/webhook               - Webhook do Stripe
- GET  /api/payments/methods               - Listar métodos de pagamento
- POST /api/payments/methods               - Adicionar método de pagamento
```

### Configuration (application.yml)
```yaml
stripe:
  api:
    key: ${STRIPE_API_KEY}
    public_key: ${STRIPE_PUBLIC_KEY}
  webhook:
    secret: ${STRIPE_WEBHOOK_SECRET}
```

---

## 🛒 4.2 - Carrinho de Compras

### Componentes a Criar

#### 1. **CarrinhoItem.java** (Entity)
```java
@Entity
public class CarrinhoItem {
    private Long id;
    private Long usuarioId;
    private Long promocaoId;
    private Integer quantidade;
    private BigDecimal precoUnitario;
    private BigDecimal subtotal;
    private LocalDateTime createdAt;
}
```

#### 2. **CarrinhoService.java** (~300 linhas)
```
- addItem(usuarioId, promocaoId, quantidade)
- removeItem(usuarioId, itemId)
- updateQuantity(itemId, novaQuantidade)
- getCarrinho(usuarioId)
- clearCarrinho(usuarioId)
- calculateTotal(usuarioId)
- validateCarrinho(usuarioId)
```

#### 3. **CarrinhoController.java** (~200 linhas)
```
- GET  /api/carrinho                      - Obter carrinho
- POST /api/carrinho/items                - Adicionar item
- PUT  /api/carrinho/items/{itemId}       - Atualizar quantidade
- DELETE /api/carrinho/items/{itemId}     - Remover item
- DELETE /api/carrinho                    - Limpar carrinho
- GET  /api/carrinho/total                - Calcular total
```

#### 4. **CarrinhoRepository.java**
```
- findByUsuarioId(Long usuarioId)
- findByUsuarioIdAndPromocaoId(Long, Long)
```

#### 5. **DTOs**
```
- CarrinhoItemRequest.java
- CarrinhoItemResponse.java
- CarrinhoResponse.java
```

### Endpoints (6 endpoints)
```
GET  /api/carrinho                   - Obter carrinho do usuário
POST /api/carrinho/items             - Adicionar item ao carrinho
PUT  /api/carrinho/items/{id}        - Atualizar quantidade
DELETE /api/carrinho/items/{id}      - Remover item
DELETE /api/carrinho                 - Limpar carrinho
GET  /api/carrinho/total             - Obter total
```

---

## 📝 4.3 - Pedidos (Orders)

### Componentes a Criar

#### 1. **Pedido.java** (Entity)
```java
@Entity
public class Pedido {
    private Long id;
    private Long usuarioId;
    private OrderStatus status;    // PENDENTE, PROCESSANDO, COMPLETO, CANCELADO
    private BigDecimal total;
    private String desconto;       // Código de promoção usado
    private BigDecimal desconto_percentual;
    private String endereco;
    private String telefone;
    private String paymentIntentId; // Stripe
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @OneToMany
    List<PedidoItem> itens;
}
```

#### 2. **PedidoItem.java** (Entity)
```java
@Entity
public class PedidoItem {
    private Long id;
    private Long pedidoId;
    private Long promocaoId;
    private Integer quantidade;
    private BigDecimal precoUnitario;
    private BigDecimal subtotal;
}
```

#### 3. **PedidoService.java** (~350 linhas)
```
- createPedido(usuarioId, carrinhoId, paymentDetails)
- processPedido(pedidoId)
- completePedido(pedidoId, paymentIntentId)
- cancelPedido(pedidoId)
- getPedido(pedidoId)
- getUserPedidos(usuarioId, Pageable)
- updatePedidoStatus(pedidoId, status)
- validatePedido(pedidoId)
- applyDiscountCode(pedidoId, codigo)
```

#### 4. **PedidoController.java** (~300 linhas)
```
- POST /api/pedidos                       - Criar pedido
- GET  /api/pedidos/{id}                  - Obter detalhes
- GET  /api/pedidos                       - Listar pedidos do usuário
- PUT  /api/pedidos/{id}/status           - Atualizar status
- DELETE /api/pedidos/{id}                - Cancelar pedido
- POST /api/pedidos/{id}/aplicar-cupom   - Aplicar código de desconto
- GET  /api/pedidos/{id}/recibo           - Gerar recibo
```

#### 5. **PedidoRepository.java**
```
- findByUsuarioId(Long usuarioId, Pageable)
- findByStatus(OrderStatus status, Pageable)
- findByPaymentIntentId(String paymentIntentId)
```

#### 6. **DTOs**
```
- CreatePedidoRequest.java
- PedidoResponse.java
- PedidoItemResponse.java
- OrderStatusRequest.java
```

### Endpoints (7 endpoints)
```
POST   /api/pedidos                    - Criar novo pedido
GET    /api/pedidos/{id}               - Obter detalhes do pedido
GET    /api/pedidos                    - Listar pedidos do usuário
PUT    /api/pedidos/{id}/status        - Atualizar status
DELETE /api/pedidos/{id}               - Cancelar pedido
POST   /api/pedidos/{id}/cupom         - Aplicar código de desconto
GET    /api/pedidos/{id}/recibo        - Gerar recibo
```

---

## 🔐 4.4 - Cupons & Descontos

### Componentes a Criar

#### 1. **Cupom.java** (Entity)
```java
@Entity
public class Cupom {
    private Long id;
    private String codigo;              // Código único
    private String descricao;
    private Integer percentualDesconto;  // 1-100%
    private BigDecimal valorMinimo;     // Valor mínimo para usar
    private LocalDateTime dataInicio;
    private LocalDateTime dataFim;
    private Integer usoMaximo;          // Quantidade de usos
    private Integer usoAtual;           // Usos realizados
    private Boolean ativo;
    private LocalDateTime createdAt;
}
```

#### 2. **CupomService.java** (~250 linhas)
```
- validateCupom(codigo, totalPedido)
- useCupom(codigo, pedidoId)
- calculateDiscount(codigo, total)
- createCupom(CreateCupomRequest)
- listCuponsAtivos(Pageable)
- getCupom(codigo)
- decrementUsoCupom(codigo)
```

#### 3. **CupomController.java** (~200 linhas)
```
- POST /api/cupons                       - Criar cupom (admin)
- GET  /api/cupons                       - Listar cupons (admin)
- GET  /api/cupons/validar/{codigo}     - Validar cupom (público)
- PUT  /api/cupons/{id}                  - Atualizar cupom (admin)
- DELETE /api/cupons/{id}                - Deletar cupom (admin)
```

#### 4. **DTOs**
```
- CreateCupomRequest.java
- CupomResponse.java
- ValidateCupomResponse.java
```

### Endpoints (5 endpoints)
```
POST   /api/cupons                     - Criar novo cupom
GET    /api/cupons                     - Listar cupons
GET    /api/cupons/validar/{codigo}    - Validar cupom
PUT    /api/cupons/{id}                - Atualizar cupom
DELETE /api/cupons/{id}                - Deletar cupom
```

---

## 📧 4.5 - Email & Notificação de Pedidos

### Componentes a Criar

#### 1. **EmailService.java** (~200 linhas)
```
- sendOrderConfirmation(Pedido)
- sendOrderShipped(Pedido)
- sendOrderDelivered(Pedido)
- sendRefundEmail(Pedido)
- sendPromotionalEmail(User, Promocao)
```

#### 2. **EmailTemplate (Thymeleaf)**
```
- order-confirmation.html
- order-shipped.html
- order-delivered.html
- refund-notification.html
- promotional-email.html
```

#### 3. **OrderEventListener.java**
```
- @EventListener para eventos de pedido
- Dispara emails automaticamente
```

---

## 📊 Resumo Fase 4

### Componentes Totais
- StripeService + StripeController
- CarrinhoService + CarrinhoController
- PedidoService + PedidoController
- CupomService + CupomController
- EmailService
- 20+ endpoints de pagamento, carrinho, pedidos e cupons
- 15+ DTOs

### Endpoints Totais Fase 4: 20+
```
6 endpoints de pagamento/Stripe
6 endpoints de carrinho
7 endpoints de pedidos
5 endpoints de cupons
```

### Linhas de Código: ~2,200+

---

---

# FASE 5 - DEVOPS & DEPLOYMENT

## 🐳 5.1 - Docker & Containerização

### Arquivos a Criar

#### 1. **Dockerfile** (app)
```dockerfile
FROM openjdk:21-jdk-slim as builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline

COPY src src
RUN mvn clean package -DskipTests

FROM openjdk:21-jdk-slim
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

#### 2. **docker-compose.yml** (stack completo)
```yaml
version: '3.8'

services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/netflix_mercados
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      ELASTICSEARCH_HOST: elasticsearch
      ELASTICSEARCH_PORT: 9200
    depends_on:
      - db
      - elasticsearch
    networks:
      - netflix_network

  db:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: netflix_mercados
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - netflix_network

  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.10.0
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
    ports:
      - "9200:9200"
    volumes:
      - elasticsearch_data:/usr/share/elasticsearch/data
    networks:
      - netflix_network

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    networks:
      - netflix_network

volumes:
  postgres_data:
  elasticsearch_data:

networks:
  netflix_network:
    driver: bridge
```

#### 3. **.dockerignore**
```
.git
.gitignore
.gradle
.idea
target/
*.log
node_modules
.env
.env.local
```

#### 4. **docker-compose.prod.yml** (produção)
Versão otimizada com nginx, healthchecks, etc

---

## 🔄 5.2 - CI/CD Pipeline (GitHub Actions)

### Arquivo: **.github/workflows/ci-cd.yml**

```yaml
name: CI/CD Pipeline

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main, develop ]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 21
      uses: actions/setup-java@v3
      with:
        java-version: '21'
        distribution: 'temurin'
    
    - name: Cache Maven packages
      uses: actions/cache@v3
      with:
        path: ~/.m2
        key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
    
    - name: Build with Maven
      run: mvn clean package
    
    - name: Run Tests
      run: mvn test
    
    - name: Upload Coverage
      uses: codecov/codecov-action@v3
    
    - name: Build Docker Image
      run: docker build -t netflix-mercados:${{ github.sha }} .
    
    - name: Push to Docker Registry
      if: github.ref == 'refs/heads/main'
      run: |
        echo ${{ secrets.DOCKER_PASSWORD }} | docker login -u ${{ secrets.DOCKER_USERNAME }} --password-stdin
        docker tag netflix-mercados:${{ github.sha }} ${{ secrets.DOCKER_USERNAME }}/netflix-mercados:latest
        docker push ${{ secrets.DOCKER_USERNAME }}/netflix-mercados:latest

  deploy:
    needs: build
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Deploy to AWS
      run: |
        # Script de deployment para AWS/Azure
        ./scripts/deploy.sh ${{ secrets.AWS_CREDENTIALS }}
    
    - name: Health Check
      run: |
        curl -f http://api.netflix-mercados.com/actuator/health || exit 1
```

---

## ☁️ 5.3 - AWS Deployment

### Arquivos de Configuração

#### 1. **buildspec.yml** (CodeBuild)
```yaml
version: 0.2

phases:
  pre_build:
    commands:
      - echo Logging in to Amazon ECR...
      - aws ecr get-login-password --region $AWS_DEFAULT_REGION | docker login --username AWS --password-stdin $AWS_ACCOUNT_ID.dkr.ecr.$AWS_DEFAULT_REGION.amazonaws.com
  build:
    commands:
      - echo Build started on `date`
      - mvn clean package
      - docker build -t $IMAGE_REPO_NAME:$IMAGE_TAG .
      - docker tag $IMAGE_REPO_NAME:$IMAGE_TAG $AWS_ACCOUNT_ID.dkr.ecr.$AWS_DEFAULT_REGION.amazonaws.com/$IMAGE_REPO_NAME:$IMAGE_TAG
  post_build:
    commands:
      - echo Pushing the Docker image...
      - docker push $AWS_ACCOUNT_ID.dkr.ecr.$AWS_DEFAULT_REGION.amazonaws.com/$IMAGE_REPO_NAME:$IMAGE_TAG

artifacts:
  files: imageDetail.json
```

#### 2. **terraform/main.tf** (Infrastructure as Code)
```hcl
# RDS PostgreSQL
resource "aws_db_instance" "netflix_mercados_db" {
  identifier     = "netflix-mercados-db"
  engine         = "postgres"
  engine_version = "15.3"
  instance_class = "db.t3.micro"
  allocated_storage = 20
}

# ECS Cluster
resource "aws_ecs_cluster" "netflix_mercados" {
  name = "netflix-mercados-cluster"
}

# ECS Service
resource "aws_ecs_service" "netflix_mercados" {
  name            = "netflix-mercados-service"
  cluster         = aws_ecs_cluster.netflix_mercados.id
  task_definition = aws_ecs_task_definition.netflix_mercados.arn
  desired_count   = 2
}

# Load Balancer
resource "aws_lb" "netflix_mercados" {
  name               = "netflix-mercados-alb"
  internal           = false
  load_balancer_type = "application"
  security_groups    = [aws_security_group.alb.id]
}
```

---

## 🔒 5.4 - Nginx & SSL

### Arquivo: **nginx.conf**
```nginx
upstream app {
    server app:8080;
}

server {
    listen 443 ssl http2;
    server_name api.netflix-mercados.com;
    
    ssl_certificate /etc/nginx/certs/cert.pem;
    ssl_certificate_key /etc/nginx/certs/key.pem;
    
    location / {
        proxy_pass http://app;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
    
    location /ws {
        proxy_pass http://app;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
    }
}

server {
    listen 80;
    server_name api.netflix-mercados.com;
    return 301 https://$server_name$request_uri;
}
```

---

## 📊 Resumo Fase 5

### Componentes Totais
- Dockerfile + docker-compose.yml
- CI/CD Pipeline (GitHub Actions)
- Infrastructure as Code (Terraform)
- Nginx Configuration
- Scripts de deployment

### Tecnologias
- Docker & Docker Compose
- GitHub Actions
- AWS (ECS, RDS, ALB)
- Terraform (IaC)
- Nginx
- SSL/TLS

### Linhas de Código: ~800+

---

---

# FASE 6 - TESTES UNITÁRIOS & INTEGRAÇÃO

## 🧪 Objetivo

Implementar cobertura abrangente de testes com JUnit5 e Mockito, garantindo qualidade e confiabilidade do código.

---

## 6.1 - Testes de Controllers

### Testes a Implementar

#### 1. **MercadoControllerTest.java** (~300 linhas)
```java
@WebMvcTest(MercadoController.class)
public class MercadoControllerTest {
    
    @Test
    void testCreateMercado_Success() { }
    
    @Test
    void testCreateMercado_ValidationError() { }
    
    @Test
    void testSearchMercadosByLocation() { }
    
    @Test
    void testGetMercado_NotFound() { }
    
    @Test
    void testUpdateMercado_Unauthorized() { }
    
    @Test
    void testDeleteMercado_Success() { }
}
```

#### 2. **PromocaoControllerTest.java** (~250 linhas)
```java
@WebMvcTest(PromocaoController.class)
public class PromocaoControllerTest {
    @Test
    void testCreatePromocao_Success() { }
    
    @Test
    void testGetPromocoesByMercado() { }
    
    @Test
    void testValidateCodigo_Success() { }
    
    @Test
    void testUpdatePromocao_Forbidden() { }
}
```

#### 3. **HorarioControllerTest.java** (~250 linhas)
Similar aos anteriores

#### 4. **PedidoControllerTest.java** (~300 linhas)
Similar aos anteriores

#### 5. **SearchControllerTest.java** (~280 linhas)
Testes de busca e filtros

### Total Controller Tests: 5 classes (~1,380 linhas)

---

## 6.2 - Testes de Services

#### 1. **MercadoServiceTest.java** (~400 linhas)
```java
@ExtendWith(MockitoExtension.class)
public class MercadoServiceTest {
    
    @Mock
    MercadoRepository mercadoRepository;
    
    @InjectMocks
    MercadoService mercadoService;
    
    @Test
    void testCreateMercado_Valid() { }
    
    @Test
    void testCreateMercado_InvalidCoordinates() { }
    
    @Test
    void testSearchByLocation_Haversine() { }
    
    @Test
    void testApproveMercado_AdminOnly() { }
}
```

#### 2. **PromocaoServiceTest.java** (~350 linhas)
```java
@ExtendWith(MockitoExtension.class)
public class PromocaoServiceTest {
    
    @Test
    void testCreatePromocao_ValidateDateRange() { }
    
    @Test
    void testCreatePromocao_DuplicateCode() { }
    
    @Test
    void testGetPromocaoByCodigo_Vigente() { }
    
    @Test
    void testGetPromocaoByCodigo_Expirada() { }
}
```

#### 3. **HorarioServiceTest.java** (~300 linhas)
Similar

#### 4. **PedidoServiceTest.java** (~400 linhas)
```java
@ExtendWith(MockitoExtension.class)
public class PedidoServiceTest {
    
    @Test
    void testCreatePedido_Valid() { }
    
    @Test
    void testApplyCupom_ValidCode() { }
    
    @Test
    void testApplyCupom_ExpiredCode() { }
    
    @Test
    void testApplyCupom_MinimumNotMet() { }
}
```

#### 5. **StripeServiceTest.java** (~350 linhas)
Mock Stripe API calls

#### 6. **SearchServiceTest.java** (~300 linhas)
Mock Elasticsearch calls

### Total Service Tests: 6 classes (~2,100 linhas)

---

## 6.3 - Testes de Validators

#### 1. **MercadoValidatorTest.java** (~250 linhas)
```java
public class MercadoValidatorTest {
    
    private MercadoValidator validator;
    
    @BeforeEach
    void setUp() {
        validator = new MercadoValidator();
    }
    
    @Test
    void testValidateCoordinates_Valid() { }
    
    @Test
    void testValidateCoordinates_OutOfRange() { }
    
    @Test
    void testValidateEndereco_Valid() { }
}
```

#### 2. **PromocaoValidatorTest.java** (~200 linhas)

#### 3. **HorarioValidatorTest.java** (~200 linhas)

#### 4. **PedidoValidatorTest.java** (~200 linhas)

### Total Validator Tests: 4 classes (~850 linhas)

---

## 6.4 - Testes de Integração

#### 1. **MercadoIntegrationTest.java** (~350 linhas)
```java
@SpringBootTest
@AutoConfigureMockMvc
public class MercadoIntegrationTest {
    
    @Autowired
    MockMvc mockMvc;
    
    @Autowired
    MercadoRepository mercadoRepository;
    
    @Test
    @Transactional
    void testCreateAndRetrieveMercado() { }
    
    @Test
    @Transactional
    void testUpdateMercado() { }
}
```

#### 2. **PromocaoIntegrationTest.java** (~300 linhas)

#### 3. **PedidoIntegrationTest.java** (~400 linhas)

#### 4. **SearchIntegrationTest.java** (~300 linhas)

### Total Integration Tests: 4 classes (~1,350 linhas)

---

## 6.5 - Testes de Repositório

#### 1. **MercadoRepositoryTest.java** (~200 linhas)
```java
@DataJpaTest
public class MercadoRepositoryTest {
    
    @Autowired
    MercadoRepository repository;
    
    @Test
    void testFindByCidade() { }
    
    @Test
    void testFindByStatusAndAprovacao() { }
}
```

#### 2. **PromocaoRepositoryTest.java** (~150 linhas)

#### 3. **PedidoRepositoryTest.java** (~200 linhas)

### Total Repository Tests: 3 classes (~550 linhas)

---

## 6.6 - Cobertura de Testes

### Target Coverage
```
Controllers:     >80%
Services:        >85%
Repositories:    >90%
Validators:      >95%
Overall:         >80%
```

### Configuração Coverage (pom.xml)
```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.10</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

---

## 📊 Resumo Fase 6

### Testes Criados
- 5 Controller Tests (~1,380 linhas)
- 6 Service Tests (~2,100 linhas)
- 4 Validator Tests (~850 linhas)
- 4 Integration Tests (~1,350 linhas)
- 3 Repository Tests (~550 linhas)

### Total de Testes: 22 classes (~6,230 linhas)

### Coverage Target: >80% global

---

---

# RESUMO GERAL - FASES 3, 4, 5, 6

## 📊 Estatísticas Completas

| Fase | Componentes | Endpoints | LOC | Status |
|------|------------|-----------|-----|--------|
| 1 | Infraestrutura | 5 | 3,500 | ✅ |
| 2 | Mercados | 67 | 7,120 | ✅ |
| **3** | **Busca & Analytics** | **12** | **~2,000** | ⏳ |
| **4** | **Pagamento & Pedidos** | **20** | **~2,200** | ⏳ |
| **5** | **DevOps & Deploy** | - | **~800** | ⏳ |
| **6** | **Testes** | - | **~6,230** | ⏳ |
| **Total** | | **~104 endpoints** | **~29,850 LOC** | |

---

## 🎯 Timeline Estimado

### Fase 3 - Busca & Analytics
- **Duração**: 3-4 semanas
- **Esforço**: Alto (Elasticsearch)
- **Prioridade**: Alta

### Fase 4 - Pagamento & Pedidos
- **Duração**: 4-5 semanas
- **Esforço**: Muito Alto (Stripe integration)
- **Prioridade**: Crítica

### Fase 5 - DevOps & Deploy
- **Duração**: 2-3 semanas
- **Esforço**: Médio-Alto (CI/CD setup)
- **Prioridade**: Alta

### Fase 6 - Testes
- **Duração**: 4-6 semanas (pode ser paralela)
- **Esforço**: Alto (coverage)
- **Prioridade**: Alta

---

## 🔐 Considerações de Segurança

### Fase 3 (Busca)
- Validar e sanitizar queries de busca
- Rate limiting em endpoints de busca
- Proteger dados sensíveis em índices

### Fase 4 (Pagamento)
- PCI-DSS compliance
- Criptografia de dados sensíveis
- Validação de cupons (anti-fraud)
- Webhook signature verification

### Fase 5 (Deploy)
- Secrets management (AWS Secrets Manager)
- VPC e security groups
- HTTPS/TLS obrigatório
- WAF (Web Application Firewall)

### Fase 6 (Testes)
- Testes de segurança (OWASP)
- Testes de carga
- Testes de penetração

---

## 📚 Dependências Necessárias

### Fase 3
```xml
<!-- Elasticsearch -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-elasticsearch</artifactId>
</dependency>
```

### Fase 4
```xml
<!-- Stripe -->
<dependency>
    <groupId>com.stripe</groupId>
    <artifactId>stripe-java</artifactId>
    <version>latest</version>
</dependency>

<!-- Email -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>

<!-- Thymeleaf -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-thymeleaf</artifactId>
</dependency>
```

### Fase 6
```xml
<!-- JUnit5 -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>

<!-- Mockito -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <scope>test</scope>
</dependency>

<!-- JaCoCo -->
<dependency>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <scope>test</scope>
</dependency>
```

---

## ✅ Conclusão

Com a conclusão de todas as 6 fases, você terá:

✅ Sistema completo de marketplace com 100+ endpoints
✅ Busca avançada com Elasticsearch
✅ Sistema de pagamento integrado (Stripe)
✅ Dashboard administrativo com analytics
✅ DevOps e deployment automatizado
✅ Cobertura de testes >80%
✅ ~30.000 linhas de código production-ready
✅ Documentação completa
✅ Pronto para escalabilidade

**Projeto Total: ~30.000 linhas de código, 100+ endpoints, pronto para produção!**
