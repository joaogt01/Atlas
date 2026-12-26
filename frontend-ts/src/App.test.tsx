import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { App } from "./App";

function respostaJson(corpo: unknown, status = 200): Response {
  return new Response(JSON.stringify(corpo), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}

describe("App", () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it("mostra que a API está disponível", async () => {
    const fetchMock = vi.fn().mockResolvedValue(
      respostaJson({
        status: "UP",
        service: "atlas",
      }),
    );
    vi.stubGlobal("fetch", fetchMock);

    render(<App />);

    expect(await screen.findByText("API disponível")).toBeTruthy();
    expect(fetchMock).toHaveBeenCalledWith(
      "/health",
      expect.objectContaining({
        headers: { Accept: "application/json" },
      }),
    );
  });

  it("conclui o login demonstrativo", async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(
        respostaJson({
          status: "UP",
          service: "atlas",
        }),
      )
      .mockResolvedValueOnce(
        respostaJson({
          authenticated: true,
          user: {
            name: "Usuário de demonstração",
            email: "comprador@exemplo.com",
          },
        }),
      );
    vi.stubGlobal("fetch", fetchMock);

    render(<App />);
    await screen.findByText("API disponível");

    fireEvent.change(screen.getByLabelText("E-mail"), {
      target: { value: "comprador@exemplo.com" },
    });
    fireEvent.change(screen.getByLabelText("Senha"), {
      target: { value: "senha-demo" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Entrar" }));

    await waitFor(() => {
      expect(
        screen.getByText(/Login demonstrativo concluído para/),
      ).toBeTruthy();
    });
    expect(fetchMock).toHaveBeenLastCalledWith(
      "/api/auth/login",
      expect.objectContaining({
        method: "POST",
        body: JSON.stringify({
          email: "comprador@exemplo.com",
          password: "senha-demo",
        }),
      }),
    );
  });

  it("mostra o detalhe de erro devolvido pela API", async () => {
    const fetchMock = vi
      .fn()
      .mockResolvedValueOnce(
        respostaJson({
          status: "UP",
          service: "atlas",
        }),
      )
      .mockResolvedValueOnce(
        respostaJson(
          {
            title: "Requisição inválida",
            status: 400,
            detail: "Um ou mais campos são inválidos.",
            code: "validation_error",
            errors: [
              {
                field: "email",
                message: "informe um e-mail válido",
              },
            ],
          },
          400,
        ),
      );
    vi.stubGlobal("fetch", fetchMock);

    render(<App />);
    await screen.findByText("API disponível");
    fireEvent.change(screen.getByLabelText("E-mail"), {
      target: { value: "invalido@exemplo.com" },
    });
    fireEvent.change(screen.getByLabelText("Senha"), {
      target: { value: "x" },
    });
    fireEvent.click(screen.getByRole("button", { name: "Entrar" }));

    const alerta = await screen.findByRole("alert");
    expect(alerta.textContent).toContain("Um ou mais campos são inválidos.");
  });
});
