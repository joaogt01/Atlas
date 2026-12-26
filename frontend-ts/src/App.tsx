import { type FormEvent, useEffect, useState } from "react";
import {
  consultarSaude,
  loginDemonstrativo,
  type LoginResponse,
} from "./api";

type EstadoSaude = "verificando" | "online" | "offline";

export function App() {
  const [saude, setSaude] = useState<EstadoSaude>("verificando");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [login, setLogin] = useState<LoginResponse | null>(null);
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    let ativo = true;

    consultarSaude()
      .then(() => {
        if (ativo) {
          setSaude("online");
        }
      })
      .catch(() => {
        if (ativo) {
          setSaude("offline");
        }
      });

    return () => {
      ativo = false;
    };
  }, []);

  async function entrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setErro("");
    setLogin(null);
    setEnviando(true);

    try {
      setLogin(await loginDemonstrativo(email, password));
    } catch (error) {
      setErro(
        error instanceof Error
          ? error.message
          : "Não foi possível concluir o login.",
      );
    } finally {
      setEnviando(false);
    }
  }

  const rotuloSaude = {
    verificando: "Verificando conexão…",
    online: "API disponível",
    offline: "API indisponível",
  }[saude];

  return (
    <main className="pagina">
      <section className="apresentacao" aria-labelledby="titulo-atlas">
        <span className="marca">Atlas</span>
        <h1 id="titulo-atlas">
          Entenda cada parcela do seu financiamento imobiliário.
        </h1>
        <p>
          O primeiro passo do projeto está no ar: o front-end é empacotado e
          servido pelo Spring Boot na mesma origem.
        </p>
        <div className={`saude saude--${saude}`} role="status">
          <span aria-hidden="true" />
          {rotuloSaude}
        </div>
      </section>

      <section className="cartao" aria-labelledby="titulo-login">
        <h2 id="titulo-login">Login demonstrativo</h2>
        <p className="aviso">
          Este formulário pertence ao hello world da Fase 0. Nenhum dado é
          salvo e a autenticação real entra na Fase 2.
        </p>

        <form onSubmit={entrar}>
          <label htmlFor="email">E-mail</label>
          <input
            id="email"
            name="email"
            type="email"
            autoComplete="username"
            placeholder="comprador@exemplo.com"
            value={email}
            onChange={(event) => setEmail(event.target.value)}
            required
          />

          <label htmlFor="password">Senha</label>
          <input
            id="password"
            name="password"
            type="password"
            autoComplete="current-password"
            placeholder="Qualquer senha"
            value={password}
            onChange={(event) => setPassword(event.target.value)}
            required
          />

          <button type="submit" disabled={enviando}>
            {enviando ? "Entrando…" : "Entrar"}
          </button>
        </form>

        {erro && (
          <p className="mensagem mensagem--erro" role="alert">
            {erro}
          </p>
        )}

        {login && (
          <p className="mensagem mensagem--sucesso" role="status">
            Olá, {login.user.name}. Login demonstrativo concluído para{" "}
            {login.user.email}.
          </p>
        )}
      </section>
    </main>
  );
}
