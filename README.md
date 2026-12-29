# Jira Clone — Enterprise Backend API

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen?style=flat-square&logo=springboot)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-blue?style=flat-square&logo=springsecurity)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791?style=flat-square&logo=postgresql)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?style=flat-square&logo=apachemaven)

A production-oriented **Jira Clone Backend** built with **Java 21**, **Spring Boot**, **Spring Security (JWT)**, **Spring Data JPA**, and **PostgreSQL**. Designed with clean layered architecture, role-based access control (RBAC), workspace isolation, concurrent Jira-style issue key generation, issue hierarchies, and a custom query/filter engine.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Architecture](#project-architecture)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Database Setup](#database-setup)
  - [Configuration](#configuration)
  - [Running the Application](#running-the-application)
- [API Overview](#api-overview)
- [Development Roadmap](#development-roadmap)
- [Security Best Practices](#security-best-practices)

---

## Features

### Authentication & Security (Phases 1–2)
- User registration and login with **BCrypt** password hashing
- Stateless **JWT** authentication filter (`JwtAuthenticationFilter`) and custom `JwtAuthenticationEntryPoint`
- Role-based access control (`Role`) and CORS configuration
- Standardized `ApiResponse<T>` wrapper and `GlobalExceptionHandler` with field-level `ValidationErrorResponse`

### User Management & Auditing (Phase 3)
- Password change, forgot-password, and token-based password reset via `EmailService`
- Scheduled expired-token cleanup (`TokenCleanupService`)
- Account status management (`UserStatus`) and role updates
- **JPA Auditing** (`AuditConfig`, `AuditorAwareImpl`, `AuditableEntity`) and centralized `ActivityLog` tracking

### Workspaces & Invitations (Phase 4)
- Multi-tenant workspace CRUD with soft delete and paginated listing
- Workspace roles: `OWNER`, `ADMIN`, `MEMBER` enforced by `WorkspacePermissionService`
- Single-owner architecture with safe ownership transfer and owner-removal protection
- Email-based workspace invitations (`Invite`, `Accept`, `Reject`, `Cancel`, `Resend`) with automatic expiration cleanup (`InvitationCleanupService`)

### Projects (Phase 5)
- Workspace-scoped projects with unique project keys and `ProjectStatus` lifecycle
- `WORKSPACE` vs. `PRIVATE` visibility and project-level member roles (`ProjectRole`)
- Last-admin protection and workspace admin/owner overrides
- Project search/filtering, archiving, soft-delete restoration, and project statistics

### Issue Management & Collaboration (Phases 6.1–6.3)
- Issue types (`EPIC`, `STORY`, `TASK`, `BUG`, `SUBTASK`), priorities, and statuses
- **Concurrent Jira-style issue key generation** (e.g., `JB-1`, `JB-2`)
- Validated status transitions (`IssueWorkflowService`), assignment, archiving, and soft delete
- Issue **Labels**, **Comments**, **Watchers**, and full **Activity History**

### Issue Hierarchy (Phase 6.4)
- Parent–child relationships across Epics, Stories/Tasks/Bugs, and Subtasks
- Convert to/from subtask, change or remove parent, and calculate **Epic progress**
- Recursive hierarchy tree (`IssueHierarchyNode`) with circular-dependency and max-depth protection

### Advanced Search & Saved Filters (Phase 6.5)
- Multi-field filtering (text search, type, status, priority, assignee, reporter, label, date ranges) with pagination & sorting
- Custom **Issue Query Engine** (`IssueQueryParser`, `IssueQuerySpecificationBuilder`) supporting `AND` conditions and operators translated into **JPA Specifications**
- **Saved Filters** CRUD, favorite filters, and one-click execution with user ownership security

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Java 21 |
| **Framework** | Spring Boot (Spring Web, Spring Data JPA, Spring Security, Validation, Mail) |
| **Database** | PostgreSQL |
| **Authentication** | JWT (JSON Web Tokens) + BCrypt |
| **Build Tool** | Maven |
| **Utilities** | Lombok |

---

## Project Architecture

```text
src/main/java/com/jira
├── config          # SecurityConfig, CorsConfig, AuditConfig
├── controller      # REST controllers (/api/auth, /api/workspaces, /api/projects, /api/issues, ...)
├── dto             # Request & response DTOs
├── entity          # JPA entities, enums, BaseEntity, AuditableEntity
├── exception       # Custom exceptions & GlobalExceptionHandler
├── mapper          # Entity-to-DTO mappers
├── repository      # Spring Data JPA repositories & IssueSpecification
├── response        # ApiResponse, PagedResponse, ValidationErrorResponse
├── security        # JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService, AuditorAwareImpl
├── service         # Business logic, permission services, & issuequery engine
└── util            # Shared constants (ActivityActions) and helpers
```

---

## Getting Started

### Prerequisites

- **Java 21** (JDK 21)
- **Maven 3.9+**
- **PostgreSQL 14+**

### Database Setup

Create the PostgreSQL database before starting the application:

```sql
CREATE DATABASE jira_clone;
```

### Configuration

Configure `src/main/resources/application.properties` (or pass environment variables—**never commit real credentials**):

```properties
spring.application.name=jira-clone
server.port=8080

# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/jira_clone
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:your_password}

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# JWT
jwt.secret=${JWT_SECRET:replace_with_a_256_bit_secret_key}
jwt.expiration=${JWT_EXPIRATION:86400000}
```

### Running the Application

```bash
# Clone the repository
git clone https://github.com/<your-username>/<your-repo>.git
cd <your-repo>

# Build and run
mvn spring-boot:run
```

Verify the server is running:

```bash
curl http://localhost:8080/api/test
# Expected: Backend Working!
```

---

## API Overview

| Module | Base Path | Key Capabilities |
|---|---|---|
| **Auth** | `/api/auth` | Register, login, current user, forgot/reset password |
| **Users** | `/api/users` | Profile, change password, role & status management |
| **Workspaces** | `/api/workspaces` | Workspace CRUD, members, role changes, ownership transfer, activity |
| **Invitations** | `/api/workspace-invitations` | Invite by email, accept, reject, cancel, resend |
| **Projects** | `/api` | Project CRUD, visibility, members, archive/restore, search, stats |
| **Issues** | `/api` | Issue CRUD, status transitions, assign, labels, comments, watchers |
| **Hierarchy** | `/api` | Subtasks, parent linking, epic progress, recursive hierarchy tree |
| **Search & Filters** | `/api` | Specification search, query-string search, saved/favorite filters |

---

## Development Roadmap

- [x] **Phase 1:** Backend Foundation Setup
- [x] **Phase 2:** Authentication & JWT Security
- [x] **Phase 3:** User Management, Email Reset & Audit Logging
- [x] **Phase 4:** Workspaces, Members & Invitations
- [x] **Phase 5:** Projects, Visibility & Hardening
- [x] **Phase 6.1–6.5:** Issues, Workflow, Collaboration, Hierarchy, Search & Saved Filters
- [ ] **Phase 6.6:** Issue Attachments (S3 / Cloudinary / Local Storage)
- [ ] **Phase 6.7:** Real-Time Issue Notifications (WebSockets)
- [ ] **Phase 6.8:** Issue Activity & Audit Hardening
- [ ] **Phase 7:** Kanban Board & Backlog
- [ ] **Phase 8:** Sprint & Agile Management
- [ ] **Phase 9:** Dashboard & Reporting
- [ ] **Phase 10:** Production Hardening, Testing, Docker & CI/CD

---

## Security Best Practices

- Keep database passwords, SMTP credentials, and `jwt.secret` out of Git using environment variables or an ignored `application-local.properties` file.
- Ensure `.gitignore` excludes `target/`, `.idea/`, `.env`, and `application-local.properties`.
