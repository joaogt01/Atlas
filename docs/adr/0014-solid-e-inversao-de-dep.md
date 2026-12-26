# 0014. Princípios SOLID e Inversão de Dependências

Data: 2026-12-21

Status: Aceito

Este documento descreve a aplicação dos princípios SOLID no código-base do projeto Atlas, com ênfase na Inversão de Dependências (D), para garantir modularidade, testabilidade e manutenibilidade.

## Contexto

A aplicação dos princípios SOLID reduz acoplamento, aumenta a reutilização de código e facilita a manutenção e extensão do sistema. A Inversão de Dependências, em particular, permite que módulos de alto nível (ex.: serviços) dependam de abstrações (interfaces) ao invés de implementações concretas, facilitando substituição de componentes sem alterar a lógica de negócio.

## Decisão

1. **Single Responsibility Principle (SRP)**:
   - Cada classe deve ter uma única responsabilidade.
   - Exemplo: `ValorMonetario` representa apenas um valor monetário, sem lógica de negócio (ex.: cálculo de juros). Cálculos são delegados a classes específicas (ex.: `Calculadora`).

2. **Open/Closed Principle (OCP)**:
   - Componentes devem estar abertos para extensão, mas fechados para modificação.
   - Exemplo: O motor de cálculo usa interfaces (ex.: `EstrategiaCalculo`) para permitir novas estratégias sem alterar o código existente.

3. **Liskov Substitution Principle (LSP)**:
   - Subtipos devem ser substituíveis por seus supertipos sem quebrar o comportamento esperado.
   - Exemplo: Implementações de `ProcessadorPagamento` devem garantir que métodos como `processarPagamento()` comportem-se de forma consistente.

4. **Interface Segregation Principle (ISP)**:
   - Evitar interfaces "gordas"; criar interfaces específicas para o uso necessário.
   - Exemplo: `CalculadoraValorMonetario` não depende de `ServicoPagamento` se não for necessário.

5. **Dependency Inversion Principle (DIP)**:
   - Módulos de alto nível não devem depender de módulos de baixo nível; ambos devem depender de abstrações.
   - Exemplo: O serviço `ServicoFinanciamento` depende da interface `Calculadora`, não da implementação concreta `CalculadoraSimples`. Isso permite injetar mocks em testes ou trocar a implementação (ex.: para Stripe ou PagSeguro) sem alterar o serviço.

### Como isso se aplica no projeto Atlas?

- **Motor de cálculo (engine)**:
  - `ValorMonetario` é um modelo de domínio puro (sem dependência de Spring).
  - `Calculadora` é uma interface que define operações (ex.: `calcularJuros()`), implementada por classes como `CalculadoraSimples` ou `CalculadoraCompostos`.
  - Serviços de alto nível (ex.: `ServicoFinanciamento`) dependem da interface `Calculadora`, não da implementação concreta.

- **Injeção de dependências**:
  - O Spring Boot usa `@Autowired` para injetar interfaces (ex.: `@Autowired private Calculadora calculadora;`).
  - Isso permite que, em testes, uma implementação mockada de `Calculadora` seja injetada sem alterar o código de produção.

## Referências

- ADR-0004: Motor de cálculo duplo — define a necessidade de estratégias de cálculo modulares.
- ADR-0009: Estratégia de testes — incentiva testes unitários, que se beneficiam da DIP.