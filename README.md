# Book Worm E-Commerce Platform

[![Built with IBM Bob](https://img.shields.io/badge/Built%20With-IBM%20Bob%20Agentic%20AI-0062FF?style=for-the-badge&logo=ibm)](DEVELOPMENT_WITH_IBM_BOB.md)
[![Java 21](https://img.shields.io/badge/Java-21%20LTS%20(Virtual%20Threads)-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](pom.xml)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](pom.xml)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16%20Alpine-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](docker-compose.yml)

> Production-grade RESTful E-Commerce and E-Bookstore platform backend designed and implemented using **IBM Bob** (Agentic AI Software Engineer), **Spring Boot 3.4.1**, **Java 21 Virtual Threads**, **PostgreSQL 16**, and **Flyway**.

---

## 🤖 Agentic AI & Video Presentation

- 📖 **[Evidence of IBM Bob Agentic Development](DEVELOPMENT_WITH_IBM_BOB.md):** Detailed breakdown of agentic prompts, tool invocation matrices, schema generation, and code authoring workflows.
- 🎥 **[3-Minute Video Explanation Script & Storyboard](VIDEO_EXPLANATION_SCRIPT.md):** Complete video recording guide with timed narration, visual cues, and feature demonstrations.
- 📄 **[Full Technical Architecture Documentation](DOCUMENTATION.md)** / **[Microsoft Word Format](DOCUMENTATION.docx)**: In-depth architecture, Mermaid ER diagrams, sequence flows, and REST API contracts.

---

## Tech Stack Summary

- **Agentic Engineering:** IBM Bob Autonomous Software Engineer
- **Java Version:** OpenJDK 21 (LTS) with Virtual Threads enabled (`spring.threads.virtual.enabled: true`)
- **Framework:** Spring Boot 3.4.1 (Web, Security, Data JPA, Validation)
- **Database:** PostgreSQL 16 Alpine
- **Database Migration:** Flyway 10.20.1
- **Security & Tokens:** Spring Security 6.4 + JJWT 0.12.6 (Stateless JWT HS256)
- **Object Mapping:** MapStruct 1.6.3 + Lombok 1.18.36
- **API Documentation:** SpringDoc OpenAPI / Swagger UI 2.7.0 (OpenAPI 3.0.3)
- **Connection Pool:** HikariCP 5.1.0
- **Build Tool:** Apache Maven 3.9.9
- **CI/CD:** GitHub Actions (`.github/workflows/ci.yml`)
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

- **API Base Path:** `http://localhost:8080/api/v1`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON Spec:** `http://localhost:8080/v3/api-docs`
