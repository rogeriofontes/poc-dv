# AWS Cert Manager — Sistema de Gestão de Certificações AWS

API REST construída com **Spring Boot 3**, **Java 21**, **PostgreSQL 16**, **Flyway**, **Swagger/OpenAPI 3** seguindo arquitetura de **Monólito Modular com DDD**.

## Stack

| Tecnologia | Versão |
|------------|--------|
| Java | 21 (LTS) |
| Spring Boot | 3.3.3 |
| PostgreSQL | 16 |
| Next.js | 16 |
| Flyway | 10.x |
| MapStruct | 1.5.5 |
| SpringDoc OpenAPI | 2.6.0 |
| Docker Compose | 3.9 |
| Terraform | >= 1.5 |

## Estrutura de Módulos (DDD)

```
aws-cert-manager/
├── cert-shared/           # Shared Kernel (BaseEntity, DTOs, Exceptions)
├── cert-employees/        # Bounded Context: Employees
├── cert-squads/           # Bounded Context: Squads
├── cert-certifications/   # Bounded Context: Certifications + Evidence
├── cert-study-plans/      # Bounded Context: Study Plans + Goals
├── cert-vouchers/         # Bounded Context: Vouchers
├── cert-app/              # Application Runner + Flyway + Config
├── frontend/              # Next.js 16 Frontend
├── infra/terraform/       # AWS ECS Fargate Infrastructure (Terraform)
└── .github/workflows/     # CI/CD Pipelines
```

## Quick Start (Local com Docker)

### 1. Subir toda a stack

```bash
docker-compose up -d --build
```

| Serviço | URL | Credenciais |
|---------|-----|-------------|
| Backend API | http://localhost:8080 | — |
| Frontend | http://localhost:3000 | — |
| Swagger UI | http://localhost:8080/swagger-ui.html | — |
| PostgreSQL | localhost:5432 | `certmanager` / `certmanager123` |
| pgAdmin | http://localhost:5050 | `admin@certmanager.com` / `admin123` |

### 2. Subir apenas banco + pgAdmin (dev local)

```bash
docker-compose up -d postgres pgadmin
```

### 3. Build e Run (sem Docker)

```bash
mvn clean install -DskipTests
mvn spring-boot:run -pl cert-app

# Frontend (outro terminal)
cd frontend && npm install && npm run dev
```

## Docker

### Dockerfile Backend (multi-stage)

- **Build stage**: Eclipse Temurin JDK 21 + Maven → compila o JAR
- **Runtime stage**: Eclipse Temurin JRE 21 Alpine → imagem mínima (~200MB)
- Health check via `/actuator/health`
- Roda como usuário não-root

### Dockerfile Frontend (multi-stage)

- **Build stage**: Node 20 → `npm run build` com output `standalone`
- **Runtime stage**: Node 20 Alpine → `node server.js`
- Health check via `/`

### Build manual das imagens

```bash
# Backend
docker build -t aws-cert-manager-backend .

# Frontend
docker build -t aws-cert-manager-frontend ./frontend
```

## CI/CD (GitHub Actions)

### CI Pipeline (`.github/workflows/ci.yml`)

Triggers: Push para `main`/`develop`, PRs para `main`.

| Job | Descrição |
|-----|-----------|
| `backend-test` | Maven build + testes com PostgreSQL (service container) |
| `frontend-build` | `npm ci` + lint + build |
| `docker-build` | Build das imagens Docker (cache via GitHub Actions) |

### CD Pipeline (`.github/workflows/deploy.yml`)

Trigger: Push para `main` (exceto docs).

| Step | Descrição |
|------|-----------|
| AWS Credentials | OIDC via `aws-actions/configure-aws-credentials` |
| ECR Login | Push para Amazon ECR |
| Build & Push | Imagens backend + frontend taggeadas com SHA + latest |
| Deploy Backend | Atualiza task definition + deploy no ECS Fargate |
| Deploy Frontend | Atualiza task definition + deploy no ECS Fargate |

**Secrets necessários no GitHub:**

| Secret | Descrição |
|--------|-----------|
| `AWS_ROLE_ARN` | ARN do IAM Role para OIDC (GitHub → AWS) |
| `API_URL` | URL pública da API (ex: `http://alb-dns.amazonaws.com`) |

## Infraestrutura AWS (Terraform)

### Arquitetura

```
Internet → ALB (80/443)
             ├── /api/*        → ECS Fargate (Backend, port 8080)
             └── /*            → ECS Fargate (Frontend, port 3000)

ECS Tasks → RDS PostgreSQL 16 (private subnet)
```

### Recursos provisionados

| Recurso | Descrição |
|---------|-----------|
| VPC | 2 subnets públicas + 2 privadas, NAT Gateway |
| ECR | 2 repositórios (backend + frontend) com lifecycle policy |
| ECS Cluster | Fargate com Container Insights |
| ECS Services | Backend (512 CPU, 1024 MiB) + Frontend (256 CPU, 512 MiB) |
| ALB | Application Load Balancer com path-based routing |
| RDS | PostgreSQL 16, gp3, encrypted, 20GB |
| CloudWatch | Log groups com 30 dias de retenção |
| IAM | Task execution role + task role (least privilege) |

### Deploy da infraestrutura

```bash
cd infra/terraform

# Copiar e editar variáveis
cp terraform.tfvars.example terraform.tfvars
# Editar terraform.tfvars com seus valores

# Inicializar (criar bucket S3 e tabela DynamoDB antes)
terraform init

# Planejar
terraform plan

# Aplicar
terraform apply
```

### Pré-requisitos AWS

1. **S3 Bucket** para Terraform state: `certmanager-terraform-state`
2. **DynamoDB Table** para state locking: `certmanager-terraform-locks`
3. **IAM Role** com OIDC para GitHub Actions (federated identity)

```bash
# Criar bucket para state
aws s3api create-bucket --bucket certmanager-terraform-state --region us-east-1

# Criar tabela DynamoDB para lock
aws dynamodb create-table \
  --table-name certmanager-terraform-locks \
  --attribute-definitions AttributeName=LockID,AttributeType=S \
  --key-schema AttributeName=LockID,KeyType=HASH \
  --billing-mode PAY_PER_REQUEST
```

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

## Testes

```bash
# Rodar todos os testes (72 testes: 40 unitários + 32 integração)
mvn clean test

# Testes usam Testcontainers (PostgreSQL 16 em Docker)
```
