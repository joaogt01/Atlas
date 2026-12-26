# 0011. Deploy manual por tag com rollback automático por verificação de saúde

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 11 do documento de arquitetura descreve o processo de **deploy manual por tag** e a mecanismo de **rollback automático** acionado pela verificação de saúde. Um ponto importante destacado é o **limite conhecido sobre migrações incompatíveis**: o rollback automático reverte apenas a imagem da aplicação, não a migração de banco. Portanto, qualquer migração que quebre compatibilidade com a versão anterior deve ser tratada como risco especial e exigir dump prévio e rollback manual. O workflow de deploy registra a tag atualmente em produção antes de iniciar a migração, para que, em caso de falha, ele possa restaurar a versão anterior automaticamente. Essa estratégia permite minimizar o tempo de indisponibilidade, mas não elimina a necessidade de testes cuidadosos de migrações.

## Decisão

Deploy manual por tag com rollback automático por verificação de saúde.

## Alternativas consideradas

1. **Deploy automático via CI sem rollback** – simplificaria a cadeia, mas não ofereceria recuperação automática em caso de falha, aumentando o risco de downtime prolongado.
2. **Deploy com migração automática e rollback de banco** – exigiria scripts de migração reversível e maior complexidade no pipeline, algo que ainda não está previsto para o MVP.
3. **Deploy manual sem verificação de saúde** – reduziria a automação, mas deixaria o processo totalmente à critério humano, aumentando a chance de erros operacionais.

A solução adotada mantém a **simplicidade do deploy manual** (apenas disparar o workflow com a tag desejada) e **garante recuperação automática** quando a verificação de saúde falha, ao redeployar a última tag estável. O principal cuidado será garantir que migrações incompatíveis sejam versionadas adequadamente e que backups sejam realizados antes de aplicar alterações que não podem ser revertidas automaticamente.

## Consequências

- **Garantia de disponibilidade**: o rollback automático reduz o impacto de um deploy malsucedido, revertendo para a última versão conhecida estável do código.
- **Responsabilidade sobre migrações**: migrações que alteram o esquema do banco precisam ser acompanhadas de dump manual e validação prévia; caso falhem, o rollback só traz de volta o código, não o esquema migrado.
- **Complexidade operacional**: o time de operações precisa seguir o procedimento de registros de tags e monitorar a verificação de saúde; falta de atenção pode deixar o sistema em um estado inconsistente.

## Referências

Seção 11 do documento de arquitetura.