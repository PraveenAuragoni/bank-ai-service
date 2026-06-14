# Multi-stage build — smaller final image

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /build
COPY pom.xml .
# Download dependencies first (cache layer)
RUN mvn dependency:go-offline -q
COPY src ./src
# Build JAR — skip tests in Docker build
RUN mvn clean package -DskipTests -q

# Stage 2: Runtime — much smaller image
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Create non-root user for security
RUN groupadd -r bankapp && useradd -r -g bankapp bankapp

# Copy JAR from builder
COPY --from=builder /build/target/*.jar app.jar

# Create folders
RUN mkdir -p bank_docs logs && chown -R bankapp:bankapp /app

# Switch to non-root user
USER bankapp

# Expose port
EXPOSE 9002

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=90s --retries=3 \
    CMD curl -f http://localhost:9002/actuator/health || exit 1

# JVM tuning for containers
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport"

# Run
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]