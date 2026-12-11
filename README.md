# Book Worm E-Commerce Platform

> Production-grade RESTful E-Commerce and E-Bookstore platform backend built with **Spring Boot 3.4.1**, **Java 21 Virtual Threads**, **PostgreSQL 16**, and **Flyway**.

For full comprehensive architecture, diagrams, and API contracts, please refer to [`DOCUMENTATION.md`](DOCUMENTATION.md) and [`book_worm_e_commerce_openapi_spec.md`](book_worm_e_commerce_openapi_spec.md).

---

## Tech Stack Summary

- **Java Version:** OpenJDK 21 (LTS) with Virtual Threads enabled
- **Framework:** Spring Boot 3.4.1 (Web, Security, Data JPA, Validation)
- **Database:** PostgreSQL 16 Alpine
- **Database Migration:** Flyway 10.20.1
- **Security & Tokens:** Spring Security 6.4 + JJWT 0.12.6 (Stateless JWT HS256)
- **Object Mapping:** MapStruct 1.6.3 + Lombok 1.18.36
- **API Documentation:** SpringDoc OpenAPI / Swagger UI 2.7.0 (OpenAPI 3.0.3)
- **Connection Pool:** HikariCP 5.1.0
- **Build Tool:** Apache Maven 3.9.9
- **Testing:** JUnit 5, Mockito, AssertJ, Testcontainers PostgreSQL 1.20.4

---

## Quick Start

### 1. Start PostgreSQL
```bash
docker compose up -d
```

### 2. Build & Test
```bash
mvn clean test
```

### 3. Run Application
```bash
mvn spring-boot:run
```

- API Base Path: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON Spec: `http://localhost:8080/v3/api-docs`
