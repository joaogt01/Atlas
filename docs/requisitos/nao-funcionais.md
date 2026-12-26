# Requisitos Não Funcionais

## Correção Financeira
- É o maior risco do produto. Valores devem ser representados em escala fixa (seção 7) e submetidos a arredondamento explícito por banco e validação contra bases oficiais.

## Custo
- Zero no início, usando planos gratuitos. As condições dos planos gratuitos mudam com frequência e devem ser confirmadas antes da contratação.

## Desempenho
- O cálculo de até 360 parcelas deve ser praticamente instantâneo e rodar também no navegador.

## Privacidade
- Guardar o mínimo possível de dados e estar dentro da LGPD.

## Disponibilidade
- Sem meta rígida. É aceita a primeira requisição lenta após inatividade (cold start) no host gratuito.

## Observabilidade
- Logs estruturados e ferramenta externa de erros com remoção de dados sensíveis (scrubbing). Sem monitor externo contínuo no MVP.

## Manutenibilidade
- Projeto solo, com estrutura modular, testes automatizados e CI bloqueante.

## Extensibilidade
- Adicionar um novo banco sem alterar o motor de cálculo.