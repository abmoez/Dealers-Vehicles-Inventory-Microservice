# MS1 - Multi-Tenant Inventory Management Microservice

A Spring Boot-based microservice for managing dealers and their vehicle inventory in a multi-tenant environment. This service provides comprehensive CRUD operations for dealers and vehicles, with role-based access control and tenant isolation.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Configuration](#configuration)
- [Authentication & Authorization](#authentication--authorization)
- [JWT Claims Structure](#jwt-claims-structure)
- [API Documentation](#api-documentation)
- [Multi-Tenancy](#multi-tenancy)
- [Database Schema](#database-schema)
- [Running the Application](#running-the-application)
- [Project Structure](#project-structure)
- [Error Handling](#error-handling)
- [Security Considerations](#security-considerations)

## Overview

MS1 is a multi-tenant inventory management system that enables dealers to manage their vehicle inventory. The service implements:

- **Multi-tenancy**: Complete tenant isolation at the data level
- **Role-based Access Control**: Different permissions for `GLOBAL_ADMIN` and `USER` roles
- **JWT Authentication**: Secure token-based authentication
- **RESTful API**: Comprehensive REST endpoints for dealers and vehicles
- **Advanced Search**: Filtering and pagination capabilities for vehicles

## Features

### Dealer Management
- Create, read, update, and delete dealers
- Tenant-scoped dealer operations
- Email uniqueness validation per tenant
- Subscription type management (BASIC/PREMIUM)

### Vehicle Management
- Full CRUD operations for vehicles
- Advanced search with multiple filters:
  - Model name (case-insensitive partial match)
  - Status (AVAILABLE/SOLD)
  - Price range (min/max)
  - Subscription type filter (PREMIUM dealers only)
- Pagination and sorting support
- Automatic association with dealer from JWT claims

### Admin Features
- Dealer count statistics by subscription type (GLOBAL_ADMIN only)
- Cross-tenant analytics

### Security Features
- JWT token validation
- Tenant isolation enforcement
- Cross-tenant access prevention
- Role-based endpoint protection

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.5.7
- **Spring Security**: JWT-based authentication
- **Spring Data JPA**: Data persistence layer
- **Hibernate**: ORM framework
- **PostgreSQL**: Database
- **JWT (jjwt)**: 0.12.3 for token handling
- **Lombok**: Code generation
- **Maven**: Build tool

## Architecture

The microservice follows a layered architecture:

```
Controller Layer (REST APIs)
    ↓
Service Layer (Business Logic)
    ↓
Repository Layer (Data Access)
    ↓
Database (PostgreSQL)
```

**Key Components:**
- **Controllers**: Handle HTTP requests and responses
- **Services**: Implement business logic and transaction management
- **Repositories**: Data access using Spring Data JPA
- **Security Filter**: JWT validation and tenant context management
- **Specifications**: Dynamic query building for complex searches
- **Mappers**: Entity-DTO conversion

## Prerequisites

Before running the application, ensure you have:

- **Java 21** or higher
- **Maven 3.6+**
- **PostgreSQL 12+** (running and accessible)
- **JWT Secret Key** (for token validation)

## Installation & Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd ms1
```

### 2. Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE postgres;
```

Or use an existing database and update the connection string in `application.properties`.

### 3. Configure Application Properties

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/postgres
spring.datasource.username=postgres
spring.datasource.password=your_password
jwt.secret=your_jwt_secret_key_here
```

**Important**: 
- Update the database connection details
- Set a secure JWT secret key (minimum 256 bits recommended)
- The JWT secret must match the one used to sign tokens

### 4. Build the Application

```bash
mvn clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR file:

```bash
java -jar target/ms1-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080` by default.

## Configuration

### Application Properties

| Property | Description | Default |
|----------|-------------|---------|
| `spring.datasource.url` | PostgreSQL connection URL | - |
| `spring.datasource.username` | Database username | - |
| `spring.datasource.password` | Database password | - |
| `jwt.secret` | Secret key for JWT validation | - |
| `spring.jpa.hibernate.ddl-auto` | Hibernate DDL mode | `update` |
| `spring.jpa.show-sql` | Show SQL queries in logs | `true` |

### Environment Variables

You can override properties using environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/postgres
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your_password
export JWT_SECRET=your_jwt_secret
```

## Authentication & Authorization

### Authentication Flow

1. Client sends request with JWT token in `Authorization` header
2. Client includes tenant ID in `X-Tenant-Id` header
3. `JwtAuthFilter` validates:
   - Token presence and format
   - Token signature and expiration
   - Tenant ID header presence
   - Tenant ID matches JWT tenant claim
4. Security context is populated with user details
5. Request proceeds to controller

### Required Headers

All authenticated requests must include:

```
Authorization: Bearer <jwt_token>
X-Tenant-Id: <tenant_id>
```

### Authorization Rules

- **`/admin/**`**: Requires `GLOBAL_ADMIN` role
- **`/vehicles/**`**: Requires authentication (any role)
- **`/dealers/**`**: Requires authentication (any role)

### Error Responses

| Status Code | Scenario |
|-------------|----------|
| `400 Bad Request` | Missing `X-Tenant-Id` header |
| `401 Unauthorized` | Missing/invalid JWT token |
| `403 Forbidden` | Cross-tenant access attempt or insufficient permissions |

## JWT Claims Structure

The microservice expects JWT tokens with the following claims structure:

```json
{
  "sub": "5263d9c5-de53-4b86-bbc0-4a6c583474ce",  // Dealer ID (UUID)
  "tenantId": "tenant_05",                        // Tenant identifier
  "roles": [                                      // User roles
    "GLOBAL_ADMIN"                                // or "USER"
  ]
}
```

### Claim Details

- **`sub` (Subject)**: The dealer's unique identifier (UUID format)
  - Used to associate vehicles with dealers
  - Extracted from JWT and used in vehicle creation/updates
  
- **`tenantId`**: The tenant identifier
  - Must match the `X-Tenant-Id` header value
  - Used for data isolation
  - Stored in thread-local context during request processing

- **`roles`**: Array of user roles
  - `GLOBAL_ADMIN`: Full access including admin endpoints
  - `USER`: Standard user access (dealers and vehicles)

### Example JWT Token

```json
{
  "sub": "5263d9c5-de53-4b86-bbc0-4a6c583474ce",
  "tenantId": "tenant_05",
  "roles": ["USER"],
  "iat": 1234567890,
  "exp": 1234571490
}
```

## API Documentation

### Base URL

```
http://localhost:8080
```

### Vehicle Endpoints

#### Create Vehicle
```http
POST /vehicles
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
Content-Type: application/json

{
  "model": "Toyota Camry",
  "price": 25000,
  "status": "AVAILABLE"
}
```

**Response:** `201 Created`
```json
{
  "id": "uuid",
  "model": "Toyota Camry",
  "price": 25000,
  "status": "AVAILABLE",
  "dealerId": "5263d9c5-de53-4b86-bbc0-4a6c583474ce",
  "dealerName": "Dealer Name"
}
```

#### Get Vehicle by ID
```http
GET /vehicles/{id}
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
```

**Response:** `200 OK`

#### Get All Vehicles (with filters)
```http
GET /vehicles?model=Toyota&status=AVAILABLE&priceMin=20000&priceMax=30000&subscription=PREMIUM&page=0&size=10&sortBy=price&sortDir=ASC
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
```

**Query Parameters:**
- `model` (optional): Filter by model name (partial match, case-insensitive)
- `status` (optional): Filter by status (`AVAILABLE` or `SOLD`)
- `priceMin` (optional): Minimum price filter
- `priceMax` (optional): Maximum price filter
- `subscription` (optional): Filter by dealer subscription (`PREMIUM` only)
- `page` (default: 0): Page number
- `size` (default: 10): Page size
- `sortBy` (default: `id`): Field to sort by
- `sortDir` (default: `ASC`): Sort direction (`ASC` or `DESC`)

**Response:** `200 OK` (Paginated)

#### Update Vehicle
```http
PATCH /vehicles/{id}
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
Content-Type: application/json

{
  "model": "Toyota Camry 2024",
  "price": 27000,
  "status": "SOLD"
}
```

**Response:** `200 OK`

#### Delete Vehicle
```http
DELETE /vehicles/{id}
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
```

**Response:** `204 No Content`

### Dealer Endpoints

#### Create Dealer
```http
POST /dealers
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
Content-Type: application/json

{
  "name": "ABC Motors",
  "email": "contact@abcmotors.com",
  "subscriptionType": "PREMIUM"
}
```

**Response:** `201 Created`

#### Get Dealer by ID
```http
GET /dealers/{id}
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
```

**Response:** `200 OK`

#### Get All Dealers
```http
GET /dealers?page=0&size=10&sortBy=name&sortDir=ASC
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
```

**Response:** `200 OK` (Paginated)

#### Update Dealer
```http
PATCH /dealers/{id}
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
Content-Type: application/json

{
  "name": "ABC Motors Updated",
  "subscriptionType": "BASIC"
}
```

**Response:** `200 OK`

#### Delete Dealer
```http
DELETE /dealers/{id}
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
```

**Response:** `204 No Content`

### Admin Endpoints

#### Get Dealers Count by Subscription Type
```http
GET /admin/dealers/countBySubscription
Authorization: Bearer <token>
X-Tenant-Id: tenant_05
```

**Required Role:** `GLOBAL_ADMIN`

**Response:** `200 OK`
```json
{
  "BASIC": 15,
  "PREMIUM": 8
}
```

## Multi-Tenancy

### Tenant Isolation

The microservice implements **row-level multi-tenancy**:

- Every entity (`Dealer`, `Vehicle`) includes a `tenantId` field
- All queries automatically filter by tenant ID
- Tenant ID is extracted from JWT token and validated against `X-Tenant-Id` header
- Cross-tenant access is prevented at the security filter level

### Tenant Context

The tenant ID is stored in a thread-local context (`TenantContext`) during request processing:

1. Extracted from JWT `tenantId` claim
2. Validated against `X-Tenant-Id` header
3. Stored in thread-local storage
4. Used in all database queries
5. Cleared after request completion

### Tenant Validation Flow

```
Request → JWT Validation → Extract tenantId from JWT
    ↓
Validate X-Tenant-Id header matches JWT tenantId
    ↓
Store in TenantContext
    ↓
All queries filter by tenantId
    ↓
Clear TenantContext
```

## Database Schema

### Dealer Entity

```sql
CREATE TABLE dealer (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    subscription_type VARCHAR(50) NOT NULL,
    CONSTRAINT unique_email_per_tenant UNIQUE (email, tenant_id)
);
```

**Fields:**
- `id`: UUID (primary key)
- `tenantId`: Tenant identifier
- `name`: Dealer name
- `email`: Unique email per tenant
- `subscriptionType`: `BASIC` or `PREMIUM`

### Vehicle Entity

```sql
CREATE TABLE vehicle (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(255) NOT NULL,
    model VARCHAR(255) NOT NULL,
    price INTEGER NOT NULL,
    status VARCHAR(50) NOT NULL,
    dealer_id UUID NOT NULL,
    FOREIGN KEY (dealer_id) REFERENCES dealer(id)
);
```

**Fields:**
- `id`: UUID (primary key)
- `tenantId`: Tenant identifier
- `model`: Vehicle model name
- `price`: Vehicle price (integer)
- `status`: `AVAILABLE` or `SOLD`
- `dealerId`: Foreign key to dealer

### Indexes

Recommended indexes for performance:

```sql
CREATE INDEX idx_vehicle_tenant_id ON vehicle(tenant_id);
CREATE INDEX idx_vehicle_dealer_id ON vehicle(dealer_id);
CREATE INDEX idx_dealer_tenant_id ON dealer(tenant_id);
CREATE INDEX idx_vehicle_status ON vehicle(status);
CREATE INDEX idx_vehicle_price ON vehicle(price);
```

## Running the Application

### Development Mode

```bash
mvn spring-boot:run
```

### Production Mode

1. Build the JAR:
```bash
mvn clean package
```

2. Run the JAR:
```bash
java -jar target/ms1-0.0.1-SNAPSHOT.jar
```

### With Custom Profile

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Docker (if configured)

```bash
docker build -t ms1:latest .
docker run -p 8080:8080 ms1:latest
```

## Project Structure

```
ms1/
├── src/
│   ├── main/
│   │   ├── java/com/example/ms1/
│   │   │   ├── controller/          # REST controllers
│   │   │   │   ├── AdminController.java
│   │   │   │   ├── DealerController.java
│   │   │   │   └── VehicleController.java
│   │   │   ├── service/             # Business logic
│   │   │   │   ├── AdminService.java
│   │   │   │   ├── DealerService.java
│   │   │   │   └── VehicleService.java
│   │   │   ├── repository/         # Data access
│   │   │   │   ├── DealerRepository.java
│   │   │   │   ├── VehicleRepository.java
│   │   │   │   └── specification/  # JPA Specifications
│   │   │   │       └── VehicleSpecification.java
│   │   │   ├── entity/             # JPA entities
│   │   │   │   ├── Dealer.java
│   │   │   │   └── Vehicle.java
│   │   │   ├── dto/                # Data transfer objects
│   │   │   │   ├── request/
│   │   │   │   └── response/
│   │   │   ├── mapper/             # Entity-DTO mappers
│   │   │   │   ├── DealerMapper.java
│   │   │   │   └── VehicleMapper.java
│   │   │   ├── security/           # Security configuration
│   │   │   │   ├── JwtAuthFilter.java
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── jwt/
│   │   │   │   └── util/
│   │   │   ├── enums/              # Enumerations
│   │   │   │   ├── SubscriptionTypeEnum.java
│   │   │   │   └── VehicleStatusEnum.java
│   │   │   ├── exception/          # Exception handling
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── Ms1Application.java # Main application class
│   │   └── resources/
│   │       └── application.properties
│   └── test/                       # Test files
└── pom.xml                         # Maven configuration
```

## Error Handling

The microservice uses a global exception handler to provide consistent error responses:

### Error Response Format

```json
{
  "timestamp": "2025-11-27T01:00:00.000+00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Vehicle not found with id: uuid",
  "path": "/vehicles/uuid"
}
```

### Common Error Scenarios

| Status | Error | Description |
|--------|-------|-------------|
| 400 | Bad Request | Missing required headers, invalid request body |
| 401 | Unauthorized | Invalid or missing JWT token |
| 403 | Forbidden | Cross-tenant access or insufficient permissions |
| 404 | Not Found | Resource not found |
| 500 | Internal Server Error | Server-side errors |

## Security Considerations

### Production Checklist

- [ ] Change default JWT secret to a secure, randomly generated key
- [ ] Use environment variables for sensitive configuration
- [ ] Enable HTTPS/TLS
- [ ] Configure CORS appropriately
- [ ] Set up proper logging and monitoring
- [ ] Implement rate limiting
- [ ] Use connection pooling with appropriate limits
- [ ] Enable database SSL connections
- [ ] Regular security updates for dependencies
- [ ] Implement token refresh mechanism
- [ ] Add request/response logging for audit trails

### JWT Secret Management

**Never commit JWT secrets to version control!**

Use secure secret management:
- Environment variables
- Secret management services (AWS Secrets Manager, HashiCorp Vault, etc.)
- Encrypted configuration files

### Token Validation

The service validates:
- Token signature
- Token expiration
- Required claims presence
- Tenant ID consistency

## Testing

### Manual Testing with cURL

**Example: Create a Vehicle**
```bash
curl -X POST http://localhost:8080/vehicles \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "X-Tenant-Id: tenant_05" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "Toyota Camry",
    "price": 25000,
    "status": "AVAILABLE"
  }'
```

**Example: Search Vehicles**
```bash
curl -X GET "http://localhost:8080/vehicles?model=Toyota&status=AVAILABLE&page=0&size=10" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "X-Tenant-Id: tenant_05"
```

### Unit Tests

Run tests with:
```bash
mvn test
```

## Actuator Endpoints

Spring Boot Actuator is configured. Available endpoints:

- `/actuator/health` - Health check

## License

[Specify your license here]

## Support

For issues and questions, please contact [your contact information] or create an issue in the repository.

---

**Version:** 0.0.1-SNAPSHOT  
**Last Updated:** November 2025

