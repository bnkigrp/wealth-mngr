
# Module Guide

**Project:** Wealth Manager
**Version:** 1.0
**Status:** Active

---

# 1. Purpose

This document describes the modular structure of the Wealth Manager platform.

It defines:

* Module responsibilities
* Module ownership
* Allowed dependencies
* Communication rules
* Design principles
* Package organization

Every developer should understand this document before creating or modifying modules.

---

# 2. Related Documents

| Document                                        | Purpose               |
| ----------------------------------------------- | --------------------- |
| [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)           | Project overview      |
| [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)       | Engineering vision    |
| [ARCHITECTURE.md](./ARCHITECTURE.md)             | Overall architecture  |
| [TECH_STACK.md](./TECH_STACK.md)                 | Approved technologies |
| [CODING_STANDARDS.md](./CODING_STANDARDS.md)     | Coding standards      |
| [NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md) | Naming standards      |
| [API_GUIDELINES.md](./API_GUIDELINES.md)         | REST API standards    |
| [DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md) | Development workflow |

---

# 3. Architectural Style

The Wealth Manager platform follows a **Modular Monolith** architecture using **Hexagonal Architecture (Ports and Adapters)**.

Each Maven module has a single responsibility and communicates with other modules only through well-defined interfaces.

Modules must remain loosely coupled and highly cohesive.

---

# 4. Module Structure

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

# 5. Module Dependency Diagram

```text
                   wm-bootstrap
                         │
      ┌──────────────────┼──────────────────┐
      │                  │                  │
      ▼                  ▼                  ▼
wm-adapter-rest   wm-adapter-postgres   wm-adapter-zerodha
      │                  │                  │
      └──────────────────┼──────────────────┘
                         ▼
                  wm-application
                         │
                         ▼
                     wm-ports
                         │
                         ▼
                    wm-domain
                         │
                         ▼
                    wm-common
```

Dependencies always point toward the business core.

Reverse dependencies are prohibited.

---

# 6. Module Overview

| Module              | Responsibility                                                    |
| ------------------- | ----------------------------------------------------------------- |
| wm-common           | Shared utilities and common infrastructure-independent components |
| wm-domain           | Domain model and business rules                                   |
| wm-ports            | Interfaces defining inbound and outbound contracts                |
| wm-application      | Application services and use cases                                |
| wm-adapter-postgres | Persistence implementation                                        |
| wm-adapter-zerodha  | Zerodha integration                                               |
| wm-adapter-rest     | REST API implementation                                           |
| wm-adapter-excel    | Excel report generation                                           |
| wm-bootstrap        | Spring Boot application startup and configuration                 |

---

# 7. wm-common

## Purpose

Provides reusable components shared across multiple modules.

## Typical Contents

* Constants
* Utility classes
* Shared exceptions
* Base value objects
* Common enums
* Shared helper classes

## Should NOT Contain

* Business logic
* Spring components
* Controllers
* JPA entities
* Repository implementations

---

# 8. wm-domain

## Purpose

Represents the business core of the application.

## Typical Contents

* Aggregates
* Entities
* Value Objects
* Domain Services
* Business Rules
* Domain Events

## Allowed Dependencies

* wm-common

## Forbidden Dependencies

* Spring
* Hibernate
* REST
* PostgreSQL
* Zerodha SDK
* Apache POI

The domain must remain framework-independent.

---

# 9. wm-ports

## Purpose

Defines the contracts used by the application.

Ports isolate the business core from infrastructure.

## Typical Contents

### Inbound Ports

* PortfolioService
* TradeService
* ReportService

### Outbound Ports

* BrokerPort
* PortfolioRepositoryPort
* MarketDataPort
* ReportGeneratorPort

## Allowed Dependencies

* wm-domain
* wm-common

---

# 10. wm-application

## Purpose

Coordinates business workflows.

Implements use cases.

## Typical Contents

* Application Services
* Use Cases
* Transaction Coordination
* Validation
* Business Orchestration

## Example Use Cases

* Sync Holdings
* Sync Orders
* Sync Trades
* Generate Reports
* Calculate Portfolio Value

## Allowed Dependencies

* wm-domain
* wm-ports
* wm-common

Application services should not contain infrastructure-specific code.

---

# 11. wm-adapter-postgres

## Purpose

Implements persistence using PostgreSQL.

## Responsibilities

* JPA Entities
* Spring Data Repositories
* Repository Adapters
* Flyway Migrations
* Database Configuration

## Allowed Dependencies

* wm-application
* wm-ports
* wm-domain
* wm-common

No business logic belongs in this module.

---

# 12. wm-adapter-zerodha

## Purpose

Implements the Zerodha Kite Connect integration.

## Responsibilities

* OAuth Authentication
* Token Refresh
* Holdings
* Positions
* Orders
* Trades
* Funds
* User Profile
* API Request/Response Mapping

## Allowed Dependencies

* wm-application
* wm-ports
* wm-domain
* wm-common

Broker-specific code must remain isolated here.

---

# 13. wm-adapter-rest

## Purpose

Exposes REST endpoints.

## Responsibilities

* Controllers
* Request DTOs
* Response DTOs
* Validation
* Exception Handling
* OpenAPI Documentation

Controllers should delegate all business processing to the application layer.

---

# 14. wm-adapter-excel

## Purpose

Generates Excel reports.

## Responsibilities

* Portfolio Reports
* Holdings Reports
* Trade Reports
* Formatting
* Workbook Generation

Business calculations should occur in the application layer, not in report generation.

---

# 15. wm-bootstrap

## Purpose

Application entry point.

## Responsibilities

* Spring Boot startup
* Configuration
* Dependency Injection
* Component Scanning
* Profile Selection
* Application Lifecycle

This module assembles the application but should contain minimal business logic.

---

# 16. Module Communication Rules

Modules communicate only through public interfaces.

Communication must not bypass the defined ports.

Avoid direct dependencies between adapters.

---

# 17. Package Organization

Example package layout:

```text
com.wealthmanager
├── common
├── domain
├── ports
├── application
├── adapter
│   ├── postgres
│   ├── zerodha
│   ├── rest
│   └── excel
└── bootstrap
```

Each package should have a clear and focused responsibility.

---

# 18. Dependency Rules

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

The following are **not allowed**:

* Domain → Adapter
* Domain → Spring Boot
* Domain → Database
* Application → REST Controller
* Application → JPA Repository
* Adapter → Another Adapter (directly)

---

# 19. Adding a New Module

Before creating a new module, evaluate whether:

* Existing modules can be extended.
* The responsibility is truly independent.
* The module has a single purpose.
* The new dependency graph remains simple.

Every new module should have:

* A clearly defined responsibility.
* Documented ownership.
* Well-defined interfaces.
* Tests.
* Updated architecture documentation.

---

# 20. Module Design Principles

Each module should:

* Have one primary responsibility.
* Expose a minimal public API.
* Hide implementation details.
* Minimize dependencies.
* Maximize cohesion.
* Be independently testable.

---

# 21. Future Modules

The architecture supports additional modules, for example:

```text
wm-adapter-groww
wm-adapter-upstox
wm-adapter-nse
wm-adapter-bse
wm-adapter-email
wm-adapter-notification
wm-adapter-cache
wm-adapter-marketdata
wm-adapter-ai
```

New modules should integrate through existing ports or introduce new ports where appropriate.

---

# 22. Best Practices

* Keep modules small and focused.
* Avoid cyclic dependencies.
* Do not expose internal implementation classes.
* Prefer interfaces over concrete implementations.
* Keep infrastructure concerns outside the business core.
* Reuse existing modules before creating new ones.

---

# 23. Module Review Checklist

Before introducing or modifying a module, verify:

* The module has a single responsibility.
* Dependencies follow the approved direction.
* Business logic is not duplicated.
* Public interfaces are minimal.
* Documentation has been updated.
* Automated tests are included.

---

# 24. Summary

The Wealth Manager platform is organized as a modular monolith where each module has a clearly defined purpose and communicates through explicit interfaces.

Following these module boundaries helps ensure the application remains maintainable, testable, extensible, and ready for future growth without compromising the integrity of the business core.

---

# 25. References

For additional guidance, refer to:

* [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)
* [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)
* [ARCHITECTURE.md](./ARCHITECTURE.md)
* [TECH_STACK.md](./TECH_STACK.md)
* [CODING_STANDARDS.md](./CODING_STANDARDS.md)
* [NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md)
* [API_GUIDELINES.md](./API_GUIDELINES.md)
* [DATABASE_DESIGN.md](./DATABASE_DESIGN.md)
* [TESTING_GUIDE.md](./TESTING_GUIDE.md)
* [SECURITY.md](./SECURITY.md)
* [DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md)
