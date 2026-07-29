set

# Naming Conventions

## Purpose

This document defines the naming conventions used throughout the Wealth Manager project. Consistent naming improves readability, maintainability, discoverability, and collaboration across the codebase.

These conventions apply to all source code, configuration, documentation, database objects, APIs, and Git workflows.

---

# 1. General Principles

* Use meaningful and descriptive names.
* Prefer complete words over abbreviations.
* Keep names concise but unambiguous.
* Follow established Java and Spring ecosystem conventions.
* Maintain consistency throughout the project.
* Avoid unnecessary prefixes or suffixes.
* Avoid names that differ only by capitalization.

---

# 2. File Naming Convention

Documentation files use **UPPERCASE_WITH_UNDERSCORES**.

### Examples

```text
README.md
LICENSE
CHANGELOG.md
CONTRIBUTING.md
PROJECT_BRIEF.md
SOLUTION_INTENT.md
ARCHITECTURE.md
TECH_STACK.md
CODING_STANDARDS.md
ROADMAP.md
DATABASE_DESIGN.md
API_GUIDELINES.md
MODULE_GUIDE.md
SECURITY.md
TESTING_GUIDE.md
DEPLOYMENT.md
```

Configuration files remain lowercase.

```text
application.yml
application-dev.yml
application-test.yml
application-prod.yml
docker-compose.yml
```

---

# 3. Directory Naming Convention

Directories use **lowercase**.

### Examples

```text
docs/
modules/
src/
main/
test/
resources/
config/
database/
migration/
images/
diagrams/
scripts/
logs/
```

Avoid:

```text
Docs/
Database/
Modules/
```

---

# 4. Java Package Naming Convention

Packages use **lowercase**.

Reverse domain notation is mandatory.

### Examples

```text
com.wealthmanager.common
com.wealthmanager.domain
com.wealthmanager.application
com.wealthmanager.ports
com.wealthmanager.adapter.zerodha
com.wealthmanager.adapter.postgres
com.wealthmanager.adapter.rest
com.wealthmanager.bootstrap
```

Never use uppercase letters.

---

# 5. Java Class Naming Convention

Classes use **PascalCase**.

### Examples

```text
Portfolio
Holding
Trade
Order
BrokerAccount
PortfolioService
HoldingRepository
PortfolioController
TradeMapper
ExcelReportGenerator
```

Class names should be nouns.

---

# 6. Interface Naming Convention

Interfaces use **PascalCase**.

Avoid the "I" prefix.

Correct:

```text
BrokerPort
PortfolioRepository
ReportGenerator
AuthenticationService
```

Incorrect:

```text
IBrokerPort
IPortfolioRepository
```

---

# 7. Record Naming Convention

Java Records follow the same naming as classes.

Examples

```text
HoldingDto
TradeDto
PortfolioSummary
UserProfile
```

---

# 8. Enum Naming Convention

Enum types use PascalCase.

Enum constants use UPPER_SNAKE_CASE.

Example

```java
public enum OrderStatus {

    PENDING,

    EXECUTED,

    CANCELLED,

    REJECTED

}
```

---

# 9. Method Naming Convention

Methods use **camelCase**.

Method names should begin with a verb.

Examples

```text
calculatePortfolioValue()

syncHoldings()

findHolding()

saveTrade()

generateReport()

refreshAccessToken()

authenticate()

validateOrder()
```

Boolean methods should begin with:

```text
is

has

can

should

exists
```

Examples

```text
isAuthenticated()

hasHoldings()

canTrade()

shouldRefreshToken()

existsById()
```

---

# 10. Variable Naming Convention

Variables use **camelCase**.

Examples

```text
portfolioValue

holdingCount

marketPrice

accessToken

refreshToken

brokerAccount

tradeHistory
```

Avoid abbreviations.

Bad

```text
accTok

prtVal

hp
```

---

# 11. Constant Naming Convention

Constants use **UPPER_SNAKE_CASE**.

Examples

```text
DEFAULT_TIMEOUT

MAX_RETRY_COUNT

APPLICATION_NAME

ZERODHA_BASE_URL

DEFAULT_CURRENCY
```

---

# 12. Static Final Variables

Follow constant naming.

Example

```java
private static final String APPLICATION_NAME

private static final Duration DEFAULT_TIMEOUT
```

---

# 13. Database Naming Convention

Database objects use **snake_case**.

Tables

```text
broker_account

portfolio_snapshot

holding

position

trade

order_history

market_price
```

Columns

```text
id

uuid

created_at

updated_at

instrument_token

broker_account_id

average_price

market_value
```

Indexes

```text
idx_trade_created_at

idx_holding_symbol

idx_portfolio_snapshot_date
```

Constraints

```text
pk_trade

fk_trade_account

uk_broker_account_uuid
```

---

# 14. REST API Naming Convention

REST endpoints use lowercase.

Use hyphens where appropriate.

Examples

```text
/api/v1/holdings

/api/v1/positions

/api/v1/orders

/api/v1/trades

/api/v1/portfolio-summary

/api/v1/broker/auth

/api/v1/reports/excel
```

Avoid verbs.

Incorrect

```text
/getHoldings

/createOrder

/updateTrade
```

---

# 15. URL Parameter Naming

Use camelCase.

Example

```text
?page=1

&pageSize=50

&sortBy=symbol

&brokerAccountId=10
```

---

# 16. JSON Naming Convention

JSON fields use camelCase.

Example

```json
{
  "portfolioValue": 1250000,
  "marketValue": 1265000,
  "totalProfit": 15000
}
```

---

# 17. YAML Naming Convention

Use lowercase.

Examples

```text
application.yml

application-dev.yml

application-prod.yml
```

Property names

```yaml
server:
  port: 8080

spring:
  datasource:

wealth-manager:
  zerodha:
```

---

# 18. Environment Variables

Environment variables use **UPPER_SNAKE_CASE**.

Examples

```text
SPRING_PROFILES_ACTIVE

DATABASE_URL

DATABASE_USERNAME

DATABASE_PASSWORD

ZERODHA_API_KEY

ZERODHA_API_SECRET
```

---

# 19. Maven Module Naming Convention

Modules use lowercase with hyphens.

Examples

```text
wm-common

wm-domain

wm-ports

wm-application

wm-adapter-rest

wm-adapter-postgres

wm-adapter-zerodha

wm-adapter-excel

wm-bootstrap
```

---

# 20. Git Branch Naming Convention

Use lowercase.

Examples

```text
main

develop

feature/zerodha-login

feature/portfolio-sync

bugfix/token-refresh

hotfix/login-failure

release/v1.0.0
```

---

# 21. Git Tag Naming Convention

Examples

```text
v0.1.0

v0.2.0

v1.0.0

v1.1.0
```

Follow Semantic Versioning.

---

# 22. Test Naming Convention

Test classes

```text
PortfolioServiceTest

HoldingRepositoryTest

TradeControllerTest
```

Integration tests

```text
PortfolioServiceIT

HoldingRepositoryIT
```

---

# 23. Exception Naming Convention

Exceptions end with **Exception**.

Examples

```text
BrokerAuthenticationException

PortfolioNotFoundException

ValidationException

ReportGenerationException
```

---

# 24. DTO Naming Convention

DTO classes end with **Dto**.

Examples

```text
HoldingDto

TradeDto

PortfolioSummaryDto
```

---

# 25. Entity Naming Convention

Entities use singular nouns.

Examples

```text
Holding

Trade

Position

BrokerAccount
```

Avoid

```text
Holdings

Trades
```

---

# 26. Repository Naming Convention

Repositories end with **Repository**.

Examples

```text
HoldingRepository

TradeRepository

PortfolioRepository
```

---

# 27. Service Naming Convention

Services end with **Service**.

Examples

```text
PortfolioService

AuthenticationService

TradeService
```

---

# 28. Controller Naming Convention

Controllers end with **Controller**.

Examples

```text
PortfolioController

TradeController

BrokerController
```

---

# 29. Mapper Naming Convention

Mappers end with **Mapper**.

Examples

```text
HoldingMapper

TradeMapper

PortfolioMapper
```

---

# 30. Configuration Naming Convention

Configuration classes end with **Configuration**.

Examples

```text
DatabaseConfiguration

SecurityConfiguration

OpenApiConfiguration
```

---

# 31. Documentation Naming Convention

Major documents use uppercase with underscores.

Examples

```text
PROJECT_BRIEF.md

SOLUTION_INTENT.md

ARCHITECTURE.md

ROADMAP.md

TECH_STACK.md
```

Architecture Decision Records

```text
ADR-001-HEXAGONAL-ARCHITECTURE.md

ADR-002-POSTGRESQL.md

ADR-003-SPRING-BOOT.md

ADR-004-BROKER-ABSTRACTION.md
```

---

# Summary

| Item                  | Convention                       |
| --------------------- | -------------------------------- |
| Documentation files   | UPPERCASE_WITH_UNDERSCORES       |
| Configuration files   | lowercase                        |
| Directories           | lowercase                        |
| Java packages         | lowercase                        |
| Java classes          | PascalCase                       |
| Interfaces            | PascalCase (no "I" prefix)       |
| Methods               | camelCase                        |
| Variables             | camelCase                        |
| Constants             | UPPER_SNAKE_CASE                 |
| Enums                 | PascalCase / UPPER_SNAKE_CASE    |
| Database tables       | snake_case                       |
| Database columns      | snake_case                       |
| REST endpoints        | lowercase with hyphens           |
| JSON fields           | camelCase                        |
| YAML properties       | lowercase                        |
| Environment variables | UPPER_SNAKE_CASE                 |
| Maven modules         | lowercase with hyphens           |
| Git branches          | lowercase                        |
| Git tags              | Semantic Versioning (`v1.0.0`) |
| Test classes          | `*Test`, `*IT`               |
| DTOs                  | `*Dto`                         |
| Entities              | Singular PascalCase              |
| Repositories          | `*Repository`                  |
| Services              | `*Service`                     |
| Controllers           | `*Controller`                  |
| Mappers               | `*Mapper`                      |
| Configuration classes | `*Configuration`               |
