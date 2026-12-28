# Regras de Negócio — Meu Portal MEI (MVP)

## 1. Conta e MEI

- BR-01: Uma conta de usuário corresponde a **um único MEI**.
- BR-02: Todos os dados (orçamentos, recibos, lançamentos, perfil) pertencem exclusivamente a essa conta.
- BR-03: Não há compartilhamento de dados entre contas.

## 2. Autenticação

- BR-04: Cadastro exige e-mail único e senha.
- BR-05: Recuperação de senha via e-mail com token de uso único e expiração.
- BR-06: Sessão inválida após logout ou expiração do token.

## 3. Planos e limites

- BR-07: Toda conta inicia no **plano gratuito** (salvo configuração administrativa futura).
- BR-08: Limites do plano são aplicados **no momento da ação** (criar orçamento, recibo, lançamento etc.).
- BR-09: Ao atingir o limite, a ação é bloqueada com mensagem clara e orientação para upgrade (quando plano pago existir).
- BR-10: Limites e preços de planos são **configuráveis** (não hardcoded no código da aplicação).

### Limites do plano gratuito — DECISÃO PENDENTE

Valores ainda **não aprovados**. Alternativas sugeridas para decisão do Rodrigo:

| Recurso              | Alternativa A (restritiva) | Alternativa B (moderada) | Alternativa C (generosa) |
|----------------------|----------------------------|---------------------------|---------------------------|
| Orçamentos / mês     | 5                          | 15                        | 30                        |
| Recibos / mês        | 5                          | 15                        | 30                        |
| Lançamentos financeiros / mês | 30                | 100                       | Ilimitado                 |
| Histórico retenção   | 3 meses                    | 12 meses                  | Ilimitado                 |
| PDFs gerados         | Conta no limite de docs    | Idem                      | Idem                      |

**Recomendação técnica**: começar com Alternativa B e tornar os números configuráveis via tabela `plan_limits`.

## 4. Calculadora de preço

- BR-11: **Margem** = (Preço − Custo) / Preço.  
  Ex.: margem 30% → Preço = Custo / (1 − 0,30).
- BR-12: **Markup** = (Preço − Custo) / Custo.  
  Ex.: markup 30% → Preço = Custo × (1 + 0,30).
- BR-13: A interface deve deixar explícito qual método está sendo usado e o resultado do outro método (para educação do usuário).
- BR-14: Custos e preços são em BRL, com 2 casas decimais.

## 5. Orçamentos

- BR-15: Orçamento possui status: `rascunho`, `enviado`, `aprovado`, `recusado`, `expirado`.
- BR-16: Orçamento aprovado pode ser vinculado a uma receita futura (rastreabilidade).
- BR-17: Número sequencial de orçamento por MEI (ex.: ORC-2026-0001).
- BR-18: Validade do orçamento é informada pelo usuário (data).

## 6. Recibos

- BR-19: Recibo possui número sequencial por MEI (ex.: REC-2026-0001).
- BR-20: Recibo gerado pode ser vinculado a um lançamento de receita.
- BR-21: Recibo não substitui nota fiscal (aviso legal no PDF e na UI).

## 7. Controle financeiro e indicadores (separação obrigatória)

Esta seção define a **semântica oficial** dos indicadores. A UI, a API e os relatórios devem usar os mesmos termos.

| Conceito | Definição no produto | Como calcular |
|----------|----------------------|---------------|
| **Receita** | Entrada de valor registrada pelo MEI | Lançamento com `type = REVENUE` |
| **Despesa** | Saída de valor registrada pelo MEI | Lançamento com `type = EXPENSE` |
| **Faturamento (do período)** | Soma das **receitas** no período | Σ receitas em `[from, to]` |
| **Resultado financeiro (lucro simplificado)** | Faturamento − Despesas no período | `revenueTotal − expenseTotal` |
| **Faturamento acumulado no ano (YTD)** | Soma das receitas desde 1º de janeiro do ano civil até a data de referência | Σ receitas no ano |
| **Limite anual do MEI** | Teto legal/configurável de faturamento anual para acompanhamento | Valor **configurável** (não hardcoded). Exibido junto ao YTD quando definido |

### Regras

- BR-22: **Receita** = entrada de valor no caixa/conta do MEI.
- BR-23: **Despesa** = saída de valor.
- BR-24: **Faturamento** (no contexto do produto) = soma das receitas no período (visão de vendas/serviços prestados).
- BR-25: **Resultado financeiro / lucro simplificado** = Receitas − Despesas no período.  
  **Não** chamar esse valor de “faturamento”.
- BR-26: Lançamentos devem registrar data de competência (e, opcionalmente, data de pagamento).
- BR-27: Exclusão de lançamento deve ser soft-delete ou gerar registro de auditoria (decisão pendente).
- BR-28: Categorias padrão sugeridas (configuráveis):
  - Receitas: Serviços, Vendas, Outros.
  - Despesas: Materiais, Aluguel, Marketing, Transporte, Impostos, Outros.
- BR-28A: O dashboard e o endpoint `/financial-summary` devem exibir **separadamente**: faturamento do período, despesas, resultado financeiro e faturamento acumulado no ano.
- BR-28B: O limite anual do MEI é **configurável** (parâmetro de sistema ou por conta). Não codificar valor fixo de legislação no código-fonte.
- BR-28C: O produto **não** emite nota fiscal e **não** substitui obrigações acessórias; os indicadores são de apoio gerencial.

## 8. Documentos PDF

- BR-29: PDFs de orçamento e recibo devem conter:
  - Dados do MEI (nome, CNPJ, endereço, contato).
  - Dados do cliente/pagador.
  - Itens e totais.
  - Número e data do documento.
  - Aviso: “Este documento não substitui nota fiscal”.
- BR-30: PDFs são gerados sob demanda e armazenados (ou regeneráveis a partir dos dados) — decisão de armazenamento pendente.

## 9. Segurança e privacidade

- BR-31: Dados pessoais e financeiros são isolados por conta.
- BR-32: Senhas nunca são armazenadas em texto claro.
- BR-33: Acesso a qualquer recurso exige autenticação e pertencer à conta dona do recurso.

## 10. Decisões pendentes do Rodrigo

1. **Limites exatos do plano gratuito** (tabela acima).
2. **Valor e nome do plano pago** (quando existir).
3. **Política de exclusão**: soft-delete + auditoria vs hard-delete com confirmação.
4. **Armazenamento de PDF**: gravar arquivo (S3/local) ou regenerar sempre a partir do banco.
5. **Validação de CNPJ**: apenas máscara/formato no MVP ou integração futura com Receita.
6. **Multi-usuário no futuro**: o modelo de dados deve já prever `organization_id` / `mei_id` separado de `user_id`?
7. **Categorias financeiras**: fixas no MVP ou 100% customizáveis pelo usuário.
8. **Cálculo de preço salvo**: permitir salvar “preços calculados” como catálogo de serviços/produtos no MVP?
9. **Valor inicial do limite anual de faturamento MEI** a ser usado como default configurável (apenas para acompanhamento, sem integração oficial).

Documentar a decisão escolhida em `docs/architecture/decisions.md` quando aprovada.
