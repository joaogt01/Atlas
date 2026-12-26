# 0012. Minimização de dados (sem guardar PDF original, CPF, endereço)

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 6 do documento de arquitetura (“Minimização”) define o princípio de **coletar o mínimo necessário** para cumplir com as exigências do negócio e com a LGPD. Concretamente, isso significa que os dados sensíveis como **PDF original, CPF e endereço** devem ser descartados imediatamente após a extração no navegador, antes de qualquer envio ao back‑end. A seção 12 complementa isso ao descrever os procedimentos de retenção e exclusão de contas inativas e de linhas técnicas expiradas. Essas diretrizes reforçam a necessidade de **não persistir** informações que possam identificar diretamente indivíduos ou que não sejam essenciais para a operação.

## Decisão

Minimizar dados, não armazenar PDF original, CPF, endereço.

## Alternativas consideradas

1. **Armazenar PDFs para auditoria completa** – garantiria registro completo, mas violaria o princípio de minimização e aumentaria os custos de armazenamento e de tratamento de dados sensíveis.
2. **Manter CPF e endereço para futuros usos** – poderia facilitar funcionalidades futuras, mas introduziria risco de exposição de dados pessoais e exigiria tratamento adicional de consentimento e segurança.
3. **Descartar esses dados imediatamente após uso** – elimina quase toda a superfície de ataque relativa a informações pessoais e mantém o sistema alinhado às melhores práticas de privacidade.

A alternativa selecionada — **descartar imediatamente** — cumpre a exigência de minimização, reduz custos operacionais e simplifica a arquitetura ao evitar a necessidade de criptografia ou controle de acesso a esses campos.

## Consequências

- **Menor risco de vazamento**: ao não manter dados sensíveis em longo prazo, a superfície de ataque é drasticamente reduzida.
- **Simplicidade de compliance**: menos dados armazenados significa menos esforço para demonstrar conformidade com LGPD em auditorias.
- **Limitação de funcionalidades futuras**: caso haja necessidade de reutilizar esses dados, será necessário solicitar novamente ao usuário ou buscar fontes alternativas.

## Referências

Seção 6 (“Minimização”) e seção 12 do documento de arquitetura.