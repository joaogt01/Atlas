# 0005. Representação numérica em escala fixa (bigint, 12 casas decimais)

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 7 do documento de arquitetura descreve a necessidade de representar valores monetários com precisão, evitando erros de ponto flutuante. Dois motores – Java no back‑end e TypeScript no navegador – precisam concordar sobre o formato interno. O risco técnico destacado inclui overflow ao usar `long` em Java: o tipo `long` suporta até ~9,2 × 10¹⁸, e ao aplicar a escala fixa de 10⁻¹² (12 casas decimais) o valor inteiro máximo suportável seria cerca de 9,2 × 10⁶, o que pode ser ultrapassado em cálculos de amortização em grandes períodos. Por isso são avaliadas três abordagens: usar `BigInteger`, usar a função `Math.multiplyHigh` para multiplicação de 128 bits, ou implementar verificação explícita de overflow antes de cada operação. A decisão deveser tomada antes de codificar o motor Java para que os testes de borda estejam em vigor.

## Decisão

Usar representação numérica em escala fixa com `bigint` e 12 casas decimais.

## Alternativas consideradas

1. **`BigInteger`** – oferece precisão arbitrária, mas tem overhead de desempenho e exige ajustes na API de cálculo.
2. **Multiplicação de 128 bits (`Math.multiplyHigh`)** – pode ser mais eficiente, mas não está disponível em TypeScript e exigiria polyfill.
3. **Verificação de overflow manual** – adiciona código de validação em cada operação, aumentando a complexidade, mas elimina dependência de tipos maiores.

A alternativa escolhida – **`bigint` com 12 casas decimais** – equilibra precisão e performance nas linguagens alvo, permitindo que ambos os motores compartilhem o mesmo contrato de dados sem depender de bibliotecas externas. Essa escolha será validada por testes de propriedade que garantem que somas, subtrações e multiplicações permanecem dentro dos limites esperados.

## Consequências

- **Consistência de cálculos**: ambos os motores usarão o mesmo modelo numérico, evitando divergências que quebrariam o CI.
- **Complexidade de overflow**: será necessário implementar verificações de overflow no Java e convencer‑se de que `bigint` em TypeScript comporta os mesmos limites; testes de borda Cobrirão casos extremos.
- **Impacto na API**: os métodos que aceitam valores monetários terão assinaturas que refletem escala fixa (por exemplo, `long` em Java convertido para `bigint` em TypeScript), exigindo adaptações nos serviços de domínio.

## Referências

Seção 7 do documento de arquitetura, incluindo o parágrafo sobre risco de overflow em `long` e as discussões sobre `BigInteger`, multiplicação de 128 bits ou verificação de overflow.