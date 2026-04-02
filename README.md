# AI Gateway SaaS

A multi-tenant AI application access and billing platform built with Java and Vue.

## Highlights

- Multi-tenant platform with tenant, app, API key, usage, billing, file and audit modules
- Admin console plus OpenAPI-compatible access layer
- JWT-based admin authentication and API key based machine authentication
- Redis-based quota and rate-limit support
- MySQL-based billing and usage records
- Kafka integration with sync fallback for usage settlement
- MinIO-based file storage

## Tech Stack

- Backend: Java 17, Spring Boot, Spring Security, MyBatis-Plus, MySQL, Redis, Kafka, MinIO
- Frontend: Vue 3, TypeScript, Vite, Pinia, Element Plus, ECharts
- Deployment: Docker Compose, Nginx

## Quick Start

### Option 1: Docker Compose

Requirements:

- Docker Desktop 4.0+
- Docker Compose v2

Steps:

1. Open a terminal in `deploy/`
2. Copy `.env.example` to `.env`
3. Run `docker compose up -d --build`

Or on Windows PowerShell:

```powershell
cd deploy
.\start.ps1
```

Default URLs:

- Frontend: `http://localhost:18081`
- Backend: `http://localhost:18080`
- Swagger UI: `http://localhost:18080/swagger-ui/index.html`
- MinIO Console: `http://localhost:9001`

Default accounts:

- Platform admin: `platform_admin / Admin@123456`
- Tenant admin: `tenant_admin / Admin@123456`
- Tenant developer: `tenant_dev / Dev@123456`
- Tenant finance: `tenant_finance / Finance@123456`
- Tenant code: `demo-tenant`

### Option 2: Local Development

Backend:

```powershell
cd backend
mvn -DskipTests package
java -jar target/ai-gateway-saas-1.0.0-SNAPSHOT.jar
```

Frontend:

```powershell
cd frontend
npm install
npm run dev
```

## OpenAPI Demo

Create an API key from the tenant console, then call the OpenAPI endpoint:

```bash
curl -X POST "http://localhost:18080/openapi/v1/chat/completions" \
  -H "Authorization: Bearer <your-secret-key>" \
  -H "Content-Type: application/json" \
  -d "{\"model\":\"gpt-4.1-mini\",\"messages\":[{\"role\":\"user\",\"content\":\"ping\"}]}"
```

## Deployment Notes

- The frontend production image proxies `/api` and `/openapi/v1` to the backend container through Nginx.
- Docker deployment does not require local JDK, Node.js, MySQL, Redis or MinIO installation.
- Kafka is included in the stack. By default, usage settlement runs in sync mode for simpler first-time startup. You can enable Kafka-driven settlement by setting `APP_USAGE_ASYNC_ENABLED=true` and `APP_KAFKA_CONSUMER_ENABLED=true` in `deploy/.env`.

## Repository Structure

```text
backend/   Spring Boot backend
frontend/  Vue admin console
deploy/    Docker Compose and startup scripts
docs/      Project design and API documents
```

## GitHub Checklist

Before publishing:

- Review `deploy/.env.example` and replace demo secrets if needed
- Add screenshots to the repository if you want a stronger portfolio page
- Keep generated files such as `target/`, `dist/`, `node_modules/` and local tools out of Git
