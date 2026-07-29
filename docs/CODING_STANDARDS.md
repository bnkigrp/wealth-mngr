# Coding Standards

**Project:** Wealth Manager
**Version:** 1.0
**Status:** Active

---

# 1. Purpose

This document defines the coding standards, engineering practices, and development guidelines for the Wealth Manager project.

The objective is to ensure that all source code is:

* Consistent
* Readable
* Maintainable
* Testable
* Secure
* Extensible
* Production-ready

These standards apply to all modules within the project.

---

# 2. Scope

This document applies to:

* Java source code
* Spring Boot configuration
* Hibernate/JPA entities
* REST APIs
* SQL scripts
* Database migrations
* Unit tests
* Integration tests
* Documentation
* Build configuration
* Docker configuration
* CI/CD pipelines

---

## 3. Related Documents

The following documents define the project vision, architecture, standards, and guidelines. They should be read together.

| Document                                        | Description                                                                                                                            |
| ----------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------- |
| [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)           | Project overview, objectives, scope, stakeholders, and deliverables.                                                                   |
| [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)       | Architectural vision, engineering principles, and long-term design intent.                                                             |
| [ARCHITECTURE.md](./ARCHITECTURE.md)             | System architecture, module structure, dependency rules, and design patterns.                                                          |
| [TECH_STACK.md](./TECH_STACK.md)                 | Technology stack, framework versions, compatibility, and dependencies.                                                                 |
| [NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md) | Naming conventions for files, folders, packages, classes, methods, variables, database objects, APIs, Git branches, and documentation. |
| [DATABASE_DESIGN.md](./DATABASE_DESIGN.md)       | Database architecture, schema design, entity relationships, indexes, and migration strategy.                                           |
| [API_GUIDELINES.md](./API_GUIDELINES.md)         | REST API design standards, request/response conventions, versioning, and error handling.                                               |
| [TESTING_GUIDE.md](./TESTING_GUIDE.md)           | Unit testing, integration testing, Testcontainers, code coverage, and testing best practices.                                          |
| [SECURITY.md](./SECURITY.md)                     | Security architecture, authentication, authorization, secret management, and secure coding practices.                                  |
| [DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md) | Development workflow, branching strategy, and process guidelines.                                                                |
| [ROADMAP.md](./ROADMAP.md)                       | Planned features, future enhancements, milestones, and release roadmap.                                                                |

> **Important**
>
> The project documentation is modular. Each document has a specific responsibility and should not duplicate content from another document.
>
> In particular, all naming rules are maintained exclusively in **[NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md)**.
>
> Any updates to naming standards must be made only in that document.

# 4. General Principles

The project follows the following engineering principles.

* Keep code simple.
* Prefer readability over cleverness.
* Write self-explanatory code.
* Keep methods small.
* Keep classes focused.
* Follow the Single Responsibility Principle.
* Design for maintainability.
* Minimize dependencies.
* Avoid unnecessary complexity.

---

# 5. Clean Code Principles

Developers should follow clean code practices.

## Do

* Write meaningful code.
* Keep functions focused.
* Remove dead code.
* Remove commented-out code.
* Refactor duplicated logic.
* Keep classes cohesive.
* Prefer composition over inheritance.

## Avoid

* God classes
* Long methods
* Deep nesting
* Excessive comments explaining poor code
* Hardcoded values
* Hidden side effects

---

# 6. SOLID Principles

The application should follow SOLID principles.

* Single Responsibility Principle
* Open/Closed Principle
* Liskov Substitution Principle
* Interface Segregation Principle
* Dependency Inversion Principle

These principles should guide all architectural decisions.

---

# 7. Architecture Standards

The application follows:

* Hexagonal Architecture
* Modular Monolith
* Domain-Centric Design
* Ports and Adapters
* Dependency Injection

Business logic must remain independent from:

* Spring
* Hibernate
* Database
* Broker SDKs
* REST framework

---

# 8. Module Dependency Rules

Dependencies must always point toward the application core.

Allowed dependency direction:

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

Reverse dependencies are prohibited.

---

# 9. Java Language Standards

Use modern Java language features where appropriate.

Examples include:

* Records
* Switch expressions
* Pattern matching
* Text blocks
* Sealed classes (when appropriate)
* Enhanced Stream API

Avoid outdated Java practices unless compatibility requires them.

---

# 10. Dependency Injection

Only constructor injection is permitted.

Field injection is prohibited.

Avoid static service classes.

Dependencies should be explicit through constructors.

---

# 11. Exception Handling

Exceptions should:

* Be meaningful.
* Include actionable messages.
* Preserve root causes.
* Avoid exposing sensitive information.

Business exceptions and technical exceptions should be separated.

Never swallow exceptions silently.

---

# 12. Logging Standards

Logging should be:

* Consistent
* Structured
* Informative
* Secure

Do not log:

* Passwords
* Secrets
* Access tokens
* API keys
* Personal sensitive information

Use appropriate log levels.

| Level | Usage                         |
| ----- | ----------------------------- |
| ERROR | Application failures          |
| WARN  | Recoverable issues            |
| INFO  | Business events               |
| DEBUG | Development diagnostics       |
| TRACE | Detailed troubleshooting only |

---

# 13. Validation Standards

Input validation must occur:

* At API boundaries
* Before business processing
* Before persistence

Prefer Jakarta Validation annotations.

Business validation belongs in the application layer.

---

# 14. API Standards

REST APIs should:

* Be resource-oriented
* Use proper HTTP methods
* Return meaningful HTTP status codes
* Be versioned
* Be documented with OpenAPI

API implementations should remain thin.

Business logic belongs in the application layer.

---

# 15. Persistence Standards

Persistence concerns belong only in the PostgreSQL adapter.

Business logic must never depend on JPA.

Entities should represent persistence.

Domain models should represent business concepts.

Avoid leaking persistence annotations into the application layer.

---

# 16. Mapping Standards

Use MapStruct for object mapping.

Avoid manual mapping unless necessary.

Mapping responsibilities include:

* Entity ↔ Domain
* Domain ↔ DTO
* Broker Model ↔ Domain

---

# 17. Configuration Standards

Use YAML configuration.

Separate configuration by profile.

Profiles:

* dev
* test
* prod

Never commit:

* Passwords
* API secrets
* Tokens
* Credentials

Use environment variables or secure secret management.

---

# 18. Testing Standards

Every feature should include automated tests.

Types of tests include:

* Unit tests
* Integration tests
* Repository tests
* Controller tests
* End-to-end tests (future)

Business logic should be testable without Spring Boot.

Integration tests should use Testcontainers where applicable.

---

# 19. Documentation Standards

Public APIs should be documented.

Architecture changes should update:

* Architecture documentation
* Solution Intent
* ADRs

Major features should include developer documentation.

Documentation should evolve with the codebase.

---

# 20. Database Standards

Database changes must use Flyway migrations.

Never modify production schema manually.

Every schema change must be version-controlled.

Database scripts should be repeatable where appropriate.

---

# 21. Security Standards

Follow secure coding practices.

Examples:

* Validate all external input.
* Encrypt sensitive data.
* Protect secrets.
* Use HTTPS.
* Follow the principle of least privilege.
* Avoid SQL injection.
* Avoid command injection.
* Avoid exposing internal errors.

---

# 22. Performance Guidelines

Prefer readability first.

Optimize only after measurement.

Avoid:

* N+1 database queries
* Unnecessary object creation
* Repeated remote calls
* Premature optimization

Use profiling before introducing performance-related complexity.

---

# 23. Code Review Checklist

Before merging code, verify:

* Builds successfully
* Tests pass
* No duplicated code
* No unused imports
* No dead code
* Logging is appropriate
* Exceptions are handled correctly
* Documentation updated
* Security considered
* Architecture respected

---

# 24. Git Standards

Follow Conventional Commits.

Examples:

```
feat(portfolio): add holdings synchronization

fix(auth): refresh expired access token

refactor(report): simplify Excel generation

docs: update architecture guide

test(service): improve portfolio coverage
```

Keep commits:

* Small
* Focused
* Atomic

---

# 25. Code Quality Tools

The project uses:

* Maven Enforcer
* Spotless
* Checkstyle
* PMD
* SpotBugs
* JaCoCo

Builds should fail when critical quality gates are violated.

---

# 26. Build Standards

The project must build successfully using:

```
./mvnw clean verify
```

or

```
mvn clean verify
```

No warnings should be ignored without justification.

---

# 27. Documentation Update Policy

Whenever introducing:

* New module
* New architecture
* New API
* New database object
* New integration

the corresponding documentation must also be updated.

Code and documentation should remain synchronized.

---

# 28. Guiding Principles

When making implementation decisions, prefer:

1. Simplicity over cleverness.
2. Readability over brevity.
3. Maintainability over shortcuts.
4. Composition over inheritance.
5. Explicit behavior over implicit behavior.
6. Interfaces over concrete implementations.
7. Automation over manual processes.
8. Long-term maintainability over short-term convenience.

---

# 29. Compliance

All contributors are expected to follow these standards.

Exceptions should be documented and approved through an Architecture Decision Record (ADR) where appropriate.

---

# 30. References

For additional standards, refer to:

* `NAMING_CONVENTIONS.md`
* `ARCHITECTURE.md`
* `SOLUTION_INTENT.md`
* `TECH_STACK.md`
* `API_GUIDELINES.md`
* `DATABASE_DESIGN.md`
* `TESTING_GUIDE.md`
* `SECURITY.md`
* `DEVELOPMENT_GUIDELINES.md`

Together, these documents define the engineering standards for the Wealth Manager platform.
