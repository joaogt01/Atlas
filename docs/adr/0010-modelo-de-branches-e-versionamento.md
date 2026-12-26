# 0010. Modelo de branches (GitFlow simplificado) e versionamento SemVer

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 4 do documento de arquitetura apresenta a necessidade de um **fluxo de branches** que garanta que `main` e `develop` permaneçam protegidos (sem push direto) e que novas funcionalidades sejam desenvolvidas em ramificações curtas (`feature/*`). A descrição de “Versionamento e releases” indica a adoção de **SemVer** (`vX.Y.Z`) e a criação de tags somente após merge de um PR de release (`develop` → `main`). Essas práticas evitam alterações acidentais em produção e permitem que o histórico de mudanças seja rastreável, o que é essencial para um projeto solo que ainda não tem revisores externos.

## Decisão

Adotar modelo de branches GitFlow simplificado e versionamento SemVer.

## Alternativas consideradas

1. **Trunk‑based development** – todos os desenvolvedores committariam diretamente em `main`. Embora simplifique o fluxo, aumenta o risco de instabilidade em produção e não permite isolar features antes do deployment.
2. **GitHub Flow puro (feature branches sem `develop`)** – criaria branches por feature e faria merge direto em `main` após revisão. Isso eliminaria a necessidade de `develop` mas perderia a barreira de proteção que `develop` oferece para integrar múltiplas features antes de um release.
3. **GitLab Flow ou outras extensões** – introduziriam ferramentas adicionais e complexidade de configuração que não são necessárias no contexto atual de custos zero.

A proposta escolhida — **GitFlow simplificado com `develop` como branch de integração e merges via PR, usando tags SemVer apenas ao lançar em `main`** — equilibra **segurança** (proteção de branches críticas), **visibilidade** (PRs servem como ponto de revisão) e **rastreabilidade** (tags ligam releases a commits específicos).

## Consequências

- **Sobrecarga de gerenciamento de branches**: desenvolvedores precisarão seguir a convenção de nomes (`feature/<nome>`, `hotfix/<nome>`) e garantir que PRs sejam criados para cada alteração que alters `develop` ou `main`.
- **Dependência de pull requests**: mesmo sendo um projeto solo, o hábito de abrir PRs e revisar mudanças antes do merge ajuda a detectar erros de lógica ou quebrar mudanças de API.
- **Carga adicional ao criar tags**: embora automatizada em parte pelo workflow, a criação de tags SemVer requer atenção manual para atualizar o número da versão e escrever o changelog, o que pode introduzir atrasos caso esquecido.

## Referências

Seção 4 e “Fluxo de branches” / “Versionamento e releases” do documento de arquitetura.