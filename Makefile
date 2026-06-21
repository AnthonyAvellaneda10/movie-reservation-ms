.PHONY: help infra-up infra-down infra-restart infra-clean build docker-rebuild logs ps

# Default target
help:
	@echo ""
	@echo "  Spring Boot Cloud - Comandos disponibles"
	@echo "  -----------------------------------------"
	@echo "  make infra-up                    Levanta toda la infraestructura Docker (Postgres, Kafka, Kafka UI)"
	@echo "  make infra-down                  Detiene y elimina los contenedores"
	@echo "  make infra-restart               Reinicia la infraestructura"
	@echo "  make ps                          Estado de los contenedores"
	@echo "  make logs service=xxx            Tail de logs de un servicio Docker"
	@echo "  make build service=xxx           Compila un servicio Maven (genera el JAR)"
	@echo ""
	@echo "  Ejemplos:"
	@echo "  make logs service=postgres-ms"
	@echo "  make build service=movie-service"
	@echo ""

infra-up:
	docker compose -f docker/docker-compose.yml up -d
	@echo ""
	@echo "  Infraestructura levantada. Accesos:"
	@echo "  ------------------------------------"
	@echo "  Eureka Server: http://localhost:50001"
	@echo "  Config Server: http://localhost:50002"
	@echo "  pgAdmin:       http://localhost:5050"
	@echo "  Kafka UI:      http://localhost:9000"
	@echo ""

infra-down:
	docker compose -f docker/docker-compose.yml down

# Elimina contenedores Y volúmenes — útil cuando cambia la estructura de la BD
# o se quiere empezar desde cero (re-ejecuta los scripts de init-db)
infra-clean:
	docker compose -f docker/docker-compose.yml down -v
	@echo "Contenedores y volumenes eliminados. Usa make infra-up para empezar desde cero."

infra-restart: infra-down infra-up

ps:
	docker compose -f docker/docker-compose.yml ps

logs:
	docker logs -f $(service)

build:
	cd $(service) && mvn package -DskipTests -q
	@echo "Build de $(service) completado -> $(service)/target/"

# Reconstruye la imagen Docker de un servicio y reinicia solo ese contenedor.
# Usar cuando cambia codigo de un servicio que corre en Docker (ej: payment-gateway-service).
docker-rebuild:
	docker compose -f docker/docker-compose.yml build $(service)
	docker compose -f docker/docker-compose.yml up -d --no-deps $(service)
	@echo "$(service) reconstruido y reiniciado"
