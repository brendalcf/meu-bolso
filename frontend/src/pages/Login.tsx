import { useState } from 'react'
import type { FormEvent } from 'react'
import { ArrowRight, Eye, EyeOff } from 'lucide-react'
import { createApi, errorMessage } from '../services/api'
import type { LoginResponse, User } from '../types'

interface Props {
  onLogin: (token: string, user: User) => void
}

export default function Login({ onLogin }: Props) {
  const [register, setRegister] = useState(false)
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setBusy(true)
    setError('')

    try {
      const api = createApi()

      if (register) {
        await api.post('/auth/register', { name, email, password })
      }

      const { data } = await api.post<LoginResponse>('/auth/login', {
        email,
        password
      })

      const profile = await createApi(data.accessToken).get<User>('/auth/me')

      onLogin(data.accessToken, profile.data)
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="login-page">
      <section className="login-card">
        <h1 className="login-brand">folga<span>.</span></h1>

        <h2>{register ? 'Crie sua conta' : 'Bem-vindo de volta'}</h2>

        <p className="muted">
          {register
            ? 'Comece a organizar suas finanças.'
            : 'Suas finanças, do seu jeito.'}
        </p>

        <form onSubmit={handleSubmit}>
          {register && (
            <label>
              Nome
              <input
                required
                maxLength={120}
                autoComplete="name"
                value={name}
                onChange={e => setName(e.target.value)}
                placeholder="Seu nome"
              />
            </label>
          )}

          <label>
            E-mail
            <input
              type="email"
              required
              autoComplete="email"
              maxLength={255}
              value={email}
              onChange={e => setEmail(e.target.value)}
              placeholder="voce@email.com"
            />
          </label>

          <label>
            Senha
            <div className="password-field">
              <input
                type={showPassword ? 'text' : 'password'}
                required
                minLength={register ? 12 : undefined}
                maxLength={72}
                autoComplete={register
                  ? 'new-password'
                  : 'current-password'}
                value={password}
                onChange={e => setPassword(e.target.value)}
                placeholder="Sua senha"
              />
              <button
                type="button"
                className="icon-button"
                aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'}
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </div>
          </label>

          {error && <p className="error-message" role="alert">{error}</p>}

          <button className="primary-button login-submit" disabled={busy}>
            {busy ? 'Aguarde...' : register ? 'Criar conta' : 'Entrar'}
            <ArrowRight size={18} />
          </button>
        </form>

        <p className="login-switch">
          {register ? 'Já possui uma conta?' : 'Ainda não tem uma conta?'}
          <button
            className="text-button"
            type="button"
            onClick={() => {
              setRegister(!register)
              setError('')
            }}
          >
            {register ? 'Entrar' : 'Cadastre-se'}
          </button>
        </p>
      </section>
    </main>
  )
}
