import { useEffect, useMemo, useState } from 'react'
import {
  Plus,
  Pencil,
  Trash2,
  ChevronDown,
  LayoutGrid,
  ArrowLeftRight,
  Wallet,
  Target,
  ArrowDownLeft,
  ArrowUpRight
} from 'lucide-react'
import { createApi, errorMessage } from '../services/api'
import type {
  DashboardData, Card, Reminder, FinancialGoal, Transaction
} from '../types'
import DashboardForms from '../components/DashboardForms'
import type { Draft } from '../components/DashboardForms'
import './Dashboard.css'

interface Snapshot {
  key: string
  budget: DashboardData
  cards: Card[]
  reminders: Reminder[]
  goals: FinancialGoal[]
  transactions: Transaction[]
}

const money = (value: number) =>
  value.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })

function localDate(date = new Date()) {
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

function shortDate(date: string) {
  const [, month, day] = date.split('-')
  return `${day}/${month}`
}

function clamp(value: number) {
  return Math.min(100, Math.max(0, value))
}

export default function Dashboard({
  token,
  userName
}: {
  token: string
  userName: string
}) {
  const api = useMemo(() => createApi(token), [token])
  const today = localDate()

  const [month, setMonth] = useState(today.slice(0, 7))
  const [revision, setRevision] = useState(0)
  const [snapshot, setSnapshot] = useState<Snapshot | null>(null)
  const [loadError, setLoadError] = useState({ key: '', message: '' })
  const [actionError, setActionError] = useState('')
  const [draft, setDraft] = useState<Draft | null>(null)
  const [purchase, setPurchase] = useState(0)
  const [openCardId, setOpenCardId] = useState<number | null>(null)
  const [activeNav, setActiveNav] = useState('inicio')

  const [year, monthNumber] = month.split('-').map(Number)

  const referenceDate = month === today.slice(0, 7)
    ? today
    : localDate(new Date(year, monthNumber, 0))

  const key = month + ':' + revision

  useEffect(() => {
    let active = true

    Promise.all([
      api.get<DashboardData>('/budgets/' + month),
      api.get<Card[]>('/cards', { params: { referenceDate } }),
      api.get<Reminder[]>('/reminders', { params: { referenceDate } }),
      api.get<FinancialGoal[]>('/goals'),
      api.get<Transaction[]>('/transactions', { params: { month } })
    ]).then(([budget, cards, reminders, goals, transactions]) => {
      if (!active) return

      setSnapshot({
        key,
        budget: budget.data,
        cards: cards.data,
        reminders: reminders.data,
        goals: goals.data,
        transactions: transactions.data
      })
    }).catch(error => {
      if (active) setLoadError({ key, message: errorMessage(error) })
    })

    return () => { active = false }
  }, [api, month, referenceDate, key])

  function navigateTo(section: string) {
  setActiveNav(section)

  document.getElementById(section)?.scrollIntoView({
    behavior: window.matchMedia(
      '(prefers-reduced-motion: reduce)'
    ).matches ? 'auto' : 'smooth',
    block: 'start'
  })
}

  function refresh() {
    setRevision(r => r + 1)
    setDraft(null)
    setActionError('')
  }

  async function remove(path: string) {
    if (!window.confirm('Deseja excluir este registro?')) return

    try {
      await api.delete(path)
      refresh()
    } catch (error) {
      setActionError(errorMessage(error))
    }
  }

  if (loadError.key === key) {
    return (
      <main className="dashboard">
        <p role="alert" className="error-message">{loadError.message}</p>
        <button className="outline-button" onClick={refresh}>Tentar novamente</button>
      </main>
    )
  }

  if (!snapshot || snapshot.key !== key) {
    return <main className="dashboard muted">Carregando suas finanças...</main>
  }

  const { budget: b, cards, reminders, goals, transactions } = snapshot
  const groupedTransactions = transactions.reduce<
  Record<string, Transaction[]>
>((groups, transaction) => {
  const date = transaction.transactionDate

  if (!groups[date]) {
    groups[date] = []
  }

  groups[date].push(transaction)

  return groups
}, {})
  const methods = b.expensesByPaymentMethod
  const pixAndCash = methods.PIX + methods.CASH

  const segments = [
    { label: 'Crédito', value: methods.CREDIT, color: 'var(--accent)' },
    { label: 'Débito', value: methods.DEBIT, color: 'var(--cream)' },
    { label: 'Pix e dinheiro', value: pixAndCash, color: 'var(--secondary)' },
    { label: 'Reserva', value: b.reservedAmount, color: 'var(--olive)' },
    { label: 'Pendências', value: b.pendingExpenses, color: 'var(--warning)' },
    { label: 'Livre', value: b.freeAmount, color: 'var(--track)' }
  ]

  const barTotal = segments.reduce((sum, s) => sum + Math.max(0, s.value), 0)
  const projected = b.freeAmount - purchase

  return (
    <main className="dashboard">

      <div className="dashboard-toolbar">
        <label className="month-selector">
          Mês de referência
          <input type="month" value={month}
            onChange={e => { if (e.target.value) setMonth(e.target.value) }} />
        </label>

        <button className="primary-button"
          onClick={() => setDraft({ kind: 'transaction' })}>
          <Plus size={18} /> Nova compra
        </button>
      </div>

      {actionError && <p role="alert" className="error-message">{actionError}</p>}


      <section id="inicio" className="budget-overview">

  <h2 className="dashboard-greeting">
    Olá, {userName.trim().split(/\s+/)[0]}!
  </h2>

  <div className="overview-top">
          <div className="income-line">
            <span>Da sua renda de</span>
            <button className="income-button"
              onClick={() => setDraft({ kind: 'budget' })}>
              {money(b.totalIncome)} <Pencil size={16} />
            </button>
          </div>

          <p>Disponível por dia: <strong>{money(b.dailyAvailable)}</strong></p>
        </div>

        <div className="balance-headline">
          <h1>
            {b.usedPercentage === null
              ? 'Defina sua renda'
              : `${Math.round(b.usedPercentage)}% já foi usado`}
          </h1>
          <p>{b.remaining >= 0 ? 'restam' : 'excedeu'}{' '}
            <strong>{money(Math.abs(b.remaining))}</strong>
          </p>
        </div>

        <div className="budget-bar" aria-label="Distribuição do orçamento">
          {segments.filter(s => s.value > 0).map(s => (
            <div key={s.label}
              style={{ background: s.color, flex: s.value / barTotal }}
              title={`${s.label}: ${money(s.value)}`} />
          ))}
          {barTotal === 0 && <div style={{ flex: 1, background: 'var(--track)' }} />}
        </div>

        <div className="budget-legend">
          {segments.filter(s => s.label !== 'Pendências' || s.value > 0).map(s => (
            <div key={s.label}>
              <i style={{ background: s.color }} />
              <span>{s.label}</span>
              <strong>{money(s.value)}</strong>
            </div>
          ))}
        </div>
      </section>

      <div className="dashboard-main-grid">

        <section>
          <div className="section-heading">
            <h2>Planejado e já gasto</h2>
            <div className="section-actions">
              <button className="outline-button"
                onClick={() => setDraft({ kind: 'category' })}>
                <Plus size={16} /> Categoria
              </button>
              <button className="outline-button" disabled={!b.categories.length}
                onClick={() => setDraft({ kind: 'limit' })}>
                Mudar limites
              </button>
            </div>
          </div>

          <div className="category-grid">
            {b.categories.map(c => (
              <article className="category-card" key={c.categoryId}
                style={{ borderTopColor: c.color }}>
                <div className="section-heading">
                  <h3>{c.name}</h3>
                  <span>{c.percentage === null ? '—' : `${Math.round(c.percentage)}%`}</span>
                </div>

                <div className="category-amount">
                  <strong>{money(c.spent)}</strong>
                  {c.limit !== null && <span> de {money(c.limit)}</span>}
                </div>

                <div className="progress-track">
                  <div style={{
                    width: `${clamp(c.percentage || 0)}%`,
                    background: c.remaining !== null && c.remaining < 0
                      ? 'var(--warning)' : c.color
                  }} />
                </div>

                <p className={c.remaining !== null && c.remaining < 0 ? 'warning' : ''}>
                  {c.remaining === null ? 'Limite não definido'
                    : c.remaining < 0 ? `Passou ${money(-c.remaining)}`
                    : c.remaining === 0 ? 'Chegou no limite'
                    : `Ainda pode ${money(c.remaining)}`}
                </p>

                <div className="category-actions">
                  <button className="text-button"
                    onClick={() => setDraft({ kind: 'limit', categoryId: c.categoryId })}>
                    Alterar limite
                  </button>
                  <button className="icon-button" aria-label={`Editar ${c.name}`}
                    onClick={() => setDraft({ kind: 'category', item: c })}>
                    <Pencil size={15} />
                  </button>
                  <button className="icon-button" aria-label={`Excluir ${c.name}`}
                    onClick={() => remove('/categories/' + c.categoryId)}>
                    <Trash2 size={15} />
                  </button>
                </div>
              </article>
            ))}
            {!b.categories.length && (
              <div className="empty-state">
                Crie suas próprias categorias para começar.
              </div>
            )}
          </div>
        </section>

        <section id="carteira">
          <div className="section-heading">
            <h2>Sua carteira</h2>
            <button className="outline-button"
              onClick={() => setDraft({ kind: 'card' })}>
              <Plus size={16} /> Cartão
            </button>
          </div>

          <div className="wallet-stack">
            <article className="wallet-cash">
              <span>Pix e dinheiro</span>
              <strong>{money(pixAndCash)}</strong>
            </article>
            <article className="wallet-debit">
              <span>Débito</span>
              <strong>{money(methods.DEBIT)}</strong>
            </article>
            {cards.map(c => (
  <article className="wallet-credit" key={c.id}>

    <button
      type="button"
      className="wallet-credit-toggle"
      aria-expanded={openCardId === c.id}
      aria-controls={`card-details-${c.id}`}
      onClick={() => setOpenCardId(
        previous => previous === c.id ? null : c.id
      )}
    >
      <span className="wallet-card-name">
        <strong title={c.name}>{c.name}</strong>
        <small>•••• {c.lastFour}</small>
      </span>

      <strong className="wallet-card-preview">
        {money(c.currentInvoice)}
      </strong>

      <ChevronDown
        size={18}
        className={openCardId === c.id ? 'chevron-open' : ''}
      />
    </button>

    <div
      id={`card-details-${c.id}`}
      className="wallet-credit-details"
      hidden={openCardId !== c.id}
    >
      <p>Fatura atual</p>

      <strong className="invoice-amount">
        {money(c.currentInvoice)}
      </strong>

      <p className="wallet-due-date">
        Vence em {shortDate(c.dueDate)}
      </p>

      <div className="card-actions">
        <button
          className="icon-button"
          aria-label={`Editar ${c.name}`}
          onClick={() => setDraft({ kind: 'card', item: c })}
        >
          <Pencil size={16} />
        </button>

        <button
          className="icon-button"
          aria-label={`Excluir ${c.name}`}
          onClick={() => remove('/cards/' + c.id)}
        >
          <Trash2 size={16} />
        </button>
      </div>
    </div>

  </article>
))}
          </div>

          <section className="simulator">
            <div className="section-heading">
              <h2>Posso comprar?</h2>
              <strong>{money(purchase)}</strong>
            </div>

            <input type="range" aria-label="Valor da compra"
              min={0} max={Math.max(2000, purchase, Math.ceil(b.freeAmount / 100) * 100)}
              step={10} value={purchase}
              onChange={e => setPurchase(Number(e.target.value))} />

            <div className="simulator-options">
              {[50, 100, 300, 800].map(value => (
                <button className="outline-button" key={value}
                  onClick={() => setPurchase(value)}>R$ {value}</button>
              ))}
            </div>

            <p className={projected < 0 ? 'warning' : ''}>
              {purchase === 0 ? 'Arraste ou toque num valor.'
                : projected < 0 ? `Faltariam ${money(-projected)}.`
                : `Saldo livre após a compra: ${money(projected)}.`}
            </p>
          </section>
        </section>
      </div>

      <div className="dashboard-bottom-grid">
        <section>
          <div className="section-heading">
            <h2>Datas para não esquecer</h2>
            <button className="outline-button"
              onClick={() => setDraft({ kind: 'transaction', pending: true })}>
              <Plus size={16} /> Conta
            </button>
          </div>

          <div className="reminders-grid">
            {reminders.map((r, index) => (
              <article className="reminder-card" key={index}>
                <strong>{shortDate(r.date)}</strong>
                <h3>
                  {r.type === 'CARD_CLOSING' ? 'Fatura fecha'
                    : r.type === 'CARD_DUE' ? 'Fatura vence' : r.title}
                </h3>
                <p>{money(r.amount)}</p>
                <small className={r.daysRemaining < 0 ? 'warning' : ''}>
                  {r.daysRemaining < 0 ? `Atrasado há ${-r.daysRemaining} dias`
                    : r.daysRemaining === 0 ? 'Hoje' : `Em ${r.daysRemaining} dias`}
                </small>
              </article>
            ))}
            {!reminders.length && <p className="muted">Nenhum vencimento próximo.</p>}
          </div>
        </section>

        <section id="metas">
          <div className="section-heading">
            <h2>Seus planos</h2>
            <button className="outline-button"
              onClick={() => setDraft({ kind: 'goal' })}>
              <Plus size={16} /> Meta
            </button>
          </div>

          <div className="goals-grid">
            {goals.map(g => (
              <article key={g.id} className="goal-card">
                <div className="goal-ring" style={{
                  background: `conic-gradient(var(--accent) ${clamp(g.percentage)}%, var(--track) 0)`
                }}>
                  <span>{Math.round(g.percentage)}%</span>
                </div>
                <div>
                  <h3>{g.name}</h3>
                  <p>{money(g.savedAmount)}</p>
                  <small className="muted">de {money(g.targetAmount)}</small>
                  <div className="goal-actions">
                    <button className="icon-button" aria-label={`Editar ${g.name}`}
                      onClick={() => setDraft({ kind: 'goal', item: g })}>
                      <Pencil size={15} />
                    </button>
                    <button className="icon-button" aria-label={`Excluir ${g.name}`}
                      onClick={() => remove('/goals/' + g.id)}>
                      <Trash2 size={15} />
                    </button>
                  </div>
                </div>
              </article>
            ))}
            {!goals.length && <p className="muted">Crie sua primeira meta.</p>}
          </div>
        </section>
      </div>

      <section id="gastos" className="transactions-section">
        <div className="section-heading">
          <h2>Seus lançamentos</h2>
          <button className="outline-button"
            onClick={() => setDraft({ kind: 'transaction' })}>
            <Plus size={16} /> Lançamento
          </button>
        </div>

        <div className="mobile-transactions">
  {Object.entries(groupedTransactions)
    .sort(([a], [b]) => b.localeCompare(a))
    .map(([date, items]) => (
      <div className="transaction-group" key={date}>

        <h3 className="transaction-date">
          {shortDate(date)}
        </h3>

        {items.map(t => {
          const category = b.categories.find(
            c => c.categoryId === t.categoryId
          )

          const isExpense = t.type === 'EXPENSE'

          return (
            <article className="mobile-transaction" key={t.id}>

              <div className="transaction-symbol">
                {isExpense
                  ? <ArrowUpRight size={21} />
                  : <ArrowDownLeft size={21} />}
              </div>

              <div className="transaction-info">
                <strong>{t.description}</strong>
                <small className="transaction-category">
                  <i
                  className="transaction-category-dot"
                  style={{
                    background: category?.color || 'var(--accent)'
                  }}
                  />
                  {category?.name || 'Sem categoria'}
                </small>
              </div>

              <strong className={
                isExpense
                  ? 'transaction-value expense'
                  : 'transaction-value income'
              }>
                {isExpense ? '−' : '+'} {money(t.amount)}
              </strong>

              <div className="transaction-footer">

                <span className="transaction-status">
                  {t.status === 'CONFIRMED'
                    ? 'Confirmado'
                    : 'Pendente'}
                </span>

                <div className="transaction-actions">
                  <button
                    type="button"
                    className="icon-button"
                    aria-label={`Editar ${t.description}`}
                    onClick={() =>
                      setDraft({ kind: 'transaction', item: t })
                    }
                  >
                    <Pencil size={16} />
                  </button>

                  <button
                    type="button"
                    className="icon-button"
                    aria-label={`Excluir ${t.description}`}
                    onClick={() => remove('/transactions/' + t.id)}
                  >
                    <Trash2 size={16} />
                  </button>
                </div>

              </div>
            </article>
          )
        })}
      </div>
    ))}

  {!transactions.length && (
    <p className="empty-state">
      Nenhum lançamento neste mês.
    </p>
  )}
</div>

        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Descrição</th>
                <th>Data</th>
                <th>Categoria</th>
                <th>Status</th>
                <th>Valor</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              {transactions.map(t => (
                <tr key={t.id}>
                  <td>{t.description}</td>
                  <td>{shortDate(t.transactionDate)}</td>
                  <td>{b.categories.find(c => c.categoryId === t.categoryId)?.name || '—'}</td>
                  <td>{t.status === 'CONFIRMED' ? 'Confirmado' : 'Pendente'}</td>
                  <td>{t.type === 'EXPENSE' ? '−' : '+'} {money(t.amount)}</td>
                  <td className="table-actions">
                    <button className="icon-button" aria-label={`Editar ${t.description}`}
                      onClick={() => setDraft({ kind: 'transaction', item: t })}>
                      <Pencil size={16} />
                    </button>
                    <button className="icon-button" aria-label={`Excluir ${t.description}`}
                      onClick={() => remove('/transactions/' + t.id)}>
                      <Trash2 size={16} />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {!transactions.length && <p className="empty-state">Nenhum lançamento neste mês.</p>}
        </div>
      </section>

      {!draft && (
  <nav className="mobile-nav" aria-label="Navegação principal">

    <button
      type="button"
      className={activeNav === 'inicio' ? 'active' : ''}
      onClick={() => navigateTo('inicio')}
    >
      <LayoutGrid size={23} />
      <span>Início</span>
    </button>

    <button
      type="button"
      className={activeNav === 'gastos' ? 'active' : ''}
      onClick={() => navigateTo('gastos')}
    >
      <ArrowLeftRight size={23} />
      <span>Gastos</span>
    </button>

    <button
      type="button"
      className="mobile-nav-add"
      aria-label="Nova compra"
      onClick={() => setDraft({ kind: 'transaction' })}
    >
      <Plus size={28} />
    </button>

    <button
      type="button"
      className={activeNav === 'carteira' ? 'active' : ''}
      onClick={() => navigateTo('carteira')}
    >
      <Wallet size={23} />
      <span>Carteira</span>
    </button>

    <button
      type="button"
      className={activeNav === 'metas' ? 'active' : ''}
      onClick={() => navigateTo('metas')}
    >
      <Target size={23} />
      <span>Metas</span>
    </button>

  </nav>
)}

      {draft && (
        <DashboardForms
          draft={draft}
          api={api}
          month={month}
          data={b}
          cards={cards}
          onClose={() => setDraft(null)}
          onSaved={refresh}
        />
      )}
    </main>
  )
}
