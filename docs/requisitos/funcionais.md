# Requisitos Funcionais

| Id | Requisito | Acesso |
|---|---|---|
| RF01 | Simular um financiamento preenchendo dados manualmente (valor, taxa, prazo, sistema, seguros, taxas) | Anônimo |
| RF02 | Simular amortização extra (pontual, recorrente, reduzir prazo ou parcela) e comparar cenários | Anônimo (limitado) e logado |
| RF03 | Criar conta com e-mail, senha e código de confirmação enviado por e-mail | Público |
| RF04 | Recuperar senha usando o mesmo mecanismo de código | Público |
| RF05 | Cadastrar um financiamento real (tipo planta ou pronto) | Logado |
| RF06 | Importar PDF ou CSV (contrato, extrato de saldo devedor ou planilha de evolução das parcelas), com o tipo escolhido pelo usuário | Logado |
| RF07 | Registrar parcelas pagas, medições de obra e amortizações extras reais | Logado |
| RF08 | Exibir painel resumo e gráficos do financiamento, mostrando o realizado ao lado do previsto | Logado |
| RF09 | Tratar o saldo devedor informado pelo banco (extrato) como verdade e recalcular a partir dele | Logado |
| RF10 | Excluir a conta e todos os dados associados | Logado |
| RF11 | Exportar os dados do próprio usuário (portabilidade, LGPD) | Logado |
| RF12 | Editar ou apagar parcela, medição ou amortização registrada, guardando histórico de versões (quem, quando, valor anterior) | Logado |
| RF13 | Encerrar a sessão atual, ou todas as sessões, e trocar a senha (ambas encerram todas as sessões) | Logado |
| RF14 | Após confirmar o e-mail, mostrar boas-vindas curta explicando realizado x previsto e depois abrir o assistente de novo financiamento | Logado |
| RF15 | Pré-preencher o assistente de novo financiamento com os parâmetros da simulação anônima feita no mesmo navegador | Logado |
| RF16 | Administrador cadastra e corrige a TR mensal (tabela global de índices) | Admin |
| RF17 | Administrador suspende ou exclui contas, por id, a partir do pedido do titular ou por abuso | Admin (via CLI) |