# Network Banking Platform

A full-stack network banking application built with **React + TypeScript** frontend and **Java 8 + Spring Boot** microservices architecture with **Eureka** service discovery and **PostgreSQL** databases.

## Architecture

```
┌─────────────────┐     ┌─────────────────┐     ┌──────────────────────────────┐
│  React Frontend │────▶│   API Gateway   │────▶│  Eureka Service Discovery    │
│  (Port 5173)    │     │   (Port 8080)   │     │  (Port 8761)                 │
└─────────────────┘     └────────┬────────┘     └──────────────────────────────┘
                                 │
         ┌───────────────────────┼───────────────────────┐
         │           │           │           │           │
    ┌────▼────┐ ┌────▼────┐ ┌────▼────┐ ┌────▼────┐ ┌────▼────┐
    │  Auth   │ │ Account │ │  Card   │ │ Mutual  │ │Insurance│
    │ Service │ │ Service │ │ Service │ │  Fund   │ │ Service │
    │  :8081  │ │  :8082  │ │  :8083  │ │  :8084  │ │  :8085  │
    └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘ └────┬────┘
         │           │           │           │           │
    ┌────▼────┐ ┌────▼────┐ ┌────▼────┐ ┌────▼────┐ ┌────▼────┐
    │ Postgres│ │ Postgres│ │ Postgres│ │ Postgres│ │ Postgres│
    │  auth   │ │ account │ │  card   │ │mutualfund│ │insurance│
    └─────────┘ └─────────┘ └─────────┘ └─────────┘ └─────────┘
```

## Features

### Frontend (React + TypeScript)
- **Register** – Create new banking account
- **Login** – Password-based login (email or mobile)
- **Mobile OTP Login** – OTP-based authentication
- **Dashboard** with four service modules:
  1. **Accounts** – Account details, transaction history, custom date-range statements
  2. **Cards** – Credit and debit card details
  3. **Mutual Funds** – Investment plans and portfolio
  4. **Insurance** – Health and term life policies

### Backend Microservices (Java 8 + Spring Boot 2.7)
| Service | Port | Description |
|---------|------|-------------|
| Eureka Server | 8761 | Service discovery |
| API Gateway | 8080 | Single entry point, routing |
| Auth Service | 8081 | Registration, login, OTP |
| Account Service | 8082 | Accounts, transactions, statements |
| Card Service | 8083 | Credit/debit cards |
| Mutual Fund Service | 8084 | Investment plans |
| Insurance Service | 8085 | Health & term policies |

## Prerequisites

- **Java 8** (JDK 1.8)
- **Maven 3.6+**
- **Node.js 18+** and npm
- **Docker** (for PostgreSQL)

## Quick Start

### 1. Start PostgreSQL

```bash
docker-compose up -d
```

This creates 5 databases: `network_banking_auth`, `network_banking_account`, `network_banking_card`, `network_banking_mutualfund`, `network_banking_insurance`.

### 2. Start Backend Services

Start in this order (each in a separate terminal):

```bash
# 1. Eureka Server
cd eureka-server
mvn spring-boot:run

# 2. Auth Service
cd auth-service
mvn spring-boot:run

# 3. Account Service
cd account-service
mvn spring-boot:run

# 4. Card Service
cd card-service
mvn spring-boot:run

# 5. Mutual Fund Service
cd mutual-fund-service
mvn spring-boot:run

# 6. Insurance Service
cd insurance-service
mvn spring-boot:run

# 7. API Gateway (start last)
cd api-gateway
mvn spring-boot:run
```

Or build all at once from root:

```bash
mvn clean install -DskipTests
```

### 3. Start Frontend

```bash
cd frontend
npm install
npm run dev
```

Open **http://localhost:5173**

## Demo Credentials

| Field | Value |
|-------|-------|
| Email | `demo@networkbank.com` |
| Mobile | `9876543210` |
| Password | `password123` |

Demo data (accounts, cards, investments, policies) is seeded for **user ID 1**. Register a new account or use the demo credentials above.

### OTP Login (Demo)
1. Enter mobile: `9876543210`
2. Click **Send OTP**
3. The OTP is shown on screen (demo mode — integrate SMS gateway for production)

## API Endpoints

All APIs are accessed via the gateway at `http://localhost:8080/api/`

### Auth
- `POST /api/auth/register` – Register new user
- `POST /api/auth/login` – Password login
- `POST /api/auth/otp/send` – Send OTP to mobile
- `POST /api/auth/otp/verify` – Verify OTP and login

### Accounts
- `GET /api/accounts/user/{userId}` – List user accounts
- `GET /api/accounts/{accountNumber}` – Account details
- `GET /api/accounts/{accountId}/transactions` – Transaction history
- `GET /api/accounts/{accountId}/statement?fromDate=&toDate=` – Custom statement

### Cards
- `GET /api/cards/user/{userId}` – All cards
- `GET /api/cards/user/{userId}/type/{CREDIT|DEBIT}` – Filter by type

### Mutual Funds
- `GET /api/mutual-funds/plans` – Available plans
- `GET /api/mutual-funds/user/{userId}/investments` – User portfolio

### Insurance
- `GET /api/insurance/user/{userId}` – All policies
- `GET /api/insurance/user/{userId}/type/{HEALTH|TERM}` – Filter by type

## Project Structure

```
Network-Banking-Project/
├── frontend/                 # React + TypeScript UI
├── eureka-server/            # Service discovery
├── api-gateway/              # API Gateway
├── auth-service/             # Authentication & OTP
├── account-service/          # Banking accounts
├── card-service/             # Credit/Debit cards
├── mutual-fund-service/      # Investments
├── insurance-service/        # Insurance policies
├── database/                 # PostgreSQL init scripts
├── docker-compose.yml
└── pom.xml                   # Parent Maven POM
```

## Technology Stack

| Layer | Technology |
|-------|------------|
| Frontend | React 18, TypeScript, Vite, React Router |
| Backend | Java 8, Spring Boot 2.7, Spring Cloud 2021 |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Database | PostgreSQL 15 |
| ORM | Spring Data JPA |

## Production Notes

- Replace simple password hashing with BCrypt
- Integrate real SMS provider for OTP (Twilio, AWS SNS)
- Use BCrypt and secure JWT secret via environment variables
- Add Spring Security with JWT validation on gateway
- Remove demo OTP from API response
- Use HTTPS and proper secrets management
