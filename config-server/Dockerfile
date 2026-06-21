# ─────────────────────────────────────────────────────────────────────────────
# Config Server — Multi-stage build
#
# Stage 1 (builder): compila con JDK + Maven
# Stage 2 (runtime): JAR + JRE + carpeta /app/config-properties (vacía)
#
# La carpeta /app/config-properties se monta como volumen en Docker Compose,
# apuntando a config-server/src/main/resources/config-properties/ en el host.
# Así los cambios en los archivos .yml se reflejan sin reconstruir la imagen.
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

# Carpeta donde Docker Compose montará los archivos de configuración del host.
# Vacía en la imagen — el contenido real viene del volumen.
RUN mkdir -p /app/config-properties

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 50002

ENTRYPOINT ["java", "-XX:+UseZGC", "-jar", "app.jar"]
