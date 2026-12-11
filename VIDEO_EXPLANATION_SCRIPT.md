# 3-Minute Video Presentation Script & Storyboard

> **Topic:** Developing the Book Worm E-Commerce Platform using IBM Bob Agentic AI  
> **Target Duration:** ~3 Minutes (180 Seconds)  
> **Presenter:** Project Developer / Engineer  

---

## Storyboard & Timing Breakdown

| Timecode | Segment / Scene | Visual Display on Screen | Voiceover Script / Talking Points |
|---|---|---|---|
| **0:00 – 0:30** | **1. Introduction & Overview** | • Title slide: *Book Worm E-Commerce Backend*<br>• Show `README.md` and repository structure.<br>• Highlight "Built with IBM Bob Agentic AI". | *"Hello! In this video, I will demonstrate how we designed and developed the Book Worm e-commerce platform using IBM Bob, an autonomous agentic AI software engineer. Book Worm is a production-grade RESTful bookstore backend built with Spring Boot 3.4.1, Java 21 Virtual Threads, and PostgreSQL 16."* |
| **0:30 – 1:15** | **2. Contract Ingestion & Architecture Design** | • Display `book_worm_e_commerce_openapi_spec.md`.<br>• Show IBM Bob analyzing endpoints and generating Flyway `V1__init_schema.sql`.<br>• Show Mermaid architecture diagram from `DOCUMENTATION.md`. | *"Our workflow began with an OpenAPI 3.0.3 contract. Instead of manually writing boilerplate, we tasked IBM Bob to ingest the specification. Using its semantic code analysis tools, Bob modeled the domain into 10 normalized relational entities, created Flyway DDL migration scripts with PostgreSQL check constraints, and established a stateless JWT security architecture with request tracing."* |
| **1:15 – 2:00** | **3. Core Logic & Pricing Engine with Agentic Tools** | • Open `PricingCalculator.java` and `MockPaymentGateway.java`.<br>• Highlight order math: coupons (`WELCOME10`, `BOOKWORM20`), points, 8% tax.<br>• Show atomic checkout and inventory checks. | *"Next, IBM Bob implemented the business logic and pricing engine. Bob authored a unified PricingCalculator that computes discounts, gift point redemptions, and 8% tax using BigDecimal with HALF_UP rounding. Bob also integrated a deterministic Mock Payment Gateway supporting Cards, UPI, and Wallets with automated decline triggers, and enforced our 48-hour order cancellation policy with stock restitution."* |
| **2:00 – 2:35** | **4. Verification, Testing & Tool Execution** | • Terminal view: running `mvn clean test`.<br>• Show green test results: `PricingCalculatorTest`, `OrderCancellationTest`, `MockPaymentGatewayTest`.<br>• Show `.github/workflows/ci.yml`. | *"To guarantee reliability, IBM Bob autonomously authored and ran comprehensive test suites, validating edge cases such as stock exhaustion, coupon validation, and cancellation time-windows. Bob also configured our automated GitHub Actions CI pipeline running Java 21 and containerized PostgreSQL."* |
| **2:35 – 3:00** | **5. Documentation & Conclusion** | • Show generated `DOCUMENTATION.md` and Word document `DOCUMENTATION.docx`.<br>• Swagger UI running on `http://localhost:8080/swagger-ui.html`.<br>• Closing slide with repository link. | *"Finally, Bob used its native OpenXML agentic tools to produce both interactive Markdown documentation with Mermaid diagrams and a fully formatted Word document. Using IBM Bob accelerated our development cycle from days to hours while ensuring strict architectural discipline and code quality. Thank you!"* |

---

## Key Talking Points Checklist for Recording

- [x] Mention **IBM Bob** explicitly as the agentic driver of the workflow.
- [x] Reference the **OpenAPI 3.0.3 contract** as the source of truth.
- [x] Highlight **Java 21 Virtual Threads** and **Spring Boot 3.4.1**.
- [x] Explain the **Pricing Engine** and **Deterministic Mock Payment Gateway**.
- [x] Show the **test execution** and **GitHub Actions CI**.
- [x] Show the generated **documentation artifacts** (`DOCUMENTATION.md` and `DOCUMENTATION.docx`).
