# Modelo de Dados — Meu Portal MEI (MVP)

## 1. Convenções

- Chaves primárias: UUID (`id`).
- Toda entidade de negócio possui `mei_id` (isolamento).
- Timestamps: `created_at`, `updated_at` (timestamptz).
- Soft-delete opcional: `deleted_at` (decisão pendente).
- Moeda: `numeric(12,2)` para valores monetários.
- Enums: preferencialmente tipos PostgreSQL ou tabelas de domínio.

## 2. Entidades principais

### users

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| id              | UUID PK        |                                    |
| email           | VARCHAR UNIQUE |                                    |
| password_hash   | VARCHAR        | bcrypt/argon2                      |
| name            | VARCHAR        | Nome do responsável                |
| active          | BOOLEAN        |                                    |
| created_at      | TIMESTAMPTZ    |                                    |
| updated_at      | TIMESTAMPTZ    |                                    |

### meis

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| id              | UUID PK        |                                    |
| owner_user_id   | UUID FK → users| Conta dona (1:1 no MVP)            |
| legal_name      | VARCHAR        | Nome / razão social                |
| trade_name      | VARCHAR        | Nome fantasia (opcional)           |
| cnpj            | VARCHAR(18)    | Formatado ou só dígitos            |
| email           | VARCHAR        | Contato comercial                  |
| phone           | VARCHAR        |                                    |
| address_street  | VARCHAR        |                                    |
| address_number  | VARCHAR        |                                    |
| address_city    | VARCHAR        |                                    |
| address_state   | CHAR(2)        |                                    |
| address_zip     | VARCHAR        |                                    |
| created_at      | TIMESTAMPTZ    |                                    |
| updated_at      | TIMESTAMPTZ    |                                    |

> No MVP: relação 1:1 entre `users` e `meis`. Modelo já preparado para futuro multi-usuário.

### plans

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| code            | VARCHAR PK     | Ex.: FREE, PRO                     |
| name            | VARCHAR        |                                    |
| description     | TEXT           |                                    |
| active          | BOOLEAN        |                                    |

### plan_limits

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| id              | UUID PK        |                                    |
| plan_code       | VARCHAR FK     |                                    |
| resource        | VARCHAR        | Ex.: QUOTES_PER_MONTH              |
| limit_value     | INTEGER        | NULL = ilimitado                   |

### subscriptions (preparação para plano pago)

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| id              | UUID PK        |                                    |
| mei_id          | UUID FK        |                                    |
| plan_code       | VARCHAR FK     |                                    |
| status          | VARCHAR        | ACTIVE, CANCELED, …                |
| started_at      | TIMESTAMPTZ    |                                    |
| ends_at         | TIMESTAMPTZ    | NULL = vigente                     |

> Cobrança real fica fora do MVP; esta tabela modela o plano vigente.

### quotes (orçamentos)

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| id              | UUID PK        |                                    |
| mei_id          | UUID FK        |                                    |
| number          | VARCHAR        | Sequencial por MEI (ORC-AAAA-NNNN) |
| status          | VARCHAR        | DRAFT, SENT, APPROVED, …           |
| client_name     | VARCHAR        |                                    |
| client_email    | VARCHAR        |                                    |
| client_phone    | VARCHAR        |                                    |
| client_document | VARCHAR        | CPF/CNPJ do cliente (opcional)     |
| valid_until     | DATE           |                                    |
| notes           | TEXT           |                                    |
| total_amount    | NUMERIC(12,2)  |                                    |
| created_at      | TIMESTAMPTZ    |                                    |
| updated_at      | TIMESTAMPTZ    |                                    |

### quote_items

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| id              | UUID PK        |                                    |
| quote_id        | UUID FK        |                                    |
| description     | VARCHAR        |                                    |
| quantity        | NUMERIC(12,3)  |                                    |
| unit_price      | NUMERIC(12,2)  |                                    |
| total_price     | NUMERIC(12,2)  |                                    |
| sort_order      | INT            |                                    |

### receipts (recibos)

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| id              | UUID PK        |                                    |
| mei_id          | UUID FK        |                                    |
| number          | VARCHAR        | REC-AAAA-NNNN                      |
| payer_name      | VARCHAR        |                                    |
| payer_document  | VARCHAR        |                                    |
| description     | TEXT           |                                    |
| amount          | NUMERIC(12,2)  |                                    |
| payment_method  | VARCHAR        | Texto livre                        |
| issued_at       | DATE           |                                    |
| created_at      | TIMESTAMPTZ    |                                    |

### financial_entries

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| id              | UUID PK        |                                    |
| mei_id          | UUID FK        |                                    |
| type            | VARCHAR        | REVENUE, EXPENSE                   |
| category        | VARCHAR        |                                    |
| amount          | NUMERIC(12,2)  | Sempre positivo; sinal pelo type   |
| entry_date      | DATE           | Competência                        |
| payment_date    | DATE           | Opcional                           |
| description     | TEXT           |                                    |
| quote_id        | UUID FK NULL   | Rastreabilidade                    |
| receipt_id      | UUID FK NULL   | Rastreabilidade                    |
| created_at      | TIMESTAMPTZ    |                                    |
| updated_at      | TIMESTAMPTZ    |                                    |
| deleted_at      | TIMESTAMPTZ    | Soft-delete (se adotado)           |

### document_sequences

| Coluna          | Tipo           | Descrição                          |
|-----------------|----------------|------------------------------------|
| mei_id          | UUID           |                                    |
| doc_type        | VARCHAR        | QUOTE, RECEIPT                     |
| year            | INT            |                                    |
| last_number     | INT            |                                    |
| PRIMARY KEY (mei_id, doc_type, year) |                |

## 3. Índices relevantes

- `quotes (mei_id, created_at)`
- `receipts (mei_id, issued_at)`
- `financial_entries (mei_id, entry_date, type)`
- `users (email)` único
- `meis (owner_user_id)` único no MVP

## 4. Relacionamentos (resumo)

```
users 1 ── 1 meis
meis 1 ── * quotes 1 ── * quote_items
meis 1 ── * receipts
meis 1 ── * financial_entries
meis 1 ── * subscriptions
plans 1 ── * plan_limits
quotes 0..1 ── * financial_entries
receipts 0..1 ── * financial_entries
```

## 5. Notas

- Flyway: scripts versionados em `src/main/resources/db/migration` (padrão Spring).
- Não há tabela de “preço calculado salvo” no modelo mínimo; pode ser adicionada se a decisão de catálogo for positiva.
