# 0009. Estratégia de testes: pirâmide, gabaritos e cobertura restrita ao motor

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 10 do documento de arquitetura define a política de qualidade do código: **pirâmide de testes**, com foco nas camadas de unidades e propriedade antes de integrar sistemas externos. O documento enfatiza que a maior parte dos testes deve ser **unitária** nos motores (Java e TypeScript), garantindo que as regras de cálculo e validação se comportem conforme especificado. Para validar a correção entre os dois motores, são usados **gabaritos JSON** armazenados em `fixtures/golden/` que são executados por ambos os lados; divergências quebram o CI. A cobertura de testes é **restrita ao motor** (cerca de 90 % nos módulos de cálculo e regras de banco) e não se estende a camadas superiores (ex.: UI) nesta fase inicial.

## Decisão

Adotar estratégia de testes pirâmide, com gabaritos e cobertura restrita ao motor.

## Alternativas consideradas

1. **Teste end‑to‑end completo** – cobriria toda a pilha de UI até o back‑end, mas exigiria infraestrutura adicional, runner de navegador e manutenção de scripts instáveis, o que não se alinha ao objetivo de MVP e custo zero.
2. **Testes de integração apenas nas APIs** – reduziriam a complexidade dos testes de UI, mas não garantiriam consistência dos cálculos no front‑end, permitindo divergências entre cliente e servidor.
3. **Teste manual ou ad‑hoc** – dependeria de revisão humana etênera, violando a política de CI bloqueante descrita na seção 10.

A alternativa selecionada oferece **rapidez de feedback**, **detecção precoce de regressões** nos cálculos financeiros e **facilidade de CI** (gabaritos são parte do pipeline). O trade‑off principal é a ausência de teste de fluxo completo do usuário, o que será abordado em fases posteriores quando houver recursos para automatizar testes de UI.

## Consequências

- **Garantia de consistência**: divergências entre os dois motores resultam em falha de build, forçando correção antes do merge.
- **Manutenção de fixtures**: os arquivos de gabarito precisam ser atualizados de forma coordenada; alterações exigirão aprovação explícita em pull request.
- **Foco limitado em UI**: testes de usabilidade ou de fluxos de usuário serão adiamidos para fases posteriores; isso pode deixar lacunas de regressão UI não capturadas inicialmente.

## Referências

Seção 10 do documento de arquitetura.