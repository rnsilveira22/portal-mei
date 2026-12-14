# Roadmap — Meu Portal MEI

## Fase 0 — Documentação e fundação (atual)

- [x] Visão, requisitos, regras de negócio
- [x] Arquitetura, modelo de dados, segurança, ADRs
- [x] Backlog (épicos, histórias, critérios de aceite)
- [x] Estratégia de testes
- [ ] Aprovação das decisões pendentes pelo Rodrigo

## Fase 1 — MVP técnico (incrementos)

Ordem sugerida de entrega de valor:

| Incremento | Conteúdo                         | Resultado para o usuário          |
|------------|----------------------------------|-----------------------------------|
| 1          | Auth + perfil MEI + isolamento      | Conta segura e dados cadastrados  |
| 2          | Calculadora margem/markup        | Precificação correta              |
| 3          | Orçamentos + PDF + limites       | Documento comercial profissional  |
| 4          | Recibos + PDF                    | Comprovante simples               |
| 5          | Financeiro + faturamento         | Visão de lucro e receitas         |
| 6          | Hardening, testes, polish UX     | Confiança e estabilidade          |

Cada incremento deve ser **pequeno, demonstrável e preferencialmente deployável**.

## Fase 2 — Pós-MVP (não comprometido)

Itens candidatos (prioridade a definir):

- Gateway de pagamento e assinatura recorrente real.
- Upgrade self-service de plano.
- Catálogo de serviços/produtos com preços salvos.
- Multi-usuário (colaboradores do mesmo MEI).
- Exportação de dados (CSV) e exclusão de conta (LGPD).
- App mobile (PWA ou nativo).
- Integrações governamentais (NFS-e, DAS) — apenas após validação de demanda e complexidade.
- Lembretes de validade de orçamento.
- Dashboard com gráficos.

## Marcos de decisão do Rodrigo

Antes de iniciar a implementação do Incremento 1, idealmente fechar:

1. Limites numéricos do plano gratuito.
2. Política de exclusão de lançamentos (soft vs hard + auditoria).
3. Estratégia de armazenamento de PDF (regenerar vs persistir).
4. Se a calculadora já grava catálogo de preços no MVP.

## Métricas de acompanhamento (após lançamento do MVP)

- Cadastros / semana
- % de usuários que geram ≥ 1 orçamento ou recibo
- Uso da calculadora
- Retenção D7 / D30
- Taxa de bloqueio por limite (sinal de upgrade)

---

Este roadmap é vivo e deve ser atualizado a cada incremento entregue e a cada decisão de produto.
