# ==============================================================================
# LifeGrid Backend - Production Multi-Stage Dockerfile
# ==============================================================================

# Stage 1: Build the Application
FROM eclipse-temurin:21-jdk-jammy AS builder

WORKDIR /build

# Copy Maven wrapper / pom.xml to cache dependencies
COPY pom.xml ./
RUN apt-get update && apt-get install -y maven && mvn dependency:go-offline -B || true

# Copy source code and build production jar
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Minimal Production Runtime
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Create non-root user for security
RUN groupadd -r lifegrid && useradd -r -g lifegrid -m lifegrid
USER lifegrid:lifegrid

# Copy built artifact from builder stage
COPY --from=builder /build/target/lifegrid-backend-0.0.1-SNAPSHOT.jar app.jar

# Environment defaults
ENV PORT=8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
