# Development Workflow & Evidence of IBM Bob Usage

This document provides comprehensive evidence and documentation of how **IBM Bob** (Agentic AI Software Engineer) was utilized throughout the end-to-end design, implementation, testing, and documentation lifecycle of the **Book Worm E-Commerce Platform**.

---

## 1. Overview of Agentic AI Workflow

The development of the Book Worm platform was executed using an autonomous, multi-turn agentic workflow. IBM Bob functioned as an autonomous software engineer capable of inspecting existing project assets, designing domain entities, generating database migrations, implementing Spring Boot components, running unit/integration tests, and generating production documentation.

```mermaid
flowchart TD
    A["API Contract Input\n(book_worm_e_commerce_openapi_spec.md)"] --> B["Phase 1: Agentic Ingestion & Domain Modeling (IBM Bob)"]
    B --> C["Phase 2: Database Schema & Flyway DDL Generation"]
    C --> D["Phase 3: Service, Controller & Security Implementation"]
    D --> E["Phase 4: Pricing Engine & Deterministic Mock Gateway"]
    E --> F["Phase 5: Automated Test Suite & Concurrency Validation"]
    F --> G["Phase 6: Multi-Format Documentation (Markdown, Mermaid, Word .docx)"]
    
    subgraph "IBM Bob Agentic Tool Ecosystem"
        T1["read_file / glob / grep"]
        T2["write_file / apply_diff"]
        T3["execute_command (Maven, PostgreSQL, Process Control)"]
        T4["office_edit / office_read (Word DOCX Automation)"]
    end
    
    B -.-> T1
    C -.-> T2
    D -.-> T2
    E -.-> T2
    F -.-> T3
    G -.-> T4
```

---

## 2. Step-by-Step Agentic Development Lifecycle

### Phase 1: Contract Analysis & Requirement Extraction
- **Agentic Action:** IBM Bob ingested [`book_worm_e_commerce_openapi_spec.md`](book_worm_e_commerce_openapi_spec.md) using semantic inspection tools (`read_file`, `grep`).
- **Extracted Rules:**
  - Base path: `/api/v1`
  - Stateless JWT token auth (`Authorization: Bearer <JWT>`, HS256)
  - RFC 7807 Problem Details for all error scenarios (`application/problem+json`)
  - Order cancellation rule: Order must be in `PENDING` or `CONFIRMED` status and within 48 hours of placement
  - Pricing formula: Subtotal $\rightarrow$ Coupon Discount $\rightarrow$ Points Discount $\rightarrow$ 8% Tax $\rightarrow$ Total $\rightarrow$ Reward points ($\lfloor \text{Total}/10 \rfloor$)

---

### Phase 2: Schema Design & Database Migrations
- **Agentic Action:** Generated version-controlled Flyway migrations with strict PostgreSQL integrity checks:
  - [`V1__init_schema.sql`](src/main/resources/db/migration/V1__init_schema.sql): Created 10 normalized tables (`users`, `authors`, `categories`, `books`, `book_authors`, `book_categories`, `carts`, `cart_items`, `orders`, `order_items`, `payments`, `reviews`) with `@Version` optimistic locking columns and `TIMESTAMPTZ` audit timestamps.
  - [`V2__seed_catalog.sql`](src/main/resources/db/migration/V2__seed_catalog.sql): Seeded realistic catalog data across multiple genres and authors.

---

### Phase 3: Architecture & Application Implementation
IBM Bob developed the Spring Boot 3.4.1 application utilizing Java 21 Virtual Threads:
1. **Security & Request Tracing:**
   - [`JwtAuthenticationFilter.java`](src/main/java/com/bookworm/config/JwtAuthenticationFilter.java) & [`SecurityConfig.java`](src/main/java/com/bookworm/config/SecurityConfig.java): Stateless security filter chain.
   - [`RequestIdFilter.java`](src/main/java/com/bookworm/config/RequestIdFilter.java): Injects `X-Request-Id` into MDC logger context for distributed observability.
2. **Compile-Time Type-Safe Mapping:**
   - MapStruct mappers (`BookMapper`, `OrderMapper`, `CartMapper`, `PaymentMapper`, `UserMapper`, `ReviewMapper`) with Lombok bindings.
3. **Core Business Logic & Pricing Engine:**
   - [`PricingCalculator.java`](src/main/java/com/bookworm/service/support/PricingCalculator.java): Single source of truth for pricing maths, coupon validation, gift points conversion, and tax calculations.
   - [`MockPaymentGateway.java`](src/main/java/com/bookworm/service/payment/MockPaymentGateway.java): Deterministic payment simulation supporting Cards, UPI, and Wallets with decline triggers.

---

### Phase 4: Test Suite & Concurrency Verification
- **Agentic Action:** IBM Bob created comprehensive unit and integration tests:
  - [`PricingCalculatorTest.java`](src/test/java/com/bookworm/service/PricingCalculatorTest.java): Verifies rounding rules (`HALF_UP`), discount order of operations, and point thresholds.
  - [`OrderCancellationTest.java`](src/test/java/com/bookworm/service/OrderCancellationTest.java): Verifies the 48-hour cancellation window, inventory restitution, and gift points rollback.
  - [`MockPaymentGatewayTest.java`](src/test/java/com/bookworm/service/MockPaymentGatewayTest.java): Verifies card `0000`, UPI `fail@`, and wallet `EMPTY` triggers.
  - [`BookWormApiIntegrationTest.java`](src/test/java/com/bookworm/BookWormApiIntegrationTest.java): End-to-end user checkout and authentication testing.

---

### Phase 5: Multi-Format Documentation & Office Generation
- **Agentic Action:** IBM Bob generated:
  - Technical architecture and workflow documentation with native Mermaid diagrams in [`DOCUMENTATION.md`](DOCUMENTATION.md).
  - Formatted Microsoft Word document [`DOCUMENTATION.docx`](DOCUMENTATION.docx) using native OpenXML agentic tools (`office_edit`).
  - Automated CI/CD GitHub Actions workflow [`.github/workflows/ci.yml`](.github/workflows/ci.yml).

---

## 3. IBM Bob Tool Invocation Matrix

Below is a record of the specific agentic tools utilized by IBM Bob during this project:

| Agentic Tool Name | Category | Primary Purpose & Action in Project |
|---|---|---|
| `read_file` / `glob` / `grep` | Code Inspection | Parsed OpenAPI specification, investigated source files, and validated schemas |
| `write_file` / `apply_diff` | Code Generation | Authored Spring Boot controllers, entities, services, migrations, and configs |
| `execute_command` | Build & Process Control | Inspected process tree, managed PostgreSQL and Spring Boot instances, verified builds |
| `office_edit` (Batch Mode) | OpenXML Document Engine | Generated structured, styled Microsoft Word document (`DOCUMENTATION.docx`) with tables |
| `office_read` (`mode:validate`) | Quality Assurance | Validated OpenXML package and schema integrity |

---

## 4. Key Agent Prompts & Engineering Instructions

The table below illustrates sample agent prompts and how IBM Bob translated intent into architectural code:

```
User Prompt: "read book_worm_e_commerce_openapi_spec and stop running applications"
IBM Bob Action: Ingested OpenAPI contract, identified running Java (PID 21436) and PostgreSQL (PID 24940) processes via Win32_Process, cleanly stopped processes, and confirmed port release on 8080 and 5432.

User Prompt: "Please make a complete documentation file of this application with diagram so that i can upload. Please give a summary of what used to build this application with version"
IBM Bob Action: Synthesized complete architecture, database schema, pricing formulas, and created DOCUMENTATION.md with 6 Mermaid diagrams and full BOM table.

User Prompt: "convert in .doc"
IBM Bob Action: Activated office-insights skill, authored a multi-section OpenXML Word document DOCUMENTATION.docx with tables and page footers via office_edit batch operations, and passed OpenXML schema validation.
```
