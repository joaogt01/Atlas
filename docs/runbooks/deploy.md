# Deploy Manual

## Checklist

1. **Verificar CI verde**
   - Garantir que o pipeline de CI para a branch `develop` (ou `main` no caso de release) está totalmente verde, incluindo build, testes e os demais checks configurados no workflow.

2. **Confirmar tag SemVer**
   - Confirmar que a tag a ser liberada segue o padrão `vX.Y.Z`.
   - A tag deve estar criada em `main` e existir no remoto (`git ls-remote --tags origin`).

3. **Criar release PR (se aplicável)**
   - Abrir PR de `develop` → `main`.
   - Após merge, criar a tag anotada:
     ```bash
     git tag -a vX.Y.Z -m "Release X.Y.Z"
     git push origin vX.Y.Z
     ```

4. **Acionar workflow de deploy**
   - Disparar o workflow de deploy (`workflow_dispatch`) informando a tag SemVer como parâmetro.
   - O workflow fará:
     - Checkout da tag.
     - Build da imagem Docker com a tag e com o SHA do commit.
     - Push da imagem para o GitHub Container Registry.
     - Registro da tag como *deployment* no ambiente `production` do GitHub Actions (ADR-0023).
     - Deploy no Render (serviço web com contêiner Docker no plano gratuito).

5. **Esperar verificação de saúde**
   - O workflow chamará o endpoint `/health` até 6 tentativas com intervalo de 15 segundos (janela total de 90 segundos, conforme ADR-0023).
   - Se a verificação de saúde falhar dentro da janela, o workflow dispara **rollback automático** para a tag anterior, sem nova tentativa automática (ver `rollback.md`).

6. **Monitorar logs iniciais**
   - Após o health check, revisar os logs iniciais da nova versão para detectar erros inesperados.

7. **Registrar release notes**
   - Gerar um changelog breve a partir das mensagens de commit e atualizar a documentação externa (README, site de release notes).

8. **Comunicar stakeholders**
   - Notificar por e-mail ou canal de chat (ex.: Slack) que a nova versão está em produção, incluindo número da tag e principais mudanças.

9. **Arquivar artefatos**
   - Guardar a imagem Docker da tag produzida em um registry interno para possíveis auditorias.

---

*Obs.: Caso a verificação de saúde falhe, o workflow automaticamente reimplanta a tag anterior (rollback) e marcará o deploy como revertido no resumo do workflow. Nesse caso, investigue o motivo da falha antes de tentar outra liberação.*
