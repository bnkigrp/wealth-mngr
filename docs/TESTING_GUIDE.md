
# Testing Guide

**Project:** Wealth Manager
**Version:** 1.0
**Status:** Active

---

# 1. Purpose

This document defines the testing strategy, standards, and best practices for the Wealth Manager platform.

The objectives are to:

* Ensure software correctness
* Prevent regressions
* Improve code quality
* Increase developer confidence
* Enable safe refactoring
* Support continuous integration

Testing is an integral part of the software development lifecycle and is mandatory for all production code.

---

# 2. Related Documents

| Document                                    | Purpose                    |
| ------------------------------------------- | -------------------------- |
| [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)       | Project overview           |
| [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)   | Engineering vision         |
| [ARCHITECTURE.md](./ARCHITECTURE.md)         | System architecture        |
| [MODULE_GUIDE.md](./MODULE_GUIDE.md)         | Module responsibilities    |
| [TECH_STACK.md](./TECH_STACK.md)             | Approved technologies      |
| [CODING_STANDARDS.md](./CODING_STANDARDS.md) | Coding standards           |
| [API_GUIDELINES.md](./API_GUIDELINES.md)     | API testing expectations   |
| [SECURITY.md](./SECURITY.md)                 | Security testing practices |

---

# 3. Testing Objectives

Testing should verify:

* Functional correctness
* Business rules
* Integration between modules
* Database behavior
* Broker integration
* API behavior
* Error handling
* Performance of critical workflows
* Security-sensitive functionality

---

# 4. Testing Pyramid

The project follows the standard testing pyramid.

```text
                End-to-End Tests
                      ▲
              Integration Tests
                      ▲
                 Unit Tests
```

Most tests should be unit tests.

---

# 5. Testing Levels

## Unit Tests

Purpose:

* Verify individual classes.
* Validate business rules.
* Test methods in isolation.

Characteristics:

* Fast
* Repeatable
* No database
* No network
* No Spring Boot startup

Primary tools:

* JUnit 5
* Mockito
* AssertJ

---

## Integration Tests

Purpose:

* Verify interaction between components.
* Validate persistence.
* Test repositories.
* Test application services.

Primary tools:

* Spring Boot Test
* Testcontainers
* PostgreSQL

---

## API Tests

Purpose:

* Verify REST endpoints.
* Validate request and response formats.
* Verify HTTP status codes.
* Validate security.

Typical scenarios:

* Success responses
* Validation failures
* Authentication failures
* Authorization failures
* Error handling

---

## Repository Tests

Purpose:

* Verify JPA mappings.
* Validate custom queries.
* Verify indexes and constraints.

Use:

* PostgreSQL Testcontainer

---

## End-to-End Tests

Purpose:

* Validate complete business workflows.

Examples:

* Zerodha login
* Portfolio synchronization
* Report generation

These tests should be limited because they are slower.

---

# 6. Test Organization

Example project structure:

```text
src
├── main
└── test
    ├── java
    │   └── com.wealthmanager
    │       ├── application
    │       ├── domain
    │       ├── adapter
    │       └── integration
    └── resources
```

Tests should mirror the production package structure.

---

# 7. Naming Conventions

Test class:

```text
PortfolioServiceTest
```

Integration test:

```text
PortfolioServiceIT
```

Repository test:

```text
HoldingRepositoryTest
```

Controller test:

```text
PortfolioControllerTest
```

Test method examples:

```text
shouldCalculatePortfolioValue()

shouldReturnEmptyPortfolio()

shouldRejectInvalidAccessToken()

shouldImportHoldingsSuccessfully()

shouldThrowExceptionWhenPortfolioNotFound()
```

---

# 8. Test Method Structure

Follow the Arrange–Act–Assert (AAA) pattern.

```text
Arrange
Act
Assert
```

Each test should verify one behavior.

---

# 9. Assertions

Use AssertJ for readable assertions.

Example style:

```java
assertThat(portfolio.getHoldings())
        .hasSize(10);
```

Avoid excessive assertions in a single test.

---

# 10. Mocking

Mockito should be used for unit tests.

Mock:

* External services
* Broker adapters
* Repository ports
* Time providers

Avoid mocking simple value objects or domain entities.

---

# 11. Test Data

Use:

* Builder pattern
* Factory methods
* Dedicated test fixtures

Avoid duplicated setup code.

Example:

```text
PortfolioTestData

HoldingTestData

TradeTestData
```

---

# 12. Database Testing

Integration tests should use:

* PostgreSQL
* Testcontainers
* Flyway migrations

Avoid in-memory databases for persistence tests to ensure production-like behavior.

---

# 13. Broker Integration Testing

Broker adapters should be tested separately.

Prefer:

* Mocked HTTP responses
* Stub servers
* Contract tests

Avoid relying on live broker systems during automated builds.

---

# 14. API Testing

Verify:

* Request validation
* Response schema
* HTTP status codes
* Error handling
* Pagination
* Filtering
* Sorting
* Authentication
* Authorization

---

# 15. Exception Testing

Every custom exception should have tests.

Verify:

* Correct exception type
* Correct error code
* Correct message
* Proper HTTP mapping

---

# 16. Security Testing

Test:

* Unauthorized access
* Forbidden access
* Invalid tokens
* Expired tokens
* Input validation
* Sensitive endpoint protection

---

# 17. Performance Testing

Performance tests should focus on:

* Portfolio synchronization
* Large portfolio calculations
* Report generation
* Database-intensive queries

These tests are generally executed outside the normal unit test suite.

---

# 18. Regression Testing

Every bug fix should include a regression test.

The regression test should fail before the fix and pass after the fix.

---

# 19. Code Coverage

Coverage is an indicator, not a goal.

Recommended minimums:

| Layer           | Target |
| --------------- | -----: |
| Domain          |    95% |
| Application     |    90% |
| Adapters        |    80% |
| Controllers     |    80% |
| Overall Project |    85% |

Coverage should not be increased by writing low-value tests.

---

# 20. Continuous Integration

Every pull request should execute:

* Unit tests
* Integration tests
* Static analysis
* Code coverage
* Build verification

A pull request must not be merged if any required test fails.

---

# 21. Test Profiles

Recommended Spring profiles:

```text
application-test.yml
application-integration.yml
```

Production configuration must never be used during automated tests.

---

# 22. Test Data Management

Test data should be:

* Deterministic
* Minimal
* Independent
* Easy to understand
* Reusable

Avoid sharing mutable state between tests.

---

# 23. Best Practices

* Write tests before fixing bugs where practical.
* Keep tests readable.
* Test behavior, not implementation details.
* Prefer composition over large inheritance hierarchies for test utilities.
* Keep tests independent and repeatable.
* Do not rely on execution order.
* Avoid unnecessary sleeps or timing assumptions.
* Clean up external resources after tests.

---

# 24. Common Anti-Patterns

Avoid:

* Flaky tests
* Hidden dependencies
* Shared mutable test data
* Testing private methods directly
* Excessive mocking
* Long-running unit tests
* Assertions without meaningful messages where needed

---

# 25. Definition of Done

A feature is considered test complete when:

* Unit tests are implemented.
* Integration tests are added where applicable.
* API tests are updated.
* Regression tests are included for bug fixes.
* Code coverage remains above project thresholds.
* All automated tests pass.

---

# 26. Future Testing Enhancements

Potential future improvements include:

* Contract testing
* Mutation testing
* Load testing
* Chaos testing
* Accessibility testing (if a web UI is introduced)
* Visual regression testing (for future UI)
* Security penetration testing

---

# 27. Testing Checklist

Before submitting a pull request, verify:

* Unit tests added
* Integration tests updated
* Repository tests completed
* API tests updated
* Regression tests included
* Testcontainers pass
* Flyway migrations validated
* Coverage thresholds satisfied
* No flaky tests introduced
* Build passes successfully

---

# 28. References

For additional guidance, refer to:

* [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)
* [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)
* [ARCHITECTURE.md](./ARCHITECTURE.md)
* [MODULE_GUIDE.md](./MODULE_GUIDE.md)
* [TECH_STACK.md](./TECH_STACK.md)
* [CODING_STANDARDS.md](./CODING_STANDARDS.md)
* [API_GUIDELINES.md](./API_GUIDELINES.md)
* [SECURITY.md](./SECURITY.md)
* [DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md)

Testing is a shared responsibility. Every contributor is expected to write and maintain high-quality automated tests to ensure the long-term reliability and maintainability of the Wealth Manager platform.
