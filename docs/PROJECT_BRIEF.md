
# Project Brief

# Wealth Manager Platform

**Version:** 1.0
**Status:** Inception
**Owner:** Project Team

---

# 1. Executive Summary

Wealth Manager is a modern, enterprise-grade personal investment management platform designed to aggregate, manage, analyze, and report investment portfolios across one or more brokers.

The initial implementation will integrate with the Zerodha Kite Connect API while keeping the architecture broker-agnostic so additional brokers can be added without changing the core business logic.

The application is intended to provide a production-quality foundation using modern Java technologies and enterprise software engineering practices.

---

# 2. Vision

Build a secure, scalable, maintainable, and extensible wealth management platform that enables investors to:

* Connect brokerage accounts
* Synchronize holdings and positions
* Track portfolio performance
* Calculate investment returns
* Generate reports
* Analyze risk and allocation
* Maintain historical portfolio snapshots
* Support future integrations with additional brokers and market data providers

---

# 3. Project Goals

## Functional Goals

* Broker authentication
* Holdings synchronization
* Positions synchronization
* Orders and trade history
* Portfolio valuation
* Historical portfolio snapshots
* Asset allocation
* Performance analytics
* Excel and CSV reporting
* REST APIs
* Scheduler-based synchronization

## Non-Functional Goals

* High maintainability
* Modular architecture
* Clean separation of concerns
* Testability
* Extensibility
* Secure authentication
* Enterprise logging
* Production-ready deployment
* Comprehensive documentation

---

# 4. Target Users

* Individual investors
* Long-term portfolio managers
* Technical users interested in investment analytics
* Future web and mobile applications consuming the REST APIs

---

# 5. Scope (Phase 1)

* Zerodha broker integration
* Portfolio synchronization
* Holdings
* Positions
* Orders
* Trades
* PostgreSQL persistence
* REST APIs
* Excel reporting
* Portfolio snapshots
* Authentication framework
* Docker deployment

---

# 6. Out of Scope (Initial Release)

* Multi-user tenancy
* Mutual fund transaction import from external files
* Real-time streaming dashboards
* Intraday trading automation
* Portfolio rebalancing automation
* AI investment recommendations
* Cryptocurrency exchanges
* International broker integrations

These capabilities are planned for future releases.

---

# 7. Technology Stack

| Component           | Version             |
| ------------------- | ------------------- |
| Java                | 21.0.12 LTS         |
| Maven               | 3.9.16              |
| Spring Boot         | 4.1.0               |
| Spring Framework    | 7.0.8               |
| Hibernate ORM       | 7.1.34.Final        |
| Jakarta Persistence | 3.2                 |
| PostgreSQL          | 17.10               |
| Flyway              | Spring Boot managed |
| MapStruct           | 1.6.x               |
| Apache POI          | 5.x                 |
| Docker              | Latest              |
| Testcontainers      | Latest compatible   |

---

# 8. High-Level Features

* Broker authentication
* Holdings synchronization
* Position synchronization
* Orders
* Trades
* Funds
* Portfolio valuation
* Historical snapshots
* Performance analytics
* Report generation
* Portfolio allocation
* REST API
* Scheduled synchronization
* Health monitoring

---

# 9. Quality Attributes

* Modular
* Scalable
* Reliable
* Testable
* Secure
* Observable
* Maintainable
* Extensible

---

# 10. Deliverables

* Multi-module Maven project
* Production-ready source code
* REST APIs
* Database schema
* Flyway migrations
* Unit tests
* Integration tests
* Docker configuration
* CI/CD pipeline
* Documentation
* Architecture Decision Records (ADRs)

---

# 11. Success Criteria

The project is considered successful when it:

* Builds successfully with Maven.
* Runs locally using Docker.
* Synchronizes portfolio data from Zerodha.
* Stores historical investment data.
* Exposes documented REST APIs.
* Produces Excel reports.
* Achieves high automated test coverage.
* Can be extended to additional brokers with minimal changes.
