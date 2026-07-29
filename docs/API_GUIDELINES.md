
# API Guidelines

**Project:** Wealth Manager
**Version:** 1.0
**Status:** Active

---

# 1. Purpose

This document defines the REST API design standards for the Wealth Manager platform.

The objectives are to:

* Maintain consistency across all APIs.
* Improve usability for API consumers.
* Ensure long-term maintainability.
* Support future API evolution.
* Encourage industry-standard REST practices.

These guidelines apply to all HTTP APIs exposed by the application.

---

# 2. Related Documents

| Document                                        | Purpose               |
| ----------------------------------------------- | --------------------- |
| [PROJECT_BRIEF.md](./PROJECT_BRIEF.md)           | Project overview      |
| [SOLUTION_INTENT.md](./SOLUTION_INTENT.md)       | Engineering vision    |
| [ARCHITECTURE.md](./ARCHITECTURE.md)             | System architecture   |
| [CODING_STANDARDS.md](./CODING_STANDARDS.md)     | Development standards |
| [NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md) | Naming standards      |
| [SECURITY.md](./SECURITY.md)                     | Security guidelines   |
| [DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md) | Development workflow |

---

# 3. REST Principles

The platform follows REST architectural principles.

APIs should be:

* Resource-oriented
* Stateless
* Cache-friendly where applicable
* Predictable
* Consistent
* Versioned
* Secure

---

# 4. Base URL

All APIs must begin with:

```text
/api/v1
```

Example

```text
/api/v1/holdings
/api/v1/orders
/api/v1/trades
/api/v1/positions
/api/v1/portfolio
```

---

# 5. API Versioning

Versioning is mandatory.

Example

```text
/api/v1/...
```

Future versions

```text
/api/v2/...
```

Breaking changes require a new version.

---

# 6. Resource Naming

Use plural resource names.

Correct

```text
/holdings
/orders
/trades
/positions
/reports
```

Avoid

```text
/getHoldings
/createTrade
/updatePortfolio
```

---

# 7. HTTP Methods

| Method | Purpose                 |
| ------ | ----------------------- |
| GET    | Retrieve resources      |
| POST   | Create resources        |
| PUT    | Replace entire resource |
| PATCH  | Partial update          |
| DELETE | Delete resource         |

---

# 8. HTTP Status Codes

Use standard HTTP status codes.

| Code | Meaning               |
| ---- | --------------------- |
| 200  | Success               |
| 201  | Created               |
| 202  | Accepted              |
| 204  | No Content            |
| 400  | Bad Request           |
| 401  | Unauthorized          |
| 403  | Forbidden             |
| 404  | Not Found             |
| 405  | Method Not Allowed    |
| 409  | Conflict              |
| 422  | Validation Error      |
| 429  | Too Many Requests     |
| 500  | Internal Server Error |
| 503  | Service Unavailable   |

---

# 9. Request Format

Requests should use JSON unless otherwise specified.

Example

```http
POST /api/v1/orders
Content-Type: application/json
```

---

# 10. Response Format

Successful responses should return JSON.

Example

```json
{
  "id": 1001,
  "status": "SUCCESS",
  "message": "Order created successfully"
}
```

---

# 11. Standard Response Envelope

Where practical, use a consistent response structure.

Example

```json
{
  "success": true,
  "data": {},
  "message": "Operation completed successfully",
  "timestamp": "2026-07-29T12:30:15Z"
}
```

For paginated responses:

```json
{
  "success": true,
  "data": [],
  "page": 1,
  "pageSize": 50,
  "totalRecords": 250,
  "totalPages": 5
}
```

---

# 12. Error Response Format

All errors should follow a consistent structure.

Example

```json
{
  "success": false,
  "errorCode": "WM-4001",
  "message": "Invalid broker account.",
  "details": [
    "Broker account does not exist."
  ],
  "timestamp": "2026-07-29T12:35:10Z",
  "path": "/api/v1/holdings"
}
```

Avoid exposing internal implementation details or stack traces.

---

# 13. Validation

Validate all input at the API boundary.

Use Jakarta Validation annotations where applicable.

Example validations:

* Required fields
* String length
* Numeric ranges
* Enum values
* Date ranges

Business validation belongs in the application layer.

---

# 14. Pagination

Large collections must support pagination.

Query parameters:

```text
?page=1&pageSize=50
```

Optional:

```text
&sortBy=symbol
&sortDirection=asc
```

---

# 15. Filtering

Support filtering through query parameters.

Examples

```text
GET /api/v1/trades?symbol=INFY

GET /api/v1/orders?status=OPEN

GET /api/v1/holdings?broker=ZERODHA
```

---

# 16. Sorting

Support sorting using query parameters.

Example

```text
?sortBy=tradeDate

?sortDirection=desc
```

---

# 17. Date and Time

Use ISO-8601 format.

Example

```text
2026-07-29T14:30:00Z
```

Always store timestamps in UTC.

Convert to local time only for presentation.

---

# 18. Idempotency

PUT and DELETE operations should be idempotent.

For critical POST operations (such as broker synchronization), consider supporting an `Idempotency-Key` header to prevent duplicate processing.

---

# 19. Security

All APIs must:

* Require authentication where appropriate
* Validate authorization
* Use HTTPS
* Never expose secrets
* Validate user permissions

Sensitive information must never appear in responses.

---

# 20. Authentication

Broker authentication should use OAuth where supported.

Internal APIs may use JWT or session-based authentication depending on deployment requirements.

Tokens should never be logged.

---

# 21. Rate Limiting

Public APIs should support rate limiting.

Example response

```http
HTTP 429 Too Many Requests
```

Include retry information where appropriate.

---

# 22. Logging

Log:

* Request ID
* Processing time
* Endpoint
* HTTP status
* Error code (if applicable)

Do not log:

* Passwords
* API keys
* Access tokens
* Refresh tokens
* Personal sensitive information

---

# 23. API Documentation

All REST APIs must be documented using OpenAPI.

Documentation should include:

* Endpoint description
* Request body
* Response body
* Validation rules
* HTTP status codes
* Example requests
* Example responses

---

# 24. DTO Usage

Expose DTOs only.

Never expose:

* JPA entities
* Internal domain models
* Third-party SDK models

Use dedicated mappers between layers.

---

# 25. Content Types

Supported request type:

```text
application/json
```

Supported response type:

```text
application/json
```

File downloads may use appropriate MIME types (e.g., `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` for Excel).

---

# 26. API Deprecation

Deprecated APIs should:

* Be documented
* Remain functional during the deprecation period
* Include a deprecation notice where possible
* Be removed only in the next major API version

---

# 27. API Testing

Every endpoint should have:

* Unit tests
* Integration tests
* Validation tests
* Error handling tests
* Security tests

---

# 28. Performance

Avoid:

* N+1 database queries
* Excessive payload sizes
* Unnecessary nested objects

Support pagination for large datasets.

---

# 29. API Design Checklist

Before publishing an API, verify:

* Resource naming follows conventions.
* HTTP method is appropriate.
* Correct status codes are returned.
* Validation is implemented.
* Errors follow the standard format.
* Pagination is supported where needed.
* OpenAPI documentation is complete.
* Security requirements are satisfied.
* Tests are implemented.

---

# 30. Future Considerations

The API architecture should remain compatible with future additions such as:

* GraphQL
* gRPC
* WebSocket notifications
* Event-driven integrations
* Additional broker adapters

---

# 31. References

For additional guidance, refer to:

* [ARCHITECTURE.md](./ARCHITECTURE.md)
* [CODING_STANDARDS.md](./CODING_STANDARDS.md)
* [NAMING_CONVENTIONS.md](./NAMING_CONVENTIONS.md)
* [SECURITY.md](./SECURITY.md)
* [TESTING_GUIDE.md](./TESTING_GUIDE.md)
* [DEVELOPMENT_GUIDELINES.md](./DEVELOPMENT_GUIDELINES.md)

These documents together define the standards for designing, implementing, documenting, and maintaining APIs in the Wealth Manager platform.
