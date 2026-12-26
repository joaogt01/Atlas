# 0013. Administração mínima via CLI, sem telas de auditoria no MVP

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 13 do documento de arquitetura descreve a necessidade de **administração mínima** que possa ser feita via linha de comando (CLI), sem exposição de telas de auditoria no front‑end. Isso atende ao requisito de **minimização de interfaces** e evita a complexidade de construir UI completas de auditoria durante o MVP. As ações administrativas previstas incluem cadastro de índices, suspensão ou exclusão de contas, e reautenticação de senhas. Embora a documentação mencione a possibilidade de telas de auditoria futuramente, elas ficam fora do escopo inicial.

## Decisão

Implementar administração mínima via CLI, sem telas de auditoria no MVP.

## Alternativas consideradas

1. **Construir UI completa de auditoria** – forneceria experiência visual mais amigável, mas demandaria tempo de desenvolvimento significativo e aumentaria a carga de testes, o que não é viável no MVP com recursos limitados.
2. **Expor apenas comandos de API sem CLI** – limitaria a flexibilidade para scripts automatizados e dificultaria tarefas de manutenção que podem ser automatizadas via terminal.
3. **Mantém telas de auditoria já implementadas** – violaria a decisão de manter o MVP enxuto e poderia introduzir funcionalidades desnecessárias.

A escolha da **CLI** oferece **agilidade**, **automatização** de tarefas administrativas e **menor superfície de ataque** (menos UI exposta). Contudo, requer que o usuário tenha acesso a um terminal e conheça os comandos, o que pode ser um ponto de atrito para usuários menos técnicos, mas isso será mitigado pela documentação clara e scripts de apoio.

## Consequências

- **Operações de admin centralizadas**: todas as ações de gestão de contas e índices serão executadas via CLI, permitindo scripts de backup, limpeza e auditoria automatizada.
- **Curva de aprendizado**: usuários precisarão familiarizar‑se com os comandos da CLI; a documentação deverá ser completa e incluir exemplos de uso.
- **Escalabilidade limitada**: a abordagem CLI é suficiente para o MVP, mas pode precisar ser complementada por UI ou API de admin em fases posteriores.

## Referências

Seção 13 do documento de arquitetura.