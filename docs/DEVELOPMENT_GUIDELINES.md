
# Development Guidelines

**Project:** Wealth Manager
**Version:** 1.0
**Status:** Active

---

# 1. Purpose

This document defines the software development practices for the Wealth Manager project.

Its purpose is to ensure that all contributors follow a consistent development workflow that produces high-quality, maintainable, secure, and production-ready software.

These guidelines apply to every change made to the project.

---

# 2. Related Documents

| Document                                        | Purpose                         |
| ----------------------------------------------- | ------------------------------- |
| [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)           | Project overview and objectives |
| [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)       | Engineering vision              |
| [ARCHITECTURE.md](./ARCHITECTURE.md)             | System architecture             |
| [TECH_STACK.md](./TECH_STACK.md)                 | Technology stack                |
| [CODING_STANDARDS.md](./CODING_STANDARDS.md)     | Coding standards                |
| [NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md) | Naming conventions              |
| [API_GUIDELINES.md](./API_GUIDELINES.md)         | REST API standards              |
| [DATABASE_DESIGN.md](./DATABASE_DESIGN.md)       | Database standards              |
| [TESTING_GUIDE.md](./TESTING_GUIDE.md)           | Testing standards               |
| [SECURITY.md](./SECURITY.md)                     | Security practices              |
| [ROADMAP.md](./ROADMAP.md)                       | Product roadmap                 |

---

# 3. Development Principles

Every change should aim to:

* Improve maintainability.
* Preserve readability.
* Respect the existing architecture.
* Minimize technical debt.
* Be fully tested.
* Be well documented.
* Keep the codebase production-ready.

---

# 4. Development Workflow

Each feature should follow this workflow:

```text
Requirement

↓

Design

↓

Implementation

↓

Unit Tests

↓

Integration Tests

↓

Documentation Update

↓

Code Review

↓

Merge

↓

Release
```

Do not skip any step.

---

# 5. Branching Strategy

The project uses Git with the following branch structure:

```text
main
develop
feature/*
bugfix/*
hotfix/*
release/*
```

Examples:

```text
feature/portfolio-sync
feature/zerodha-login
feature/report-generation

bugfix/token-refresh

release/v1.0.0
```

---

# 6. Commit Standards

Use Conventional Commits.

Examples:

```text
feat(portfolio): synchronize holdings

fix(auth): refresh expired access token

refactor(report): simplify Excel export

docs: update architecture documentation

test(service): improve portfolio coverage
```

Each commit should represent one logical change.

---

# 7. Feature Development

Before implementation:

* Understand the business requirement.
* Review existing architecture.
* Identify affected modules.
* Design before coding.
* Consider edge cases.
* Consider performance implications.

During implementation:

* Keep changes focused.
* Reuse existing components.
* Avoid duplicated logic.
* Follow project standards.

---

# 8. Dependency Management

Before adding a new dependency:

* Verify it is actively maintained.
* Prefer mature and widely adopted libraries.
* Evaluate licensing.
* Avoid duplicate functionality.
* Document why the dependency is required.

Dependencies should be added only when they provide clear value.

---

# 9. Documentation Updates

Documentation is part of the deliverable.

Whenever introducing:

* New module
* New API
* New database object
* New configuration
* New integration
* New workflow

update the corresponding documentation.

Code and documentation must remain synchronized.

---

# 10. Database Changes

All schema changes must use Flyway migrations.

Never modify production schemas manually.

Every migration should:

* Be version controlled.
* Be repeatable where appropriate.
* Be reviewed.
* Be tested.

---

# 11. Configuration Management

Application configuration should:

* Support environment-specific profiles.
* Externalize secrets.
* Avoid hard-coded credentials.
* Use environment variables where appropriate.

Supported profiles:

* dev
* test
* prod

---

# 12. Error Handling

Errors should:

* Be handled consistently.
* Preserve root causes.
* Return meaningful messages.
* Avoid exposing internal implementation details.

Use custom exceptions for business errors.

---

# 13. Logging

Logging should help diagnose problems without exposing sensitive information.

Log:

* Business events
* Processing time
* Error identifiers
* Request identifiers

Do not log:

* Passwords
* Tokens
* API keys
* Secrets
* Personal sensitive information

---

# 14. Testing Requirements

Every new feature should include:

* Unit tests
* Integration tests (where applicable)
* Validation tests
* Error scenario tests

Bug fixes should include regression tests.

---

# 15. Code Reviews

Every change should be reviewed before merging.

Reviewers should verify:

* Correctness
* Readability
* Architecture compliance
* Test coverage
* Security
* Performance considerations
* Documentation updates

---

# 16. Refactoring

Refactoring is encouraged when it improves the codebase.

Refactoring should:

* Preserve behavior.
* Improve readability.
* Reduce duplication.
* Simplify maintenance.

Avoid mixing large refactoring efforts with unrelated feature work.

---

# 17. Performance

Before optimizing:

* Measure performance.
* Identify bottlenecks.
* Optimize the actual problem.

Avoid premature optimization.

---

# 18. Security

Security should be considered throughout development.

Examples:

* Validate all input.
* Protect secrets.
* Use HTTPS.
* Apply least-privilege access.
* Sanitize external data.
* Avoid exposing internal errors.

---

# 19. Build Requirements

Before committing, ensure:

```bash
./mvnw clean verify
```

completes successfully.

Do not commit code that fails the build.

---

# 20. Static Analysis

The project uses automated quality tools.

Developers should resolve issues reported by:

* Checkstyle
* SpotBugs
* PMD
* Spotless
* Maven Enforcer

Warnings should not be ignored without justification.

---

# 21. Pull Request Checklist

Before creating a pull request, confirm that:

* The project builds successfully.
* All tests pass.
* No unnecessary files are included.
* Documentation has been updated.
* Database migrations are included (if applicable).
* API documentation has been updated (if applicable).
* Code follows project standards.

---

# 22. Release Process

Each release should include:

* Verified build
* Passing automated tests
* Updated documentation
* Version update
* Release notes
* Git tag

Follow Semantic Versioning:

```text
MAJOR.MINOR.PATCH
```

Examples:

```text
v1.0.0
v1.1.0
v1.1.1
```

---

# 23. Technical Debt

Technical debt should be minimized.

When unavoidable:

* Document it.
* Explain why it exists.
* Create a follow-up task for resolution.

Avoid introducing unnecessary complexity.

---

# 24. Continuous Improvement

The project should evolve continuously.

Regularly:

* Improve architecture.
* Simplify code.
* Remove duplication.
* Increase test coverage.
* Update dependencies.
* Improve documentation.

---

# 25. Development Checklist

Before marking work complete:

* Requirement understood
* Architecture respected
* Code implemented
* Unit tests added
* Integration tests completed
* Documentation updated
* Static analysis passed
* Build successful
* Code reviewed
* Ready for release

---

# 26. Definition of Done

A task is considered complete only when:

* Requirements are fully implemented.
* Code follows project standards.
* Automated tests pass.
* Documentation is updated.
* Build succeeds.
* Code review is complete.
* No critical issues remain.

---

# 27. Guiding Principles

When making development decisions, prioritize:

1. Simplicity over complexity.
2. Maintainability over shortcuts.
3. Readability over cleverness.
4. Correctness over speed.
5. Reusability over duplication.
6. Automation over manual work.
7. Long-term quality over short-term convenience.

---

# 28. References

Refer to the following documents for detailed guidance:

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
* [ROADMAP.md](./ROADMAP.md)

These documents collectively define the engineering standards, development process, and architectural practices for the Wealth Manager platform.
