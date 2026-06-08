# 🏭 Inventory Management System

> Full-stack enterprise inventory management built with **Java 17 + Spring Boot 3**, **Quasar Framework + Vue 3**, **PostgreSQL 16**, and **Docker**.

---

## 📋 Table of Contents

- [Access Credentials](#-access-credentials)
- [Architecture Overview](#-architecture-overview)
- [Technology Stack](#-technology-stack)
- [Entity-Relationship Model](#-entity-relationship-model)
- [Application Features](#-application-features)
- [Prerequisites](#-prerequisites)
- [Quick Start with Docker](#-quick-start-with-docker)
- [Port Configuration](#-port-configuration)
- [Local Development Setup](#-local-development-setup)
- [API Documentation](#-api-documentation)
- [Environment Variables](#-environment-variables)
- [Running Tests](#-running-tests)
- [Project Structure](#-project-structure)
- [Engineering Principles](#-engineering-principles)
- [Deployment (AWS/GCP)](#-deployment-awsgcp)

---

## 🔑 Access Credentials

| Profile | Email | Password | Permissions |
|---------|-------|----------|-------------|
| **Administrator** | `admin@inventory.com` | `admin123` | Full CRUD: companies, products, inventory |
| **External (1)** | `user1@inventory.com` | `user1_123` | Read-only: view companies |
| **External (2)** | `user2@inventory.com` | `user2_123` | Read-only: view companies |

> Passwords are stored using **BCrypt (strength 12)** — never in plain text.

---

## 🏗️ Architecture Overview

```
┌──────────────────────────────────────────────────────────┐
│                     DOCKER NETWORK                        │
│                                                          │
│  ┌─────────────┐    ┌──────────────┐    ┌────────────┐  │
│  │  Frontend   │───▶│   Backend    │───▶│ PostgreSQL │  │
│  │  Quasar     │    │ Spring Boot  │    │    16      │  │
│  │ Nginx :8081 │    │   :8090      │    │   :5433    │  │
│  └─────────────┘    └──────────────┘    └────────────┘  │
│                            │                             │
│                     ┌──────┴──────┐                      │
│                     │ Mail Server │                       │
│                     │ (SMTP/TLS)  │                       │
│                     └─────────────┘                      │
└──────────────────────────────────────────────────────────┘
```

### Backend Layers (Clean Architecture)

```
Controller  →  Service (Interface)  →  ServiceImpl  →  Repository  →  Entity
     ↓                ↓
   DTOs          Business Logic
(Request/       + PDF Generation
 Response)      + Email Sending
```

---

## 🛠️ Technology Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.3 |
| ORM | Hibernate 6 / Spring Data JPA |
| Security | Spring Security 6 + JWT (jjwt 0.12.3) |
| Database | PostgreSQL 16 |
| Migrations | Flyway 9 |
| PDF | iTextPDF 5.5.13 |
| Email | Spring Mail (Jakarta Mail / SMTP) |
| API Docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Frontend | Quasar Framework 2 + Vue 3 (Composition API) |
| State | Pinia |
| HTTP Client | Axios |
| Containerization | Docker + Docker Compose |
| Build | Maven 3.9 / npm |

---

## 📊 Entity-Relationship Model

```
ROLES ──< USERS
USERS ──< COMPANIES (created_by)

COMPANIES ──< PRODUCTS
COMPANIES ──< INVENTORY
COMPANIES ──< ORDERS

PRODUCTS >──< CATEGORIES  (product_categories – Many to Many)
PRODUCTS ──< INVENTORY
PRODUCTS ──< ORDER_ITEMS

CUSTOMERS ──< ORDERS       (One Customer → Many Orders)
ORDERS    ──< ORDER_ITEMS  (One Order → Many Products via ORDER_ITEMS)
```

### Constraints
- ✅ A Product can belong to **multiple Categories** (M:M via `product_categories`)
- ✅ A Customer can have **multiple Orders** (1:M `orders.customer_id`)
- ✅ An Order can have **multiple Products** (M:M via `order_items`)

---

## ✨ Application Features

### Views

| View | Path | Access |
|------|------|--------|
| Login | `/login` | Public |
| Companies | `/companies` | All authenticated users |
| Products | `/products` | Admin only |
| Inventory | `/inventory` | Admin only |

### Functionality by Role

#### 👑 Administrator (`admin@inventory.com` / `admin123`)
- ✅ Create, edit, delete companies (NIT, name, address, phone)
- ✅ Create, edit, soft-delete products (code, name, characteristics, multi-currency prices, categories)
- ✅ Add products to inventory per company
- ✅ Manage stock quantities with low-stock alerts
- ✅ **Download inventory as PDF**
- ✅ **Send inventory PDF to any email via SMTP**

#### 👤 External Users (`user1@inventory.com` / `user2@inventory.com`)
- ✅ View list of companies (read-only)

---

## 📦 Prerequisites

- **Docker Desktop** ≥ 24.x ← Recommended (no other tools needed)
- **OR** for local development:
  - Java 17+ (JDK)
  - Maven 3.9+
  - Node.js 20+
  - npm 9+
  - PostgreSQL 16

---

## 🚀 Quick Start with Docker

### 1. Clone or unzip the project
```bash
# If cloning from git:
git clone https://github.com/your-org/inventory-app.git
cd inventory-app

# If using the ZIP:
unzip inventory-app-v8.zip
cd inventory-app
```

### 2. Configure environment
```bash
cp .env.example .env
# Edit .env if you need to change ports or add SMTP credentials
```

### 3. Run everything
```bash
docker compose up --build -d
```

### 4. Access the application

| Service | URL | Notes |
|---------|-----|-------|
| **Frontend** | http://localhost:**8081** | Main application |
| **Backend API** | http://localhost:**8090** | REST API |
| **Swagger UI** | http://localhost:**8090**/swagger-ui.html | API docs |
| **PostgreSQL** | localhost:**5433** | DB client (optional) |

### 5. Stop
```bash
docker compose down          # Stop (keeps data)
docker compose down -v       # Stop + wipe database
```

---

## 🔌 Port Configuration

By default the application uses these **host ports** to avoid conflicts with common services:

| Service | Host Port | Internal Port | Change via |
|---------|-----------|---------------|------------|
| Frontend (Nginx) | **8081** | 80 | `FRONTEND_PORT` in `.env` |
| Backend (Spring Boot) | **8090** | 8080 | `BACKEND_PORT` in `.env` |
| PostgreSQL | **5433** | 5432 | `POSTGRES_PORT` in `.env` |

### Changing ports

Edit your `.env` file (copy from `.env.example` first):

```env
FRONTEND_PORT=3000    # Frontend will be at http://localhost:3000
BACKEND_PORT=9000     # Backend API will be at http://localhost:9000
POSTGRES_PORT=5434    # PostgreSQL will be at localhost:5434
```

Then restart:
```bash
docker compose down
docker compose up -d
```

> **Note:** Inside the Docker network, services always talk to each other on their **internal ports** (8080, 5432, 80). Only the host-facing ports change.

---

## 💻 Local Development Setup

### Backend

```bash
cd backend

# 1. Start only PostgreSQL via Docker
docker compose up postgres -d
# PostgreSQL available at localhost:5433

# 2. Run Spring Boot
mvn spring-boot:run

# API available at: http://localhost:8080
```

### Frontend

```bash
cd frontend

# 1. Install dependencies
npm install

# 2. Start Quasar dev server (with hot-reload)
quasar dev
# or: npm run dev

# App available at: http://localhost:9000
# Dev server proxies /api → http://localhost:8080 automatically
```

---

## 📖 API Documentation

Once the backend is running, Swagger UI is available at:

```
http://localhost:8090/swagger-ui.html
```

### Key Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/login` | Public | Login, get JWT |
| GET | `/api/companies` | Any | List companies |
| POST | `/api/companies` | ADMIN | Create company |
| PUT | `/api/companies/{nit}` | ADMIN | Update company |
| DELETE | `/api/companies/{nit}` | ADMIN | Delete company |
| GET | `/api/products` | Any | List products |
| POST | `/api/products` | ADMIN | Create product |
| GET | `/api/inventory/company/{nit}` | ADMIN | Inventory by company |
| POST | `/api/inventory` | ADMIN | Add to inventory |
| GET | `/api/inventory/company/{nit}/pdf` | ADMIN | Download PDF |
| POST | `/api/inventory/company/{nit}/send-email` | ADMIN | Email PDF |
| GET | `/api/categories` | Any | List categories |

### Authentication
All protected endpoints require:
```
Authorization: Bearer <JWT_TOKEN>
```

---

## ⚙️ Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `FRONTEND_PORT` | `8081` | Host port for the frontend |
| `BACKEND_PORT` | `8090` | Host port for the backend API |
| `POSTGRES_PORT` | `5433` | Host port for PostgreSQL |
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL internal port |
| `DB_NAME` | `inventory_db` | Database name |
| `DB_USER` | `inventory_user` | Database user |
| `DB_PASSWORD` | `inventory_pass` | Database password |
| `JWT_SECRET` | *(see .env.example)* | JWT signing key (Base64, 32+ bytes) |
| `JWT_EXPIRATION` | `86400000` | JWT expiry in ms (24 h) |
| `CORS_ORIGINS` | `http://localhost:8081` | Comma-separated allowed origins |
| `MAIL_HOST` | `smtp.gmail.com` | SMTP server host |
| `MAIL_PORT` | `587` | SMTP port (TLS) |
| `MAIL_USERNAME` | — | Email sender address |
| `MAIL_PASSWORD` | — | Gmail App Password |

### Gmail App Password Setup
1. Enable 2-Factor Authentication on your Google account
2. Go to **Google Account → Security → App Passwords**
3. Create a password for "Mail" → use it as `MAIL_PASSWORD`

---

## 🧪 Running Tests

```bash
cd backend

# Run all unit tests
mvn test

# Run with coverage report
mvn test jacoco:report
# Report: target/site/jacoco/index.html

# Run specific test class
mvn test -Dtest=CompanyServiceTest
```

### Test Coverage
- `CompanyServiceTest` – 7 unit tests (create, update, delete, findById, findAll, duplicates)
- `ProductServiceTest` – 5 unit tests (create, duplicate code, company not found, soft delete, not found)
- `AuthControllerTest` – 3 integration tests (success, invalid email, bad credentials)

---

## 📁 Project Structure

```
inventory-app/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/inventory/
│   │   │   │   ├── config/           # SecurityConfig, ApplicationConfig, OpenApiConfig
│   │   │   │   ├── controller/       # REST controllers
│   │   │   │   ├── dto/
│   │   │   │   │   ├── request/      # LoginRequest, CompanyRequest, etc.
│   │   │   │   │   └── response/     # ApiResponse, PageResponse, etc.
│   │   │   │   ├── entity/           # JPA entities
│   │   │   │   ├── exception/        # Custom exceptions + GlobalExceptionHandler
│   │   │   │   ├── repository/       # Spring Data JPA repositories
│   │   │   │   ├── security/         # JwtService, JwtAuthenticationFilter
│   │   │   │   └── service/
│   │   │   │       ├── *Service.java        # Interfaces
│   │   │   │       └── impl/                # Implementations
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/migration/
│   │   │           ├── V1__initial_schema.sql
│   │   │           └── V2__seed_data.sql
│   │   └── test/                     # Unit tests
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── boot/                     # axios.ts, pinia.ts
│   │   ├── css/                      # app.scss
│   │   ├── layouts/                  # MainLayout.vue
│   │   ├── pages/
│   │   │   ├── auth/LoginPage.vue
│   │   │   ├── admin/
│   │   │   │   ├── ProductsPage.vue
│   │   │   │   └── InventoryPage.vue
│   │   │   ├── CompaniesPage.vue
│   │   │   └── ErrorNotFound.vue
│   │   ├── router/index.ts           # Vue Router + guards
│   │   ├── services/index.ts         # API service layer
│   │   ├── stores/auth.ts            # Pinia auth store
│   │   └── types/index.ts            # TypeScript interfaces
│   ├── Dockerfile
│   ├── nginx.conf
│   └── quasar.config.js
│
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

---

## 🏛️ Engineering Principles

### SOLID
- **S** – Each class has a single responsibility (controllers handle HTTP, services handle business logic, repositories handle DB)
- **O** – Service interfaces allow new implementations without modifying existing code
- **L** – Service implementations are substitutable for their interfaces
- **I** – Specific interfaces (`CompanyService`, `ProductService`) instead of one bloated interface
- **D** – All dependencies injected via constructor (`@RequiredArgsConstructor`)

### Clean Architecture
- **Entities** – JPA domain objects (no framework-specific logic)
- **Use Cases** – Service layer with business rules
- **Interface Adapters** – Controllers, DTOs, Repositories
- **Framework & Drivers** – Spring Boot, Hibernate, PostgreSQL

### Clean Code
- Meaningful names throughout
- Short, single-purpose methods
- DTOs separate domain from API contracts
- Global exception handling removes try-catch from controllers
- Transactions properly scoped (`readOnly = true` by default)

### Security
- JWT tokens (HS256, configurable expiry)
- BCrypt password hashing (strength 12)
- Role-based access control (`ROLE_ADMIN`, `ROLE_EXTERNAL`)
- CORS configured via environment variable
- Non-root Docker user
- No sensitive data in logs

### Patterns Used
- **Repository Pattern** – Spring Data JPA
- **DTO Pattern** – Request/Response objects
- **Factory/Builder** – Lombok `@Builder`
- **Strategy** – Pluggable service implementations
- **Chain of Responsibility** – Spring Security filter chain

---

## ☁️ Deployment (AWS/GCP)

### AWS ECS

```bash
# 1. Build and push images to ECR
aws ecr get-login-password --region us-east-1 | \
  docker login --username AWS --password-stdin <account>.dkr.ecr.us-east-1.amazonaws.com

docker build -t inventory-backend ./backend
docker tag inventory-backend:latest \
  <account>.dkr.ecr.us-east-1.amazonaws.com/inventory-backend:latest
docker push <account>.dkr.ecr.us-east-1.amazonaws.com/inventory-backend:latest

# Repeat for frontend, then create ECS cluster + services
# Use RDS PostgreSQL as managed database
```

### GCP Cloud Run

```bash
gcloud builds submit --tag gcr.io/PROJECT_ID/inventory-backend ./backend
gcloud run deploy inventory-backend \
  --image gcr.io/PROJECT_ID/inventory-backend \
  --platform managed --region us-central1 \
  --set-env-vars DB_HOST=...,DB_PASSWORD=...
```

---

## 📝 Notes

- **First run:** Flyway automatically applies V1 and V2 migrations, creating tables and seed data.
- **Reset data:** Run `docker compose down -v && docker compose up -d` to wipe and reseed the database.
- **Email:** Configure real SMTP credentials in `.env` for the email feature. Gmail App Password is the easiest option.
- **PDF:** No additional configuration needed — iTextPDF generates reports in memory.
- **JWT secret:** Change the default secret in production to a secure random 32-byte Base64 string.
- **Port conflicts:** Change `FRONTEND_PORT`, `BACKEND_PORT`, or `POSTGRES_PORT` in `.env` if any port is already in use.

---

*Built with ❤️ using Spring Boot, Quasar Framework, and PostgreSQL.*
