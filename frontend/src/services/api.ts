import axios from 'axios'

export function createApi(token?: string) {
  return axios.create({
    baseURL: import.meta.env.VITE_API_URL
      || 'http://localhost:8081/api/v1',
    timeout: 10000,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {})
    }
  })
}

export function errorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const status = error.response?.status

    if (status === 401) return 'Credenciais inválidas ou sessão expirada.'
    if (status === 409) return 'Esse registro já existe ou está em uso.'
    if (status === 400) return 'Confira os dados informados.'
    if (status === 404) return 'Registro não encontrado.'
    if (!error.response) return 'Não foi possível conectar ao servidor.'
  }

  return 'Algo deu errado. Tente novamente.'
}
