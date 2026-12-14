# Architecture Decision Records (ADR) — Meu Portal MEI

## ADR-001: Stack tecnológica do MVP

**Status**: Aceito (obrigatório pelo escopo)

**Contexto**: Necessidade de stack moderna, tipada e com boa produtividade.

**Decisão**:
- Frontend: Vue 3 + TypeScript
- Backend: Java 21 + Spring Boot (API REST)
- Banco: PostgreSQL + Flyway

**Consequências**: Time precisa dominar as duas stacks; deploy separado de front e back.

---

## ADR-002: Modelo de multi-tenancy

**Status**: Aceito

**Contexto**: Isolamento de dados entre MEIs é requisito crítico.

**Decisão**: Shared database + shared schema com coluna `mei_id` em todas as entidades de negócio. Filtro obrigatório na camada de persistência/serviço.

**Alternativas rejeitadas**: schema-por-tenant (complexidade operacional alta para MVP).

**Consequências**: Simplicidade operacional; disciplina rigorosa de filtros; testes de isolamento obrigatórios.

---

## ADR-003: Autenticação via JWT

**Status**: Aceito (proposto)

**Contexto**: API stateless facilita escalar o backend.

**Decisão**: JWT como access token. Refresh token opcional na primeira versão.

**Consequências**: Revogação imediata de access token é limitada (mitigar com TTL curto).

---

## ADR-004: Planos e limites configuráveis

**Status**: Aceito

**Contexto**: Limites e valores não devem ser hardcoded.

**Decisão**: Tabelas `plans` e `plan_limits`. Enforcement no backend antes de operações de escrita.

**Consequências**: Mudança de limite sem deploy de código (apenas dados).

---

## ADR-005: Numeração de documentos por MEI

**Status**: Aceito

**Contexto**: Orçamentos e recibos precisam de número legível e único por MEI.

**Decisão**: Tabela `document_sequences` com chave (mei_id, doc_type, year) e incremento atômico.

**Consequências**: Evita race condition com `SELECT … FOR UPDATE` ou equivalente.

---

## ADR-006: Geração de PDF no backend

**Status**: Proposto

**Contexto**: PDF deve refletir dados oficiais do MEI e ser consistente.

**Decisão**: Gerar PDF no backend (biblioteca Java a escolher: OpenPDF / OpenHTMLToPDF / similar).

**Alternativas**: Gerar no frontend (html2pdf) — rejeitada por consistência e controle de layout.

**Pendente**: Escolha definitiva da biblioteca e se o PDF será armazenado ou apenas regenerado.

---

## ADR-007: Soft-delete em lançamentos financeiros

**Status**: Pendente (Rodrigo)

**Contexto**: Rastreabilidade vs simplicidade.

**Alternativas**:
- A) Soft-delete (`deleted_at`) + exclusão lógica nas consultas.
- B) Hard-delete com registro de auditoria em tabela de eventos.
- C) Hard-delete simples (não recomendado).

**Recomendação**: A ou B.

---

## ADR-008: Armazenamento de PDFs gerados

**Status**: Pendente (Rodrigo)

**Alternativas**:
- A) Regenerar sob demanda a partir dos dados (mais simples, sem storage de arquivos).
- B) Persistir arquivo (S3/local) e servir download direto.

**Recomendação MVP**: A (regenerar), salvo necessidade de carimbo/assinatura futura.

---

## ADR-009: Catálogo de preços / serviços salvos

**Status**: Pendente (Rodrigo)

**Contexto**: Calculadora pode ser apenas efêmera ou alimentar um catálogo reutilizável em orçamentos.

**Alternativas**:
- A) Apenas cálculo efêmero no MVP.
- B) Permitir salvar itens de serviço/produto com preço calculado.

**Impacto**: B exige tabela adicional e UI de catálogo.

---

## Como adicionar novas decisões

1. Criar novo ADR-NNN neste arquivo.
2. Status: Proposto → Aceito / Rejeitado / Substituído.
3. Registrar data e contexto resumido.
