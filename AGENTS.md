# Sapphire Business Onboarding Service - Agent Documentation

## Overview
The Sapphire Business Onboarding Service is a Temporal workflow-based microservice that orchestrates long-running partner and service onboarding processes. It provides asynchronous partner/service creation with signal-based approval mechanisms, enabling human-in-the-loop workflows that can wait for external approvals for up to 7 days.

## Purpose & Role in Landscape
This service acts as the **onboarding orchestration layer** for the Sapphire wellness platform, managing:
- **Partner Onboarding**: Creating wellness service providers (gyms, yoga studios, nutritionists, etc.)
- **Service Onboarding**: Creating individual services offered by partners
- **Approval Workflows**: Signal-based activation/rejection with configurable timeouts
- **Webhook Management**: Recording webhook endpoints for external system integration
- **State Persistence**: Durable workflow execution that survives service restarts

The service enables a controlled onboarding process where partners and services are created in a pending state, then activated or rejected through explicit signals, allowing for manual review, compliance checks, or automated validation before going live.

## Integration Points
- **Upstream**: 
  - Admin/Operations UI or API clients (REST endpoints)
  - External approval systems (via signals)
- **Downstream Services**:
  - `sapphire-wellness-partner-service` - Partner and service creation/management
  - Temporal Server (port 7233) - Workflow orchestration
  - PostgreSQL (port 5432) - Webhook persistence
- **Workflow Signals**: External systems can send activate/reject signals to running workflows

## Boundary Conditions

### Workflow Constraints
- **Timeout Duration**: 7 days maximum wait for approval signal
- **Signal Types**: `activate` or `reject` only
- **Workflow ID**: Unique per partner/service onboarding
- **State Persistence**: All workflow state stored in Temporal
- **Idempotency**: Duplicate workflow IDs rejected

### API Limits
- **Request Validation**: All fields validated via Spring Validation
- **Workflow Execution**: Asynchronous - returns immediately with workflow ID
- **Signal Delivery**: Synchronous - confirms signal sent to Temporal
- **Status Queries**: Real-time workflow state from Temporal

### Data Constraints
- **Partner Creation**: Requires userId, businessName, email, phone, address, KYC documents
- **Service Creation**: Requires userId, partnerId, service spec, pricing, availability, contract
- **Webhook Storage**: PostgreSQL persistence for webhook URLs
- **Document Types**: Predefined enum (BUSINESS_LICENSE, TAX_ID, etc.)

### Timeout Behavior
- **No Signal Received**: Workflow times out after 7 days
- **Timeout State**: Marked as `TIMED_OUT`
- **Cleanup**: Workflow completes, no automatic retry
- **Manual Recovery**: New workflow must be started

### Error Handling
- **Activity Failures**: Automatic retry with exponential backoff (Temporal default)
- **External API Errors**: Propagated to workflow, can be retried
- **Database Errors**: Transaction rollback, workflow can retry
- **Invalid Signals**: Rejected with error response

### Known Limitations
- **No Batch Operations**: One partner/service per workflow
- **No Workflow Cancellation**: Must wait for timeout or send reject signal
- **No State Modification**: Cannot change partner/service details after creation
- **Single Approval Step**: No multi-stage approval process
- **No Notification System**: External systems must poll or implement webhooks

## Tech Stack

### Core Framework
- **Java 17** - Programming language
- **Spring Boot 3.2.0** - Application framework
- **Maven 3.8+** - Build tool

### Workflow Engine
- **Temporal SDK 1.20.0** - Durable workflow orchestration
  - Workflow execution and state management
  - Signal-based communication
  - Automatic retry and error handling
  - 7-day workflow timeout support

### Spring Boot Starters
- **spring-boot-starter-web** - REST API endpoints
- **spring-boot-starter-data-jpa** - Database access with JPA/Hibernate
- **spring-boot-starter-validation** - Request validation
- **spring-boot-starter-actuator** - Health checks and metrics
- **spring-boot-starter-webflux** - WebClient for external API calls

### Database
- **PostgreSQL 15** - Production database
- **Flyway** - Database migrations (implicit via Spring Boot)
- **H2** - In-memory database for testing

### Data & Serialization
- **Jackson Databind** - JSON processing
- **Jackson JSR-310** - Java 8 date/time serialization
- **Lombok 1.18.30** - Boilerplate code reduction

### Testing
- **spring-boot-starter-test** - Spring Boot testing support
- **temporal-testing 1.20.0** - Temporal workflow testing utilities
- **H2 Database** - In-memory database for tests

### Deployment
- **Docker** - Multi-stage build (Maven + Eclipse Temurin JRE Alpine)
- **Docker Compose** - Local development orchestration
- **Port 8086** - HTTP REST API
- **Health Check** - `/business-onboarding/actuator/health`

### Infrastructure Dependencies
- **Temporal Server** - Workflow execution engine
- **PostgreSQL** - Webhook and state persistence
- **Docker Network** - Service communication

## Architecture Pattern
- **Temporal Workflow Pattern** - Long-running, durable workflows
- **Signal-based Communication** - External events trigger workflow state changes
- **Activity Pattern** - External API calls encapsulated as activities
- **Human-in-the-Loop** - Workflows wait for manual approval/rejection
- **Saga Pattern** - Compensating transactions for rollback (implicit in Temporal)
- **Repository Pattern** - JPA repositories for database access
- **REST API** - Synchronous HTTP endpoints for workflow management
- **Webhook Pattern** - Recording webhook URLs for external notifications