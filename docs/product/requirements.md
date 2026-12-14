# Requisitos do MVP — Meu Portal MEI

## 1. Requisitos funcionais

### RF-01 — Cadastro e autenticação de usuários

- O sistema deve permitir cadastro de novo usuário (MEI) com e-mail e senha.
- O sistema deve autenticar o usuário e manter sessão segura.
- O sistema deve permitir recuperação de senha.
- Cada conta representa um único MEI (isolamento de dados por conta).

### RF-02 — Perfil do MEI

- O usuário deve poder cadastrar e editar dados básicos do MEI (nome/razão social, CNPJ, endereço, telefone, e-mail comercial).
- Esses dados devem ser utilizados na geração de orçamentos e recibos.

### RF-03 — Calculadora de preço de venda e serviços

- O sistema deve permitir calcular preço de venda a partir de:
  - Custo (materiais, mão de obra, outros).
  - Despesas fixas rateadas (opcional).
  - Margem de lucro desejada **ou** markup desejado.
- O sistema deve **distinguir claramente** margem e markup e explicar a diferença na interface.
- O resultado deve mostrar o preço sugerido e o breakdown do cálculo.
- O cálculo pode ser salvo como “tabela de preços” ou reutilizado em orçamentos (opcional no MVP — ver decisões pendentes).

### RF-04 — Geração de orçamentos em PDF

- O usuário deve poder criar orçamento com: dados do cliente, itens (descrição, quantidade, valor unitário), validade, observações.
- O sistema deve gerar PDF com layout profissional contendo dados do MEI e do cliente.
- Orçamentos devem ser persistidos (histórico).
- O usuário deve poder listar, visualizar e re-download de orçamentos anteriores.
- Deve ser possível marcar orçamento como “aprovado”, “recusado” ou “expirado” (status simples).

### RF-05 — Geração de recibos em PDF

- O usuário deve poder criar recibo com: dados do pagador, descrição do serviço/produto, valor, data, forma de pagamento (texto livre).
- O sistema deve gerar PDF com dados do MEI.
- Recibos devem ser persistidos (histórico) e permitir re-download.

### RF-06 — Controle financeiro

- O usuário deve poder registrar **receitas** e **despesas**.
- Cada lançamento deve ter: tipo (receita/despesa), valor, data, categoria, descrição, forma de pagamento (opcional).
- O sistema deve permitir vínculo opcional de receita a um recibo ou orçamento aprovado (rastreabilidade).
- Listagem, filtros por período e categorias.
- Edição e exclusão (com regra de soft-delete ou auditoria — ver decisões).

### RF-07 — Acompanhamento de faturamento

- O sistema deve apresentar visão consolidada de:
  - Faturamento (receitas no período).
  - Despesas no período.
  - Lucro (receitas − despesas) no período.
- Filtros por mês, trimestre e ano.
- Separação conceitual clara entre **faturamento**, **receitas**, **despesas** e **lucro**.

### RF-08 — Planos e limites

- O sistema deve associar cada conta a um plano (gratuito ou pago).
- Limites do plano gratuito devem ser aplicados (quantidade de orçamentos, recibos, lançamentos financeiros, etc.).
- Limites e definição de planos devem ser **configuráveis** (tabela/configuração, não código hardcoded).
- Quando o limite for atingido, o sistema deve informar o usuário e bloquear a ação específica.

### RF-09 — Isolamento de dados

- Toda consulta e mutação deve ser restrita aos dados do MEI autenticado.
- Não deve ser possível acessar dados de outro MEI por manipulação de IDs ou APIs.

## 2. Requisitos não funcionais

### RNF-01 — Stack

- Frontend: Vue 3 + TypeScript.
- Backend: Java 21 + Spring Boot (API REST).
- Banco: PostgreSQL + Flyway.

### RNF-02 — Segurança

- Autenticação baseada em token (JWT ou sessão segura).
- Senhas armazenadas com hash forte (bcrypt/argon2).
- HTTPS em produção.
- Proteção contra CSRF (quando aplicável), XSS e injeção.
- Isolamento multi-tenant por conta.

### RNF-03 — Performance e usabilidade

- Respostas de API em tempo razoável para uso interativo (< 2s em operações comuns sob carga moderada).
- Interface responsiva (desktop e mobile web).

### RNF-04 — Observabilidade e auditoria

- Log de operações críticas (criação de documentos, alterações financeiras).
- Rastreabilidade de lançamentos financeiros.

### RNF-05 — Disponibilidade e backup

- Estratégia de backup do banco a ser definida na infraestrutura (fora do escopo de código do MVP, mas documentada).

## 3. Fora de escopo (MVP)

- Integrações governamentais (NFS-e, DAS, Receita).
- Gateway de pagamento e cobrança automática de assinatura.
- Multi-usuário / permissões por papel dentro do mesmo MEI.
- App nativo.
- Relatórios avançados / BI.
- Importação em massa de dados.

## 4. Dependências e premissas

- O CNPJ e dados do MEI são informados pelo usuário (sem validação oficial no MVP).
- Moeda padrão: BRL.
- Fuso horário padrão: America/Sao_Paulo.
