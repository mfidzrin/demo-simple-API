# Finance Collections API

A Spring Boot 4.0 reactive web application for managing financial collections with multi-currency support and real-time exchange rate conversion.

## Technology Stack

- **Framework**: Spring Boot 4.0 (Spring WebFlux)
- **Java**: 24
- **Database**: Microsoft SQL Server with R2DBC
- **Build Tool**: Gradle
- **API Spec**: OpenAPI 3.0 with code generation

## Features

### Collections Management
- CRUD operations for financial collections
- Multi-currency support with automatic exchange rate conversion
- Real-time forex rates from Frankfurter API
- Reactive transaction management

### Currency Services
- Paginated currency list from third-party API
- Automatic currency support detection (3-char codes)
- Caching for improved performance

## API Endpoints

### Collections
- `GET /v1/collections` - List all collections
- `POST /v1/collections` - Create collection (with optional currency conversion)
- `GET /v1/collections/{id}` - Get collection by ID
- `PUT /v1/collections/{id}` - Update collection
- `DELETE /v1/collections/{id}` - Delete collection

### Currencies
- `GET /v1/currencies` - Get paginated currency list with support status

## Database Setup

1. Start SQL Server container:
   ```bash
   ./gradlew bootRun
   ```
   (Docker Compose integration handles container lifecycle)

2. Database schema: `demo`
3. Flyway manages migrations automatically

## Testing with Postman

Import the OpenAPI specification into Postman:
1. Open Postman
2. Import → File → Select `src/main/resources/api.yaml`
3. Generated collection includes all endpoints with examples

## Configuration

- **Database**: `application-dev.yaml` (dev profile)
- **Caching**: In-memory cache for currency data
- **Logging**: Business-focused logging for audit trails

## Build & Run

```bash
# Build
./gradlew build

# Run application
./gradlew bootRun

# Run tests (no tests implemented yet)
./gradlew test
```

## API Documentation

- OpenAPI spec: `src/main/resources/api.yaml`
- Swagger UI: Available at runtime (Spring Boot Actuator)

## Architecture

- **Controller**: HTTP request handling
- **Service**: Business logic and transaction management
- **Adapter**: External API integration (Forex, Currency)
- **Repository**: Reactive database operations
- **Entity**: Database model mapping