# Visão do Produto — Meu Portal MEI

## Propósito

O **Meu Portal MEI** é um SaaS voltado a Microempreendedores Individuais (MEI) de todos os tipos de atividade. O produto ajuda o empreendedor a precificar corretamente, emitir documentos comerciais (orçamentos e recibos) e acompanhar a saúde financeira do negócio de forma simples e confiável.

## Problema

MEIs frequentemente:

- Precificam por intuição, confundindo margem e markup.
- Emitem orçamentos e recibos de forma manual (Word, papel, WhatsApp).
- Não separam claramente faturamento, receitas, despesas e lucro.
- Perdem rastreabilidade das operações financeiras.
- Não têm visão consolidada do faturamento mensal/anual.

## Solução (MVP)

Um portal web com:

1. **Calculadora de preço de venda e serviços** — com distinção explícita entre margem e markup.
2. **Geração de orçamentos em PDF**.
3. **Geração de recibos em PDF**.
4. **Controle financeiro** — registro de receitas e despesas com rastreabilidade.
5. **Acompanhamento de faturamento** — visão consolidada por período.

## Público-alvo

Todos os tipos de MEI (serviços, comércio, indústria), com ou sem experiência em gestão financeira.

## Modelo comercial (visão)

- **Plano gratuito**: funcionalidades essenciais com limites configuráveis.
- **Plano pago**: assinatura mensal com limites ampliados ou ilimitados.
- Limites e valores de planos são **configuráveis** (não hardcoded).

Pagamentos (gateway) e integrações governamentais (DAS, nota fiscal, etc.) **ficam fora do MVP**.

## Princípios de produto

- Simplicidade primeiro: interface clara, linguagem acessível ao MEI.
- Dados isolados por MEI (multi-tenant por conta).
- Rastreabilidade: toda operação financeira relevante deve ser auditável.
- Transparência nos cálculos de preço (mostrar como o preço foi obtido).
- Segurança e proteção de dados desde o início.

## Fora de escopo do MVP

- Emissão de Nota Fiscal de Serviço (NFS-e) ou qualquer integração com prefeituras/Receita.
- Pagamento de DAS ou guia de impostos.
- Gateway de pagamento / cobrança recorrente automatizada (apenas modelagem de planos).
- Multi-usuário por MEI (colaboradores).
- App mobile nativo.
- Integrações com contabilidade ou ERP.
- Marketplace ou funcionalidades sociais.

## Métricas de sucesso (inicial)

- Taxa de cadastro → primeiro orçamento/recibo gerado.
- Uso recorrente da calculadora de preço.
- Retenção mensal no plano gratuito.
- Conversão gratuito → pago (quando plano pago estiver ativo).

## Status

Documento de visão inicial do MVP. Decisões comerciais pendentes estão listadas em `business-rules.md` e no roadmap.
