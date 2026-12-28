# Visão de Arquitetura — Meu Portal MEI (MVP)

## 1. Estilo arquitetural

Arquitetura em camadas com separação clara entre:

- **Frontend** (SPA): Vue 3 + TypeScript.
- **Backend** (API REST): Java 21 + Spring Boot.
- **Banco de dados**: PostgreSQL, versionado com Flyway.

Comunicação exclusiva via API REST (JSON). O frontend não acessa o banco diretamente.

## 2. Diagrama lógico (alto nível)

```
┌─────────────────┐       HTTPS/JSON        ┌──────────────────────────┐
│  Vue 3 + TS     │ ───────────────────────► │  Spring Boot (API REST)  │
│  (SPA)          │ ◄─────────────────────── │  Java 21                 │
└─────────────────┘                          │                          │
                                             │  - Auth (JWT)            │
                                             │  - Domain services       │
                                             │  - PDF generation        │
                                             │  - Plan/limit enforcement│
                                             └────────────┬─────────────┘
                                                          │
                                                          ▼
                                               ┌──────────────────────┐
                                               │  PostgreSQL          │
                                               │  + Flyway migrations │
                                               └──────────────────────┘
```

## 3. Componentes principais do backend

| Componente              | Responsabilidade                                      |
|-------------------------|-------------------------------------------------------|
| Auth module             | Cadastro, login, refresh/recovery de senha, JWT       |
| MEI / Profile module    | Dados do MEI da conta                                 |
| Pricing calculator      | Cálculo margem/markup                                 |
| Quote (Orçamento)       | CRUD + geração PDF + numeração                        |
| Receipt (Recibo)        | CRUD + geração PDF + numeração                        |
| Finance module          | Lançamentos, categorias, consolidação de faturamento  |
| Plan / Limits module    | Consulta de plano e enforcement de limites            |
| PDF service             | Geração de documentos (biblioteca a definir)          |

## 4. Multi-tenancy

- Modelo **shared database, shared schema** com isolamento por `mei_id` (ou `account_id`).
- Toda entidade de negócio possui `mei_id`.
- Filtros obrigatórios em repositórios/queries (e idealmente em camada de segurança / aspect).
- Nunca confiar apenas no frontend para filtrar dados.

## 5. Autenticação e autorização

- JWT (access token de curta duração + refresh token opcional).
- Claims mínimas: `sub` (user_id), `mei_id`, `plan_code`.
- Autorização: o recurso solicitado deve pertencer ao `mei_id` do token.
- Planos: verificação de limite antes de operações de escrita sensíveis.

## 6. Geração de PDF

- Serviço dedicado no backend.
- Templates com dados do MEI + documento.
- Alternativas técnicas (decisão em ADRs): OpenPDF, Flying Saucer, OpenHTMLToPDF, ou similar.

## 7. Frontend

- Vue 3 + Composition API + TypeScript.
- Roteamento (Vue Router).
- Estado global mínimo (Pinia recomendado).
- Cliente HTTP (Axios ou fetch wrapper) com interceptor de token.
- Páginas principais: Login/Cadastro, Dashboard, Calculadora, Orçamentos, Recibos, Financeiro, Perfil, Planos.

## 8. Infraestrutura (visão)

- Ambiente de desenvolvimento local com Docker Compose (PostgreSQL).
- Produção: a definir (container + managed PostgreSQL).
- Segredos via variáveis de ambiente.
- Backup de banco: responsabilidade de infraestrutura.

## 9. Princípios

- API first / contract-oriented.
- Validações de negócio no backend.
- Idempotência onde fizer sentido (ex.: regeneração de PDF).
- Código e schema versionados (Git + Flyway).
- Sem lógica de negócio no frontend além de UX.

## 10. Fora do MVP de arquitetura

- Event-driven / mensageria.
- Microserviços.
- CQRS completo.
- Cache distribuído (Redis) — avaliar apenas se necessário.
- CDN de assets estáticos (pode ser adicionado depois).
