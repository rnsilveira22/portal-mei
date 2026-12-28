# Meu Portal MEI

Portal web SaaS para Microempreendedores Individuais (MEIs): precificação, orçamentos, recibos e controle financeiro simples.

## Stack

| Camada | Tecnologia |
|--------|------------|
| Frontend | Vue 3 + TypeScript + Vite + Pinia + Vue Router |
| Backend | Java 21 + Spring Boot 3 + Spring Security + JPA + Flyway |
| Banco | PostgreSQL 16 |
| Infra local | Docker Compose |

## Estrutura do monorepositório

```
portal-mei/
├── backend/          # API Spring Boot
├── frontend/         # SPA Vue 3
├── docs/             # Documentação de produto e arquitetura
├── .github/workflows/
├── docker-compose.yml
└── .env.example
```

## Pré-requisitos

- Docker e Docker Compose
- (Opcional para dev local sem container) JDK 21, Maven 3.9+, Node 20+

## Subir o ambiente local

```bash
cp .env.example .env
# Edite .env e altere JWT_SECRET e POSTGRES_PASSWORD

docker compose up --build
```

Serviços:

| Serviço | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080/api/v1 |
| Health | http://localhost:8080/actuator/health |
| Swagger (quando habilitado) | http://localhost:8080/swagger-ui.html |

## Desenvolvimento sem Docker (backend)

```bash
# Suba apenas o Postgres
docker compose up -d db

cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

## Desenvolvimento sem Docker (frontend)

```bash
cd frontend
npm install
npm run dev
```

## Documentação

- [Visão do produto](docs/product/vision.md)
- [Requisitos](docs/product/requirements.md)
- [Regras de negócio](docs/product/business-rules.md)
- [Arquitetura](docs/architecture/overview.md)
- [Modelo de dados](docs/architecture/data-model.md)
- [Contrato REST](docs/api/rest-contract.md)
- [Critérios de aceite](docs/backlog/acceptance-criteria.md)

## Segurança

- Nunca commite `.env` ou segredos.
- Senhas com hash (BCrypt).
- Isolamento de dados por `mei_id` em todas as entidades de negócio.

## Status do MVP

Incremento 1 em andamento: autenticação, perfil MEI, planos e isolamento multi-tenant.
