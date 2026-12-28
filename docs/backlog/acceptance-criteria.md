# Critérios de Aceite Detalhados — Meu Portal MEI (MVP)

Este documento complementa `user-stories.md` com critérios testáveis.  
Cada critério deve ser verificável por teste automatizado ou checklist de QA.

---

## US-001 — Cadastro

1. Dado e-mail válido e senha com ≥ 8 caracteres, quando submeto o cadastro, então a conta é criada e recebo confirmação de sucesso.
2. Dado e-mail já existente, quando submeto o cadastro, então recebo erro de conflito (409) e a conta não é duplicada.
3. Dado senha com menos de 8 caracteres, quando submeto, então a validação impede o envio (frontend e backend).
4. Após cadastro, a conta está associada ao plano FREE.
5. O sistema cria automaticamente o registro de MEI vinculado ao usuário (relação 1:1).

## US-002 — Login

1. Credenciais válidas → status 200 + access token JWT.
2. Credenciais inválidas → status 401 e mensagem genérica (não revelar se o e-mail existe).
3. Token contém claims `sub` (user_id) e `mei_id`.
4. Token expirado → 401 em qualquer endpoint protegido.

## US-003 — Logout

1. Após logout, o cliente descarta o access token.
2. Tentativa de usar token após logout no cliente resulta em redirecionamento para login.
3. (Se refresh token for adotado) o refresh token é invalidado no backend.

## US-004 — Recuperação de senha

1. Solicitação com e-mail cadastrado gera token de uso único com expiração ≤ 1h.
2. Uso do token válido redefine a senha e invalida o token.
3. Token expirado ou já usado → erro 400/410.
4. E-mail inexistente → resposta genérica de sucesso (não enumerar usuários).
5. Se infraestrutura de e-mail não estiver disponível no MVP, o fluxo deve ser documentado como pendente de integração (sem implementação fictícia).

## US-005 — Dados do MEI

1. Usuário autenticado consegue criar/atualizar apenas o próprio MEI.
2. CNPJ aceita formatação e persiste de forma consistente.
3. Dados salvos são retornados no GET do perfil.
4. Campos obrigatórios mínimos: nome/razão social e CNPJ.
5. Dados do MEI aparecem nos PDFs de orçamento e recibo.

## US-006 — Isolamento

1. Usuário A não consegue GET/PUT/DELETE de recursos com ID pertencente ao usuário B (resposta 404).
2. Listagens nunca retornam itens de outro `mei_id`.
3. Teste automatizado cobre pelo menos quotes, receipts e financial_entries.
4. Manipulação de path/query com ID de outro tenant não vaza informação.

## US-007 — Modelo de planos e limites configuráveis

1. Planos e limites existem em tabelas (`plans`, `plan_limits`), não em constantes de código.
2. Consulta do plano vigente do MEI retorna limites atuais.
3. Alterar `limit_value` no banco altera o comportamento sem novo deploy.

## US-008 — Associação ao plano gratuito

1. Todo novo usuário inicia com plano FREE.
2. Existe registro em `subscriptions` (ou equivalente) com status ACTIVE.

## US-009 — Limites de plano

1. Ao atingir o limite configurado de orçamentos no período, POST de novo orçamento retorna erro de negócio e nada é persistido.
2. O mesmo vale para recibos e lançamentos financeiros.
3. A mensagem indica que o limite do plano foi atingido (código `PLAN_LIMIT_REACHED`).
4. Contagem considera apenas o período mensal corrente (timezone America/Sao_Paulo).

## US-010 / US-011 — Calculadora

1. Custo 100, margem 20% → preço = 125,00.
2. Custo 100, markup 20% → preço = 120,00.
3. Margem ≥ 100% ou negativa → erro de validação.
4. Markup negativo → erro de validação.
5. Interface exibe qual método foi usado e o valor equivalente no outro método.
6. Valores monetários com 2 casas decimais (BRL).

## US-012 — Explicação margem × markup

1. A UI contém texto claro explicando a diferença entre margem e markup.
2. O breakdown do cálculo é visível após o cálculo.

## US-013 — Criar orçamento

1. Orçamento com N itens calcula total = soma (qtd × unitário) − descontos (se houver).
2. Campos obrigatórios: cliente (nome) e pelo menos 1 item.
3. Status inicial = DRAFT (ou equivalente).
4. Orçamento fica vinculado ao `mei_id` do usuário autenticado.
5. Validação de limite de plano ocorre antes da persistência.

## US-014 — Numeração sequencial de orçamento

1. Número gerado no formato ORC-AAAA-NNNN, único por MEI/ano.
2. Numeração é atômica (sem colisão em criação concorrente).
3. Sequência reinicia a cada ano civil.

## US-015 — Gerar PDF do orçamento

1. PDF contém: dados do MEI, dados do cliente, itens, quantidades, valores unitários, subtotal, descontos, total, número, data, observações e aviso de “não substitui nota fiscal”.
2. PDF é baixável via endpoint autenticado (Content-Type application/pdf).
3. Usuário só baixa PDF do próprio MEI.

## US-016 — Listar e filtrar orçamentos

1. Listagem retorna apenas orçamentos do MEI autenticado.
2. Filtros por status e período funcionam.
3. Paginação disponível quando a quantidade for relevante.

## US-017 — Alterar status do orçamento

1. Transições de status permitidas são validadas (ex.: DRAFT → SENT → APPROVED/REJECTED/EXPIRED).
2. Status inválido retorna erro de validação.
3. Histórico de alteração de status é refletido em `updated_at`.

## US-018 — Re-download de PDF

1. Orçamento já emitido permite download novamente.
2. Conteúdo do PDF permanece consistente com os dados persistidos do documento.

## US-019 — Criar recibo

1. Recibo exige: pagador, descrição, valor e data.
2. Valor deve ser positivo.
3. Recibo vinculado ao `mei_id` do usuário.
4. Validação de limite de plano antes da persistência.

## US-020 — Numeração sequencial de recibo

1. Número REC-AAAA-NNNN único por MEI/ano.
2. Geração atômica sem colisão.

## US-021 — Gerar PDF do recibo

1. PDF contém dados do MEI, pagador, valor, descrição, data, número e aviso legal (“não substitui nota fiscal”).
2. Download autenticado e restrito ao próprio MEI.

## US-022 — Listar e re-download de recibos

1. Listagem isolada por MEI.
2. Re-download disponível para recibos existentes.

## US-023 — Registrar receita

1. Receita exige: valor (> 0), data de competência, tipo REVENUE.
2. Categoria e descrição são aceitos.
3. Lançamento vinculado ao `mei_id`.
4. Limite de plano aplicado.

## US-024 — Registrar despesa

1. Despesa exige: valor (> 0), data de competência, tipo EXPENSE.
2. Mesmas regras de isolamento e limite da receita.

## US-025 — Vincular receita a recibo ou orçamento

1. É possível associar `quote_id` e/ou `receipt_id` ao lançamento.
2. Só é permitido vincular documentos do mesmo MEI.
3. Vínculo inválido (documento de outro MEI) → 404 ou erro de validação.

## US-026 — Listar e filtrar lançamentos

1. Filtros por período (início/fim), tipo e categoria.
2. Timezone padrão: America/Sao_Paulo.
3. Listagem nunca mistura dados de outros MEIs.

## US-027 — Visão de faturamento e indicadores

1. No período selecionado:
   - **Faturamento (receitas)** = soma das receitas (type = REVENUE).
   - **Despesas** = soma das despesas (type = EXPENSE).
   - **Resultado financeiro (lucro simplificado)** = Faturamento − Despesas.
2. Os três indicadores são exibidos de forma separada e rotulada na UI e na API.
3. Lançamentos soft-deleted (se adotado) não entram no consolidado.
4. Filtro por mês/trimestre/ano funciona corretamente.
5. Existe indicador de **faturamento acumulado no ano civil** para acompanhamento do limite anual do MEI (valor do limite é configurável, não hardcoded).

## US-028 — Editar/excluir lançamento

1. Edição permite alterar campos permitidos (valor, data, categoria, descrição).
2. Exclusão segue a política definida (soft-delete ou hard-delete + auditoria).
3. Usuário só edita/exclui lançamentos do próprio MEI.

## US-029 / US-030 / US-031 — Testes

1. Pipeline (ou comando local documentado) executa testes de API dos fluxos críticos.
2. Suite de isolamento multi-tenant passa em CI.
3. Testes unitários da calculadora cobrem margem e markup (casos felizes e inválidos).
4. Teste de limite de plano verifica bloqueio e ausência de persistência.

---

## Observações

- Critérios adicionais podem ser acrescentados conforme histórias forem refinadas nas sprints.
- Decisões pendentes do Product Owner (limites numéricos, soft-delete, storage de PDF) impactam critérios de US-009, US-028 e geração de PDF.
