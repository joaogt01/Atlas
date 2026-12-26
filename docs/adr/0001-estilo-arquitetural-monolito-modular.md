# 0001. Estilo arquitetural: monólito modular

Data: 2026-12-21

Status: Aceito

## Contexto

O projeto é desenvolvido por uma pessoa, com expectativa de até 100 usuários nos primeiros meses e objetivo de custo zero nas fases iniciais. A arquitetura deve ser simples de operar, fácil de versionar e suficientemente modular para permitir evoluções controladas sem Introduzir complexidade excesiva.

## Decisão

Adotar uma arquitetura monólito modular.

## Alternativas consideradas

Manter uma arquitetura monolítica totalmente acoplada; migrar para microserviços; usar uma arquitetura baseada em serverless. Cada alternativa aumentaria a sobrecarga operacional, exigiria infraestrutura adicional ou introduziria latência de desenvolvimento que não se alinha ao objetivo de MVP e ao recurso disponível.

## Consequências

A adoção de um monólito modular garante um modelo de código enxuto, facilidade de build e deploy único, e permite que decisões de versionamento e CI sejam mais diretas. Limita a possibilidade de escalar partes individuais da aplicação, mas cobre o escopo esperado até a conclusão da Fase 0.

## Referências

Seção 4, linha “Estilo geral” do documento de arquitetura; seção 15.1 (decisões de migração na versão 0.3).