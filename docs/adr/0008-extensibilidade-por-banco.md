# 0008. Extensibilidade por banco via interfaces de estratégia desde o início

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 4 (linha “Extensibilidade por banco”) e a seção 7 do documento de arquitetura descrevem a necessidade de que o sistema suporte a integração com múltiplos bancos (inicialmente apenas Caixa, mas com a possibilidade de adicionar outros no futuro) sem modificar o código‑base principal. A proposta é criar **interfaces de estratégia** que encapsulam as regras específicas de cada banco (taxas, cálculo de juros, validações de produto, etc.). Cada banco terá seu próprio pacote de implementação (por exemplo, `bank-rules` para TypeScript e um módulo correspondente no Java) que implementa essas interfaces. Essa abordagem permite que novas regras sejam aggiunte de forma **modular** e **testável**, mantendo o núcleo do sistema estável.

## Decisão

Projetar extensibilidade por banco via interfaces de estratégia desde o início.

## Alternativas consideradas

1. **Herança de classes bancárias** – faria o módulo principal depender diretamente de subclasses específicas, criando acoplamento forte e dificultando a adição de novos bancos.
2. **Configuração baseada em arquivos externos** – leria arquivos de configuração para definir regras, mas isso limitaria a complexidade das regras que podem ser expressas sem introduzir lógica no código.
3. **Métodos estáticos por banco** – dispersaria lógica espalhada pelo código‑base, tornando a manutenção caótica.

A solução baseada em **interfaces de estratégia** fornece **isolamento**, **testabilidade** (cada estratégia pode ter sua própria suíte de testes) e **extensibilidade** (basta implementar a interface e registrá‑la em um registry). Além disso, garante que as regras de negócio de cada banco permaneçam versionadas e versionáveis de forma independente.

## Consequências

- **Sobrecarga inicial de design**: será necessário definir um conjunto claro de interfaces e contratos antes do primeiro banco ser implementado.
- **Complexidade adicional de registro**: o `BankRegistry` precisa ser configurado (por ex., via SPI ou mapa estático) e mantido ao adicionar novos bancos.
- **Duplicação de lógica de validação**: algumas regras podem se sobrepor entre bancos; a arquitetura incentiva a extração de comportamento comum em super‑interfaces ou classes auxiliares para evitar duplicação.

## Referências

Seção 4 (linha “Extensibilidade por banco”) e seção 7 do documento de arquitetura.