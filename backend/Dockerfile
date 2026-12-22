# Backend Dockerfile (multi-stage)

# Build stage with Maven and JDK 21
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
RUN ./mvnw -B clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/backend/app/target/atlas-app-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
