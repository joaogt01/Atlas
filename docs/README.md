# Documentação

Guia versionado da documentação do projeto **Atlas — App de Financiamento Imobiliário**.

## Estrutura

- [`arquitetura.md`](arquitetura.md) — documento de arquitetura completo: visão e escopo, requisitos, decisões, modelo de dados, motor de cálculo, API, testes e CI, deploy, segurança, roadmap e pendências.
- `requisitos/`
  - [`funcionais.md`](requisitos/funcionais.md) — requisitos funcionais (RF01–RF17).
  - [`nao-funcionais.md`](requisitos/nao-funcionais.md) — requisitos não funcionais.
  - [`pendencias.md`](requisitos/pendencias.md) — lista canônica de pendências abertas ou adiadas.
- [`adr/`](adr/README.md) — registros de decisão de arquitetura (ADRs 0001–0023).
- `runbooks/`
  - [`deploy.md`](runbooks/deploy.md) — procedimento de deploy manual por tag.
  - [`rollback.md`](runbooks/rollback.md) — procedimento de rollback automático e manual.
  - [`migracao-de-banco.md`](runbooks/migracao-de-banco.md) — checklist de migração de banco.
- [`openapi.yaml`](openapi.yaml) — contrato HTTP da API em OpenAPI 3.1.
- [`CLAUDE.md`](../CLAUDE.md) — instruções para agentes e contribuição neste repositório.
- [`README.md`](../README.md) — visão geral e como rodar o projeto localmente.

## Como navegar

- Cada ADR referencia as seções relevantes de `docs/arquitetura.md` para contexto.
- Os runbooks contêm checklists; siga-os durante releases e migrações.
- Em caso de dúvida sobre requisito, consulte `docs/requisitos/` antes de implementar; itens em `pendencias.md` exigem confirmação do usuário.
