# Meu Portal MEI

Portal web SaaS para Microempreendedores Individuais (MEIs): precificação, orçamentos, recibos e controle financeiro simples.

## Stack

| Camada | Tecnologia |
|--------|------------|
| Frontend | Vue 3 + TypeScript + Vite + Pinia + Vue Router |
| Backend | Java 21 + Spring Boot 3 + Spring Security + JPA + Flyway |
| Banco | PostgreSQL 16 |
| PDF | OpenPDF |
| Infra local | Docker Compose |

## Módulos do MVP

- Autenticação (cadastro, login, JWT)
- Perfil MEI
- Planos e limites configuráveis
- Calculadora de preços (margem e markup)
- Orçamentos + PDF
- Recibos + PDF
- Financeiro (receitas/despesas, resumo, YTD)
- Dashboard com indicadores reais

## Subir o ambiente local

```bash
cp .env.example .env
# Edite JWT_SECRET e POSTGRES_PASSWORD

docker compose up --build
```

| Serviço | URL |
|---------|-----|
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080/api/v1 |
| Health | http://localhost:8080/actuator/health |

## Fluxo rápido de validação

1. Cadastrar usuário em `/register`
2. Login
3. Editar perfil MEI
4. Calcular preço em `/calculadora`
5. Criar orçamento e baixar PDF
6. Emitir recibo e baixar PDF
7. Lançar receita/despesa e ver resumo no dashboard

## Documentação

- [Visão](docs/product/vision.md)
- [Requisitos](docs/product/requirements.md)
- [Regras de negócio](docs/product/business-rules.md)
- [Contrato REST](docs/api/rest-contract.md)
- [Critérios de aceite](docs/backlog/acceptance-criteria.md)

## Segurança

- Senhas com BCrypt
- Isolamento por `mei_id`
- Limites de plano aplicados no backend
- Segredos apenas via variáveis de ambiente
