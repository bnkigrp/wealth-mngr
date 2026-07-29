
# Technology Stack

**Project:** Wealth Manager
**Version:** 1.0
**Status:** Active

---

# 1. Purpose

This document defines the approved technology stack for the Wealth Manager platform.

It serves as the authoritative reference for:

* Programming languages
* Frameworks
* Build tools
* Libraries
* Databases
* Testing tools
* Development tools
* Deployment technologies

All contributors should use the versions specified in this document unless an approved Architecture Decision Record (ADR) states otherwise.

---

# 2. Related Documents

| Document                                        | Purpose                         |
| ----------------------------------------------- | ------------------------------- |
| [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)           | Project overview and objectives |
| [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)       | Architectural vision            |
| [ARCHITECTURE.md](./ARCHITECTURE.md)             | System architecture             |
| [CODING_STANDARDS.md](./CODING_STANDARDS.md)     | Coding standards                |
| [NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md) | Naming conventions              |
| [API_GUIDELINES.md](./API_GUIDELINES.md)         | REST API standards              |
| [DATABASE_DESIGN.md](./DATABASE_DESIGN.md)       | Database architecture           |
| [SECURITY.md](./SECURITY.md)                     | Security guidelines             |
| [TESTING_GUIDE.md](./TESTING_GUIDE.md)           | Testing standards               |
| [DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md) | Development workflow    |

---

# 3. Approved Technology Stack

| Category                | Technology                | Version                       |
| ----------------------- | ------------------------- | ----------------------------- |
| JDK                     | Java                      | **21.0.12 LTS**         |
| Framework               | Spring Framework          | **7.0.8**               |
| Framework               | Spring Boot               | **4.1.0**               |
| ORM                     | Hibernate ORM             | **7.1.34.Final**        |
| Persistence             | Jakarta Persistence (JPA) | **3.2**                 |
| Build Tool              | Apache Maven              | **3.9.16**              |
| Database                | PostgreSQL                | **17.10**               |
| Migration               | Flyway                    | Spring Boot Managed           |
| API Documentation       | Springdoc OpenAPI         | Compatible with Spring Boot 4 |
| Object Mapping          | MapStruct                 | Latest compatible             |
| JSON                    | Jackson                   | Spring Boot Managed           |
| Validation              | Jakarta Validation        | Spring Boot Managed           |
| Logging                 | SLF4J + Logback           | Spring Boot Managed           |
| Testing                 | JUnit 5                   | Spring Boot Managed           |
| Mocking                 | Mockito                   | Latest compatible             |
| Integration Testing     | Testcontainers            | Latest compatible             |
| Assertions              | AssertJ                   | Latest compatible             |
| Build Wrapper           | Maven Wrapper             | 3.9.16                        |
| Containerization        | Docker                    | Latest Stable                 |
| Container Orchestration | Docker Compose            | Latest Stable                 |
| Version Control         | Git                       | Latest Stable                 |
| CI/CD                   | GitHub Actions            | Latest Stable                 |

---

# 4. Programming Language

## Java 21.0.12 LTS

Java 21 is the project's standard language version.

Advantages:

* Long-Term Support (LTS)
* Improved performance
* Modern language features
* Enhanced concurrency support
* Better garbage collection
* Mature ecosystem

Developers should use Java 21 features where appropriate while prioritizing readability.

---

# 5. Framework

## Spring Framework 7.0.8

Spring provides:

* Dependency Injection
* Transaction Management
* Validation
* Configuration
* Event Handling
* AOP Support

Business logic should remain independent of Spring-specific APIs whenever practical.

---

## Spring Boot 4.1.0

Spring Boot provides:

* Auto Configuration
* Embedded Web Server
* Production Monitoring
* Externalized Configuration
* Metrics
* Dependency Management

Boot serves as the application's runtime framework.

---

# 6. Persistence Layer

## Hibernate ORM 7.1.34.Final

Responsibilities:

* ORM Mapping
* SQL Generation
* Caching Support
* Transaction Integration

Hibernate usage is isolated to the persistence adapter.

---

## Jakarta Persistence (JPA)

Used for:

* Entity Mapping
* Persistence API
* Repository Implementations

Business logic should never depend directly on JPA annotations or APIs.

---

# 7. Database

## PostgreSQL 17.10

Primary database features:

* ACID Compliance
* Reliability
* Excellent indexing
* JSON support
* Strong performance
* Mature ecosystem

Only PostgreSQL is supported in the initial release.

---

## Flyway

Responsibilities:

* Versioned schema migrations
* Database initialization
* Schema evolution
* Repeatable migrations

All schema changes must be delivered through Flyway migration scripts.

---

# 8. API Layer

## Spring Web

Provides:

* REST Controllers
* Request Mapping
* JSON Serialization
* Validation Integration

---

## Springdoc OpenAPI

Provides:

* OpenAPI Specification
* Swagger UI
* Interactive API Documentation

Every public API should be documented.

---

# 9. Mapping

## MapStruct

Used for compile-time object mapping.

Typical mappings:

* Entity ↔ Domain
* Domain ↔ DTO
* Broker Models ↔ Domain

Avoid manual mapping unless there is a clear need.

---

# 10. JSON Processing

## Jackson

Responsibilities:

* JSON Serialization
* JSON Deserialization
* REST Payload Conversion

Configuration should remain centralized.

---

# 11. Validation

## Jakarta Validation

Validation should occur:

* At API boundaries
* Before business processing
* Before persistence

Use standard validation annotations whenever possible.

---

# 12. Logging

## SLF4J

Application logging abstraction.

---

## Logback

Logging implementation.

Recommended log levels:

* ERROR
* WARN
* INFO
* DEBUG
* TRACE

Never log passwords, API keys, access tokens, refresh tokens, or sensitive personal information.

---

# 13. Testing Stack

## JUnit 5

Primary testing framework.

---

## Mockito

Used for:

* Mock objects
* Unit testing
* Interaction verification

---

## AssertJ

Provides fluent assertions for readable tests.

---

## Testcontainers

Used for:

* PostgreSQL Integration Tests
* End-to-End Integration Testing
* Environment Consistency

---

# 14. Build Tool

## Apache Maven 3.9.16

Responsibilities:

* Build
* Dependency Management
* Testing
* Packaging
* Reporting

The project uses a multi-module Maven structure.

---

## Maven Wrapper

All contributors should build the project using the Maven Wrapper to ensure a consistent Maven version.

Typical commands:

```text
./mvnw clean verify
./mvnw test
./mvnw spring-boot:run
```

---

# 15. Containerization

## Docker

Used for:

* Local Development
* Testing
* Deployment

---

## Docker Compose

Used for:

* PostgreSQL
* Supporting Infrastructure
* Local Development Environment

---

# 16. Version Control

## Git

Branch strategy:

* main
* develop
* feature/*
* bugfix/*
* hotfix/*
* release/*

Follow Conventional Commits.

---

# 17. Continuous Integration

## GitHub Actions

Pipeline responsibilities:

* Build
* Unit Tests
* Integration Tests
* Static Analysis
* Code Coverage
* Artifact Packaging

---

# 18. Code Quality Tools

The project includes:

* Maven Enforcer
* Checkstyle
* SpotBugs
* PMD
* Spotless
* JaCoCo

These tools are part of the automated build process.

---

# 19. External Integrations

Initial integrations include:

* Zerodha Kite Connect API

Future integrations may include:

* Additional brokerage APIs
* Market data providers
* Notification services
* Cloud storage providers

All integrations should be implemented through adapters.

---

# 20. Development Tools

Recommended IDEs:

* IntelliJ IDEA
* Eclipse
* Visual Studio Code

Recommended utilities:

* Git
* Docker Desktop
* Postman (or equivalent API client)
* pgAdmin

---

# 21. Version Compatibility

| Component                  | Compatible With                           |
| --------------------------- | ----------------------------------------- |
| Java 21.0.12                | Spring Framework 7.0.8, Spring Boot 4.1.0 |
| Spring Framework 7.0.8      | Spring Boot 4.1.0                         |
| Spring Boot 4.1.0           | Hibernate ORM 7.1.34.Final                |
| Hibernate ORM 7.1.34.Final  | PostgreSQL 17.10                          |
| Maven 3.9.16                | Java 21.0.12                              |

> The project should be validated against the complete dependency tree after upgrades to ensure compatibility and avoid version conflicts.

---

# 22. Upgrade Policy

Technology upgrades should:

* Be planned.
* Be tested.
* Be documented.
* Preserve backward compatibility where possible.
* Be approved through an ADR for major version changes.

Avoid upgrading core technologies in the middle of a release cycle.

---

# 23. Technology Selection Principles

New technologies should:

* Be actively maintained.
* Have strong community support.
* Use compatible licenses.
* Be widely adopted.
* Provide clear long-term value.
* Integrate cleanly with the existing architecture.

Avoid introducing overlapping libraries that solve the same problem.

---

# 24. References

For additional guidance, refer to:

* [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)
* [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)
* [ARCHITECTURE.md](./ARCHITECTURE.md)
* [CODING_STANDARDS.md](./CODING_STANDARDS.md)
* [NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md)
* [API_GUIDELINES.md](./API_GUIDELINES.md)
* [DATABASE_DESIGN.md](./DATABASE_DESIGN.md)
* [TESTING_GUIDE.md](./TESTING_GUIDE.md)
* [SECURITY.md](./SECURITY.md)
* [DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md)

Together, these documents define the technical foundation, architecture, engineering practices, and implementation standards for the Wealth Manager platform.
