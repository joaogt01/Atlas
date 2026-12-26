import type { components } from "@atlas/shared";

export type HealthResponse = components["schemas"]["HealthResponse"];
export type LoginResponse = components["schemas"]["LoginResponse"];
export type ValidationProblem = components["schemas"]["ValidationProblem"];

async function lerJson<T>(response: Response): Promise<T> {
  if (response.ok) {
    return (await response.json()) as T;
  }

  const problema = (await response.json().catch(() => null)) as
    | ValidationProblem
    | null;
  throw new Error(
    problema?.detail ?? "Não foi possível concluir a requisição.",
  );
}

export async function consultarSaude(): Promise<HealthResponse> {
  const response = await fetch("/health", {
    headers: { Accept: "application/json" },
  });
  return lerJson<HealthResponse>(response);
}

export async function loginDemonstrativo(
  email: string,
  password: string,
): Promise<LoginResponse> {
  const response = await fetch("/api/auth/login", {
    method: "POST",
    headers: {
      Accept: "application/json",
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ email, password }),
  });
  return lerJson<LoginResponse>(response);
}
