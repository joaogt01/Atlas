# Atlas — App de Financiamento Imobiliário

Aplicação web de acompanhamento de financiamento imobiliário: back-end em Java com Spring Boot (monólito modular) e front-end em React/Vite servido pelo próprio Spring Boot.

## Documentação

- [Documento de arquitetura](docs/arquitetura.md)
- [Requisitos funcionais](docs/requisitos/funcionais.md)
- [Requisitos não funcionais](docs/requisitos/nao-funcionais.md)
- [Pendências](docs/requisitos/pendencias.md)
- [Decisões de arquitetura (ADRs)](docs/adr/README.md)
- [Contrato HTTP (OpenAPI)](docs/openapi.yaml)

## Estrutura do repositório

- `backend/engine`: motor de cálculo Java e regras de banco (domínio puro).
- `backend/front`: compila o React e empacota os assets no build Maven.
- `backend/app`: API Spring Boot, que também serve o front-end.
- `frontend-ts`: aplicação React/Vite e pacotes TypeScript.
- `fixtures/golden`: gabaritos JSON compartilhados pelos dois motores.
- `docs`: arquitetura, requisitos, ADRs, contrato OpenAPI e runbooks.

## Como rodar localmente

Pré-requisitos: Java 21, Node.js 22 e npm.

Build completo (front-end, backend e testes):

```bash
./mvnw -B verify
```

Executar a aplicação empacotada:

```bash
./mvnw -B clean package
java -jar backend/app/target/atlas-app-*.jar
```

Durante o desenvolvimento do front-end, o Vite faz proxy de `/health` e `/api`
para `http://localhost:8080`:

```bash
./mvnw -B clean package -DskipTests
java -jar backend/app/target/atlas-app-*.jar
cd frontend-ts && npm run dev
```

Contrato HTTP: [`docs/openapi.yaml`](docs/openapi.yaml).

## Como contribuir

Ver `CLAUDE.md` para o fluxo de branches, convenção de commits e o que o CI verifica antes do merge.
