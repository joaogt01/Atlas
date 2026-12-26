# 0003. Front-end React servido pelo Spring Boot

Data: 2026-12-21

Status: Aceito

## Contexto

O projeto هو تطبيق ويب يهدف إلى تقديم محاكاة تمويل عقاري للعملاء. متطلبات المستخدم تتطلب واجهة تفاعلية وديناميكية مع مخططات ورسوم بيانية. تم اختيار React لكونه بيئة تطوير frentewidely used and podporaneci для komponentbased development. Hostear el front-end junto con el back-end en un único contenedor simplifica el proceso de CI/CD e evita la necesidad de un servidor independiente o una infraestructura adicional, que serían más costosas en las fases iniciales del MVP.

Además, la arquitectura indica que el front-end debe ser servido por Spring Boot sin usar Next.js ni un BFF (Backend-for-Frontend). Esta elección reduce la complejidad operativa y alinea el despliegue con el mismo pipeline de versionamento y release descrito en la sección 4 y 15.1.

## Decisão

Servir o front-end React pelo Spring Boot, sem nächsten.js nem BFF.

## Alternativas consideradas

1. **Next.js como aplicação separada** – exigiria um segundo processo, configuração adicional de roteamento e deploy separado, aumentando custos de infraestrutura e complexidade de versionamento.
2. **Aplicação Node/Express como BFF** – introduziria um layer adicional que não traz benefícios claros no MVP, além de duplicar a responsabilidade de servir assets estáticos.
3. **Serviço serverless para o front-end (ex.: Cloudflare Workers)** – não seria compatível com a estratégia de deploy manual por tag descrita na seção 11, que depende de uma única imagem de contêiner que inclui tanto back-end quanto front-end.

## Consequências

- **Simplicidade de implantação**: um único artefato Docker contendo both o back-end e o front-end permite deploy manual por tag (seção 11) sem etapas externas.
- **Uniformidade de versionamento**: a mesma tag SemVer controla tanto a lógica de negócio quanto a apresentação, facilitando o rollback automático descrito na seção 11.
- **Limitação de ferramentas avançadas de front-end**: recursos como hot‑module replacement ou build-specific optimizações de Next.js não estão disponíveis, mas isso é aceitável para o escopo inicial do MVP.

## Referências

Seção 4 (linha "Front-end") e seção 15.1 do documento de arquitetura.