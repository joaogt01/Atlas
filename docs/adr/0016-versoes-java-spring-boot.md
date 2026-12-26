# 0016. Versões da stack: Java 21 LTS e Spring Boot 4.2.0

Data: 2026-12-21

Status: Aceito

## Contexto

A pendência "Versão do Java LTS e versão do Spring Boot a adotar" estava aberta em `docs/requisitos/pendencias.md`. O `pom.xml` da raiz já declara `<java.version>21</java.version>` e usa o `spring-boot-starter-parent` 4.2.0, e o CI e os Dockerfiles foram ajustados para o JDK 21. É preciso fixar essas versões para que código, CI e imagem de produção usem o mesmo ambiente.

## Decisão

Adotar **Java 21 LTS** e **Spring Boot 4.2.0** em todo o projeto.

## Alternativas consideradas

1. **Java 25** – versão mais recente presente no POM original; exigiria atualizar CI e Dockerfiles e poderia reduzir a compatibilidade com ferramentas de análise estática e plugins.
2. **Java 17** – versão LTS anterior, usada no workflow inicial; já não corresponde à configuração do `pom.xml` atual e perderia recursos mais recentes da linguagem.

## Consequências

- Backend, CI, Dockerfiles e ambiente local usam o mesmo JDK 21 e Spring Boot 4.2.0.
- Atualizações de versão passam a exigir decisão explícita e novo ADR, para evitar divergência entre os ambientes.
- O projeto segue em uma versão LTS suportada por mais tempo.

## Referências

- ADR-0002 (stack do back-end: Java com Spring Boot)
- `docs/requisitos/pendencias.md`
- `pom.xml`
