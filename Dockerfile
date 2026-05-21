# Stage 1: Build the application
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app

# Copy maven wrapper and pom.xml
COPY .mvn/ .mvn
COPY mvnw pom.xml ./

# Pre-fetch dependencies to speed up subsequent builds
RUN ./mvnw dependency:go-offline -B

# Copy project source code
COPY src ./src

# Compile and package application without running tests (tests executed in CI)
RUN ./mvnw package -DskipTests -B

# Stage 2: Runtime image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create a non-root user and group for running the application
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

# Expose microservice REST port
EXPOSE 8080

# Environment variables with sensible defaults (can be overridden)
ENV SPRING_PROFILES_ACTIVE=prod \
    SERVER_PORT=8080

# Copy the compiled JAR artifact from builder stage
COPY --from=builder /app/target/solicitudes-api-1.0.0-SNAPSHOT.jar app.jar

# Ensure proper permissions for execution
RUN chown -R appuser:appgroup /app

# Use non-root user
USER appuser

# Launch Spring Boot executable
ENTRYPOINT ["java", "-jar", "app.jar"]
