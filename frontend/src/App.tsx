import { useState } from 'react'
import { LogOut } from 'lucide-react'
import Login from './pages/Login'
import type { Theme, User } from './types'
import './App.css'
import Dashboard from './pages/Dashboard'

export default function App() {
  const [theme, setTheme] = useState<Theme>(() =>
    localStorage.getItem('meu-bolso-theme') === 'blue'
      ? 'blue' : 'rose'
  )

  const [session, setSession] = useState<{
    token: string
    user: User
  } | null>(null)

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
              onClick={() => setSession(null)}>
              <LogOut size={20} />
            </button>
          )}
        </div>
      </header>

      {session ? (
        <Dashboard
        token={session.token}
        userName={session.user.name}
        />
      ) : (
        <Login onLogin={(token, user) => setSession({ token, user })} />
      )}
    </div>
  )
}
