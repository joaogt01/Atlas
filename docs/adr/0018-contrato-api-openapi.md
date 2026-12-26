# 0018. Contrato da API em OpenAPI 3.1

Data: 2026-12-21

Status: Aceito

## Contexto

Java e TypeScript compartilham contrato na API, e a pendência "Formato dos contratos da API compartilhados" precisava ser fechada antes de criar os endpoints do hello world e o pacote `shared`. Sem uma fonte de verdade, os tipos do front-end e os DTOs do back-end podem divergir.

## Decisão

Usar **OpenAPI 3.1** como fonte de verdade dos contratos da API. O contrato fica versionado no repositório, é usado para gerar os tipos TypeScript consumidos pelo front-end e passa a ser validado no CI. Erros seguem Problem Details (RFC 9457, `application/problem+json`), conforme a seção 9 do documento de arquitetura.

## Alternativas consideradas

1. **JSON Schema** – mais leve e bom para validar payloads, porém menos padronizado para descrever rotas HTTP, respostas e erros; exigiria mais cola manual entre Java e TypeScript.
2. **Tipos duplicados manualmente** – menor configuração inicial, mas aumenta o risco de divergência entre back-end e front-end.

## Consequências

- O contrato da API vira um artefato revisável em PR e validado pelo CI.
- Tipos TypeScript passam a ser gerados a partir do OpenAPI, reduzindo divergência com os DTOs Java.
- Novos endpoints e formatos de erro exigem atualização explícita do contrato.

## Referências

- Seção 9 do documento de arquitetura (API)
- ADR-0004 (motor de cálculo duplo)
- `docs/requisitos/pendencias.md`
