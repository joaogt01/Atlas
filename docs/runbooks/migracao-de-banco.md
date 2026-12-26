# Migração de Banco

## Checklist

1. **Identificar se a migração é marcada como “importante”**
   - Migrações que alteram o esquema de maneira incompatível (ex.: remoção de coluna, mudança de tipo de dado) devem ser marcadas como importantes no documento de arquitetura (seção 11).
   - Nesses casos, o workflow de deploy exige a confirmação de que o dump prévio foi feito antes de aplicar a migração.

2. **Fazer dump completo do banco antes da migração**
   - Executar `pg_dump` (ou equivalente) para gerar um arquivo de backup `.sql` ou `.dump`.
   - Armazenar o dump em local seguro (ex.: bucket S3, disco criptografado) e registrar a checksum para auditoria.
   - **Retenção:** manter o dump até que a nova versão esteja estável em produção e o rollback (se necessário) tenha sido verificado.

3. **Planejar estratégia expandir-depois-contrair**
   - **Expandir:** adicionar novas colunas, tabelas ou índices que não afetam o esquema existente.
   - **Contrair:** remover ou modificar colunas apenas após garantir que a nova versão não depende delas; geralmente envolve:
     - Criar coluna nova ao lado da antiga.
     - Atualizar a aplicação para gravar em ambas.
     - Após um período de estabilidade, remover a coluna antiga.
   - Essa abordagem permite que a aplicação continue funcionando mesmo se houver bugs no novo schema.

4. **Aplicar migrações via Flyway (ou ferramenta equivalente)**
   - As migrações são arquivos versionados (ex.: `V001__add_user_table.sql`).
   - Executar `flyway migrate` com a nova versão.
   - Monitorar os logs da execução para garantir que todas as migrações sejam aplicadas com sucesso.

5. **Verificar integridade pós-migração**
   - Executar um conjunto de testes de validação (ex.: queries de leitura, inserções de exemplo) que confirmem que os dados migrados estão corretos.
   - Se houver inconsistências, é possível restaurar o dump e reavaliar a estratégia de migração.

6. **Atualizar documentação de versionamento**
   - Registrar a versão da migração no histórico de releases (ex.: “v1.2.0 – migração de esquema de pagamentos”).
   - Atualizar o `CHANGELOG.md` ou outro documento de releases.

7. **Comunicar stakeholders**
   - Notificar equipe de operações e, se houver, os administradores de banco sobre a janela de migração, horário previsto e plano de rollback.

8. **Monitorar após a migração**
   - Verificar logs de aplicação e métricas de banco (latência, erros) por pelo menos 30 minutos após a migração.
   - Caso detecte degradação, execute rollback automático (se a verificação de saúde falhar) ou proceda com o rollback manual usando o dump previamente salvo.

---

*Este procedimento garante que a migração seja executada com segurança, minimizando risco de perda de dados e permitindo reverter rapidamente caso algo falhe.*
