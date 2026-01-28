# Build stage
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copia o pom.xml e faz download das dependências
COPY pom.xml .
RUN mvn dependency:go-offline

# Copia todo o código-fonte
COPY src ./src

# Compila a aplicação
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copia o JAR do estágio de build
COPY --from=builder /app/target/*.jar app.jar

# Expõe a porta
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/api/health || exit 1

# Executa a aplicação
ENTRYPOINT ["java", "-jar", "app.jar"]
