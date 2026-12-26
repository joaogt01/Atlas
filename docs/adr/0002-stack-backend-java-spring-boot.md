# 0002. Stack do back-end: Java com Spring Boot

Data: 2026-12-21

Status: Aceito

## Contexto

O projeto precisa de um back-end robusto, com ecossistema maduro, grande comunidade e suporte a recursos empresariais como transações, segurança e integração fácil com bancos de dados. Adicionalmente, a escolha precisa ser compatível com as restrições de custo zero e enable quick onboarding for a solo developer. A documentação indica que a stack deve ser Java com Spring Boot, uma escolha que substitui uma avaliação anterior de NestJS e que já está alinhada com as decisões de arquitetura da versão 0.3, especialmente na seção 15.1 que detalha os substitutos.

## Decisão

Utilizar Java com Spring Boot para o back-end.

## Alternativas consideradas

Explorar Node.js com NestJS; usar Python com FastAPI; permanecer com uma stack mais lightweight como Flask. Cada alternativa trazia either maior curva de aprendizado, menor maturidade de integração com bancos regulados ou maiores custos de operação em ambientes de produção free tier, além de exigir reescrita de componentes já prototipados em Java.

## Consequências

A escolha de Java/Spring Boot garante acesso a um rico ecossistema de bibliotecas, ferramentas de monitoramento e suporte empresarial, permitindo implementar regras de negócio complexas, transações ACID e integração com o PostgreSQL de forma direta. O principal trade‑off é um maior peso inicial no container Docker e um tempo de build mais longo, mas isso é compensado pelo ambiente de desenvolvimento estabelecido e pela compatibilidade com as ferramentas de CI já definidas.

## Referências

Seção 4 (linha "Back-end") e seção 15.1 do documento de arquitetura.