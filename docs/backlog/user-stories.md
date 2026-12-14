# Histórias de Usuário — Meu Portal MEI (MVP)

Formato: ID | Descrição | Valor | Prioridade | Dependências | Estimativa (Fibonacci) | Critérios de aceite (resumo) | Cenários de teste (resumo)

Prioridade: P0 (obrigatório MVP) > P1 > P2.

---

## E1 — Fundação

### US-001 — Cadastro de usuário
**Como** visitante, **quero** me cadastrar com e-mail e senha, **para** acessar o portal.
- **Valor**: Porta de entrada do produto.
- **Prioridade**: P0
- **Dependências**: —
- **Estimativa**: 5
- **Aceite**: e-mail único; senha com política mínima; conta criada no plano FREE; redirecionamento pós-cadastro.
- **Cenários**: cadastro válido; e-mail duplicado; senha fraca; campos obrigatórios.

### US-002 — Login
**Como** usuário cadastrado, **quero** autenticar, **para** usar o sistema.
- **Valor**: Acesso seguro.
- **Prioridade**: P0
- **Dependências**: US-001
- **Estimativa**: 3
- **Aceite**: JWT válido retornado; erro genérico em credenciais inválidas.
- **Cenários**: sucesso; senha errada; usuário inexistente.

### US-003 — Logout
**Como** usuário autenticado, **quero** encerrar a sessão.
- **Prioridade**: P0 | **Estimativa**: 1 | **Dependências**: US-002

### US-004 — Recuperação de senha
**Como** usuário, **quero** redefinir minha senha via e-mail.
- **Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-001
- **Aceite**: token de uso único e expiração; senha atualizada; token invalidado após uso.

### US-005 — Cadastrar/editar dados do MEI
**Como** MEI, **quero** informar meus dados comerciais, **para** que apareçam nos documentos.
- **Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-002
- **Aceite**: CNPJ com máscara; campos salvos e recuperáveis; apenas o dono edita.

### US-006 — Isolamento de dados entre MEIs
**Como** sistema, **devo** garantir que um MEI nunca veja dados de outro.
- **Prioridade**: P0 | **Estimativa**: 8 | **Dependências**: US-002, modelo de dados
- **Aceite**: testes automatizados de isolamento; 404 ao tentar acessar ID de outro tenant.

---

## E2 — Planos

### US-007 — Modelo de planos e limites configuráveis
**Como** sistema, **devo** ter planos e limites em dados, não em código.
- **Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: —

### US-008 — Associar plano gratuito na criação da conta
**Como** novo usuário, **devo** iniciar no plano gratuito.
- **Prioridade**: P0 | **Estimativa**: 2 | **Dependências**: US-001, US-007

### US-009 — Bloquear ação ao atingir limite
**Como** usuário no plano gratuito, **quero** ser informado quando atingir o limite.
- **Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-007, módulos de orçamento/recibo/financeiro
- **Aceite**: HTTP de negócio + mensagem clara; ação não é persistida.

---

## E3 — Calculadora

### US-010 — Calcular preço por margem
**Como** MEI, **quero** informar custo e margem desejada e obter o preço de venda.
- **Prioridade**: P0 | **Estimativa**: 3 | **Dependências**: US-002
- **Aceite**: fórmula Preço = Custo / (1 − margem); breakdown visível.

### US-011 — Calcular preço por markup
**Como** MEI, **quero** informar custo e markup desejado e obter o preço.
- **Prioridade**: P0 | **Estimativa**: 2 | **Dependências**: US-002
- **Aceite**: Preço = Custo × (1 + markup); breakdown visível.

### US-012 — Explicar diferença margem × markup
**Como** MEI, **quero** entender a diferença, **para** não precificar errado.
- **Prioridade**: P0 | **Estimativa**: 2 | **Dependências**: US-010, US-011

---

## E4 — Orçamentos

### US-013 — Criar orçamento
**Como** MEI, **quero** criar orçamento com itens e dados do cliente.
- **Prioridade**: P0 | **Estimativa**: 8 | **Dependências**: US-005, US-009

### US-014 — Numeração sequencial de orçamento
**Como** MEI, **quero** que cada orçamento tenha número único legível.
- **Prioridade**: P0 | **Estimativa**: 3 | **Dependências**: US-013

### US-015 — Gerar PDF do orçamento
**Como** MEI, **quero** baixar o orçamento em PDF.
- **Prioridade**: P0 | **Estimativa**: 8 | **Dependências**: US-013, US-005

### US-016 — Listar e filtrar orçamentos
**Como** MEI, **quero** ver o histórico de orçamentos.
- **Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-013

### US-017 — Alterar status do orçamento
**Como** MEI, **quero** marcar orçamento como aprovado/recusado/expirado.
- **Prioridade**: P1 | **Estimativa**: 3 | **Dependências**: US-013

### US-018 — Re-download de PDF de orçamento antigo
**Como** MEI, **quero** baixar novamente um orçamento já emitido.
- **Prioridade**: P0 | **Estimativa**: 2 | **Dependências**: US-015

---

## E5 — Recibos

### US-019 — Criar recibo
**Como** MEI, **quero** emitir recibo com valor e dados do pagador.
- **Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-005, US-009

### US-020 — Numeração sequencial de recibo
**Prioridade**: P0 | **Estimativa**: 2 | **Dependências**: US-019

### US-021 — Gerar PDF do recibo
**Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-019

### US-022 — Listar e re-download de recibos
**Prioridade**: P0 | **Estimativa**: 3 | **Dependências**: US-019, US-021

---

## E6 — Financeiro

### US-023 — Registrar receita
**Como** MEI, **quero** lançar uma receita com data, valor e categoria.
- **Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-002, US-009

### US-024 — Registrar despesa
**Prioridade**: P0 | **Estimativa**: 3 | **Dependências**: US-023

### US-025 — Vincular receita a recibo ou orçamento
**Como** MEI, **quero** relacionar o lançamento ao documento, **para** ter rastreabilidade.
- **Prioridade**: P1 | **Estimativa**: 5 | **Dependências**: US-023, US-015/US-021

### US-026 — Listar e filtrar lançamentos por período
**Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-023

### US-027 — Visão de faturamento e lucro no período
**Como** MEI, **quero** ver total de receitas, despesas e lucro em um período.
- **Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-023, US-024
- **Aceite**: separação clara dos conceitos; filtros mês/trimestre/ano.

### US-028 — Editar/excluir lançamento
**Prioridade**: P1 | **Estimativa**: 5 | **Dependências**: US-023  
*(regra de soft-delete pendente)*

---

## E7 — Qualidade

### US-029 — Testes automatizados de API (críticos)
**Prioridade**: P0 | **Estimativa**: 8 | **Dependências**: módulos implementados

### US-030 — Testes de isolamento multi-tenant
**Prioridade**: P0 | **Estimativa**: 5 | **Dependências**: US-006

### US-031 — Testes da calculadora (margem e markup)
**Prioridade**: P0 | **Estimativa**: 2 | **Dependências**: US-010, US-011

---

## Resumo de estimativas (pontos relativos)

| Épico | Pontos (aprox.) |
|-------|-----------------|
| E1    | ~27             |
| E2    | ~12             |
| E3    | ~7              |
| E4    | ~29             |
| E5    | ~15             |
| E6    | ~28             |
| E7    | ~15             |
| **Total** | **~133**    |

Estimativas são relativas e devem ser refinadas no planejamento de sprints.
