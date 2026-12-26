# 0020. Números no Java com BigInteger e persistência em NUMERIC(20,12)

Data: 2026-12-21

Status: Aceito

## Contexto

O ADR-0005 fixou a escala de 10⁻¹² e a representação em bigint, mas duas pendências continuavam abertas: qual representação usar no Java (`BigInteger`, multiplicação de 128 bits ou checagem de overflow em `long`) e como persistir valores monetários no PostgreSQL (centavos em `BIGINT` ou `NUMERIC`). O `ValorMonetario` já foi implementado em Java usando `BigInteger`.

## Decisão

- **Motor Java:** usar `BigInteger` em escala fixa de 10⁻¹², como já faz `ValorMonetario`; o motor TypeScript usa `bigint` na mesma escala.
- **PostgreSQL:** persistir valores monetários como `NUMERIC(20,12)`, preservando a escala do motor e evitando overflow.

## Alternativas consideradas

1. **`long` com multiplicação de 128 bits (`Math.multiplyHigh`)** – mais performático, porém mais complexo e específico da JVM; não resolveria a persistência.
2. **`long` com checagem manual de overflow** – simples, mas exige cuidado em cada operação e tem risco de erro.
3. **`BIGINT` em centavos** – compacto, mas arredonda para duas casas e exige conversão na fronteira com o motor.
4. **`BIGINT` em escala 10¹²** – mantém a escala do motor, mas o limite de 64 bits (~9,2 milhões em reais) pode estourar em financiamentos imobiliários.

## Consequências

- Operações intermediárias no motor Java não estouram, ao custo de algum overhead de `BigInteger`.
- A persistência preserva exatamente a precisão de 12 casas, com conversão explícita entre `BigInteger` e `BigDecimal`/`NUMERIC` na infraestrutura.
- O limite de precisão de `NUMERIC(20,12)` deve ser validado nos testes de borda; se o domínio precisar de valores maiores, a mudança exige migração e novo ADR.

## Referências

- ADR-0005 (representação numérica em escala fixa)
- Seção 6 e seção 7 do documento de arquitetura
- `backend/engine/src/main/java/com/atlas/engine/monetario/ValorMonetario.java`
