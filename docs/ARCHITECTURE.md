
# Architecture

**Project:** Wealth Manager
**Version:** 1.0
**Status:** Active

---

# 1. Purpose

This document describes the overall software architecture of the Wealth Manager platform.

It defines:

* Architectural style
* System structure
* Module organization
* Dependency rules
* Layer responsibilities
* Integration strategy
* Design principles

This document serves as the primary architectural reference for all developers.

---

# 2. Related Documents

| Document                                                  | Purpose                              |
| ---------------------------------------------------------- | ------------------------------------ |
| [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)                     | Project vision and scope             |
| [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)                 | Engineering vision and design intent |
| [TECH_STACK.md](./TECH_STACK.md)                           | Technology stack                     |
| [CODING_STANDARDS.md](./CODING_STANDARDS.md)               | Coding and engineering standards     |
| [NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md)           | Naming conventions                   |
| [DATABASE_DESIGN.md](./DATABASE_DESIGN.md)                 | Database architecture                |
| [API_GUIDELINES.md](./API_GUIDELINES.md)                   | REST API standards                   |
| [SECURITY.md](./SECURITY.md)                               | Security architecture                |
| [DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md)   | Development workflow and process     |

---

# 3. Architecture Overview

The Wealth Manager platform is designed as a:

* Modular Monolith
* Hexagonal Architecture (Ports and Adapters)
* Domain-Centric Architecture
* Interface-Driven System

The business core is isolated from external technologies.

External systems such as databases, brokers, REST APIs, Excel exports, and messaging are implemented as replaceable adapters.

---

# 4. Architectural Goals

The architecture aims to achieve:

* Separation of concerns
* Low coupling
* High cohesion
* Testability
* Maintainability
* Scalability
* Extensibility
* Replaceable infrastructure
* Framework independence
* Broker independence

---

# 5. High-Level Architecture

```text
                         +-----------------------+
                         |   REST API Adapter    |
                         +-----------+-----------+
                                     |
                         +-----------v-----------+
                         |     Application       |
                         |      Use Cases        |
                         +-----------+-----------+
                                     |
                         +-----------v-----------+
                         |        Ports          |
                         +-----------+-----------+
                                     |
                         +-----------v-----------+
                         |        Domain         |
                         |   Business Models     |
                         +-----------+-----------+
                                     |
      +------------------------------+------------------------------+
      |                              |                              |
+-----v------+               +--------v-------+             +--------v-------+
| PostgreSQL |               | Zerodha Adapter|             | Excel Adapter  |
|   Adapter  |               |                |             |                |
+------------+               +----------------+             +----------------+
```

---

# 6. Architectural Style

The project follows **Hexagonal Architecture (Ports and Adapters)**.

Benefits:

* Business logic is isolated.
* Frameworks become implementation details.
* Infrastructure can be replaced.
* Easier automated testing.
* Cleaner dependency management.

---

# 7. Module Structure

```text
wealth-manager
│
├── wm-common
├── wm-domain
├── wm-ports
├── wm-application
├── wm-adapter-postgres
├── wm-adapter-zerodha
├── wm-adapter-rest
├── wm-adapter-excel
└── wm-bootstrap
```

---

# 8. Module Responsibilities

## wm-common

Shared utilities and common components.

Examples:

* Constants
* Utility classes
* Common exceptions
* Shared value objects

---

## wm-domain

Contains business concepts only.

Examples:

* Portfolio
* Holding
* Position
* Trade
* Order
* Money
* Asset Allocation

No Spring or database dependencies.

---

## wm-ports

Defines interfaces used by the application.

Examples:

* BrokerPort
* PortfolioRepositoryPort
* ReportGeneratorPort
* MarketDataPort

No implementation exists in this module.

---

## wm-application

Contains application use cases.

Examples:

* SyncHoldingsUseCase
* ImportTradesUseCase
* CalculatePortfolioValueUseCase
* GenerateReportUseCase

Coordinates business workflows.

---

## wm-adapter-postgres

Implements persistence.

Contains:

* JPA Entities
* Spring Data repositories
* Repository adapters
* Flyway migrations

---

## wm-adapter-zerodha

Implements broker integration.

Responsibilities:

* OAuth
* Token refresh
* Holdings
* Positions
* Orders
* Trades
* Funds
* Profile
* API mapping

---

## wm-adapter-rest

Exposes REST endpoints.

Contains:

* Controllers
* Request DTOs
* Response DTOs
* Exception handlers

No business logic should reside here.

---

## wm-adapter-excel

Generates Excel reports.

Responsibilities:

* Export portfolio
* Export holdings
* Export trades
* Report formatting

---

## wm-bootstrap

Application entry point.

Responsibilities:

* Spring Boot startup
* Bean configuration
* Component scanning
* Application profiles

---

# 9. Dependency Rules

Dependencies must always point toward the business core.

Allowed dependency direction:

```text
Bootstrap
      ↓
Adapters
      ↓
Application
      ↓
Ports
      ↓
Domain
      ↓
Common
```

Reverse dependencies are prohibited.

---

# 10. Dependency Principles

Business modules must not depend on:

* Spring Boot
* Hibernate
* PostgreSQL
* Zerodha SDK
* REST framework
* Apache POI

These technologies belong only in adapters.

---

# 11. Layer Responsibilities

## Presentation Layer

Responsibilities:

* REST Controllers
* Request validation
* Response formatting
* HTTP handling

---

## Application Layer

Responsibilities:

* Business workflows
* Transaction coordination
* Orchestration
* Calling ports

---

## Domain Layer

Responsibilities:

* Business rules
* Domain models
* Domain services
* Value objects

---

## Infrastructure Layer

Responsibilities:

* Database
* Broker APIs
* Excel
* Configuration
* Logging

---

# 12. Communication Flow

Typical request flow:

```text
Client

↓

REST Controller

↓

Application Service

↓

Port Interface

↓

Adapter Implementation

↓

External System

↓

Application

↓

Response DTO

↓

Client
```

---

# 13. Data Flow

Broker → Adapter → Mapper → Domain → Repository → Database

Database → Repository → Domain → DTO → REST API

Excel Report → Domain → Excel Adapter → XLSX File

---

# 14. Persistence Architecture

Database access is isolated.

Only the PostgreSQL adapter may use:

* Hibernate
* JPA
* SQL
* Flyway

Business logic must never depend on persistence.

---

# 15. Broker Architecture

Each broker implements a common interface.

Example:

```text
BrokerPort
      ▲
      │
+-------------------+
| Zerodha Adapter   |
+-------------------+

Future:

+-------------------+
| Groww Adapter     |
+-------------------+

+-------------------+
| Upstox Adapter    |
+-------------------+
```

Adding a new broker should not require changes to the application or domain layers.

---

# 16. DTO Strategy

The application uses dedicated DTOs.

Never expose:

* JPA entities
* Internal domain objects
* Third-party SDK models

Mappings should be explicit.

---

# 17. Configuration Strategy

Configuration is environment-specific.

Profiles:

* dev
* test
* prod

Secrets must be externalized.

---

# 18. Error Handling

A centralized exception handling mechanism should provide:

* Standard error responses
* Error codes
* Correlation IDs
* Meaningful messages

Internal stack traces must never be exposed to API consumers.

---

# 19. Security Architecture

Security responsibilities include:

* Authentication
* Authorization
* Token management
* Secret management
* Secure communication
* Audit logging

Broker credentials should never be persisted in plain text.

---

# 20. Testing Architecture

Testing levels:

* Unit Tests
* Integration Tests
* Repository Tests
* Adapter Tests
* End-to-End Tests (future)

Business logic should be testable without Spring Boot or PostgreSQL.

---

# 21. Logging Architecture

Use structured logging.

Log:

* Request ID
* Processing time
* Error code
* Business events

Do not log secrets or sensitive personal information.

---

# 22. Future Extension Points

The architecture is designed to support:

* Multiple brokers
* Multiple users
* Multiple portfolios
* Mobile applications
* Web applications
* GraphQL
* gRPC
* Event-driven integrations
* Notification services
* AI-assisted analytics

These additions should require new adapters rather than modifications to the business core.

---

# 23. Architecture Decision Records (ADRs)

Significant architectural decisions should be documented as ADRs.

Examples:

* ADR-001: Hexagonal Architecture
* ADR-002: Modular Monolith
* ADR-003: PostgreSQL
* ADR-004: Spring Boot
* ADR-005: Broker Abstraction

ADRs provide historical context for future maintainers.

---

# 24. Architectural Principles

Every implementation should follow these principles:

1. Keep business logic independent of frameworks.
2. Depend on abstractions rather than implementations.
3. Keep modules focused on a single responsibility.
4. Minimize coupling between modules.
5. Prefer composition over inheritance.
6. Keep infrastructure replaceable.
7. Design for long-term maintainability.
8. Optimize only after measuring.
9. Write testable code.
10. Keep the architecture simple and understandable.

---

# 25. Summary

The Wealth Manager platform adopts a modular, domain-centric architecture built on Hexagonal Architecture principles.

The business core remains isolated from external technologies, enabling the platform to evolve by adding new adapters, integrations, and features while preserving the integrity of the core domain.

This architecture provides a solid foundation for a scalable, maintainable, and production-ready investment management platform.
