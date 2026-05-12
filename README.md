# AWS Cert Manager — Sistema de Gestão de Certificações AWS

API REST construída com **Spring Boot 3**, **Java 21**, **PostgreSQL 16**, **Flyway**, **Swagger/OpenAPI 3** seguindo arquitetura de **Monólito Modular com DDD**.

## Stack

| Tecnologia | Versão |
|------------|--------|
| Java | 21 (LTS) |
| Spring Boot | 3.3.3 |
| PostgreSQL | 16 |
| Flyway | 10.x |
| MapStruct | 1.5.5 |
| SpringDoc OpenAPI | 2.6.0 |
| Docker Compose | 3.9 |
| Lombok | latest |

## Estrutura de Módulos (DDD)

```
aws-cert-manager/
├── cert-shared/           # Shared Kernel (BaseEntity, DTOs, Exceptions)
├── cert-employees/        # Bounded Context: Employees
├── cert-squads/           # Bounded Context: Squads
├── cert-certifications/   # Bounded Context: Certifications + Evidence
├── cert-study-plans/      # Bounded Context: Study Plans + Goals
├── cert-vouchers/         # Bounded Context: Vouchers
└── cert-app/              # Application Runner + Flyway + Config
```

## Quick Start

### 1. Subir PostgreSQL + pgAdmin

```bash
docker-compose up -d
```

- **PostgreSQL**: `localhost:5432` (user: `certmanager`, password: `certmanager123`)
- **pgAdmin**: http://localhost:5050 (user: `admin@certmanager.com`, password: `admin123`)

### 2. Build e Run

```bash
./mvnw clean install -DskipTests
./mvnw spring-boot:run -pl cert-app
```

### 3. Acessar Swagger

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs

## Entidades DDD

| Entidade | Tipo DDD | Schema |
|----------|---------|--------|
| `Employee` | Aggregate Root | `employees` |
| `Squad` | Aggregate Root | `squads` |
| `SquadMembership` | Entity (child) | `squads` |
| `Certification` | Aggregate Root | `certifications` |
| `EmployeeCertification` | Aggregate Root | `certifications` |
| `CertificationEvidence` | Entity (child) | `certifications` |
| `StudyPlan` | Aggregate Root | `study_plans` |
| `StudyGoal` | Entity (child) | `study_plans` |
| `Voucher` | Aggregate Root | `vouchers` |

## API Endpoints

| Módulo | Base Path | Operações |
|--------|-----------|-----------|
| Employees | `/api/v1/employees` | CRUD + activate/deactivate |
| Squads | `/api/v1/squads` | CRUD + add/remove members |
| Certifications | `/api/v1/certifications` | CRUD catálogo AWS |
| Employee Certs | `/api/v1/employee-certifications` | Register + evidences + expiring |
| Study Plans | `/api/v1/study-plans` | CRUD + goals + progress + lifecycle |
| Vouchers | `/api/v1/vouchers` | CRUD + assign + use + release |
