# QA Insight - Test Intelligence SaaS Platform

A production-grade, multi-tenant SaaS web application for QA analytics and test intelligence. Built with Spring Boot and React.

## Architecture

```
┌─────────────┐     ┌──────────────────────────────────┐     ┌──────────┐
│   React UI  │────▶│         Spring Boot API           │────▶│  MongoDB │
│  (Vite +    │     │  ┌─────────────────────────────┐  │     │          │
│  TailwindCSS│     │  │ JWT Auth + RBAC + Tenancy   │  │     └──────────┘
│  + Recharts)│     │  ├─────────────────────────────┤  │
└─────────────┘     │  │ Controllers → Services →     │  │
                    │  │ Repositories                 │  │
                    │  ├─────────────────────────────┤  │
                    │  │ @Async Processing            │  │
                    │  │ Caffeine Cache               │  │
                    │  │ Flaky Test Detection          │  │
                    │  │ Slack Notifications           │  │
                    │  └─────────────────────────────┘  │
                    └──────────────────────────────────┘
```

## Tech Stack

### Backend
- Java 17, Spring Boot 3.5
- Spring Security (JWT authentication)
- Spring Data MongoDB
- Spring Cache + Caffeine (in-memory caching)
- Spring @Async (asynchronous test result processing)
- Micrometer + Prometheus (metrics)
- Spring Actuator (health checks)

### Frontend
- React 18 + TypeScript
- Vite (build tool)
- TailwindCSS (styling)
- Zustand (state management)
- Recharts (charts)
- React Router (navigation)
- Axios (HTTP client)

## Features

- **Multi-tenant isolation** -- each organization's data is fully isolated
- **JWT authentication** with role-based access control (ADMIN, QA_MANAGER, VIEWER)
- **Test result ingestion** -- upload test run results via API
- **Async processing** -- test results processed in background thread pool
- **Analytics dashboard** -- pass/fail trends, failure rates by environment, top failing tests, execution time trends
- **Flaky test detection** -- automatically identifies tests with inconsistent results
- **Full-text search** -- search test cases by name, error messages, stack traces
- **Slack notifications** -- alerts for high failure rates
- **Caching** -- analytics cached with Caffeine for fast dashboard loads

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 20+
- MongoDB 7.0+
- Docker & Docker Compose (for containerized setup)

## Quick Start with Docker

```bash
git clone <repository-url>
cd qaInsightsSaas

# Start all services
docker compose up -d

# Backend runs at http://localhost:8080
# Frontend runs at http://localhost:3000
```

## Local Development

### Backend

```bash
cd backend

# Start MongoDB locally (or via Docker)
docker run -d -p 27017:27017 --name qainsight-mongo mongo:7.0

# Run the backend
mvn spring-boot:run

# Run tests
mvn clean verify
```

### Frontend

```bash
cd frontend

# Install dependencies
npm install

# Start dev server (proxies /api to localhost:8080)
npm run dev

# Build for production
npm run build
```

## API Reference

### Authentication

```bash
# Register a new organization + admin user
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "tenantName": "Acme Corp",
    "fullName": "Jane Doe",
    "email": "jane@acme.com",
    "password": "securepass123"
  }'

# Login
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "tenantId": "<tenantId-from-register>",
    "email": "jane@acme.com",
    "password": "securepass123"
  }'
```

### Projects

```bash
# Create project
curl -X POST http://localhost:8080/api/v1/projects \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name": "Payment Service", "description": "Payment microservice tests"}'

# List projects
curl http://localhost:8080/api/v1/projects \
  -H "Authorization: Bearer <token>"
```

### Test Run Upload

```bash
# Upload test results (see sample-test-run.json for full example)
curl -X POST http://localhost:8080/api/v1/test-runs/upload \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d @sample-test-run.json
```

### Analytics

```bash
# Pass/fail trend (last 30 days)
curl "http://localhost:8080/api/v1/analytics/pass-fail-trend?projectId=<id>&days=30" \
  -H "Authorization: Bearer <token>"

# Failure rate by environment
curl "http://localhost:8080/api/v1/analytics/failure-rate-by-env?projectId=<id>" \
  -H "Authorization: Bearer <token>"

# Top failing tests
curl "http://localhost:8080/api/v1/analytics/top-failing-tests?projectId=<id>&limit=10" \
  -H "Authorization: Bearer <token>"
```

### Search

```bash
# Search test cases
curl "http://localhost:8080/api/v1/search/test-cases?q=timeout&status=FAIL&projectId=<id>" \
  -H "Authorization: Bearer <token>"
```

## Project Structure

```
qaInsightsSaas/
├── backend/
│   └── src/main/java/com/qainsight/
│       ├── config/          # Security, Cache, Async, MongoDB, Web configs
│       ├── controller/      # REST API controllers
│       ├── domain/          # Models and enums
│       ├── dto/             # Request/response DTOs
│       ├── exception/       # Global exception handling
│       ├── filter/          # Correlation ID filter
│       ├── mapper/          # Entity-DTO mappers
│       ├── repository/      # MongoDB repositories
│       ├── security/        # JWT, auth filters, tenant context
│       ├── service/         # Business logic
│       └── util/            # Constants
├── frontend/
│   └── src/
│       ├── components/      # React components (auth, charts, dashboard, etc.)
│       ├── services/        # API client
│       ├── stores/          # Zustand state stores
│       └── types/           # TypeScript types
├── docker-compose.yml
├── sample-test-run.json
└── .github/workflows/ci.yml
```

## Environment Configuration

| Variable | Default | Description |
|----------|---------|-------------|
| `MONGODB_URI` | `mongodb://localhost:27017/qainsight` | MongoDB connection string |
| `JWT_SECRET` | (built-in dev key) | Base64-encoded JWT signing key |
| `JWT_EXPIRATION` | `86400000` | Token expiry in milliseconds (24h) |
| `SLACK_WEBHOOK_URL` | (empty) | Slack incoming webhook URL |
| `SLACK_ENABLED` | `false` | Enable Slack notifications |
| `FLAKY_THRESHOLD` | `0.20` | Failure rate threshold for flaky detection |

## Roles & Permissions

| Action | ADMIN | QA_MANAGER | VIEWER |
|--------|-------|------------|--------|
| Create/edit projects | Yes | Yes | No |
| Delete projects | Yes | No | No |
| Upload test results | Yes | Yes | No |
| View dashboard/analytics | Yes | Yes | Yes |
| View test runs/cases | Yes | Yes | Yes |

## Monitoring

- **Health check**: `GET /actuator/health`
- **Metrics**: `GET /actuator/metrics`
- **Prometheus**: `GET /actuator/prometheus`
- **API docs**: `GET /swagger-ui/index.html`

## License

MIT
