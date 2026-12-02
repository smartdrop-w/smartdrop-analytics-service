# smartdrop-analytics-service

[![CI](https://github.com/smartdrop-w/smartdrop-analytics-service/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/smartdrop-w/smartdrop-analytics-service/actions/workflows/ci.yml)

> **SmartDrop - IoT Liquid Monitoring & Quality Management**  
> *UPC - Fundamentos de Arquitectura de Software (1ASI0657, 2026-20)*  
> *Autor Responsable:* **Andy Saul Pillaca Gonzales**

---

## Descripción General

Microservicio analítico de SmartDrop orientado al procesamiento de telemetría en tiempo real, evaluación de anomalías (fugas nocturnas de agua potable y excursiones térmicas en fermentación), reportes y patrones de uso.

## Resumen Técnico

| Dato | Valor |
| --- | --- |
| Puerto | `8083` |
| Base de datos | `drop_analytics_db` (TiDB Cloud Serverless / MySQL 8; perfil `dev` usa H2 en memoria) |
| Stack | Java 21, Spring Boot, Arquitectura Hexagonal / DDD |
| Patrones aplicados | Strategy (`IAlertEvaluationStrategy`, `AlertStrategyResolver`, `NightLeakDetectionStrategy`, `ThermalExcursionStrategy`), Repository Adapter |
| Health Probe | `GET /api/v1/health` |
| Swagger UI / OpenAPI | `/swagger-ui/index.html` y `/v3/api-docs` |

## Endpoints Principales

- `/api/v1/analytics/alerts` (evaluación de telemetría mediante estrategias de detección)
- `/api/v1/analytics/reports` (generación, consulta y persistencia de reportes de eficiencia hídrica)
- `/api/v1/analytics/patterns` (análisis histórico y patrones de consumo)

## Variables de Entorno

- `SPRING_PROFILES_ACTIVE`: `dev` (H2 en memoria, por defecto) o `mysql` (TiDB Cloud / MySQL 8).
- `SERVER_PORT` / `PORT`: puerto HTTP del servicio (por defecto `8083`).
- `DATABASE_HOST`, `DATABASE_PORT`, `DATABASE_USER`, `DATABASE_PASSWORD`, `DATABASE_USE_SSL`, `JPA_DDL_AUTO`: conexión a MySQL / TiDB Cloud.

## Ejecución Local, Docker y Pruebas

```powershell
# 1. Arranque local con perfil dev (H2 en memoria)
./mvnw spring-boot:run

# 2. Pruebas unitarias y de integración
./mvnw -B test

# 3. Construcción de imagen Docker
docker build -t smartdrop-analytics-service:v1.2.0 .
```

## Decisiones Arquitectónicas y Desviaciones (v1.2)

- El patrón Strategy (`AlertStrategyResolver`) desacopla las reglas de detección por dominio (`NightLeakDetectionStrategy` para uso hídrico y `ThermalExcursionStrategy` para cervecería artesanal), permitiendo agregar nuevas reglas sin modificar el flujo evaluador.
- Persistencia aislada en `drop_analytics_db` (TiDB Cloud Serverless) siguiendo el patrón Database-per-Service.
