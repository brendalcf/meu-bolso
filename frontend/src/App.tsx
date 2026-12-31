import { useEffect, useState } from 'react'
import { LogOut } from 'lucide-react'
import Login from './pages/Login'
import type { Theme, User } from './types'
import './App.css'
import Dashboard from './pages/Dashboard'
import { isAxiosError } from 'axios'
import { createApi } from './services/api'

export default function App() {
  const [theme, setTheme] = useState<Theme>(() =>
    localStorage.getItem('meu-bolso-theme') === 'blue'
      ? 'blue' : 'rose'
  )

  const [session, setSession] = useState<{
    token: string
    user: User
  } | null>(null)
  const [restoring, setRestoring] = useState(() =>
  Boolean(sessionStorage.getItem('folga-token'))
)

  const [restoreError, setRestoreError] = useState('')

  useEffect(() => {
  const token = sessionStorage.getItem('folga-token')

  if (!token) return

  let active = true

  createApi(token).get<User>('/auth/me')
    .then(({ data }) => {
      if (active) setSession({ token, user: data })
    })
    .catch(error => {
      if (!active) return

      if (
        isAxiosError(error) &&
        [401, 403].includes(error.response?.status || 0)
      ) {
        sessionStorage.removeItem('folga-token')
      } else {
        setRestoreError('Não foi possível restaurar sua sessão.')
      }
    })
    .finally(() => {
      if (active) setRestoring(false)
    })

  return () => {
    active = false
  }
}, [])

function handleLogin(token: string, user: User) {
  sessionStorage.setItem('folga-token', token)
  setSession({ token, user })
}

function handleLogout() {
  sessionStorage.removeItem('folga-token')
  setSession(null)
  setRestoreError('')
}

  function changeTheme(value: Theme) {
    setTheme(value)
    localStorage.setItem('meu-bolso-theme', value)
  }

  return (
    <div className="app" data-theme={theme}>
      <header className="app-header">
        <span className="brand">folga.</span>
        <span className="folga-brand-description">
    gastos, cartões, metas
  </span>

        <div className="header-actions">
          <div className="theme-toggle" aria-label="Tema de cores">
            <button
              className={theme === 'rose' ? 'active' : ''}
              aria-label="Tema rosé"
              title="Rosé"
              aria-pressed={theme === 'rose'}
              onClick={() => changeTheme('rose')}
            >
              <span className="theme-swatch rose-swatch" />
            </button>

            <button
              className={theme === 'blue' ? 'active' : ''}
              aria-label="Tema azul"
              title="Azul"
              aria-pressed={theme === 'blue'}
              onClick={() => changeTheme('blue')}
            >
              <span className="theme-swatch blue-swatch" />
            </button>
          </div>

          {session && (
            <button className="icon-button" aria-label="Sair"
              onClick={handleLogout}>
              <LogOut size={20} />
            </button>
          )}
        </div>
      </header>

      {restoring ? (
  <main className="dashboard muted">
    Restaurando sua sessão...
  </main>
) : restoreError ? (
  <main className="dashboard">
    <p role="alert">{restoreError}</p>

    <button
      className="primary-button"
      onClick={() => window.location.reload()}
    >
      Tentar novamente
    </button>

    <button
      className="outline-button"
      onClick={handleLogout}
    >
      Voltar ao login
    </button>
  </main>
) : session ? (
  <Dashboard
    token={session.token}
    userName={session.user.name}
  />
) : (
  <Login onLogin={handleLogin} />
)}
</div>
)
}
