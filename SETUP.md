# Guia Completo — Como Rodar o Projeto AWS Cert Manager

## Pré-requisitos

| Ferramenta | Versão Mínima | Verificar |
|------------|---------------|-----------|
| Java (JDK) | 21 | `java -version` |
| Maven | 3.6+ | `mvn -version` |
| Node.js | 20+ | `node -v` |
| npm | 9+ | `npm -v` |
| Docker | 24+ | `docker -v` |
| Docker Compose | 2.0+ | `docker compose version` |
| Git | 2.30+ | `git -v` |

---

## Opção 1 — Rodar Tudo com Docker (Recomendado)

A forma mais rápida de subir o projeto completo. Não precisa de Java, Maven ou Node instalados.

### 1. Clonar o repositório

```bash
git clone https://github.com/rogeriofontes/poc-dv.git
cd poc-dv
git checkout develop
```

### 2. Subir toda a stack

```bash
docker-compose up -d --build
```

Isso sobe 4 serviços:

| Serviço | URL | Descrição |
|---------|-----|-----------|
| **Backend** | http://localhost:8080 | API REST Spring Boot |
| **Frontend** | http://localhost:3000 | Dashboard Next.js |
| **PostgreSQL** | localhost:5432 | Banco de dados |
| **pgAdmin** | http://localhost:5050 | Interface gráfica do banco |

### 3. Verificar se tudo está rodando

```bash
# Ver status dos containers
docker-compose ps

# Testar backend (health check)
curl http://localhost:8080/actuator/health

# Resposta esperada:
# {"status":"UP"}

# Testar se o frontend está acessível
curl -s -o /dev/null -w "%{http_code}" http://localhost:3000
# Resposta esperada: 200
```

### 4. Acessar as interfaces

- **Swagger UI** (testar API): http://localhost:8080/swagger-ui.html
- **Frontend** (dashboard): http://localhost:3000
- **pgAdmin** (banco): http://localhost:5050
  - Email: `admin@certmanager.com`
  - Senha: `admin123`
  - O servidor PostgreSQL já vem pré-configurado

### 5. Parar tudo

```bash
# Parar sem remover dados
docker-compose down

# Parar e remover volumes (apaga dados do banco)
docker-compose down -v
```

---

## Opção 2 — Desenvolvimento Local (Sem Docker para Backend/Frontend)

Ideal para desenvolvimento, com hot-reload e debug.

### 1. Clonar o repositório

```bash
git clone https://github.com/rogeriofontes/poc-dv.git
cd poc-dv
git checkout develop
```

### 2. Subir o banco de dados (Docker)

```bash
docker-compose up -d postgres pgadmin
```

Aguarde o banco ficar healthy:

```bash
docker-compose ps
# certmanager-postgres deve mostrar (healthy)
```

### 3. Build do backend

```bash
# Compilar todos os módulos (sem rodar testes)
mvn clean install -DskipTests

# Ou compilar com testes (requer Docker para Testcontainers)
mvn clean install
```

### 4. Rodar o backend

```bash
mvn spring-boot:run -pl cert-app
```

O backend vai:
- Conectar no PostgreSQL (localhost:5432)
- Executar as migrations do Flyway automaticamente
- Criar schemas: `employees`, `squads`, `certifications`, `study_plans`, `vouchers`
- Fazer seed de 12 certificações AWS reais
- Iniciar na porta **8080**

Verifique:
```bash
curl http://localhost:8080/actuator/health
# {"status":"UP"}
```

### 5. Rodar o frontend (outro terminal)

```bash
cd frontend
npm install
npm run dev
```

O frontend vai iniciar na porta **3000** com hot-reload.

### 6. Verificar tudo

| URL | O que acessar |
|-----|---------------|
| http://localhost:8080/swagger-ui.html | Swagger UI — documentação interativa da API |
| http://localhost:8080/actuator/health | Health check do backend |
| http://localhost:3000 | Dashboard — página principal |
| http://localhost:3000/employees | Gestão de colaboradores |
| http://localhost:3000/certifications | Gestão de certificações |
| http://localhost:3000/expirations | Alertas de expiração |
| http://localhost:3000/squads | Visão por squad |
| http://localhost:5050 | pgAdmin — interface do banco |

---

## Opção 3 — Build e Run do JAR diretamente

### 1. Subir o banco

```bash
docker-compose up -d postgres
```

### 2. Build do JAR

```bash
mvn clean package -DskipTests
```

O JAR é gerado em: `cert-app/target/cert-app-0.1.0-SNAPSHOT.jar`

### 3. Rodar o JAR

```bash
java -jar cert-app/target/cert-app-0.1.0-SNAPSHOT.jar
```

Com variáveis de ambiente customizadas:

```bash
DB_HOST=localhost \
DB_PORT=5432 \
DB_NAME=certmanager \
DB_USERNAME=certmanager \
DB_PASSWORD=certmanager123 \
java -jar cert-app/target/cert-app-0.1.0-SNAPSHOT.jar
```

---

## Rodar Testes

### Testes unitários + integração (72 testes)

```bash
# Requer Docker rodando (Testcontainers sobe PostgreSQL automaticamente)
mvn clean test
```

Resultado esperado:
```
[INFO] Tests run: 72, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Apenas testes de um módulo

```bash
# Testes de certificações
mvn test -pl cert-certifications

# Testes de vouchers
mvn test -pl cert-vouchers

# Testes de squads
mvn test -pl cert-squads

# Testes de integração (cert-app)
mvn test -pl cert-app
```

### Frontend lint

```bash
cd frontend
npm run lint
```

---

## Estrutura do Projeto

```
poc-dv/
├── cert-shared/              # Shared Kernel — BaseEntity, enums, exceptions
├── cert-employees/           # Módulo Employees — CRUD de colaboradores
├── cert-squads/              # Módulo Squads — times e membros
├── cert-certifications/      # Módulo Certifications — catálogo + registros
├── cert-study-plans/         # Módulo Study Plans — planos e metas
├── cert-vouchers/            # Módulo Vouchers — gestão de vouchers
├── cert-app/                 # App Runner — Spring Boot main, config, Flyway
│   └── src/main/resources/
│       ├── application.yml           # Configuração Spring Boot
│       └── db/migration/             # Flyway migrations (V1-V7)
├── frontend/                 # Next.js 16 — Dashboard, 5 páginas
│   ├── src/app/              # App Router pages
│   ├── src/components/       # Componentes reutilizáveis
│   └── src/lib/api.ts        # Client HTTP para backend
├── infra/
│   ├── pgadmin/              # Config pré-conectada do pgAdmin
│   └── terraform/            # Infraestrutura AWS ECS Fargate
├── .github/workflows/        # GitHub Actions CI/CD
├── Dockerfile                # Backend Docker (multi-stage)
├── docker-compose.yml        # Orquestração local
├── CONTRIBUTING.md           # Gitflow e convenções
└── pom.xml                   # Maven parent POM
```

---

## Variáveis de Ambiente

| Variável | Default | Descrição |
|----------|---------|-----------|
| `DB_HOST` | `localhost` | Host do PostgreSQL |
| `DB_PORT` | `5432` | Porta do PostgreSQL |
| `DB_NAME` | `certmanager` | Nome do banco |
| `DB_USERNAME` | `certmanager` | Usuário do banco |
| `DB_PASSWORD` | `certmanager123` | Senha do banco |
| `SERVER_PORT` | `8080` | Porta do backend |
| `SPRING_PROFILES_ACTIVE` | — | Profile Spring (docker, prod) |
| `NEXT_PUBLIC_API_URL` | `http://localhost:8080` | URL da API para o frontend |

---

## API — Endpoints Principais

### Employees

```bash
# Listar colaboradores
curl http://localhost:8080/api/v1/employees

# Criar colaborador
curl -X POST http://localhost:8080/api/v1/employees \
  -H "Content-Type: application/json" \
  -d '{
    "name": "João Silva",
    "email": "joao@empresa.com",
    "department": "Engineering",
    "position": "Senior Developer"
  }'
```

### Squads

```bash
# Listar squads
curl http://localhost:8080/api/v1/squads

# Criar squad
curl -X POST http://localhost:8080/api/v1/squads \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Cloud Team",
    "description": "Time de cloud e infraestrutura"
  }'
```

### Certifications

```bash
# Listar catálogo de certificações AWS
curl http://localhost:8080/api/v1/certifications

# Registrar certificação de um colaborador
curl -X POST http://localhost:8080/api/v1/employee-certifications \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": 1,
    "certificationId": 1,
    "obtainedDate": "2025-01-15",
    "expirationDate": "2028-01-15",
    "credentialId": "AWS-SAA-123456"
  }'

# Ver certificações expirando nos próximos 90 dias
curl "http://localhost:8080/api/v1/employee-certifications/expiring?days=90"
```

### Vouchers

```bash
# Listar vouchers
curl http://localhost:8080/api/v1/vouchers

# Criar voucher
curl -X POST http://localhost:8080/api/v1/vouchers \
  -H "Content-Type: application/json" \
  -d '{
    "code": "AWS-VOUCHER-2025-001",
    "certificationId": 1,
    "expirationDate": "2025-12-31",
    "costType": "FULL",
    "costValue": 300.00
  }'
```

### Study Plans

```bash
# Listar planos de estudo
curl http://localhost:8080/api/v1/study-plans

# Criar plano de estudo
curl -X POST http://localhost:8080/api/v1/study-plans \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": 1,
    "certificationId": 1,
    "title": "Preparação SAA-C03",
    "startDate": "2025-06-01",
    "targetDate": "2025-09-01"
  }'
```

---

## Troubleshooting

### Porta 5432 já em uso

```bash
# Verificar o que está usando a porta
sudo lsof -i :5432

# Matar o processo ou mudar a porta no docker-compose.yml
```

### Porta 8080 já em uso

```bash
# Rodar o backend em outra porta
SERVER_PORT=8081 mvn spring-boot:run -pl cert-app
```

### Docker build muito lento

```bash
# Limpar cache do Docker
docker system prune -a

# Rebuild sem cache
docker-compose build --no-cache
```

### Testes falhando por falta de Docker

Os testes de integração usam **Testcontainers**, que precisa de Docker rodando.

```bash
# Verificar se Docker está rodando
docker info

# Se não estiver, iniciar
sudo systemctl start docker
```

### Frontend não conecta no backend

Verifique se o backend está rodando em `localhost:8080`:

```bash
curl http://localhost:8080/actuator/health
```

Se estiver em outra porta/host, configure:

```bash
NEXT_PUBLIC_API_URL=http://localhost:8081 npm run dev
```

### Flyway migration error

Se o banco já existir com dados inconsistentes:

```bash
# Remover volume do PostgreSQL e recriar
docker-compose down -v
docker-compose up -d postgres
# Aguardar e rodar o backend novamente
```

---

## Gitflow — Fluxo de Trabalho

```bash
# Criar feature
git checkout develop
git pull origin develop
git checkout -b feature/minha-feature

# Desenvolver, commitar (Conventional Commits)
git commit -m "feat: descrição da mudança"

# Push e abrir PR para develop
git push origin feature/minha-feature
```

Para mais detalhes, veja [CONTRIBUTING.md](./CONTRIBUTING.md).
