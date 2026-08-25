# Sapphire Business Onboarding Service

A Temporal workflow-based microservice for managing partner onboarding processes with long-running workflows and signal-based approvals.

## Overview

This service orchestrates the partner onboarding workflow using Temporal, providing:
- Asynchronous partner creation
- Signal-based approval/rejection mechanism
- Webhook integration for external systems
- Durable workflow execution with 7-day timeout
- Automatic retry and error handling

## Architecture

- **Framework**: Spring Boot 3.2.0
- **Workflow Engine**: Temporal 1.20.0
- **Database**: PostgreSQL 15
- **Java Version**: 17

## Prerequisites

- Docker & Docker Compose
- Java 17 (for local development)
- Maven 3.8+ (for local development)
- Temporal Server running (locally or accessible)

## Quick Start with Docker

### 1. Clone and Configure

```bash
# Copy environment file
cp .env.example .env

# Edit .env with your configuration
nano .env
```

### 2. Start Services

```bash
# Build and start all services
docker-compose up -d

# View logs
docker-compose logs -f business-onboarding-service

# Check health
curl http://localhost:8086/business-onboarding/actuator/health
```

### 3. Stop Services

```bash
docker-compose down

# Remove volumes (caution: deletes data)
docker-compose down -v
```

## API Endpoints

**Base URL**: `http://localhost:8086/business-onboarding`

### 1. Create Partner (Start Workflow)

```bash
POST /business-onboarding/partner-onboarding/partners

Request Body:
{
  "userId": "user123",
  "businessName": "Acme Corp",
  "email": "contact@acme.com",
  "phone": "+1234567890",
  "address": {
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "country": "USA"
  },
  "kycDocuments": [
    {
      "documentType": "BUSINESS_LICENSE",
      "documentNumber": "BL123456",
      "issuedDate": "2024-01-01",
      "expiryDate": "2025-01-01"
    }
  ]
}

Response:
{
  "workflowId": "abc-123-def-456",
  "partnerId": "partner-789",
  "status": "RUNNING",
  "activateUrl": "http://localhost:8086/business-onboarding/partner-onboarding/workflows/abc-123-def-456/activate",
  "rejectUrl": "http://localhost:8086/business-onboarding/partner-onboarding/workflows/abc-123-def-456/reject",
  "statusUrl": "http://localhost:8086/business-onboarding/partner-onboarding/workflows/abc-123-def-456/status",
  "createdAt": "2026-02-12T15:00:00"
}
```

### 2. Activate Partner (Send Signal)

```bash
GET /business-onboarding/partner-onboarding/workflows/{workflowId}/activate?userId=admin&notes=Approved

Response:
{
  "workflowId": "abc-123-def-456",
  "partnerId": "partner-789",
  "status": "ACTIVATED",
  "message": "Partner activation signal sent successfully",
  "processedAt": "2026-02-12T15:05:00"
}
```

### 3. Reject Partner (Send Signal)

```bash
GET /business-onboarding/partner-onboarding/workflows/{workflowId}/reject?userId=admin&reason=Incomplete documents

Response:
{
  "workflowId": "abc-123-def-456",
  "partnerId": "partner-789",
  "status": "REJECTED",
  "message": "Partner rejection signal sent successfully",
  "processedAt": "2026-02-12T15:05:00"
}
```

### 4. Get Workflow Status

```bash
GET /business-onboarding/partner-onboarding/workflows/{workflowId}/status

Response:
{
  "workflowId": "abc-123-def-456",
  "partnerId": "partner-789",
  "status": "RUNNING",
  "currentState": "AWAITING_APPROVAL",
  "startedAt": "2026-02-12T15:00:00",
  "lastUpdatedAt": "2026-02-12T15:05:00",
  "timeoutAt": "2026-02-19T15:00:00"
}
```

### 5. Create Service (Start Workflow)

```bash
POST /business-onboarding/service-onboarding/services

Request Body:
{
  "userId": "sarah.chen@sapphirewellness.com",
  "partnerId": "4a070304-cd74-4f49-ab8b-459c1a58e508",
  "spec": {
    "serviceCode": "YOGA-ONLINE-30D",
    "name": "30 Day Online Yoga Program",
    "category": "FITNESS",
    "serviceType": "DIGITAL",
    "description": "Instructor-led online yoga program"
  },
  "metadata": {
    "labels": {
      "difficulty": "beginner",
      "language": "en"
    },
    "annotations": {
      "io.sapphire.service.contentOwner": "yoga-team",
      "io.sapphire.service.sla": "99.5"
    },
    "tags": ["yoga", "mindfulness"],
    "links": [
      {
        "rel": "content",
        "href": "https://partner.site/yoga"
      }
    ]
  },
  "pricing": [
    {
      "pricingModel": "SUBSCRIPTION",
      "currency": "USD",
      "amount": 29.99,
      "billingCycle": "MONTHLY"
    }
  ],
  "availability": [
    {
      "country": "IN",
      "city": "Bangalore",
      "platform": "APP"
    },
    {
      "country": "IN",
      "city": "Mumbai",
      "platform": "WEB"
    }
  ],
  "contract": {
    "contractStart": "2026-02-01",
    "contractEnd": "2027-02-01",
    "revenueShare": 15.00,
    "sla": {
      "uptime": "99.5%",
      "responseTime": "200ms"
    }
  }
}

Response:
{
  "workflowId": "service-abc-123",
  "serviceId": "service-789",
  "status": "RUNNING",
  "activateUrl": "http://localhost:8086/business-onboarding/service-onboarding/workflows/service-abc-123/activate",
  "rejectUrl": "http://localhost:8086/business-onboarding/service-onboarding/workflows/service-abc-123/reject",
  "statusUrl": "http://localhost:8086/business-onboarding/service-onboarding/workflows/service-abc-123/status",
  "createdAt": "2026-02-14T15:00:00"
}
```

### 6. Activate Service (Send Signal)

```bash
GET /business-onboarding/service-onboarding/workflows/{workflowId}/activate?userId=operations@company.com&notes=Service%20ready%20for%20production

Response:
{
  "workflowId": "service-abc-123",
  "partnerId": "service-789",
  "status": "ACTIVATED",
  "message": "Service activation signal sent successfully",
  "processedAt": "2026-02-14T15:05:00"
}
```

### 7. Reject Service (Send Signal)

```bash
GET /business-onboarding/service-onboarding/workflows/{workflowId}/reject?userId=operations@company.com&notes=Service%20not%20ready%20for%20production

Response:
{
  "workflowId": "service-abc-123",
  "partnerId": "service-789",
  "status": "REJECTED",
  "message": "Service rejection signal sent successfully",
  "processedAt": "2026-02-14T15:05:00"
}
```

### 8. Get Service Workflow Status

```bash
GET /business-onboarding/service-onboarding/workflows/{workflowId}/status

Response:
{
  "workflowId": "service-abc-123",
  "partnerId": "service-789",
  "status": "RUNNING",
  "currentState": "AWAITING_APPROVAL",
  "startedAt": "2026-02-14T15:00:00",
  "lastUpdatedAt": "2026-02-14T15:05:00",
  "timeoutAt": "2026-02-21T15:00:00"
}
```

## Workflow States

- `CREATED` - Initial state
- `PARTNER_CREATED` - Partner created in external system
- `WEBHOOK_CREATED` - Webhook record created
- `AWAITING_APPROVAL` - Waiting for activate/reject signal (up to 7 days)
- `ACTIVATED` - Partner activated
- `REJECTED` - Partner rejected
- `TIMED_OUT` - Workflow timed out without signal

## Environment Variables

See `.env.example` for all configuration options:

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Application port | 8086 |
| `POSTGRES_DB` | Database name | sapphire |
| `TEMPORAL_SERVER_HOST` | Temporal server host | host.docker.internal |
| `TEMPORAL_NAMESPACE` | Temporal namespace | sapphire-dev |
| `PARTNER_SERVICE_BASE_URL` | External partner service URL | - |

## Local Development

### Build

```bash
mvn clean package -DskipTests
```

### Run

```bash
# Start PostgreSQL and Temporal separately
# Then run the application
mvn spring-boot:run
```

### Run Tests

```bash
mvn test
```

## Database Migrations

Flyway migrations are located in `src/main/resources/db/migration/`

- `V1__create_partner_webhook_table.sql` - Partner webhook table
- `V2__create_service_webhook_table.sql` - Service webhook table

## Monitoring

- **Health Check**: `/business-onboarding/actuator/health`
- **Metrics**: `/business-onboarding/actuator/metrics`
- **Info**: `/business-onboarding/actuator/info`

## Troubleshooting

### Service won't start

```bash
# Check logs
docker-compose logs business-onboarding-service

# Check database connection
docker-compose logs postgres
```

### Temporal connection issues

Ensure Temporal server is running and accessible at the configured host/port.

```bash
# Test Temporal connection
curl http://localhost:7233/api/v1/namespaces
```

### Database migration errors

```bash
# Reset database (caution: deletes all data)
docker-compose down -v
docker-compose up -d postgres
# Wait for postgres to be ready, then start the service
docker-compose up -d business-onboarding-service
```

## Contributing

1. Create feature branch
2. Make changes
3. Run tests
4. Submit pull request

## License

Proprietary - Sapphire Wellness

---

Made with Bob