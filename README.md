# HealthDekho Insurance API

Spring Boot service for customer accounts, insurance products, policy registration, recommendations, and premium schedules. The React client is in [`../frontHealth/`](../frontHealth/).

This guide describes the DTO and entity classes and the endpoint flow from the supplied API contract. Controllers and repositories were not inspected, so the paths below reflect that contract; Java DTO fields are taken from the source records and may differ from its examples.

## API conventions

- Base URL: `http://localhost:8080`
- JSON requests and responses; dates use `YYYY-MM-DD`.
- Protected requests use `Authorization: Bearer <token>`.
- Custom errors generally return `{ "message": "..." }`.
- Money is represented by `BigDecimal` in the API and stored with two decimal places.

## Flows

1. **Browse:** `GET /api/products` is public and returns active catalog items.
2. **Create an account:** `POST /api/customers` accepts `SignUpReq`. A valid date of birth must be in the past.
3. **Sign in:** `POST /api/auth/login` accepts `LoginReq` and returns `AuthRes`. Store the token and send it as a bearer token on protected routes.
4. **Review policies:** `GET /api/dashboard/policies` returns the authenticated customer's policies; `GET /api/dashboard/available-products` returns products not already registered by that customer.
5. **Get recommendations:** `POST /api/recommendations` accepts optional preferences and returns recommendation items. `GET /api/recommendations/history` returns saved items.
6. **Register a policy:** obtain the profile with `GET /api/customers/me`, then send `POST /api/policies/register` with a product ID, optional start date, and optional recommendation item ID. The response includes the created policy number, dates, premium totals, status, and generated installment count.

## Request and response DTOs

All records serialize to JSON using the field names shown here. Validation annotations are noted where present.

| DTO | Fields |
| --- | --- |
| `SignUpReq` | `email` (required, email); `password` (must equal the configured common password); `customerName` (required); `dateOfBirth` (required, past date); `phoneNumber` (required) |
| `LoginReq` | `email` (required, email); `password` (required) |
| `AuthRes` | `token`; `customerId`; `customerName`; `email` |
| `UpdateReq` | `email`; `customerName`; `dateOfBirth`; `phoneNumber`; `address` |
| `CustomerRes` | `customerId`; `customerName`; `email`; `dateOfBirth`; `phoneNumber` |
| `ProductRes` | `productId`; `productCode`; `policyName`; `policyType`; `policyTermYears`; `premiumFrequency`; `premiumAmount`; `sumInsured` |
| `PolicyResponse` | `policyId`; `policyNumber`; `policyName`; `policyType`; `policyTermYears`; `policyStartDate`; `policyMaturityDate`; `premiumFrequency`; `premiumAmount`; `sumInsured`; `totalPremiumPayable`; `policyStatus` |
| `RecommendationReq` | `dateOfBirth`; `insuranceGoals`; `preferredTermYears`; `preferredPolicyType` |
| `RecommendationRes` | `recommendationId`; `productId`; `productCode`; `policyName`; `policyType`; `policyTermYears`; `sumInsured`; `premiumFrequency`; `premiumAmount`; `recommendationReason`; `suitabilityDescription` |
| `AiProductSuggestion` | `productCode`; `recommendationReason`; `suitabilityDescription` |
| `PolicyRegistrationReq` | `productId` (required); `policyStartDate`; `recommendationItemId` |
| `PolicyRegistrationRes` | `policyId`; `policyNumber`; `customerName`; `dateOfBirth`; `phoneNumber`; `policyType`; `policyName`; `policyTermYears`; `policyStartDate`; `policyMaturityDate`; `premiumFrequency`; `premiumAmount`; `sumInsured`; `totalPremiumPayable`; `policyStatus`; `totalInstallmentsGenerated`; `message` |

`PremiumFrequency` values are `MONTHLY`, `QUARTERLY`, `HALF_YEARLY`, and `YEARLY`. Policy status values are `ACTIVE`, `LAPSED`, and `MATURED`.

### Differences from the supplied API examples

The DTOs define the response shape; the illustrative guide uses some different aliases. In particular, catalog and recommendation products expose `policyTermYears` (not `termMonths`); dashboard policies expose `policyStartDate`, `policyMaturityDate`, and `policyStatus` (not `startDate`, `maturityDate`, and `status`); customer fields use `customerName` and `phoneNumber`. The current frontend follows the DTO names while retaining the supplied endpoint paths.

## Persistence model

Tables below are the names declared by the JPA entities. IDs are identity-generated `Long` values. The ER model captures the mapped entity relationships:

```text
Customer 1 ─── * CustomerPolicy * ─── 1 InsuranceProduct
Customer 1 ─── * PolicyRecommendation * ─── 1 InsuranceProduct
CustomerPolicy 1 ─── * PremiumInstallment 1 ─── * PremiumPayment
Customer 1 ─── * InsuranceClaim * ─── 1 CustomerPolicy
```

| Table | Main data and constraints |
| --- | --- |
| `customers` | Name, email (unique), date of birth, password hash, phone, optional address, creation timestamp |
| `insurance_products` | Unique product code, name/type, term in years, frequency, premium and coverage (`NUMERIC(15,2)`), entry-age bounds, active flag |
| `customer_policies` | Unique policy number; customer and product foreign keys; start/maturity dates; term, frequency, premium, coverage, total payable and status. Unique `(customer_id, product_id)` prevents duplicate ownership of a product. |
| `premium_installments` | Policy foreign key; installment number, due and grace dates, premium, penalty, paid amount and status. Unique `(policy_id, installment_number)`. |
| `premium_payments` | Installment foreign key; receipt, payment date, premium and penalty paid, method, unique optional transaction reference, creation timestamp |
| `policy_recommendations` | Customer and product foreign keys; goal, calculated age, rationale, suitability, model name and creation timestamp |
| `insurance_claims` | Customer and policy foreign keys; claim details, documents and compliance states, AI assessment summary, status and decision fields |

Money fields use `BigDecimal` with precision 15 and scale 2. Business dates use `LocalDate`; audit timestamps use `LocalDateTime`. Entity enums are persisted as strings. `CustomerPolicy` cascades persistence and deletion to its installments; payments and recommendations also have mapped parent relationships.

Recommendation rows directly reference a product and customer; there is no separate recommendation-request entity in this model. Claim assessment and decision fields are stored on `insurance_claims`; the model does not define separate assessment or decision entities.

## Authentication and password handling

`JwtUtil` creates a JWT with an `HS256` header and an email subject (`sub`) plus expiration (`exp`). It signs `base64url(header).base64url(payload)` using HMAC-SHA256 and the configured `app.jwt.secret`; expiration comes from `app.jwt.expiration-ms`, defaulting to 86,400,000 ms (24 hours). `JwtFilter` reads `Authorization: Bearer ...`, validates the signature and expiry through `JwtUtil`, then places the email in Spring Security's authentication context. A missing or invalid token does not establish authentication.

JWT payloads are base64url-encoded, not encrypted; do not put secrets or sensitive personal data in them. The code constructs and parses JWT JSON with string operations, so it assumes the current fixed claim layout.

`SecurityConfig` uses Spring Security's BCrypt encoder. The common password is configured as `app.auth.common-password` (`password123` in this project). Seeded customer hashes are synchronized to that configured password at startup; new signups are stored as BCrypt hashes of the same value. Signup requests must submit that shared password, and login authenticates it against the customer's stored hash. The `PasswordHasher` PBKDF2 helper is not used by this authentication flow.

## Scope notes

The database schema is treated as externally managed: `spring.jpa.hibernate.ddl-auto` defaults to `validate`, so Hibernate validates mappings without creating or altering tables. DTOs and entities describe customer, catalog, registration, recommendations, payments, and claims. Premium payment request/response DTOs and separate claim assessment/decision entities are not present in the source set.
