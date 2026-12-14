# Épicos do MVP — Meu Portal MEI

Os épicos estão ordenados por prioridade de entrega (incrementos pequenos e independentes sempre que possível).

## E1 — Fundação: autenticação e perfil do MEI

**Objetivo**: Permitir que o usuário se cadastre, autentique e configure os dados básicos do MEI.

**Valor**: Sem isso nenhum outro módulo funciona de forma segura e personalizada.

**Histórias relacionadas**: US-001 a US-006.

---

## E2 — Planos e enforcement de limites

**Objetivo**: Modelar planos, associar plano à conta e bloquear ações quando o limite for atingido.

**Valor**: Base do modelo freemium; protege abuso do plano gratuito.

**Histórias relacionadas**: US-007 a US-009.

**Dependência**: E1.

---

## E3 — Calculadora de preço (margem e markup)

**Objetivo**: Oferecer ferramenta clara de precificação com distinção margem × markup.

**Valor**: Diferencial educativo e prático para o MEI.

**Histórias relacionadas**: US-010 a US-012.

**Dependência**: E1 (usuário autenticado). Pode ser entregue em paralelo a E2.

---

## E4 — Orçamentos + PDF

**Objetivo**: Criar, listar, versionar status e gerar PDF de orçamentos.

**Valor**: Documento comercial profissional e histórico.

**Histórias relacionadas**: US-013 a US-018.

**Dependência**: E1, E2 (limites).

---

## E5 — Recibos + PDF

**Objetivo**: Criar, listar e gerar PDF de recibos.

**Valor**: Comprovante simples para o cliente final.

**Histórias relacionadas**: US-019 a US-022.

**Dependência**: E1, E2.

---

## E6 — Controle financeiro e faturamento

**Objetivo**: Registrar receitas/despesas, vincular a documentos e visualizar consolidado de faturamento/lucro.

**Valor**: Visão da saúde financeira do negócio.

**Histórias relacionadas**: US-023 a US-028.

**Dependência**: E1, E2; vínculo opcional com E4/E5.

---

## E7 — Qualidade, segurança e observabilidade

**Objetivo**: Testes automatizados, hardening de segurança e logs essenciais.

**Valor**: Confiança para evoluir o produto.

**Histórias relacionadas**: US-029 a US-031.

**Dependência**: Transversal (acompanha os demais épicos).

---

## Ordem sugerida de incrementos

1. E1 (auth + perfil)
2. E2 (planos) — pode iniciar modelagem em paralelo com E1
3. E3 (calculadora) — valor rápido e independente
4. E4 (orçamentos)
5. E5 (recibos)
6. E6 (financeiro)
7. E7 contínuo
