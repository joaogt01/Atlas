# Rollback

## Checklist

1. **Detectar falha na verificação de saúde**
   - O workflow de deploy interrompe a sequência se o endpoint `/health` não retornar `200 OK` após 6 tentativas com intervalo de 15 segundos (janela de 90 segundos, conforme ADR-0023).
   - O log exibirá a mensagem “Health check failed – initiating rollback”.

2. **Confirmar tag anterior**
   - O workflow consulta o último *deployment* bem-sucedido no ambiente `production` do GitHub Actions, que registra a tag atualmente em produção (ADR-0023).
   - Verifique a tag listada como “previous_tag” ou “previous_version”.

3. **Restaurar a imagem anterior**
   - O workflow puxa a imagem Docker taggeada com a tag anterior do GitHub Container Registry.
   - O novo deploy usa essa imagem para re-subir o serviço.

4. **Validar saúde pós-rollback**
   - O workflow repete a verificação de saúde na nova tentativa.
   - Se novamente falhar, o processo será interrompido e o estado será considerado “rollback falhou”.

5. **Notificar stakeholders**
   - Informar por e-mail ou canal de chat que ocorreu um rollback, indicando a tag revertida e o motivo provável.

6. **Investigar causa raiz**
   - Analisar logs e métricas para determinar o motivo da falha (ex.: erro de migração, incompatibilidade de dependência, problema de configuração).
   - Se a causa estiver relacionada a migrações de banco, rever o procedimento em **migracao-de-banco.md**.

7. **Documentar o incidente**
   - Registrar em um ticket ou canal interno:
     - Tag afetada.
     - Hora da falha.
     - Motivo identificado.
     - Ações corretivas executadas.

8. **Re-tentar release (opcional)**
   - Após correção da causa, pode-se voltar a tentar a release original, garantindo que todos os passos de verificação estejam bem definidos.

---

*Este procedimento garante que o sistema retorne a um estado estável automaticamente, mas que a causa da falha seja investigada antes de prosseguir com novos lançamentos.*
