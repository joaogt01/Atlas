# 0021. `bank-rules` no Java dentro do módulo `engine`

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 5 do documento de arquitetura marcava como "suposição a confirmar" se o pacote `bank-rules` existiria nos dois motores, com a mesma forma, dentro do módulo `engine` também no lado Java.

## Decisão

Confirmar que `bank-rules` existe nos dois lados com o mesmo formato:

- **Java:** pacote de domínio puro dentro de `backend/engine`, sem novo módulo Maven e sem dependências de Spring ou JPA, espelhando `frontend-ts/packages/bank-rules`.
- **TypeScript:** pacote `frontend-ts/packages/bank-rules`.

Ambos expõem as mesmas estratégias de `BankRules` e o `BankRegistry` descritos no ADR-0008.

## Alternativas consideradas

1. **Módulo Maven separado `backend/bank-rules`** – isola melhor o pacote, mas adiciona um módulo ao reactor, mais POMs e configuração para um projeto solo com um único banco no MVP.
2. **Manter `bank-rules` apenas no TypeScript** – reduziria duplicação inicial, mas quebraria a simetria entre os motores e a validação dupla exigida pelo ADR-0004.

## Consequências

- `engine` continua sendo o único módulo de domínio puro com cálculo e regras por banco, com cobertura de testes restrita a ele (ADR-0009).
- As fronteiras de pacote devem ser verificadas por ArchUnit no Java e dependency-cruiser/ESLint no TypeScript.
- Se no futuro o pacote crescer a ponto de justificar um módulo próprio, a extração deverá ser decidida em novo ADR.

## Referências

- ADR-0004 (motor de cálculo duplo)
- ADR-0008 (extensibilidade por banco via interfaces de estratégia)
- Seção 5 e seção 7 do documento de arquitetura
