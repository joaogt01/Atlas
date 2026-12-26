# 0017. Build do front-end com Vite

Data: 2026-12-21

Status: Aceito

## Contexto

O front-end React é servido pelo Spring Boot (ADR-0003), e `frontend-ts/` ainda contém apenas um `package.json` provisório. A pendência "Ferramenta de build do React dentro do módulo `front`" precisava ser decidida antes de estruturar os pacotes TypeScript e o hello world de ponta a ponta.

## Decisão

Usar **Vite** como ferramenta de build do front-end React dentro de `frontend-ts/`, gerando assets estáticos que o módulo Maven `backend/front` copia/empacota para o `atlas-app`.

## Alternativas consideradas

1. **Create React App** – descontinuado e sem evolução; não é recomendado para projetos novos.
2. **Next.js** – já substituído na arquitetura 0.2; exigiria servidor Node/BFF e contraria o ADR-0003.
3. **Parcel** – menos configuração inicial, porém com ecossistema menor e integração menos direta com o padrão de testes do projeto.
4. **Webpack manual** – controle total, mas aumenta a configuração e a manutenção sem ganho no MVP.

## Consequências

- O build do front-end passa a ser `vite build`, com saída de assets estáticos consumidos pelo Spring Boot.
- O módulo `backend/front` precisa invocar o build do front-end durante o `package` do Maven.
- O ambiente de desenvolvimento e os testes do front-end usam o ecossistema Vite/Vitest, alinhado às ferramentas da seção 10 do plano.

## Referências

- ADR-0003 (front-end React servido pelo Spring Boot)
- Seção 5 do documento de arquitetura (estrutura do repositório)
- `docs/requisitos/pendencias.md`
