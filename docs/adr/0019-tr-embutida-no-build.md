# 0019. TR do simulador anônimo embutida no build

Data: 2026-12-21

Status: Aceito

## Contexto

O simulador anônimo roda inteiramente no navegador, sem servidor, mas a TR mensal é cadastrada e corrigida pelo administrador no banco. A pendência pedia escolher entre embutir a TR no build ou expor um endpoint público de leitura.

## Decisão

Embutir no build do front-end um **snapshot versionado da TR** para o simulador anônimo. O administrador continua editando a TR no banco para os fluxos autenticados; a atualização do snapshot do simulador anônimo acontece no próximo deploy. Não haverá endpoint público de TR no MVP.

## Alternativas consideradas

1. **Endpoint público de leitura** – mantém a TR sempre atual, mas faz o simulador anônimo depender de rede/servidor e exige abrir uma rota pública com CORS.
2. **Híbrido com fallback** – consulta o endpoint e usa um snapshot se falhar; mais robusto, porém mais complexo para o MVP.

## Consequências

- O simulador anônimo continua funcionando offline e sem depender do back-end.
- A TR vista no simulador anônimo só muda após novo deploy; isso deve ficar claro na documentação e no release.
- O build do front-end precisa incluir uma etapa que gere/atualize o snapshot da TR versionado.

## Referências

- Seção 7 do documento de arquitetura (motor de cálculo e TR)
- RF16 (administração da TR mensal)
- `docs/requisitos/pendencias.md`
