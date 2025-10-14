# syntax=docker/dockerfile:1.5
# Multi-stage build for Maven + Java 17 runtime (Temurin)
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /workspace

# Copy only pom first to leverage Docker cache for dependencies
COPY pom.xml ./

# Use BuildKit cache for .m2 to speed up repeated builds (requires DOCKER_BUILDKIT=1)
RUN --mount=type=cache,target=/root/.m2 mvn -B -f pom.xml -DskipTests dependency:go-offline

# Copy source and build
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -DskipTests package

# Runtime: Temurin slim JRE for Java 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy jar from builder stage (handles variable artifact name)
COPY --from=builder /workspace/target/*.jar app.jar

# JVM options (tweak as needed)
ENV JAVA_OPTS="-Xms256m -Xmx512m -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8081

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
