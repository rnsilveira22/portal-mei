# Contrato REST — Meu Portal MEI (MVP)

Documento de contrato da API REST do backend.  
Base path sugerido: `/api/v1`  
Formato: JSON (`Content-Type: application/json`)  
Autenticação: `Authorization: Bearer <access_token>` nos endpoints protegidos.

Códigos de erro de negócio devem usar corpo padronizado, por exemplo:

```json
{
  "code": "PLAN_LIMIT_REACHED",
  "message": "Limite de orçamentos do plano gratuito atingido neste mês.",
  "details": {}
}
```

---

## 1. Autenticação

### POST `/auth/register`
Cria conta + MEI + assinatura FREE.

**Body**
```json
{
  "name": "string",
  "email": "string",
  "password": "string"
}
```

**Respostas**
- `201 Created` — conta criada (pode retornar token ou exigir login)
- `409 Conflict` — e-mail já cadastrado
- `400 Bad Request` — validação

### POST `/auth/login`

**Body**
```json
{
  "email": "string",
  "password": "string"
}
```

**Respostas**
- `200 OK`
```json
{
  "accessToken": "jwt",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "meiId": "uuid",
  "userId": "uuid"
}
```
- `401 Unauthorized` — credenciais inválidas (mensagem genérica)

### POST `/auth/logout`
Invalida sessão/refresh (se aplicável). Requer autenticação.

- `204 No Content`

### POST `/auth/forgot-password`

**Body**: `{ "email": "string" }`  
- `200 OK` (sempre genérico)

### POST `/auth/reset-password`

**Body**
```json
{
  "token": "string",
  "newPassword": "string"
}
```
- `200 OK` / `400` / `410`

---

## 2. Perfil / MEI

### GET `/me`
Dados do usuário autenticado + resumo do MEI e plano.

### GET `/mei`
Dados comerciais do MEI.

### PUT `/mei`
Atualiza dados do MEI.

**Body (exemplo)**
```json
{
  "legalName": "string",
  "tradeName": "string",
  "cnpj": "string",
  "email": "string",
  "phone": "string",
  "addressStreet": "string",
  "addressNumber": "string",
  "addressCity": "string",
  "addressState": "string",
  "addressZip": "string"
}
```

---

## 3. Planos

### GET `/plans/current`
Retorna plano vigente e limites.

```json
{
  "planCode": "FREE",
  "limits": [
    { "resource": "QUOTES_PER_MONTH", "limitValue": 15, "used": 3 },
    { "resource": "RECEIPTS_PER_MONTH", "limitValue": 15, "used": 1 },
    { "resource": "FINANCIAL_ENTRIES_PER_MONTH", "limitValue": 100, "used": 12 }
  ]
}
```

---

## 4. Calculadora de preços

### POST `/pricing/calculate`
Cálculo efêmero (não persiste, salvo decisão futura de catálogo).

**Body**
```json
{
  "cost": 100.00,
  "method": "MARGIN",
  "percent": 20.0
}
```

`method`: `MARGIN` | `MARKUP`

**Resposta 200**
```json
{
  "method": "MARGIN",
  "cost": 100.00,
  "percent": 20.0,
  "suggestedPrice": 125.00,
  "equivalentOtherMethodPercent": 25.0,
  "breakdown": {
    "cost": 100.00,
    "marginAmount": 25.00,
    "price": 125.00
  }
}
```

- `400` se margem ≥ 100% ou percentuais inválidos.

---

## 5. Clientes (opcional embutido nos documentos no MVP)

No modelo atual, dados de cliente/pagador podem ser denormalizados em quotes/receipts.  
Se houver recurso de clientes:

- `GET /clients`
- `POST /clients`
- `GET /clients/{id}`
- `PUT /clients/{id}`
- `DELETE /clients/{id}`

Todos isolados por `mei_id`.

---

## 6. Orçamentos (Quotes)

### GET `/quotes`
Query params: `status`, `from`, `to`, `page`, `size`

### POST `/quotes`
Cria orçamento.

**Body (exemplo)**
```json
{
  "clientName": "string",
  "clientEmail": "string",
  "clientPhone": "string",
  "clientDocument": "string",
  "validUntil": "2026-12-31",
  "notes": "string",
  "items": [
    {
      "description": "string",
      "quantity": 1,
      "unitPrice": 100.00
    }
  ]
}
```

**Respostas**
- `201 Created`
- `422` / erro de negócio se limite de plano atingido (`PLAN_LIMIT_REACHED`)

### GET `/quotes/{id}`
### PUT `/quotes/{id}`
### PATCH `/quotes/{id}/status`
Body: `{ "status": "SENT" }`

### GET `/quotes/{id}/pdf`
Retorna `application/pdf`.

---

## 7. Recibos (Receipts)

### GET `/receipts`
### POST `/receipts`

**Body**
```json
{
  "payerName": "string",
  "payerDocument": "string",
  "description": "string",
  "amount": 150.00,
  "paymentMethod": "PIX",
  "issuedAt": "2026-12-28"
}
```

### GET `/receipts/{id}`
### GET `/receipts/{id}/pdf`

Mesmas regras de isolamento e limite de plano.

---

## 8. Financeiro

### GET `/financial-entries`
Query: `type` (REVENUE|EXPENSE), `from`, `to`, `category`, `page`, `size`

### POST `/financial-entries`

**Body**
```json
{
  "type": "REVENUE",
  "category": "Serviços",
  "amount": 200.00,
  "entryDate": "2026-12-15",
  "paymentDate": "2026-12-15",
  "description": "string",
  "quoteId": null,
  "receiptId": null
}
```

### GET `/financial-entries/{id}`
### PUT `/financial-entries/{id}`
### DELETE `/financial-entries/{id}`

### GET `/financial-summary`
Query: `from`, `to` (obrigatórios ou default mês corrente)

**Resposta 200**
```json
{
  "period": { "from": "2026-12-01", "to": "2026-12-31" },
  "revenueTotal": 5000.00,
  "expenseTotal": 1200.00,
  "financialResult": 3800.00,
  "yearToDateRevenue": 45000.00,
  "annualRevenueLimit": null,
  "currency": "BRL"
}
```

**Definições (contrato)**
- `revenueTotal` = **Faturamento do período** (soma de receitas)
- `expenseTotal` = total de despesas do período
- `financialResult` = receita − despesa (resultado financeiro / lucro simplificado)
- `yearToDateRevenue` = faturamento acumulado no ano civil
- `annualRevenueLimit` = limite anual configurável do MEI (null se não configurado)

Esses campos **não** devem ser misturados semanticamente na API nem na UI.

---

## 9. Dashboard

### GET `/dashboard`
Agrega indicadores do mês corrente + contagens de documentos.

```json
{
  "greetingName": "string",
  "monthRevenue": 0,
  "monthExpense": 0,
  "monthResult": 0,
  "yearToDateRevenue": 0,
  "quotesThisMonth": 0,
  "receiptsThisMonth": 0,
  "plan": { "code": "FREE", "limits": [] }
}
```

---

## 10. Convenções gerais

| Tema | Convenção |
|------|-----------|
| IDs | UUID |
| Datas | ISO-8601 (`YYYY-MM-DD` ou timestamptz) |
| Moeda | `number` com 2 casas; sempre BRL no MVP |
| Paginação | `page` (0-based ou 1-based — definir na implementação e manter consistente), `size`, resposta com `content`, `totalElements`, `totalPages` |
| Erros de validação | `400` com lista de campos |
| Não autorizado | `401` |
| Recurso de outro tenant | `404` |
| Limite de plano | `422` ou `403` com `code=PLAN_LIMIT_REACHED` |

---

## 11. Fora do contrato do MVP

- Endpoints de cobrança / gateway de pagamento
- Integrações governamentais
- Webhooks
- GraphQL

---

## 12. Evolução

Este contrato deve ser refletido em OpenAPI/Swagger no backend (`/v3/api-docs` + UI Swagger) assim que a implementação iniciar.  
Qualquer breaking change exige versionamento (`/api/v2`) ou acordo explícito.
