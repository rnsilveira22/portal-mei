# Estratégia de Testes — Meu Portal MEI (MVP)

## 1. Objetivos

- Garantir correção das regras de negócio críticas (preço, limites, isolamento, consolidado financeiro).
- Prevenir regressões em autenticação e multi-tenancy.
- Manter feedback rápido no desenvolvimento.

## 2. Pirâmide de testes

| Camada            | Responsabilidade                                      | Ferramentas sugeridas              |
|-------------------|-------------------------------------------------------|------------------------------------|
| Unitário          | Cálculos (margem/markup), validadores, services puros | JUnit 5, AssertJ (backend); Vitest (frontend) |
| Integração        | Repositórios, Flyway, enforcement de limites, JWT     | Spring Boot Test + Testcontainers (PostgreSQL) |
| API / Contrato    | Fluxos HTTP ponta a ponta da API                      | MockMvc ou RestAssured             |
| UI (smoke)        | Fluxos principais no browser                          | Playwright ou Cypress (poucos testes) |

No MVP priorizar **unitário + integração/API**. UI automatizada apenas nos fluxos felizes críticos, se o tempo permitir.

## 3. Escopos obrigatórios no MVP

### 3.1 Autenticação e autorização
- Cadastro, login, recovery.
- Acesso a recurso sem token → 401.
- Acesso a recurso de outro MEI → 404.

### 3.2 Isolamento multi-tenant
- Suite dedicada criando dois MEIs e tentando cross-access em quotes, receipts e financial_entries.

### 3.3 Calculadora
- Casos de margem e markup (incluindo bordas e erros).

### 3.4 Planos e limites
- Atingir limite e verificar bloqueio + ausência de persistência.

### 3.5 Documentos
- Numeração sequencial sem colisão (teste concorrente desejável).
- Geração de PDF retorna content-type adequado e conteúdo mínimo (smoke).

### 3.6 Financeiro
- Consolidado de faturamento/despesas/lucro por período.

## 4. Dados de teste

- Usar Testcontainers com PostgreSQL real para integração.
- Seeds mínimos por teste (não depender de estado global).
- Evitar dados de produção em qualquer ambiente de teste.

## 5. Qualidade de testes

- Nomes descritivos (Given/When/Then ou should_…).  
- Um assert principal por teste quando possível.  
- Não testar o framework; testar o comportamento da aplicação.  
- Cobertura como indicador, não como meta cega — foco em caminhos de negócio.

## 6. CI

- Todo PR deve executar testes unitários e de integração do backend.
- Frontend: lint + unit tests.
- Bloquear merge em caso de falha (quando CI estiver configurado).

## 7. O que não fazer no MVP

- Não inventar evidências de execução de testes.
- Não prometer cobertura de 100%.
- Não automatizar todos os fluxos de UI antes da estabilização das telas.

## 8. Definição de pronto (DoD) relacionada a testes

Uma história só é “pronta” quando:
1. Critérios de aceite atendidos.
2. Testes automatizados dos caminhos críticos da história existem e passam.
3. Isolamento multi-tenant não foi regredido.
