# Critérios de Aceite Detalhados — Meu Portal MEI (MVP)

Este documento complementa `user-stories.md` com critérios testáveis.  
Cada critério deve ser verificável por teste automatizado ou checklist de QA.

---

## US-001 — Cadastro

1. Dado e-mail válido e senha com ≥ 8 caracteres, quando submeto o cadastro, então a conta é criada e recebo confirmação de sucesso.
2. Dado e-mail já existente, quando submeto o cadastro, então recebo erro de conflito (409) e a conta não é duplicada.
3. Dado senha com menos de 8 caracteres, quando submeto, então a validação impede o envio (frontend e backend).
4. Após cadastro, a conta está associada ao plano FREE.

## US-002 — Login

1. Credenciais válidas → status 200 + access token JWT.
2. Credenciais inválidas → status 401 e mensagem genérica (não revelar se o e-mail existe).
3. Token contém claims `sub` e `mei_id`.

## US-004 — Recuperação de senha

1. Solicitação com e-mail cadastrado gera token de uso único com expiração ≤ 1h.
2. Uso do token válido redefine a senha e invalida o token.
3. Token expirado ou já usado → erro 400/410.
4. E-mail inexistente → resposta genérica de sucesso (não enumerar usuários).

## US-005 — Dados do MEI

1. Usuário autenticado consegue criar/atualizar apenas o próprio MEI.
2. CNPJ aceita formatação e persiste de forma consistente.
3. Dados salvos são retornados no GET do perfil.

## US-006 — Isolamento

1. Usuário A não consegue GET/PUT/DELETE de recursos com ID pertencente ao usuário B (resposta 404).
2. Listagens nunca retornam itens de outro `mei_id`.
3. Teste automatizado cobre pelo menos quotes, receipts e financial_entries.

## US-009 — Limites de plano

1. Ao atingir o limite configurado de orçamentos no período, POST de novo orçamento retorna erro de negócio e nada é persistido.
2. A mensagem indica que o limite do plano foi atingido.
3. Alterar `plan_limits` no banco altera o comportamento sem novo deploy de código.

## US-010 / US-011 — Calculadora

1. Custo 100, margem 20% → preço = 125,00.
2. Custo 100, markup 20% → preço = 120,00.
3. Margem ≥ 100% ou negativa → erro de validação.
4. Interface exibe qual método foi usado e o valor equivalente no outro método.

## US-013 / US-015 — Orçamento + PDF

1. Orçamento com N itens calcula total = soma (qtd × unitário).
2. Número gerado no formato ORC-AAAA-NNNN, único por MEI/ano.
3. PDF contém: dados do MEI, dados do cliente, itens, total, número, data, aviso de “não substitui nota fiscal”.
4. PDF é baixável via endpoint autenticado.

## US-019 / US-021 — Recibo + PDF

1. Número REC-AAAA-NNNN único por MEI/ano.
2. PDF contém dados do MEI, pagador, valor por extenso (desejável) ou numérico, data e aviso legal.

## US-023 / US-027 — Financeiro e faturamento

1. Receita e despesa são registradas com type distinto.
2. No período selecionado, faturamento = soma das receitas; despesas = soma das despesas; lucro = faturamento − despesas.
3. Lançamentos soft-deleted (se adotado) não entram no consolidado.
4. Filtro por mês/trimestre/ano funciona com timezone America/Sao_Paulo.

## US-029 / US-030 — Testes

1. Pipeline (ou comando local documentado) executa testes de API dos fluxos críticos.
2. Suite de isolamento multi-tenant passa em CI.
3. Testes unitários da calculadora cobrem margem e markup.

---

Critérios adicionais devem ser acrescentados conforme histórias forem refinadas nas sprints.
