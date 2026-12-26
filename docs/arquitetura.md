# Documento de Arquitetura: App de Financiamento Imobiliário

Versão 0.3 · 21/12/2026 · Atualizada pelos ADRs 0016–0023

Esta versão substitui a 0.2 (21/12/2026), que por sua vez substituiu a 0.1 (02/12/2026): a 0.2 trocou a stack para Java/Spring Boot; a 0.3 detalha branqueamento, versionamento, CI/CD e rollback (seções 4, 10 e 11). A seção 15 lista o que mudou em cada versão.

---

## 1. Visão e escopo

**Problema.** Quem entra em um financiamento imobiliário tem dificuldade para entender quanto deve, quanto da parcela vai para juros e quanto abate a dívida, o que muda ao amortizar e como a evolução da obra afeta o cálculo.

**Solução.** Aplicação web voltada ao comprador final que apresenta, de forma clara, a dívida total, a parcela mensal, a composição da parcela (juros, amortização, seguros e taxas), simulações de amortização extra e a evolução de obra.

**Usuários e modelo de negócio.** Compradores finais. Gratuito no início; freemium no futuro (o que entra no plano pago ainda não foi definido). Volume esperado: até 100 usuários no momento.

**Dois modos de uso**

- **Pré-contrato:** simulação anônima, sem cadastro, apenas com preenchimento manual e funcionalidades limitadas. Roda inteiramente no navegador, sem servidor.
- **Pós-contrato:** acompanhamento com dados concretos, parcela por parcela, com importação de PDF/CSV. Exige conta.

**Dentro do escopo do MVP**

- Banco: Caixa (com margem para outros bancos).
- Tipos: imóvel na planta (com fase de obra) e imóvel pronto.
- Sistemas de amortização: SAC e Price, por opção do usuário.
- Custos extras: seguros (MIP/DFI), taxa de administração e correção pela TR.
- Simulação de amortização extra: valor pontual, valor recorrente mensal, reduzir prazo ou reduzir parcela, e comparação de cenários lado a lado.
- Visualizações: painel resumo (dívida total, parcela atual, juros pagos x amortização, prazo restante) e gráficos (evolução do saldo devedor e composição da parcela ao longo do tempo).
- Correção de eventos já registrados (parcela, medição, amortização extra), com histórico de versões.
- Administração mínima: cadastro e correção da TR mensal, e suspensão ou exclusão de contas (seção 13).

**Fora do MVP (por enquanto)**

- Tabela completa parcela por parcela como tela dedicada, linha do tempo visual da obra e exportação de relatórios.
- Salvar simulações (elas são sempre descartáveis).
- Aplicativo mobile nativo, integração direta com bancos (Open Finance) e leitura de documentos por IA.
- Cobrança e plano pago.
- Tela de sessões com dispositivo, último uso e IP (ver seção 8).
- E-mail de aviso por inatividade e exclusão automática de contas inativas (ver seção 12).
- Telas de auditoria e de métricas.
- Teste de ponta a ponta e ambiente de staging.

---

## 2. Requisitos funcionais

| Id | Requisito | Acesso |
| --- | --- | --- |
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

---

## 3. Requisitos não funcionais

- **Correção financeira:** é o maior risco do produto. Valores em representação inteira de escala fixa (seção 7), arredondamento explícito por banco e validação contra bases oficiais.
- **Custo:** zero no início, usando planos gratuitos. As condições dos planos gratuitos mudam com frequência e devem ser confirmadas antes da contratação.
- **Desempenho:** o cálculo de até 360 parcelas deve ser praticamente instantâneo e rodar também no navegador.
- **Privacidade:** guardar o mínimo possível de dados e estar dentro da LGPD.
- **Disponibilidade:** sem meta rígida. É aceita a primeira requisição lenta após inatividade (cold start) no host gratuito.
- **Observabilidade:** logs estruturados e ferramenta externa de erros com remoção de dados sensíveis (scrubbing). Sem monitor externo contínuo no MVP.
- **Manutenibilidade:** projeto solo, com estrutura modular, testes automatizados e CI bloqueante.
- **Extensibilidade:** adicionar um novo banco sem alterar o motor de cálculo.

---

## 4. Decisões de arquitetura

| Decisão | Escolha | Justificativa |
| --- | --- | --- |
| Estilo geral | Monólito modular | Equipe de uma pessoa, até 100 usuários, custo zero. |
| Estrutura interna | Pragmática: hexagonal e DDD leve apenas nos módulos de domínio; controller, service e repositório nos módulos de apoio | Rigor onde há regra de negócio; simplicidade onde é CRUD. |
| Linguagens | Java no back-end e no motor do servidor; TypeScript no navegador (front e motor do simulador) | Padrão estruturado vindo de Spring; simulador continua sem servidor. |
| Back-end | Spring Boot | Equivalente direto ao padrão de Spring/Java já conhecido. |
| Front-end | React empacotado pelo Maven e servido pelo Spring Boot | Uma só origem, um só deploy. Sem Next.js nem BFF. |
| Build | Maven, multi-módulo (`engine`, `app`, `front`) | Padrão do ecossistema Java, com o front empacotado no mesmo build. |
| Banco | PostgreSQL gratuito (Neon ou Supabase) | Relacional, suficiente para o volume. Criptografia em repouso apenas a do provedor. |
| ORM | Spring Data JPA com Hibernate; migrações com Flyway | Equivalente ao padrão Spring. |
| Hospedagem | Container em host gratuito que pode dormir; imagem publicada no GitHub Container Registry; Cloudflare na frente (DNS, CDN, proteção) | Cold start aceito. A mesma imagem roda em qualquer host. |
| Motor de cálculo | Dois motores com gabaritos JSON compartilhados: Java no servidor e TypeScript no navegador | Navegador exibe; servidor recalcula para conferir e prevalece em divergência. |
| Cálculo híbrido | Fatos reais congelados e projeção recalculada pelo motor | Não reescreve o passado e mantém uma única fonte de verdade para o futuro. |
| Leitura de documentos | PDF e CSV lidos no navegador, extração de texto sem IA, arquivo descartado | Minimização: o documento sensível não chega ao servidor. |
| Simulações | Sempre descartáveis, calculadas no navegador, sem servidor | Reduz dados armazenados e simplifica o back-end. |
| Autenticação | E-mail e senha com código de confirmação; sessão com JWT curto e refresh token rotativo | Login social pode vir depois. Detalhes na seção 8. |
| Extensibilidade por banco | Interfaces de estratégia desde o início, nos dois motores | Menos retrabalho ao adicionar o segundo banco. |
| Desenvolvimento | Orientado a testes, com CI bloqueante | Cálculos errados não podem chegar ao usuário. |
| Branches | `main` e `develop` (GitFlow simplificado), com `feature/*` e `hotfix/*` de vida curta | Fluxo simples para projeto solo, com histórico de PR mesmo sem revisor externo. |
| Versionamento | SemVer (`vX.Y.Z`), tag criada na `main` a cada release | Rastreável e padrão; a tag é o que o workflow de deploy consome. |
| Rollback de deploy | Automático, disparado pela verificação de saúde ao final do workflow | Evita depender de o dono estar disponível no momento da falha. |
| Convenção de commit | Conventional Commits (`feat:`, `fix:`, `chore:`...) recomendada, não verificada no CI | Ajuda a escrever o changelog da release sem exigir ferramenta bloqueante. |

**Fluxo de branches**

- **`develop`:** branch de integração, protegida (sem push direto). Recebe apenas merge de `feature/*` via PR.
- **`feature/<nome-curto>`:** criada a partir de `develop` para cada tarefa (por exemplo, `feature/calc-engine-sac`, `feature/auth-jwt`). Vida curta, um PR por feature, squash merge em `develop`, branch apagada depois do merge. O CI completo roda no PR; como é projeto solo, não há exigência de segundo revisor — o PR aprovado e verde é o próprio critério de aceite.
- **`hotfix/<nome-curto>`:** criada a partir de `main` quando produção precisa de correção urgente antes do próximo release normal. Merge por PR direto em `main` (dispara tag e pode disparar deploy, seção 11); logo em seguida, a mesma correção é mesclada (ou *cherry-pick*) em `develop`, para `develop` não regredir.
- **Release para `main`:** quando `develop` está pronto, abre-se um PR de `develop` para `main`. O merge desse PR é o que fecha uma versão; a tag SemVer é criada nesse momento (ver "Versionamento e releases" abaixo).
- Nomes de branch em minúsculas, com hífen, sem referência a ferramenta externa de tarefas (o projeto ainda não tem uma).

**Versionamento e releases**

- Tags seguem SemVer: `v0.y.z` enquanto o produto estiver em MVP (antes da primeira versão pública estável), subindo para `v1.0.0` quando o escopo do MVP estiver fechado e validado.
- A tag é criada manualmente pelo dono no merge do PR de release (`develop` → `main`), com a descrição do PR servindo de changelog da versão (lista do que mudou, escrita a partir das mensagens de commit).
- Decidir se o incremento é *minor* ou *patch* é critério do dono no momento do release; não há automação de *semantic release* no MVP.
- A criação da tag não dispara deploy sozinha — o deploy em produção continua manual, apontando para uma tag específica (seção 11).
- **Mensagens de commit** seguem Conventional Commits (`feat:`, `fix:`, `chore:`, `refactor:`, `test:`, `docs:`) como convenção recomendada, mas o CI não bloqueia PR por mensagem fora do padrão. O ganho é só servir de base para escrever o changelog de cada release.

**Por que recalcular em vez de persistir o cronograma.** Com até 360 parcelas, o cálculo leva tempo desprezível, comparável ou menor que uma ida ao banco. Persistir as parcelas obrigaria a reescrever até 360 linhas a cada amortização ou medição de obra. Por isso o banco guarda apenas fatos e eventos, e o motor projeta o futuro. Se o recálculo ficar pesado no futuro, é possível acrescentar cache sem alterar o modelo.

**Por que o navegador e o servidor calculam.** O navegador mostra o resultado na hora. A cada gravação de evento, o servidor recalcula para conferir. Se o resultado divergir, o servidor prevalece: grava o evento e o navegador passa a exibir o resultado do servidor. Essa decisão foi mantida na revisão anti-overengineering.

---

## 5. Estrutura do repositório

```
backend/                    Maven, multi-módulo
  engine/                   motor de cálculo Java e regras por banco (domínio puro)
  app/                      Spring Boot: API REST e serve o front empacotado
  front/                    módulo Maven que compila o React e o empacota em app
frontend-ts/                pacotes TypeScript
  packages/calc-engine/     motor de cálculo em TypeScript (navegador)
  packages/bank-rules/      regras por banco em TypeScript
  packages/parsers/         leitores de PDF/CSV por banco e tipo de documento
  packages/shared/          tipos e schemas compartilhados
fixtures/golden/            gabaritos JSON, lidos pelos dois motores
```

> **Definições da Fase 0:** o front-end usa Vite em `frontend-ts/` (ADR-0017), os contratos da API ficam em `docs/openapi.yaml` com tipos gerados em `packages/shared/` (ADR-0018) e `bank-rules` existe nos dois motores, sendo no Java um pacote dentro de `backend/engine` (ADR-0021). Os demais pacotes TypeScript entram nas fases seguintes.

**Módulos do Spring Boot (`app`):** `auth`, `users`, `financings`, `works` (obra), `imports` e `plans` (limites e guard). Não há módulo de simulações no back-end.

| Módulo | Estrutura |
| --- | --- |
| `engine` (cálculo e `bank-rules`) | Domínio puro, sem dependência de Spring nem de JPA |
| `financings`, `works` | Hexagonal leve: domínio, casos de uso, ports e infraestrutura |
| `auth`, `users`, `plans`, `imports` | Controller, service e repositório |

**Regras de dependência**

- Nos módulos de domínio: `presentation → application → domain`; a `infrastructure` implementa os ports do domínio.
- O `engine` e o domínio não importam Spring nem JPA.
- A entidade JPA é separada do modelo de domínio, com mapper na infraestrutura (isolamento total).
- Entre módulos, só por interfaces públicas explícitas ou eventos internos. A regra é imposta por ferramenta (ArchUnit no Java; dependency-cruiser ou ESLint no TypeScript).
- `calc-engine` e `parsers` do TypeScript devem funcionar no navegador sem APIs exclusivas do Node.

---

## 6. Modelo de dados

O banco guarda **fatos e eventos**, não o cronograma completo. Valores monetários são guardados de forma exata, como `NUMERIC(20,12)` no PostgreSQL (ADR-0020). Todo registro real tem **origem** (manual, extrato ou boleto).

- **User:** e-mail, hash da senha (Argon2 ou bcrypt), data de criação, plano (`free` por padrão), papel (`user` ou `admin`), status (ativo, suspenso ou não confirmado).
- **Session:** usuário, hash do refresh token, família de rotação, dispositivo e navegador, último uso e IP (guardados, mas a tela de sessões está fora do MVP).
- **Financing:** banco, tipo (planta ou pronto), valor financiado, taxa, prazo, sistema (SAC ou Price), seguros, taxas, data de assinatura, apelido curto opcional.
- **PaymentRecord:** competência, juros, amortização, seguros, saldo devedor informado pelo banco, origem.
- **WorkMeasurement:** data, percentual de obra, valor liberado, taxa de evolução de obra.
- **ExtraPayment:** data, valor, efeito (reduzir prazo ou reduzir parcela), origem (real).
- **EventVersion:** histórico de cada evento editado ou apagado: quem, quando, valor anterior.
- **IndexRate:** índice aplicado por mês (por exemplo, a TR efetivamente aplicada). Tabela global, editável pelo admin.
- **IdempotencyKey:** chave enviada pelo cliente em cada gravação, com resultado associado.
- **RateLimitCounter:** contador por IP e por e-mail, com data de expiração.
- **UnconfirmedAccount:** contas não confirmadas, apagadas após 24h (ver seção 12).

**Fatos congelados e projeção.** Parcelas já pagas, medições de obra ocorridas e índices aplicados são dados reais e não mudam. As parcelas futuras são sempre calculadas pelo motor a partir do saldo real atual, das regras e dos eventos previstos. Na tela de acompanhamento, o realizado aparece ao lado do previsto.

**Minimização.** Não são guardados: o PDF original, endereço, nome do imóvel ou da construtora, CPF e número do contrato. Campos que o parser lê e que são identificadores são descartados no navegador antes do envio. O servidor aceita apenas campos de uma lista permitida (allowlist).

**Isolamento entre usuários.** Toda consulta de dado do usuário filtra pelo `user_id` vindo do token. Cada caso de uso verifica o dono. Há um teste automatizado de acesso cruzado para cada endpoint.

---

## 7. Motor de cálculo e contrato dos bancos

**Representação numérica.** Todo o motor usa inteiros grandes (bigint, em TypeScript) com escala fixa de 10^-12, ou seja, 12 casas decimais. Não há biblioteca externa de decimal. Na fronteira (entrada, persistência e exibição), o arredondamento é explícito e segue a política do banco.

> **Representação no Java:** `long` suporta cerca de 9,2 x 10^18. Com escala de 10^12, isso dá aproximadamente 9,2 x 10^6 de valor inteiro, e multiplicações intermediárias estouram facilmente. Por isso o motor Java usa `BigInteger` em escala fixa (ADR-0020), já implementado em `ValorMonetario`, enquanto o TypeScript usa `bigint`; os limites de precisão são cobertos por testes de borda.

**Contrato do motor.** Função pura: recebe a descrição do financiamento (valor, taxa, prazo, sistema, seguros, fase de obra) e uma lista de eventos (medições de obra, amortizações extras, mudança de TR) e devolve o cronograma completo, parcela por parcela, com juros, amortização, seguros e saldo devedor. O motor modela fases (obra e depois amortização).

**Pacote de banco** (existe nos dois motores, com a mesma forma)

```
BankPackage
  id, name
  products[]            modalidades suportadas (planta, pronto, ...)
  rules: BankRules
  parsers: DocumentParser[]     (apenas no TypeScript)
```

**Estratégias de `BankRules`**

- `IndexationStrategy`: correção do saldo (TR, IPCA, nenhum).
- `InsuranceStrategy`: MIP, DFI e outros seguros.
- `FeeStrategy`: taxa de administração e tarifas.
- `WorkPhaseStrategy`: cálculo na fase de obra (juros sobre o valor liberado, taxa de evolução).
- `RoundingPolicy`: arredondamento e precisão.
- `validate(financing)`: limites e regras da modalidade.

**`DocumentParser`** (TypeScript, no navegador)

```
supports: { documentType: 'contract' | 'statement' | 'schedule' }
parse(input: TextContent | CsvContent): Result<ParsedFinancing, ParseError>
```

A entrada é sempre texto já extraído, o que mantém o parser independente de pdf.js e testável com fixtures. A saída é o mesmo modelo de domínio para todos os bancos.

**Regras de desenho**

- Os motores conhecem apenas as interfaces das estratégias. Um `BankRegistry` mapeia o identificador do banco ao pacote.
- Parâmetros (taxas, tetos) são dados versionados por data de vigência.
- Interfaces mínimas: cada estratégia começa com um ou dois métodos e só cresce quando a Caixa exigir.
- A Caixa passa pelas mesmas interfaces que um segundo banco usaria, sem atalhos.
- Uma suíte de testes de contrato, obrigatória para todo pacote de banco, nasce junto com o pacote da Caixa.

**Gabaritos compartilhados.** Os casos de teste ficam em JSON (`fixtures/golden/`) e são lidos pelos dois motores. Se um motor diverge do gabarito, o build falha. Isso é a principal proteção contra divergência entre Java e TypeScript.

**Tipos de documento da Caixa.** O app deve aceitar contrato, extrato de saldo devedor e planilha de evolução das parcelas, com o tipo escolhido pelo usuário (sem detecção automática). Cada combinação exige um parser próprio, que só poderá ser escrito com amostras reais.

**Taxa de TR no navegador.** O simulador não tem servidor, então a TR é embutida no build como snapshot versionado (ADR-0019). A TR editada pelo admin no banco continua sendo usada nos fluxos autenticados; o snapshot do simulador anônimo é atualizado no próximo deploy.

---

## 8. Autenticação e sessão

- **Cadastro:** e-mail, senha e código de confirmação por e-mail. O cadastro avisa quando o e-mail já está em uso, priorizando a experiência do usuário.
- **Código de confirmação e recuperação:** expiração curta (10 a 15 minutos), limite de tentativas e limite de reenvio. Enviados por envio direto, sem fila.
- **Enumeração de contas:** login e recuperação de senha respondem de forma genérica. Só o cadastro revela que o e-mail existe.
- **Senhas:** Argon2 ou bcrypt.
- **Sessão:** JWT de cerca de 15 minutos em cookie `httpOnly` e `secure`, validado pela API. Um refresh token rotativo fica em outro cookie `httpOnly`, guardado como hash no banco para permitir revogação. Reuso de refresh token revogado derruba a família de sessão.
- **Várias sessões** podem estar ativas ao mesmo tempo. No MVP, "sair" e a troca de senha encerram todas as sessões. A tela de sessões com dispositivo e IP fica para depois.
- **Proteção de abuso** em cadastro, reenvio de código, login e recuperação: limite de taxa por IP e por e-mail, sem CAPTCHA. Os contadores ficam no Postgres, em tabela com expiração.
- **Papel admin:** verificado no servidor. Ações sensíveis exigem reautenticação por senha, e a sessão admin é mais curta.
- **Primeiros passos após confirmar o e-mail:** boas-vindas curta (realizado x previsto) e depois o assistente de novo financiamento.
- **Login social:** pode vir depois.

---

## 9. API

- **Formato de erro:** Problem Details (RFC 9457, `application/problem+json`), com código de erro próprio. A lista de erros por campo vai em extensão do formato.
- **Listagens:** sem paginação, com envelope `{ items }` desde o início. Cursor só na auditoria e no histórico de versões.
- **Idempotência:** toda gravação aceita chave de idempotência, guardada em tabela própria. Onde houver unicidade natural (por exemplo, parcela de uma mesma competência), ela também é imposta no banco.
- **Tetos técnicos contra abuso:** limites fixos no servidor para financiamentos por usuário, eventos por financiamento e tamanho do corpo da requisição. São configuráveis e independentes do plano.
- **Plano:** cada usuário tem um campo de plano. Os limites por plano são configuração, e a autorização fica centralizada em um guard. No MVP não há limite de financiamentos: o guard existe, mas fica aberto até haver plano pago.
- **Rotas de usuário e `/admin`:** todas na mesma origem do front, protegidas por JWT. As rotas `/admin` exigem papel admin e reautenticação. A CLI de admin chama `/admin` diretamente.
- **Validação:** rigorosa de entrada no back-end, com Bean Validation.
- **Correção de eventos:** cada evento pode ser editado ou apagado livremente. Cada alteração gera uma linha em `EventVersion`.

---

## 10. Estratégia de testes e CI

**Pirâmide de testes**

1. **Unitários dos motores** (maioria): casos calculados à mão ou em planilha, e testes de propriedade (jqwik no Java, fast-check no TypeScript). Exemplos de propriedades: o saldo final é zero; a soma das amortizações é igual ao valor financiado; no SAC a amortização é constante; no Price a parcela é constante; amortizar mais nunca aumenta o total de juros; o saldo nunca fica negativo; a ordem de eventos no mesmo dia não altera o resultado.
2. **Gabaritos (golden tests):** entrada e saída esperada vindas do simulador oficial da Caixa e, futuramente, de contratos reais. Os mesmos JSONs rodam nos dois motores. Mudar um resultado exige aprovação explícita no pull request, com justificativa.
3. **Integração:** casos de uso com banco real em container descartável (Testcontainers).
4. **Parsers:** textos de PDF de exemplo como fixtures.
5. **Acesso cruzado:** teste automatizado por endpoint, verificando que um usuário não acessa dado de outro.

**Ponta a ponta:** fora do MVP.

**Ferramentas:** JUnit 5, jqwik, ArchUnit, Testcontainers, Vitest, fast-check, GitHub Actions.

**Cobertura e mutação**

- Limite de cobertura de ramos (90%) somente no `engine` e no `bank-rules`, nos dois lados. Nos demais módulos a cobertura é informativa.
- Teste de mutação (PIT no Java; Stryker no TypeScript, se usado) roda manualmente, sem bloquear PR no MVP.

**Testes de borda.** Arredondamento e centavos com valores de borda, incluindo os limites de representação do bigint e do `long` (seção 7).

**CI bloqueante**

- `main` e `develop` protegidas: sem push direto, apenas pull request, com os mesmos checks obrigatórios antes do merge em qualquer uma das duas (PR de `feature/*` para `develop`, PR de `hotfix/*` ou de release para `main`).
- Ordem das etapas, iguais para PR em `develop` e em `main`: lint e tipos, testes unitários e de propriedade, gabaritos, integração, build da imagem.
- Verificações extras que bloqueiam o PR no MVP:
  - varredura de segredos (gitleaks);
  - dependências vulneráveis (Dependabot e verificação no CI, bloqueando em severidade alta);
  - análise estática: Checkstyle e SpotBugs no Java, ESLint no front.
- **Build e publicação da imagem:** o job de build da imagem roda em todo PR (para pegar erro de build cedo), mas só publica no GitHub Container Registry quando o push é direto em `main` (após o merge do PR de release ou de hotfix) e a tag correspondente é criada. Em `develop` e em `feature/*`, a imagem é construída mas descartada ao final do job.
- **Registro de regras assumidas:** enquanto não houver base oficial da Caixa, cada hipótese fica documentada e marcada como não verificada.

**Estado atual do CI (Fase 0):** o workflow `.github/workflows/ci.yml` executa build e testes Maven com empacotamento do front-end, verifica se os tipos gerados de `docs/openapi.yaml` estão atualizados, roda ESLint e Vitest. Testes de propriedade, gabaritos golden, integração, varredura de segredos, dependências vulneráveis, análise estática Java e build da imagem entram nas próximas fases.

---

## 11. Deploy e operação

- **Artefato:** imagem de contêiner com Dockerfile multi-stage, construída no CI e publicada no GitHub Container Registry, tagueada com a versão SemVer e com o SHA do commit. O host apenas puxa a imagem.
- **Deploy de produção:** manual. Um workflow (`workflow_dispatch`) disparado pelo dono, recebendo a tag SemVer a implantar como parâmetro, só executável com o CI daquela tag obrigatoriamente verde.
- **Migrações Flyway:** passo separado no workflow de deploy, antes de subir a nova versão. Quando a migração for marcada como importante, o workflow exige a confirmação de que o dump foi feito.
- **Verificação de saúde e rollback automático:**
  1. O workflow registra a tag atualmente em produção como *deployment* no ambiente `production` do GitHub Actions (ADR-0023), atualizado a cada deploy bem-sucedido, antes de iniciar.
  2. Roda a migração Flyway e sobe a nova imagem.
  3. Chama o endpoint de verificação de saúde até 6 tentativas com intervalo de 15 segundos (janela total de 90 segundos, ADR-0023).
  4. Se a verificação de saúde falhar dentro do prazo, o workflow volta a subir a imagem da tag anterior automaticamente e marca o deploy como revertido no resumo do workflow; não há nova tentativa automática além dessa.
  5. **Limite conhecido:** o rollback automático reverte apenas a imagem da aplicação, não a migração de banco. Por isso, toda migração continua compatível com a versão anterior do código durante a janela do deploy (padrão expandir-depois-contrair: adicionar coluna/tabela nova antes de remover a antiga, nunca os dois no mesmo deploy). Uma migração que quebra compatibilidade com a versão anterior é tratada como risco e exige rollback manual, com o dump prévio como rede de segurança (ver seção 15.4).
- **Backups:** backup do provedor do banco, mais dump manual periódico baixado pelo dono, antes de cada migração importante. Os planos gratuitos costumam ter retenção curta ou nenhuma, então o backup do provedor deve ser conferido.
- **Erros:** ferramenta externa de erros, com remoção de dados sensíveis antes do envio.
- **Ambientes:** apenas local e produção. Staging quando abrir para usuários reais.
- **Monitoramento:** sem monitor externo contínuo no MVP; a verificação de saúde do próprio workflow de deploy é o único ponto de checagem automatizado.
- **Cold start:** aceito. Estado de carregamento amigável no front. Um ping agendado só se os termos do host permitirem, sem nova rotina de CI para isso.

---

## 12. Segurança, LGPD e retenção

**Dados guardados:** e-mail, hash da senha, data de criação, plano, papel, parâmetros do financiamento, parcelas pagas, medições de obra e amortizações (somente valores, datas e origem), histórico de versões de eventos e dados técnicos de sessão.

**Princípios**

- Minimização de dados e descarte do PDF logo após a leitura no navegador.
- Sem texto livre que possa virar dado pessoal. O apelido do financiamento é curto e vem com aviso para não incluir dados pessoais.
- Consentimento claro no cadastro, exclusão de conta com apagamento total e exportação dos dados do usuário.
- Logs estruturados sem dados financeiros nem e-mails em texto aberto.

**Controles técnicos**

- TLS em tudo (a Cloudflare cuida da borda). Segredos em variáveis de ambiente. Banco aceitando conexões apenas da aplicação.
- Criptografia em repouso apenas a do provedor do banco. Não há criptografia em nível de campo.
- Dependências atualizadas automaticamente e validação rigorosa de entrada.
- Proteção de CSRF no fluxo com cookie.
- Limite de taxa conforme a seção 8.

**Retenção**

- **Contas não confirmadas** são apagadas após 24h. A limpeza é sob demanda: apagar contas vencidas no momento do cadastro.
- **Linhas técnicas vencidas** (códigos, contadores, chaves de idempotência, sessões expiradas) são apagadas em pequenos lotes durante o uso normal e ignoradas nas consultas.
- **Contas inativas:** exclusão automática e aviso por e-mail ficam para depois do MVP.

**Aviso ao usuário.** Os valores apresentados são simulações e o contrato assinado prevalece. A política de privacidade e os termos de uso precisam ser redigidos antes de abrir o cadastro a usuários reais.

---

## 13. Administração

- **Papel admin** na API; as ações administrativas são executadas via CLI, sem telas de auditoria no MVP (ADR-0013).
- **TR mensal:** cadastro e correção na tabela global de índices (`IndexRate`).
- **Suspender ou excluir contas:** feito por id, a partir do pedido do titular ou por abuso. Não há busca na tela.
- **Ferramenta interna:** linha de comando que chama os endpoints `/admin` da API, autenticada como admin (papel e reautenticação). Reaproveita a mesma lógica de exclusão e auditoria da aplicação.
- **Sem telas de auditoria nem de métricas** por enquanto. A auditoria existe nos dados (histórico de versões e registros de ações), mas sem interface.
- **Reautenticação:** por senha, para toda ação sensível, com sessão admin mais curta.

---

## 14. Roadmap em fases

Sem prazo definido: o ritmo é calmo e cauteloso, priorizando qualidade e testes.

**Fase 0: fundação**

- Repositório com Maven multi-módulo e pacotes TypeScript. CI bloqueante, protocolo de testes e registro de regras assumidas.
- Hello world de ponta a ponta: Spring Boot servindo o React empacotado, com rota de saúde e login falso.
- Levantamento das regras da Caixa (taxa de evolução de obra, TR, MIP/DFI, taxa de administração, carência).
- Decisões que bloqueavam a Fase 1, registradas nos ADRs 0016–0023.

**Fase 1: motores e simulação manual**

- `engine` (Java) e `calc-engine` (TypeScript), com o pacote da Caixa: SAC, Price, seguros, taxas e TR. Escritos por TDD, com gabaritos JSON compartilhados.
- Simulação anônima no navegador, com amortização extra e comparação de cenários.
- Validação contra o simulador oficial da Caixa.

**Fase 2: conta e acompanhamento**

- Autenticação (e-mail, senha e código), sessão, cadastro de financiamento, registro de parcelas, medições de obra e amortizações, com correção e histórico de versões.
- Painel resumo e gráficos. Fase de obra marcada como **beta** até haver gabarito real.
- Boas-vindas, pré-preenchimento a partir da simulação anônima, exclusão e exportação de dados.
- Administração mínima: TR e ferramenta de conta.

**Fase 3: importação de documentos**

- Parsers por tipo de documento da Caixa, com amostras reais.
- Importação de PDF e CSV no navegador, com conferência do usuário antes do envio.

**Fase 4: evolução**

- Segundo banco, plano pago, tabela completa, linha do tempo da obra, exportação de relatórios, staging e e-mail de aviso por inatividade.

---

## 15. Decisões revistas e pendências

### 15.1 Decisões da versão 0.1 substituídas

| Versão 0.1 | Situação na 0.2 |
| --- | --- |
| Next.js (React) na Cloudflare | Substituído: React empacotado e servido pelo Spring Boot, na mesma origem |
| NestJS no back-end | Substituído por Spring Boot |
| TypeORM, ou Prisma e Drizzle | Substituído por Spring Data JPA com Hibernate |
| Next.js como BFF e proxy de sessão | Removido: o navegador fala direto com a API |
| JWT emitido pela API e guardado pelo Next | Mantido como JWT curto em cookie `httpOnly`, emitido pela própria API |
| Segredo compartilhado Next→API (cabeçalho) | Removido, porque não há mais Next |
| Scripts de rotina agendada no GitHub Actions e endpoints `/internal` | Removidos: limpeza sob demanda |
| Outbox de e-mail com retentativas | Adiado: códigos são enviados direto; aviso por inatividade fica para depois |
| Mutação bloqueando PR (Stryker) | Adiado: roda manualmente |
| Ponta a ponta com Playwright no merge | Removido do MVP |
| Ambiente de staging | Adiado para quando abrir para usuários reais |
| Cloudflare Workers como alternativa | Descartado (já não se aplicava) |
| Cronograma completo e cálculo só no servidor | Mantido: cálculo no navegador e no servidor |

### 15.2 Decisões mantidas na revisão anti-overengineering

Estas decisões foram questionadas e mantidas como estavam: papel admin, tela da TR, CLI via `/admin`, reautenticação e auditoria; cálculo duplo (navegador exibe, servidor recalcula e prevalece); chave de idempotência em toda gravação, com tabela de chaves e unicidade natural; JWT de cerca de 15 minutos com refresh token rotativo e detecção de reuso.

### 15.2.1 Decisões de branqueamento, versionamento e CI/CD (0.3)

| Tema | Decisão |
| --- | --- |
| Branches | `feature/*` a partir de `develop`, PR com squash merge; `hotfix/*` a partir de `main`, mesclado em `main` e depois em `develop` |
| Versionamento | SemVer (`vX.Y.Z`), tag criada manualmente no merge do PR de release (`develop` → `main`) |
| Rollback | Automático: se a verificação de saúde falhar após o deploy, o workflow redeploya a tag anterior sozinho |
| Commits | Conventional Commits recomendado, sem verificação bloqueante no CI |

Essas decisões detalham, sem contradizer, o que já estava na seção 4 (monólito modular, GitFlow simplificado, CI bloqueante) e na seção 11 (deploy manual por tag). O detalhamento completo está nas seções 4, 10 e 11.

### 15.3 Pendências

A lista canônica e atualizada de pendências abertas ou adiadas está em [`docs/requisitos/pendencias.md`](requisitos/pendencias.md). As decisões que estavam abertas nesta seção foram registradas nos ADRs 0016–0023 (ver [`docs/adr/README.md`](adr/README.md)).

### 15.4 Riscos

| Risco | Mitigação |
| --- | --- |
| Erro de cálculo chegar ao usuário | Testes de propriedade, gabaritos compartilhados, CI bloqueante, cobertura de ramos e aviso de que o contrato prevalece |
| Divergência entre o motor Java e o TypeScript | Gabaritos JSON rodando nos dois lados; o servidor prevalece e grava a divergência |
| Overflow na representação numérica em Java | `BigInteger` em escala fixa (ADR-0020) e testes de borda |
| Fase de obra e pós-assinatura sem gabarito real | Marcar como beta e buscar voluntários entre os primeiros usuários para conferir com o próprio contrato |
| Parsers sem amostras reais | Deixar a importação de PDF para a Fase 3 e começar pela simulação manual |
| Generalização precoce das interfaces por banco | Interfaces mínimas, crescendo só quando a Caixa exigir |
| Cold start do host gratuito | Estado de carregamento amigável no front e, se os termos permitirem, um ping agendado |
| E-mails caindo no spam sem domínio próprio | Registrar um domínio com SPF e DKIM antes de abrir o login |
| Limpeza sob demanda deixar lixo acumulado | Contas e linhas técnicas vencidas são ignoradas nas consultas e apagadas em lotes |
| Rollback automático não reverter uma migração incompatível | Padrão expandir-depois-contrair nas migrações; migração que quebra compatibilidade é tratada à parte, com dump prévio e rollback manual |
| Excesso de cerimônia arquitetural em projeto solo | Hexagonal apenas nos módulos de domínio |
