# Instruções para o Claude Code neste repositório

## Antes de qualquer mudança de arquitetura

Este projeto documenta decisões como ADR em `docs/adr/`. Antes de mudar algo que já tem um ADR aceito (stack, modelo de dados, estratégia de cálculo, branches, deploy), pare e pergunte ao usuário, em vez de decidir sozinho. Se o usuário confirmar a mudança, abra um novo ADR com o próximo número e marque o antigo como "Substituído por ADR-NNNN" — nunca edite ou apague um ADR aceito.

## Fluxo de branches

- `feature/<nome-curto>` a partir de `develop`; PR com squash merge; branch apagada depois.
- `hotfix/<nome-curto>` a partir de `main`; PR em `main`; depois mesclar (ou cherry-pick) em `develop`.
- Release: PR de `develop` para `main`; a tag SemVer é criada no merge.
- `main` e `develop` são protegidas: sem push direto.

## Commits

Convenção recomendada (Conventional Commits): `feat:`, `fix:`, `chore:`, `refactor:`, `test:`, `docs:`. Não bloqueante no CI, mas facilita escrever o changelog da release.

## O que o CI verifica antes do merge

O workflow `.github/workflows/ci.yml` executa:

- build e testes do back-end e empacotamento do front-end via `./mvnw -B verify` (JUnit);
- geração dos tipos TypeScript a partir de `docs/openapi.yaml` e verificação de que `frontend-ts/packages/shared/src/api.ts` está atualizado;
- lint do front-end (`npm run lint`, ESLint);
- testes do front-end (`npm test`, Vitest).

Ainda não estão no CI, conforme planejado na seção 10 do documento de arquitetura: testes de propriedade (jqwik/fast-check), gabaritos golden (perfil Maven `golden`), testes de integração com Testcontainers, varredura de segredos, verificação de dependências vulneráveis, análise estática Java (Checkstyle/SpotBugs) e build da imagem Docker em todo PR.

## Motor de cálculo

Há dois motores (Java no servidor, TypeScript no navegador) que devem concordar nos mesmos gabaritos JSON em `fixtures/golden/`. Uma mudança em um motor sem a mudança equivalente no outro quebra o CI por divergência — isso é esperado e correto, não é para ser contornado.

## Numeração e dinheiro

Todo valor monetário usa a representação de escala fixa definida no ADR-0005. Nunca usar `float`/`double` para dinheiro em nenhum dos dois motores.

## Dúvida sobre requisito

Antes de implementar um requisito, conferir `docs/requisitos/funcionais.md` e `docs/requisitos/nao-funcionais.md`. Se o requisito não estiver lá, ou estiver em `docs/requisitos/pendencias.md`, perguntar ao usuário antes de assumir um comportamento.