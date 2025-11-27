# Inventory Management Microservice (MS1)

A robust, multi-tenant inventory management microservice built with Spring Boot. This service handles dealer and vehicle management with comprehensive CRUD operations, advanced search capabilities, and provides secure, tenant-isolated operations with JWT-based authentication.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Security](#security)
- [Database Schema](#database-schema)
- [Architecture](#architecture)
- [Error Handling](#error-handling)
- [Building and Deployment](#building-and-deployment)
- [Development](#development)

## Overview

MS1 is an inventory management microservice that provides:

- **Dealer Management**: Create, read, update, and delete dealers with tenant isolation
- **Vehicle Management**: Full CRUD operations for vehicles with advanced search and filtering
- **Multi-Tenant Support**: Tenant isolation with cross-tenant access prevention
- **Advanced Search**: Filter vehicles by model, status, price range, and subscription type
- **Role-Based Access Control**: Different permissions for `GLOBAL_ADMIN` and `USER` roles
- **JWT Authentication**: Secure API access with role-based authorization

## Features

- ✅ **Multi-Tenant Architecture**: Complete tenant isolation with tenant context management
- ✅ **JWT Authentication**: Secure token-based authentication with role extraction
- ✅ **Comprehensive CRUD Operations**: Full create, read, update, delete for dealers and vehicles
- ✅ **Advanced Vehicle Search**: Multi-criteria filtering with pagination and sorting
- ✅ **Comprehensive Error Handling**: Global exception handling with detailed error responses
- ✅ **Input Validation**: Request validation using Jakarta Bean Validation
- ✅ **Spring Actuator**: Health checks and monitoring endpoints
- ✅ **PostgreSQL Integration**: Reliable data persistence with JPA/Hibernate
- ✅ **JPA Specifications**: Dynamic query building for complex searches

## Technology Stack

- **Framework**: Spring Boot 3.5.7
- **Java Version**: 21
- **Database**: PostgreSQL
- **ORM**: Spring Data JPA / Hibernate
- **Security**: Spring Security with JWT (JJWT 0.12.3)
- **Build Tool**: Maven
- **Validation**: Jakarta Bean Validation
- **Monitoring**: Spring Boot Actuator

## Prerequisites

Before running this microservice, ensure you have:

- **Java 21** or higher installed
- **Maven 3.6+** installed
- **PostgreSQL** database running (default: port 5433)
- **JWT Secret Key** configured (for token validation)

## Configuration

### Application Properties

The service is configured via `src/main/resources/application.properties`:

```properties
# Application
spring.application.name=ms1

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5433/postgres
spring.datasource.username=postgres
spring.datasource.password=mypassword
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# JWT Configuration
jwt.secret=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
```

### Environment Variables

For production, consider using environment variables:

```bash
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/postgres
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=your_password
export JWT_SECRET=your_jwt_secret_key
```

## Running the Application

### 1. Start PostgreSQL Database

Ensure PostgreSQL is running on port 5433 (or update the configuration):

```bash
# Using Docker
docker run -d \
  --name postgres-ms1 \
  -e POSTGRES_PASSWORD=mypassword \
  -e POSTGRES_DB=postgres \
  -p 5433:5432 \
  postgres:latest
```

### 2. Build the Application

```bash
mvn clean install
```

### 3. Run the Application

```bash
# Using Maven
mvn spring-boot:run

# Or using the JAR file
java -jar target/ms1-0.0.1-SNAPSHOT.jar
```

The application will start on `http://localhost:8080` (default Spring Boot port).

## API Documentation

### Base URL

```
http://localhost:8080
```

### Authentication

All endpoints require JWT authentication. Include the following headers:

- `Authorization: Bearer <JWT_TOKEN>`
- `X-Tenant-Id: <TENANT_ID>`

The `X-Tenant-Id` must match the tenant ID in the JWT token claims.

### Endpoints

#### 1. Create Dealer

Creates a new dealer in the tenant.

**Endpoint**: `POST /dealers`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
Content-Type: application/json
```

**Request Body**:
```json
{
  "name": "ABC Motors",
  "email": "contact@abcmotors.com",
  "subscriptionType": "PREMIUM"
}
```

**Request Fields**:
- `name` (String, required): Dealer name
- `email` (String, required, unique per tenant): Dealer email address
- `subscriptionType` (Enum, required): Subscription type - `BASIC` or `PREMIUM`

**Response** (201 Created):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "ABC Motors",
  "email": "contact@abcmotors.com",
  "subscriptionType": "PREMIUM"
}
```

#### 2. Get Dealer by ID

Retrieves a dealer by ID.

**Endpoint**: `GET /dealers/{id}`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
```

**Path Parameters**:
- `id` (UUID): Dealer ID

**Response** (200 OK):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "ABC Motors",
  "email": "contact@abcmotors.com",
  "subscriptionType": "PREMIUM"
}
```

#### 3. Get All Dealers

Retrieves all dealers with pagination and sorting.

**Endpoint**: `GET /dealers`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
```

**Query Parameters**:
- `page` (Integer, optional, default: 0): Page number
- `size` (Integer, optional, default: 10): Page size
- `sortBy` (String, optional, default: "id"): Field to sort by
- `sortDir` (String, optional, default: "ASC"): Sort direction - `ASC` or `DESC`

**Response** (200 OK):
```json
{
  "content": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "name": "ABC Motors",
      "email": "contact@abcmotors.com",
      "subscriptionType": "PREMIUM"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

#### 4. Update Dealer

Updates an existing dealer.

**Endpoint**: `PATCH /dealers/{id}`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
Content-Type: application/json
```

**Path Parameters**:
- `id` (UUID): Dealer ID

**Request Body** (all fields optional):
```json
{
  "name": "ABC Motors Updated",
  "email": "newemail@abcmotors.com",
  "subscriptionType": "BASIC"
}
```

**Response** (200 OK):
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "name": "ABC Motors Updated",
  "email": "newemail@abcmotors.com",
  "subscriptionType": "BASIC"
}
```

#### 5. Delete Dealer

Deletes a dealer by ID.

**Endpoint**: `DELETE /dealers/{id}`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
```

**Path Parameters**:
- `id` (UUID): Dealer ID

**Response** (204 No Content)

#### 6. Create Vehicle

Creates a new vehicle associated with the dealer from JWT claims.

**Endpoint**: `POST /vehicles`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
Content-Type: application/json
```

**Request Body**:
```json
{
  "model": "Toyota Camry",
  "price": 25000,
  "status": "AVAILABLE"
}
```

**Request Fields**:
- `model` (String, required): Vehicle model name
- `price` (Integer, required, positive): Vehicle price
- `status` (Enum, required): Vehicle status - `AVAILABLE` or `SOLD`

**Response** (201 Created):
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "model": "Toyota Camry",
  "price": 25000,
  "status": "AVAILABLE",
  "dealerId": "550e8400-e29b-41d4-a716-446655440000",
  "dealerName": "ABC Motors"
}
```

#### 7. Get Vehicle by ID

Retrieves a vehicle by ID.

**Endpoint**: `GET /vehicles/{id}`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
```

**Path Parameters**:
- `id` (UUID): Vehicle ID

**Response** (200 OK):
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "model": "Toyota Camry",
  "price": 25000,
  "status": "AVAILABLE",
  "dealerId": "550e8400-e29b-41d4-a716-446655440000",
  "dealerName": "ABC Motors"
}
```

#### 8. Search Vehicles

Retrieves vehicles with advanced filtering, pagination, and sorting.

**Endpoint**: `GET /vehicles`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
```

**Query Parameters**:
- `model` (String, optional): Filter by model name (partial match, case-insensitive)
- `status` (Enum, optional): Filter by status - `AVAILABLE` or `SOLD`
- `priceMin` (Integer, optional): Minimum price filter
- `priceMax` (Integer, optional): Maximum price filter
- `subscription` (Enum, optional): Filter by dealer subscription type - `PREMIUM` only
- `page` (Integer, optional, default: 0): Page number
- `size` (Integer, optional, default: 10): Page size
- `sortBy` (String, optional, default: "id"): Field to sort by
- `sortDir` (String, optional, default: "ASC"): Sort direction - `ASC` or `DESC`

**Response** (200 OK):
```json
{
  "content": [
    {
      "id": "660e8400-e29b-41d4-a716-446655440001",
      "model": "Toyota Camry",
      "price": 25000,
      "status": "AVAILABLE",
      "dealerId": "550e8400-e29b-41d4-a716-446655440000",
      "dealerName": "ABC Motors"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1
}
```

#### 9. Update Vehicle

Updates an existing vehicle.

**Endpoint**: `PATCH /vehicles/{id}`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
Content-Type: application/json
```

**Path Parameters**:
- `id` (UUID): Vehicle ID

**Request Body** (all fields optional):
```json
{
  "model": "Toyota Camry 2024",
  "price": 27000,
  "status": "SOLD"
}
```

**Response** (200 OK):
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "model": "Toyota Camry 2024",
  "price": 27000,
  "status": "SOLD",
  "dealerId": "550e8400-e29b-41d4-a716-446655440000",
  "dealerName": "ABC Motors"
}
```

#### 10. Delete Vehicle

Deletes a vehicle by ID.

**Endpoint**: `DELETE /vehicles/{id}`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
```

**Path Parameters**:
- `id` (UUID): Vehicle ID

**Response** (204 No Content)

#### 11. Get Dealers Count by Subscription Type (Admin Only)

Retrieves dealer count statistics grouped by subscription type. Requires `GLOBAL_ADMIN` role.

**Endpoint**: `GET /admin/dealers/countBySubscription`

**Headers**:
```
Authorization: Bearer <JWT_TOKEN>
X-Tenant-Id: <TENANT_ID>
```

**Required Role**: `GLOBAL_ADMIN`

**Response** (200 OK):
```json
{
  "BASIC": 15,
  "PREMIUM": 8
}
```

### Example cURL Requests

#### Create Dealer
```bash
curl -X POST http://localhost:8080/dealers \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "X-Tenant-Id: tenant_05" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "ABC Motors",
    "email": "contact@abcmotors.com",
    "subscriptionType": "PREMIUM"
  }'
```

#### Create Vehicle
```bash
curl -X POST http://localhost:8080/vehicles \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "X-Tenant-Id: tenant_05" \
  -H "Content-Type: application/json" \
  -d '{
    "model": "Toyota Camry",
    "price": 25000,
    "status": "AVAILABLE"
  }'
```

#### Search Vehicles
```bash
curl -X GET "http://localhost:8080/vehicles?model=Toyota&status=AVAILABLE&priceMin=20000&priceMax=30000&page=0&size=10" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "X-Tenant-Id: tenant_05"
```

#### Get Vehicle by ID
```bash
curl -X GET http://localhost:8080/vehicles/660e8400-e29b-41d4-a716-446655440001 \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "X-Tenant-Id: tenant_05"
```

## Security

### JWT Authentication

The service uses JWT (JSON Web Tokens) for authentication. The JWT token must contain:

- **Subject**: Dealer ID (UUID)
- **tenantId**: Tenant identifier (must match `X-Tenant-Id` header)
- **roles**: List of user roles

### Security Features

1. **JWT Validation**: All requests are validated against the configured JWT secret
2. **Tenant Isolation**: Cross-tenant access is prevented - users can only access resources from their tenant
3. **Role-Based Access**: Admin endpoints require `GLOBAL_ADMIN` role
4. **Stateless Sessions**: Uses stateless session management

### Security Configuration

- **CSRF**: Disabled (stateless API)
- **Session Management**: Stateless
- **Filter Chain**: JWT authentication filter runs before Spring Security's default filters

### JWT Token Structure

Expected JWT claims:
```json
{
  "sub": "5263d9c5-de53-4b86-bbc0-4a6c583474ce",
  "tenantId": "tenant_05",
  "roles": ["USER", "GLOBAL_ADMIN"]
}
```

**Claim Details**:
- `sub` (Subject): The dealer's unique identifier (UUID format), used to associate vehicles with dealers
- `tenantId`: The tenant identifier, must match the `X-Tenant-Id` header value
- `roles`: Array of user roles - `GLOBAL_ADMIN` for full access including admin endpoints, `USER` for standard access

## Database Schema

### Dealer Table

```sql
CREATE TABLE dealer (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    subscription_type VARCHAR(50) NOT NULL,
    CONSTRAINT unique_email_per_tenant UNIQUE (email, tenant_id)
);

CREATE INDEX idx_dealer_tenant_id ON dealer(tenant_id);
```

### Vehicle Table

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

CREATE INDEX idx_vehicle_tenant_id ON vehicle(tenant_id);
CREATE INDEX idx_vehicle_dealer_id ON vehicle(dealer_id);
CREATE INDEX idx_vehicle_status ON vehicle(status);
CREATE INDEX idx_vehicle_price ON vehicle(price);
```

### Enums

**SubscriptionTypeEnum**:
- `BASIC`
- `PREMIUM`

**VehicleStatusEnum**:
- `AVAILABLE`
- `SOLD`

## Architecture

### Component Structure

```
com.example.ms1/
├── controller/
│   ├── AdminController.java          # Admin endpoints
│   ├── DealerController.java         # Dealer CRUD operations
│   └── VehicleController.java        # Vehicle CRUD operations
├── dto/
│   ├── request/
│   │   ├── DealerRequest.java
│   │   ├── DealerUpdateRequest.java
│   │   ├── VehicleRequest.java
│   │   ├── VehicleSearchRequest.java
│   │   └── VehicleUpdateRequest.java
│   └── response/
│       ├── DealerResponse.java
│       ├── PageResponse.java
│       └── VehicleResponse.java
├── entity/
│   ├── Dealer.java                   # JPA entity
│   └── Vehicle.java                  # JPA entity
├── enums/
│   ├── SubscriptionTypeEnum.java
│   └── VehicleStatusEnum.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── BadRequestException.java
│   ├── ForbiddenException.java
│   ├── ResourceNotFoundException.java
│   └── ErrorResponse.java
├── mapper/
│   ├── DealerMapper.java             # Entity-DTO mapping
│   └── VehicleMapper.java            # Entity-DTO mapping
├── repository/
│   ├── DealerRepository.java         # JPA repository
│   ├── VehicleRepository.java        # JPA repository
│   └── specification/
│       └── VehicleSpecification.java # Dynamic query building
├── security/
│   ├── JwtAuthFilter.java            # JWT authentication filter
│   ├── SecurityConfig.java           # Spring Security configuration
│   ├── CustomUserPrincipal.java
│   ├── jwt/
│   │   ├── JwtUtils.java
│   │   └── JwtProperties.java
│   └── util/
│       └── TenantContext.java        # Thread-local tenant storage
├── service/
│   ├── AdminService.java             # Admin business logic
│   ├── DealerService.java            # Dealer business logic
│   └── VehicleService.java           # Vehicle business logic
└── Ms1Application.java               # Main application class
```

### Request Flow

1. **Request Arrives** → `JwtAuthFilter` validates JWT and tenant
2. **Tenant Context Set** → Tenant ID stored in thread-local storage
3. **Controller** → Receives request and delegates to service
4. **Service Layer** → Business logic execution
5. **Repository** → Database operations with tenant filtering
6. **Response** → DTO mapped and returned

### Multi-Tenancy

The microservice implements **row-level multi-tenancy**:

- Every entity (`Dealer`, `Vehicle`) includes a `tenantId` field
- All queries automatically filter by tenant ID
- Tenant ID is extracted from JWT token and validated against `X-Tenant-Id` header
- Cross-tenant access is prevented at the security filter level
- Tenant ID is stored in thread-local context (`TenantContext`) during request processing

## Error Handling

The service provides comprehensive error handling with standardized error responses.

### Error Response Format

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/vehicles"
}
```

### HTTP Status Codes

- **200 OK**: Successful GET/PATCH request
- **201 Created**: Resource successfully created
- **204 No Content**: Successful DELETE request
- **400 Bad Request**: Invalid input or missing required headers
- **401 Unauthorized**: Missing or invalid JWT token
- **403 Forbidden**: Cross-tenant access attempt or insufficient permissions
- **404 Not Found**: Resource not found
- **500 Internal Server Error**: Server-side error

### Exception Types

- `ResourceNotFoundException`: Dealer or vehicle not found
- `BadRequestException`: Invalid request parameters
- `ForbiddenException`: Cross-tenant access denied
- `MethodArgumentNotValidException`: Validation errors
- `ConstraintViolationException`: Constraint violations

## Building and Deployment

### Build JAR

```bash
mvn clean package
```

The JAR file will be created at: `target/ms1-0.0.1-SNAPSHOT.jar`

### Run JAR

```bash
java -jar target/ms1-0.0.1-SNAPSHOT.jar
```

### Docker Deployment

Create a `Dockerfile`:

```dockerfile
FROM openjdk:21-jdk-slim
WORKDIR /app
COPY target/ms1-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

Build and run:

```bash
docker build -t ms1:latest .

docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5433/postgres \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=mypassword \
  ms1:latest
```

### Production Considerations

1. **Database**: Use connection pooling and proper database configuration
2. **JWT Secret**: Store securely (environment variables, secrets manager)
3. **Logging**: Configure appropriate log levels
4. **Monitoring**: Enable Spring Actuator endpoints for production monitoring
5. **SSL/TLS**: Use HTTPS in production
6. **Rate Limiting**: Consider implementing rate limiting
7. **Caching**: Consider caching for frequently accessed data

## Development

### Project Structure

The project follows standard Spring Boot Maven structure:

```
ms1/
├── src/
│   ├── main/
│   │   ├── java/com/example/ms1/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md
```

### Key Dependencies

- `spring-boot-starter-web`: REST API support
- `spring-boot-starter-data-jpa`: Database persistence
- `spring-boot-starter-security`: Security framework
- `spring-boot-starter-validation`: Input validation
- `spring-boot-starter-actuator`: Monitoring and health checks
- `jjwt`: JWT token handling
- `postgresql`: PostgreSQL driver
- `lombok`: Boilerplate code reduction

### Code Style

- Follow Java naming conventions
- Use Lombok for reducing boilerplate
- Implement proper exception handling
- Add logging for important operations
