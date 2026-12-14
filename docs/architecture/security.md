# Segurança — Meu Portal MEI (MVP)

## 1. Objetivos

- Proteger credenciais e dados financeiros do MEI.
- Garantir isolamento completo entre contas (multi-tenant).
- Reduzir superfície de ataque em API e frontend.
- Atender boas práticas mínimas de privacidade (LGPD-oriented).

## 2. Autenticação

- Cadastro com e-mail + senha.
- Senha: hash com **bcrypt** ou **Argon2** (nunca texto claro, nunca MD5/SHA1 simples).
- Login retorna **JWT** (access token) de curta duração.
- Refresh token (opcional no MVP) armazenado de forma segura (httpOnly cookie ou storage controlado).
- Recuperação de senha: token de uso único, expiração curta, invalidação após uso.

## 3. Autorização e isolamento

- Todo request autenticado carrega `user_id` e `mei_id`.
- Repositórios e serviços **sempre** filtram por `mei_id` do token.
- Validação de ownership: ao acessar `/quotes/{id}`, verificar se o orçamento pertence ao `mei_id` do usuário.
- Retornar 404 (não 403) quando o recurso existe mas pertence a outro tenant (evitar enumeração).
- Endpoints administrativos (se houver) separados e protegidos.

## 4. Controle de acesso por plano

- Antes de operações que consomem cota (criar orçamento, recibo, lançamento), consultar limites do plano vigente.
- Em caso de estouro: HTTP 402 ou 403 com código de erro de negócio claro (`PLAN_LIMIT_REACHED`).

## 5. Proteção da API

- HTTPS obrigatório em produção.
- Validação de entrada (Bean Validation / similar) em todos os DTOs.
- Proteção contra mass assignment.
- Rate limiting básico em endpoints de autenticação (login, recover).
- Headers de segurança (CORS restrito, XSS protection, etc.).
- Não expor stack traces em produção.

## 6. Frontend

- Tokens não devem ser logados.
- Preferir armazenamento seguro do refresh token.
- Sanitização de qualquer HTML renderizado (evitar XSS).
- Não confiar em validações apenas do cliente.

## 7. Dados sensíveis e LGPD (orientação)

- Minimizar dados coletados (apenas o necessário para o serviço).
- Permitir exportação/exclusão de conta em versões futuras (registrar como dívida técnica se não estiver no MVP).
- Logs não devem conter senhas, tokens completos ou dados desnecessários de clientes finais.
- Backup de banco com acesso restrito.

## 8. Auditoria

- Registrar eventos relevantes: login com falha, criação/alteração/exclusão de lançamentos financeiros, mudança de plano.
- Manter `created_at` / `updated_at` e, se adotado, `deleted_at` + usuário responsável.

## 9. Segredos e configuração

- Segredos (JWT secret, DB password) via variáveis de ambiente / secret manager.
- Nunca commitados no repositório.

## 10. Checklist mínimo pré-produção

- [ ] HTTPS
- [ ] Hash de senha forte
- [ ] Isolamento por `mei_id` testado
- [ ] CORS restrito
- [ ] Rate limit em auth
- [ ] Logs sem dados sensíveis
- [ ] Backup de banco configurado
