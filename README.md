# Spring Boot Keycloak User Management System

A comprehensive Spring Boot application that integrates with Keycloak for authentication and authorization, manages users across different Keycloak realms (mapped to organizations), stores organization data in PostgreSQL, and sends email notifications for user operations.

## Features

- **Keycloak Integration**: Complete integration with Keycloak for authentication and authorization
- **Multi-Realm Support**: Each organization maps to a separate Keycloak realm
- **User Management**: Full CRUD operations for users with Keycloak synchronization
- **Organization Management**: Create, read, update, delete organizations with PostgreSQL storage
- **Email Notifications**: Automatic email notifications for user operations
- **Security**: OAuth2/OpenID Connect secured endpoints with role-based access control
- **Docker Support**: Full Docker containerization with docker-compose

## Architecture

```
┌─────────────┐     ┌──────────────┐     ┌─────────────┐
│   Client    │────▶│  Spring Boot │────▶│  Keycloak   │
│  (Postman)  │     │  Application │     │   Server    │
└─────────────┘     └──────────────┘     └─────────────┘
                            │                     │
                            ▼                     ▼
                     ┌──────────────┐     ┌─────────────┐
                     │  PostgreSQL  │     │  PostgreSQL │
                     │ (App Data)   │     │  (Keycloak) │
                     └──────────────┘     └─────────────┘
                            │
                            ▼
                     ┌──────────────┐
                     │   MailHog    │
                     │ (Email Test) │
                     └──────────────┘
```

## Prerequisites

- Docker and Docker Compose
- Java 17+ (for local development)
- Maven 3.6+ (for local development)
- Postman or similar API testing tool

## Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd keycloak-user-management
```

### 2. Start the Application Stack

```bash
# Start all services
docker-compose up -d

# Wait for services to be healthy (about 1-2 minutes)
docker-compose ps

# Check logs if needed
docker-compose logs -f
```

### 3. Access the Services

- **Spring Boot Application**: http://localhost:8080
- **Keycloak Admin Console**: http://localhost:8081 (admin/admin)
- **MailHog Web UI**: http://localhost:8025
- **PostgreSQL**: localhost:5432 (postgres/postgres)

### 4. Stop the Services

```bash
docker-compose down

# To remove volumes as well
docker-compose down -v
```

## Configuration

### Environment Variables

Create a `.env` file in the project root to override default configurations:

```env
# Keycloak
KEYCLOAK_ADMIN=admin
KEYCLOAK_ADMIN_PASSWORD=admin

# Database
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres

# Email (for production)
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
```

### Application Properties

Key configurations in `application.yml`:

- **Database**: PostgreSQL connection settings
- **Keycloak**: Admin credentials and server URL
- **Email**: SMTP settings (defaults to MailHog for testing)
- **Security**: OAuth2 resource server configuration

## API Endpoints

### Authentication

First, obtain an access token from Keycloak:

```bash
curl -X POST http://localhost:8081/realms/master/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=user-management-client" \
  -d "client_secret=secret" \
  -d "grant_type=password" \
  -d "username=admin" \
  -d "password=admin"
```

Use the access token in the Authorization header for all API calls:
```
Authorization: Bearer <access_token>
```

### Organization Endpoints

All organization endpoints require ADMIN role.

#### Create Organization
```http
POST /api/organizations
Content-Type: application/json
Authorization: Bearer <token>

{
  "name": "Tech Corp",
  "description": "Technology company",
  "enabled": true
}
```

#### List Organizations
```http
GET /api/organizations
Authorization: Bearer <token>
```

#### Get Organization by ID
```http
GET /api/organizations/{id}
Authorization: Bearer <token>
```

#### Update Organization
```http
PUT /api/organizations/{id}
Content-Type: application/json
Authorization: Bearer <token>

{
  "name": "Updated Tech Corp",
  "description": "Updated description",
  "enabled": true
}
```

#### Delete Organization
```http
DELETE /api/organizations/{id}
Authorization: Bearer <token>
```

#### Enable/Disable Organization
```http
PUT /api/organizations/{id}/enable
PUT /api/organizations/{id}/disable
Authorization: Bearer <token>
```

#### Search Organizations
```http
GET /api/organizations/search?name=tech
Authorization: Bearer <token>
```

#### Get Enabled Organizations
```http
GET /api/organizations/enabled
Authorization: Bearer <token>
```

### User Endpoints

All user endpoints require ADMIN role.

#### Create User
```http
POST /api/users/{realm}
Content-Type: application/json
Authorization: Bearer <token>

{
  "username": "john.doe",
  "email": "john.doe@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "password": "SecurePass123!",
  "enabled": true,
  "emailVerified": false,
  "roles": ["USER"],
  "organizationId": 1,
  "phoneNumber": "+1234567890"
}
```

#### List Users by Organization
```http
GET /api/users/organization/{realm}
Authorization: Bearer <token>
```

#### Get User by ID
```http
GET /api/users/{realm}/{userId}
Authorization: Bearer <token>
```

#### Update User
```http
PUT /api/users/{realm}/{userId}
Content-Type: application/json
Authorization: Bearer <token>

{
  "email": "updated.email@example.com",
  "firstName": "Updated",
  "lastName": "Name",
  "password": "NewSecurePass123!",
  "enabled": true,
  "emailVerified": false,
  "roles": ["USER"],
  "organizationId": 1,
  "phoneNumber": "+1234567890"
}
```
