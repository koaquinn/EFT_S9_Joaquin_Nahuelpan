# VitalWatch — Sistema de Alertas Médicas en Tiempo Real

**Evaluación Final Transversal — Desarrollo Cloud Native I (DSY2206) — Semana 9**

Sistema integrado de las tres experiencias: frontend Angular con Identity as a Service,
microservicio BFF securitizado, colas RabbitMQ (Exp. 2), streaming Kafka (Exp. 3),
API Manager y base de datos Oracle. Todo dockerizado en un único `docker-compose`.

## Arquitectura

```
 Usuario ──► Angular (VitalWatch, :8088) ◄──login OIDC/PKCE──► Keycloak (IDaaS, :8180)
                    │ Bearer JWT
                    ▼
             Kong API Manager (:8000)  ── Admin API :8001
                    │
                    ▼
             BFF Hospital (:8090, Spring Security JWT)
              ├── Función cola 1: alertas  ──► RabbitMQ ──► consumidor-oracle ──► Oracle
              ├── Función cola 2: resúmenes ─►   (:5672)  └► consumidor-json ──► .json
              ├── Streaming: señales ──► Kafka cluster 3 brokers + 3 ZK (:9092-9094)
              │        productor-senales ─► procesador-senales ─► servicio-alertas ─► Oracle
              └── Proxy de lectura (alertas, resúmenes, estadísticas)
```

## Componentes (20 contenedores)

| Componente | Puerto | Rol |
|---|---|---|
| `frontend` (Angular 18 + nginx) | 8088 | UI VitalWatch: login, dashboard, formularios validados |
| `keycloak` (IDaaS) | 8180 | Realm `hospital`, usuarios y emisión de JWT |
| `kong` (API Manager) | 8000 / 8001 | Todos los endpoints registrados como services/routes |
| `bff-hospital` | 8090 | Orquesta colas y streaming; Spring Security (JWT) |
| `rabbitmq` | 5672 / 15672 | Colas de la Experiencia 2 |
| `productor-signos` / `productor-resumen` | 8081 / 8082 | Productores RabbitMQ |
| `consumidor-oracle` / `consumidor-json` | 8083 / 8084 | Consumidores RabbitMQ (Oracle + .json) |
| `kafka-1..3` + `zookeeper-1..3` + `kafka-ui` | 9092-9094 / 8085 | Cluster streaming Experiencia 3 |
| `productor-senales` / `procesador-senales` / `servicio-alertas` | 8091-8093 | Pipeline de streaming |
| `oracle-db` (XE 21c) | 1524 | Tablas `ALERTAS` y `RESUMENES` |

## Levantar el sistema

```bash
docker compose up -d --build
```

La primera vez tarda varios minutos. Verificar con `docker compose ps` (los servicios con
healthcheck deben quedar `healthy`; `kafka-init` termina en `Exited (0)` tras crear los tópicos).

## Usuarios de prueba (Keycloak)

| Usuario | Password | Roles |
|---|---|---|
| `doctor` | `doctor123` | medico |
| `admin` | `admin123` | admin, medico |

Consola de administración de Keycloak: http://localhost:8180 (`admin` / `admin`).

## Demo rápida

1. Abrir http://localhost:8088 → redirige al login de Keycloak → entrar con `doctor` / `doctor123`.
2. **Panel de alertas**: tabla en vivo desde Oracle (vía BFF + Kong), estadísticas del stream y control del simulador.
3. **Monitor de señales**: enviar una señal anómala (ej. FC 190) → viaja por Kafka → aparece como alerta `TAQUICARDIA`.
4. **Notificaciones**: publicar una alerta manual y un resumen → viajan por RabbitMQ → Oracle + archivo `.json` en `./data/alertas`.
5. Seguridad: `curl http://localhost:8000/api/bff/alertas` sin token responde **401**.

## Documentación

- `docs/Manual-Configuracion-VitalWatch.docx` — pasos de configuración de Keycloak (IDaaS), Kong (API Manager), RabbitMQ y Kafka.
- `docs/VitalWatch-EFT.postman_collection.json` — colección Postman con flujo de token automático.
- `infra/oracle/init/` — scripts de la base de datos Oracle.

## Detener

```bash
docker compose stop      # conserva datos
docker compose down -v   # borra también volúmenes
```
