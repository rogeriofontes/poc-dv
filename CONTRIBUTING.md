# Guia de Contribuição — AWS Cert Manager

## Gitflow Workflow

Este projeto segue o modelo **Gitflow** para gerenciamento de branches.

### Branches Principais

| Branch | Propósito | Deploy |
|--------|-----------|--------|
| `main` | Código em produção, sempre estável | **Produção** (AWS ECS Fargate) |
| `develop` | Branch de integração para próximo release | **Staging** (opcional) |

### Branches de Suporte

| Tipo | Prefixo | Base | Merge para | Exemplo |
|------|---------|------|------------|---------|
| Feature | `feature/` | `develop` | `develop` | `feature/dashboard-filters` |
| Release | `release/` | `develop` | `main` + `develop` | `release/1.2.0` |
| Hotfix | `hotfix/` | `main` | `main` + `develop` | `hotfix/fix-cert-expiration` |
| Bugfix | `bugfix/` | `develop` | `develop` | `bugfix/wrong-date-format` |

### Fluxo Visual

```
main:     ─────●──────────────────●──────────●──────
                \                / \          /
release:         \         ────●   \        /
                  \       /         \      /
develop:  ─────────●────●────●──────●────●────●─────
                    \       /              \
feature:             ●────●                ●────●
```

## Workflow Detalhado

### 1. Nova Feature

```bash
# Criar branch a partir de develop
git checkout develop
git pull origin develop
git checkout -b feature/nome-da-feature

# Desenvolver, commitar...
git add .
git commit -m "feat: descrição da mudança"

# Push e abrir PR para develop
git push origin feature/nome-da-feature
# Abrir PR: feature/nome-da-feature → develop
```

### 2. Release

```bash
# Criar branch de release a partir de develop
git checkout develop
git pull origin develop
git checkout -b release/1.0.0

# Ajustes finais (bump version, changelog)
git commit -m "chore: bump version to 1.0.0"

# Push e abrir PR para main
git push origin release/1.0.0
# Abrir PR: release/1.0.0 → main

# Após merge em main, criar tag
git checkout main
git pull origin main
git tag -a v1.0.0 -m "Release 1.0.0"
git push origin v1.0.0

# Merge de volta para develop
git checkout develop
git merge main
git push origin develop
```

### 3. Hotfix

```bash
# Criar branch a partir de main
git checkout main
git pull origin main
git checkout -b hotfix/descricao-do-fix

# Corrigir o bug
git commit -m "fix: descrição do fix"

# Push e abrir PR para main
git push origin hotfix/descricao-do-fix
# Abrir PR: hotfix/descricao-do-fix → main

# Após merge em main, criar tag patch
git tag -a v1.0.1 -m "Hotfix 1.0.1"
git push origin v1.0.1

# Merge de volta para develop
git checkout develop
git merge main
git push origin develop
```

## Convenção de Commits

Seguimos [Conventional Commits](https://www.conventionalcommits.org/):

| Prefixo | Uso |
|---------|-----|
| `feat:` | Nova funcionalidade |
| `fix:` | Correção de bug |
| `docs:` | Documentação |
| `style:` | Formatação (sem mudança de lógica) |
| `refactor:` | Refatoração de código |
| `test:` | Adição ou correção de testes |
| `chore:` | Tarefas de manutenção (deps, CI, config) |
| `perf:` | Melhoria de performance |
| `ci:` | Mudanças em CI/CD |

### Exemplos

```
feat: adicionar filtro por período no dashboard
fix: corrigir cálculo de expiração de certificação
docs: atualizar README com instruções de deploy
test: adicionar testes de integração para vouchers
chore: atualizar dependências do Spring Boot
ci: adicionar job de lint no pipeline
```

### Escopo (opcional)

```
feat(employees): adicionar campo de departamento
fix(vouchers): corrigir cálculo de custo parcial
test(certifications): adicionar teste de expiração
```

## Convenção de Branches

### Formato

```
tipo/descricao-curta-em-kebab-case
```

### Exemplos

```
feature/employee-import-csv
feature/dashboard-export-pdf
bugfix/wrong-expiration-calculation
hotfix/fix-login-redirect
release/1.2.0
```

## Pull Requests

### Regras

1. **Features e bugfixes** → PR para `develop`
2. **Releases** → PR para `main` (e depois sync para `develop`)
3. **Hotfixes** → PR para `main` (e depois sync para `develop`)
4. Todo PR requer **pelo menos 1 review aprovado**
5. CI deve passar antes do merge
6. Usar **Squash and Merge** para features
7. Usar **Merge Commit** para releases e hotfixes

### Checklist do PR

- [ ] Código segue as convenções do projeto
- [ ] Testes adicionados/atualizados
- [ ] Documentação atualizada (se aplicável)
- [ ] CI passando
- [ ] Branch atualizada com a base (`develop` ou `main`)

## Versionamento

Seguimos [Semantic Versioning](https://semver.org/):

```
MAJOR.MINOR.PATCH
```

| Tipo | Quando incrementar |
|------|-------------------|
| **MAJOR** | Mudanças incompatíveis na API |
| **MINOR** | Nova funcionalidade compatível |
| **PATCH** | Correção de bugs |

### Tags

```bash
# Release
git tag -a v1.0.0 -m "Release 1.0.0"

# Hotfix
git tag -a v1.0.1 -m "Hotfix: fix cert expiration"
```

## Code Review

### O que verificar

1. **Funcionalidade**: o código faz o que deveria?
2. **Testes**: há testes adequados?
3. **Performance**: há impacto de performance?
4. **Segurança**: não expõe dados sensíveis?
5. **Legibilidade**: o código é claro e bem organizado?
6. **DDD**: respeita as fronteiras dos bounded contexts?

## Setup Local

```bash
# Clonar e configurar
git clone https://github.com/rogeriofontes/poc-dv.git
cd poc-dv
git checkout develop

# Subir toda a stack
docker-compose up -d --build

# Ou apenas banco + dev local
docker-compose up -d postgres pgadmin
mvn spring-boot:run -pl cert-app
cd frontend && npm install && npm run dev
```
