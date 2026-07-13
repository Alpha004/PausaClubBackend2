# PClub Platform

Infraestructura local para el desarrollo de los microservicios de PAUSA CLUB.

## Servicios

| Servicio | URL |
|----------|-----|
| Vault | http://localhost:8200 |
| Kafka | localhost:9092 |
| Kafka UI | http://localhost:8081 |
| Redis | localhost:6379 |
| Prometheus | http://localhost:9090 |
| Grafana | http://localhost:3000 |
| OpenTelemetry Collector | localhost:4317 / 4318 |
| Elasticsearch | http://localhost:9200 |
| Kibana | http://localhost:5601 |
| SonarQube | http://localhost:9000 |

---

## Levantar la plataforma

```bash
docker compose up -d
```

---

## Detener la plataforma

```bash
docker compose down
```

---

## Eliminar contenedores y volúmenes

```bash
docker compose down -v
```

---

## Verificar estado

```bash
docker compose ps
```

---

## Ver logs

```bash
docker compose logs -f
```

---

## Objetivo

Esta plataforma será utilizada por los siguientes proyectos:

- pclub-financial-movement-command-sapi
- pclub-financial-movement-query-sapi
- pclub-report-papi

Y posteriormente:

- Experience API
- Process API
- Inventory
- Sales
- Product
- POS Flutter