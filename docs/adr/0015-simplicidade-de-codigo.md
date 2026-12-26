# 0015. Simplicidade de Código

Data: 2026-12-21

Status: Aceito

## Contexto

A complexidade excessiva no código dificulta a manutenção, aumenta a chance de bugs, e impede o onboarding de novos membros (juniors, estagiários). Priorizar a simplicidade garante que qualquer desenvolvedor possa ler, entender e modificar o código sem depender de conhecimento profundo do domínio ou de padrões avançados.

## Decisão

1. **Clareza sobre brevidade**:  
   - Nomes de variáveis, métodos e classes devem ser autoexplicativos (ex.: `calcularJuros()` em vez de `calc()`).  
   - Evitar abreviações ou termos obscuros que exigem contexto para compreensão.

2. **Estrutura simples**:  
   - Evitar arquivos com múltiplas responsabilidades (ex.: classes que fazem cálculo, validação e persistência).  
   - Separar responsabilidades em classes menores e bem nomeadas (ex.: `CalculadoraValorMonetario` apenas calcula, `ValidadorValorMonetario` valida).

3. **Comentários estratégicos**:  
   - Usar comentários apenas para explicar *por que* algo é feito, não *o que* é feito (o código já deve ser claro).  
   - Evitar comentários redundantes (ex.: `// incrementa o valor` ao lado de `value++`).

4. **Evitar complexidade desnecessária**:  
   - Não introduzir padrões de design (ex.: Strategy, Observer) sem necessidade clara.  
   - Preferir soluções diretas (ex.: `if-else` simples) em vez de abstrações excessivas.

5. **Tamanho de arquivos e quantidade**:  
   - É aceitável que arquivos sejam maiores ou que haja mais arquivos, desde que cada um tenha uma única responsabilidade clara.  
   - Não compactar código para reduzir linhas — isso prejudica legibilidade.

## Consequências

- **Positivo**:  
  - Novos desenvolvedores (juniors/estagiários) compreendem o código rapidamente.  
  - Revisões de código são mais rápidas e menos propensas a erros.  
  - Manutenção e extensão do sistema são mais fáceis.  

- **Negativo**:  
  - Tamanho maior dos arquivos e maior número de arquivos podem aumentar o tempo inicial de desenvolvimento.  
  - Possível redundância em implementações simples (mas isso é aceitável para legibilidade).

## Como aplicar

- Ao escrever um novo módulo ou refatorar código existente:  
  1. Pergunte: "Um junior poderia entender isso sem documentação adicional?"  
  2. Simplifique nomes, estruturas e lógica, mesmo que isso aumente o tamanho.  
  3. Evite abstrações prematuras — implemente apenas o necessário para atender ao requisito atual.  

- Em PRs:  
  - Certifique-se de que o código está claro mesmo sem conhecimento prévio do domínio do projeto.  
  - Se precisar de explicação em comentários ou README, reavalie a simplicidade do código.

## Referências

- ADR-0004: Motor de cálculo duplo — motiva a separação clara de responsabilidades.  
- ADR-0009: Estratégia de testes — incentiva testes unitários, que se beneficiam de código simples e modular.