# ==============================
# 🏗️ Etapa 1: Build da aplicação
# ==============================
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copia apenas o arquivo pom.xml primeiro (melhora cache do Docker)
COPY pom.xml .

# Baixa dependências antes de copiar o código (build mais rápido)
RUN mvn dependency:go-offline

# Agora copia o código-fonte
COPY src ./src

# Executa o build (sem rodar testes)
RUN mvn clean package -DskipTests

# ==============================
# 🚀 Etapa 2: Execução da aplicação
# ==============================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copia o JAR gerado da etapa de build
COPY --from=build /app/target/*.jar app.jar

# Expõe a porta da aplicação
EXPOSE 8080

# Ativa logs coloridos e executa a aplicação
ENTRYPOINT ["java", "-Dspring.output.ansi.enabled=ALWAYS", "-jar", "app.jar"]
