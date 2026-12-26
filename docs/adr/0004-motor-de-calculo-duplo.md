# 0004. Motor de cálculo duplo (Java e TypeScript) com gabaritos JSON compartilhados

Data: 2026-12-21

Status: Aceito

## Contexto

O projeto precisa de cálculos financeiros precisos tanto no front‑end (TypeScript) quanto no back‑end (Java). Para garantir consistência, ambos os motores devem ler e escrever nos mesmos gabaritos JSON armazenados em `fixtures/golden/`. Essa abordagem permite que um motor valide o outro; caso haja divergência, o resultado do servidor prevalece e o evento é gravado, mantendo uma única fonte de verdade. A seção 4 (linha “Motor de cálculo”) descreve a necessidade de um motor duplo e a seção 7 detalha a estratégia de cálculo híbrido, incluindo a escolha de representar valores com escala fixa e os cuidados com overflow.

## Decisão

Implementar motor de cálculo duplo em Java e TypeScript com gabaritos JSON compartilhados.

## Alternativas consideradas

1. **Motor único em Java** – simplificaria a infraestrutura, mas não atenderia ao requisito de que o cálculo também ocorra no navegador para visualização imediata.
2. **Motor único em TypeScript sem validação no back‑end** – reduziria a carga de desenvolvimento, porém abriria espaço para inconsistências entre os cálculos do cliente e do servidor.
3. **Sincronização via API em tempo real** – exigiria infraestrutura adicional e complicaria o pipeline de CI, além de violar a diretriz de “custo zero” no MVP.

A escolha do modelo duplo com gabaritos compartilhados oferece **consistência cross‑platform**, **detecção precoce de divergências** e **manutenção de um único contrato de teste** (os JSONs de `fixtures/golden/` são executados por ambos os motores). O trade‑off principal é a necessidade de manter duas implementações simultâneas, mas isso é compensado pela garantia de integridade dos cálculos financeiros.

## Consequências

- **Garantia de integridade**: qualquer discrepância entre os resultados dos dois motores é capturada pelo CI, que falha se houver divergência nos gabaritos.
- **Complexidade de manutenção**: duas bases de código precisam ser mantidas sincronizadas em termos de lógica de cálculo e versionamento.
- **Dependência de fixtures**: mudanças nos gabaritos exigem revisão conjunta e aprovação explícita em pull request.

## Referências

Seção 4 (linha “Motor de cálculo”) e seção 7 do documento de arquitetura.