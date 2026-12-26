# Imagem única do Atlas: o Spring Boot serve o front-end empacotado.

# Build do front-end React/Vite
FROM node:22-alpine AS frontend-builder
WORKDIR /app/frontend-ts

COPY frontend-ts/package.json frontend-ts/package-lock.json ./
COPY frontend-ts/packages/shared/package.json ./packages/shared/package.json
RUN npm ci

COPY docs/openapi.yaml /app/docs/openapi.yaml
COPY frontend-ts/ ./
RUN npm run generate:api && npm run build

# Build da aplicação com Maven e JDK 21
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# Copy Maven wrapper and module POMs
COPY .mvn .mvn
COPY mvnw .
COPY pom.xml .
COPY backend/engine/pom.xml backend/engine/pom.xml
COPY backend/app/pom.xml backend/app/pom.xml
COPY backend/front/pom.xml backend/front/pom.xml

# Copy source and build the jar
COPY backend/engine/src backend/engine/src
COPY backend/app/src backend/app/src
COPY --from=frontend-builder /app/frontend-ts/dist frontend-ts/dist
RUN ./mvnw -B clean package -DskipTests -Dfrontend.skip=true

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/backend/app/target/atlas-app-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
