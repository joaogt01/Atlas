# Pendências

Atualizado em 2026-12-21. As decisões de arquitetura e operação resolvidas nesta data estão registradas nos ADRs 0016 a 0023 (ver `docs/adr/README.md`). Este arquivo mantém apenas o que continua aberto ou adiado.

## Bloqueiam a abertura do cadastro (Fase 2)

- **Domínio próprio:** registrar o domínio e configurar SPF e DKIM no provedor de e-mail (Resend) antes de enviar mensagens a usuários reais. Em desenvolvimento, pode-se usar o remetente de teste do provedor.
- **Política de privacidade e termos de uso:** redigir e publicar antes de abrir o cadastro a usuários reais.

## Dependências externas (não bloqueiam a Fase 1)

- **Base de cálculo da Caixa:** ainda não levantada. Enquanto não houver base oficial, a Fase 1 avança com premissas documentadas e marcadas como não verificadas, conforme a seção 10 do plano.
- **Contratos ou extratos reais para gabaritos:** não há acesso no momento. Até conseguir amostras reais, usar casos sintéticos calculados à mão ou em planilha, com origem registrada; os parsers de PDF/CSV ficam para a Fase 3.

## Adiado por fase

- **Plano pago (freemium):** definir o que entra no plano pago apenas na Fase 4. No MVP, o guard de limites existe, mas fica aberto, conforme a seção 9.
