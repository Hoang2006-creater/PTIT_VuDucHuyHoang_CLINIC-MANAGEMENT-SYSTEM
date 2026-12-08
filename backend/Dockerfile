# ==============================================================================
# Stage 1: Build Spring Boot Executable JAR with Gradle Wrapper (JDK 21)
# ==============================================================================
FROM eclipse-temurin:21-jdk-alpine AS build

WORKDIR /app

# Copy Gradle Wrapper and build configuration first to leverage Docker layer cache
COPY gradlew gradlew.bat settings.gradle build.gradle ./
COPY gradle ./gradle

RUN chmod +x gradlew && ./gradlew --no-daemon dependencies || true

# Copy source code and build executable JAR
COPY src ./src
RUN ./gradlew --no-daemon bootJar

# ==============================================================================
# Stage 2: Minimal Non-Root Runtime Image (JRE 21)
# ==============================================================================
FROM eclipse-temurin:21-jre-alpine AS runtime

WORKDIR /app

# Install wget for container healthcheck and create non-root user
RUN apk add --no-cache wget \
    && addgroup -S cliniccare \
    && adduser -S -G cliniccare cliniccare

COPY --from=build --chown=cliniccare:cliniccare /app/build/libs/cliniccare.jar /app/cliniccare.jar

USER cliniccare

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=45s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health | grep -q '"status":"UP"' || exit 1

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-Duser.timezone=UTC", "-jar", "/app/cliniccare.jar"]
