# 0007. Autenticação com JWT curto e refresh token rotativo

Data: 2026-12-21

Status: Aceito

## Contexto

A seção 8 do documento de arquitetura descreve os requisitos de segurança e usabilidade para o acesso ao sistema. Os usuários precisam se cadastrar com e‑mail e senha, confirmar o e‑mail via código enviado e, posteriormente, fazer login. Para manter sessões curtas e permitir revogação fácil, a estratégia proposta usa **JWT de curta duração (cerca de 15 minutos)** armazenado em cookie `httpOnly` e **refresh token rotativo** salvo em outro cookie `httpOnly`. Cada refresh gera um novo token e invalida a família anterior, o que impede a reutilização de tokens comprometidos. Além disso, as senhas são armazenadas usando Argon2 ou bcrypt, e há limites de taxa por IP/e‑mail para impedir abusos durante cadastro, reenvio de código e login.

## Decisão

Usar autenticação com JWT curto e refresh token rotativo.

## Alternativas consideradas

1. **JWT com tempo de vida longo + token estático** – simplifica implementação, mas deixa o token vulnerável a replay attacks e dificulta revogação sem múltiplos endpoints.
2. **OAuth2 com provider externo (ex.: Google, Facebook)** – oferece experiência de login social, mas introduz dependência externa e custos adicionais, além de não atender ao requisito de minimalismo do MVP.
3. **Sessão baseada em server‑side only (ex.: session cookies)** – aumentaria o estado do servidor e exigiria estratégia de escalabilidade que não se alinha ao objetivo de custo zero e deploy em containers livres de estado.

A opção escolhida oferece **segurança reforçada** (curtoTTL, rotação automática) e **flexibilidade** para futuros recursos como multi‑device management, mantendo a simplicidade de uma implementação própria baseada em cookies.

## Consequências

- **Complexidade de gerenciamento de tokens**: será necessário controle de famílias de refresh tokens e mecanismo de detecção de reuso para invalidar sessões comprometidas.
- **Armazenamento de tokens no cliente**: os cookies `httpOnly` garantem que o JWT não seja acessível via JavaScript, mas ainda precisam ser enviados em cada request, o que pode impactar levemente o tamanho da requisição.
- **Necessidade de reautenticação em ações sensíveis**: operaciones que alteram dados sensíveis (ex.: mudança de senha) exigirão reentrada da senha, o que adiciona fluxo de UX que deve ser planejado.

## Referências

Seção 8 do documento de arquitetura.