# 0006. Modelo de dados por fatos e eventos, sem persistir o cronograma completo

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 4 do documento de arquitetura (“Por que recalcular em vez de persistir o cronograma”) explica que armazenar o cronograma completo exigiria atualizar centenas de linhas sempre que houver mudança em taxas, amortização ou fases da obra. Em vez disso, o modelo propõe registrar **fatos** (ex.: medição de obra, pagamento de parcela, alteração de índice) e **eventos** (assinatura de contrato, início da obra). O **motor de cálculo** então recomputa o futuro a partir desses fatos, garantindo que o cronograma sempre reflita o estado atual e as regras de negócio mais recentes. A seção 6 reforça a ideia de minimização de dados, indicando que apenas o necessário deve ser persistido.

## Decisão

Adotar modelo de dados por fatos e eventos, sem persistir o cronograma completo.

## Alternativas consideradas

1. **Persistir o cronograma inteiro** – cada linha de parcelas seria gravada em uma tabela específica. Essa abordagem simplifica leituras imediatatas, mas gera alta manutenção: qualquer alteração nas regras de cálculo (ex.: taxa, estratégia de amortização) exigiria scripts de migração massiva e aumentaria o risco de inconsistência.
2. **Armazenar apenas aggregates** – manter resumos como “saldo devedor” e “parcelas pagas”. Embora reduzam o volume de dados, ainda precisariam ser atualizados em cascata sempre que um fato ocorresse, e perderia‑se a trilha de auditoria completa.
3. **Modelo de fatos e eventos** – registrar immutable events (ex.: `WorkMeasurementAdded`, `ExtraPaymentApplied`) e usar um projeção para gerar o estado corrente quando necessário. Essa abordagem oferece **rastreabilidade completa**, **facilidade de auditoria** e **calculabilidade sob demanda**, alinhando‑se ao princípio de minimização descrito na seção 6.

A escolha pelo **modelo de fatos e eventos** atende aos requisitos de **escalabilidade** (não há necessidade de linhas fixingas), **rastreabilidade** (cada mudança fica registrada) e **flexibilidade** (novas regras podem ser aplicadas reativamente ao reprocessar eventos).

## Consequências

- **Cálculo sempre atualizado**: o cronograma será gerado a partir dos eventos mais recentes, garantindo que quaisquer ajustes nas taxas ou estratégias reflitam imediatamente o novo cenário.
- **Complexidade de leitura**: obtener o estado completo pode exigir reprocessar uma sequência de eventos; isso será encapsulado em serviços ou query handlers para expor vistas predefinidas (ex.: “visão resumo”).
- **Armazenamento adicional de eventos**: embora evite tabelas extensas de parcelas, ainda será necessário armazenar eventos; contudo, eles são pequenos e podem ser particionados por tempo ou tipo.

## Referências

Seção 4 (“Por que recalcular em vez de persistir o cronograma”) e seção 6 do documento de arquitetura.