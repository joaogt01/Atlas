# 0023. Operação do MVP: Render, Resend, GitHub Deployments e health check

Data: 2026-12-21

Status: Aceito

## Contexto

O ADR-0011 definiu deploy manual por tag com rollback automático, mas deixava em aberto decisões operacionais: host gratuito do back-end, provedor de e-mail transacional, local de registro da tag em produção e política inicial de timeout/tentativas do health check. A arquitetura aceita cold start em host gratuito e exige custo zero no início.

## Decisão

- **Host do back-end:** Render, em serviço web com contêiner Docker no plano gratuito; cold start é aceito, e os limites atuais do plano devem ser conferidos antes de contratar.
- **E-mail transacional:** Resend para códigos de confirmação e recuperação, com limites do plano gratuito conferidos antes de produção; o domínio próprio com SPF e DKIM é pré-requisito para abrir o cadastro a usuários reais.
- **Estado da tag em produção:** registrar a tag como *deployment* no ambiente `production` do GitHub Actions; o workflow consulta o último deployment bem-sucedido para decidir a versão de rollback.
- **Health check e rollback:** 6 tentativas com intervalo de 15 segundos (janela total de 90 segundos); se falhar dentro da janela, o workflow volta automaticamente para a tag anterior, sem nova tentativa automática.

## Alternativas consideradas

1. **Outros hosts gratuitos (Fly.io, Railway, Koyeb)** – viáveis, mas dependem das condições gratuitas vigentes; Render foi escolhido como padrão inicial, sujeito a revisão antes do deploy.
2. **Brevo ou Mailjet** – também atendem envio transacional; Resend foi escolhido pela API simples, sujeito à confirmação dos limites atuais.
3. **Variável de ambiente do host ou arquivo externo para a tag em produção** – simples, porém acopla o estado ao host ou exige sincronização manual; GitHub Deployments mantém o histórico no próprio GitHub.
4. **Outras janelas de health check** – a janela de 90 segundos equilibra cold start do Render e rapidez do rollback; poderá ser recalibrada com dados reais.

## Consequências

- O workflow de deploy usará permissões para registrar deployments (`deployments: write`) e consultar o ambiente `production`.
- A primeira requisição após inatividade pode ser lenta; o front-end deve mostrar estado de carregamento amigável.
- Se o cold start observado exigir mais de 90 segundos, o tempo de espera e o número de tentativas deverão ser recalibrados em novo ADR.
- A abertura do cadastro fica condicionada à configuração de domínio próprio, SPF/DKIM e política de privacidade/termos de uso.

## Referências

- ADR-0011 (deploy manual por tag com rollback automático)
- Seções 10, 11 e 12 do documento de arquitetura
- `docs/runbooks/deploy.md` e `docs/runbooks/rollback.md`
- `docs/requisitos/pendencias.md`
