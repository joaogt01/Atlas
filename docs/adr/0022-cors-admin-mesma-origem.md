# 0022. CORS das rotas `/admin` restrito à mesma origem

Data: 2026-12-21

Status: Aceito

## Contexto

A sessão usa cookie `httpOnly`, e as rotas `/admin` exigem papel admin e reautenticação. A pendência questionava se `/admin` deveria aceitar chamadas de qualquer origem, por causa das chamadas da CLI de administração.

## Decisão

Restringir as rotas `/admin` à **mesma origem** do front-end servido pelo Spring Boot, sem liberar CORS para origens externas. A CLI de administração acessa `/admin` diretamente fora do navegador, portanto não depende de CORS. A proteção CSRF do fluxo com cookie continua obrigatória.

## Alternativas consideradas

1. **Allowlist configurável de origens** – útil para ferramentas web externas controladas, mas adiciona configuração sem necessidade no MVP.
2. **Aceitar qualquer origem** – confiaria apenas em JWT, papel admin e reautenticação; amplia a superfície de ataque com cookie de sessão.

## Consequências

- O front-end servido pelo Spring Boot e a CLI continuam funcionando sem mudança de origem.
- Ferramentas browser externas não conseguem chamar `/admin`; se isso for necessário no futuro, a mudança exige decisão e novo ADR.
- A superfície de CORS fica reduzida, mantendo a proteção CSRF como segunda camada.

## Referências

- Seção 9, seção 12 e seção 13 do documento de arquitetura
- ADR-0007 (autenticação com JWT e refresh rotativo)
- `docs/requisitos/pendencias.md`
