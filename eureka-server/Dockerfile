# ─────────────────────────────────────────────────────────────────────────────
# Eureka Server — Multi-stage build
#
# Stage 1 (builder): compila con JDK + Maven
# Stage 2 (runtime): solo el JAR + JRE
# ─────────────────────────────────────────────────────────────────────────────

FROM maven:3.9-eclipse-temurin-25 AS builder

WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn package -DskipTests -q

# ─────────────────────────────────────────────────────────────────────────────

FROM eclipse-temurin:25-jdk AS runtime

RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 50001

ENTRYPOINT ["java", "-XX:+UseZGC", "-jar", "app.jar"]
