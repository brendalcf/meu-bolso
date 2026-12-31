import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import type { AxiosInstance } from 'axios'
import { X } from 'lucide-react'
import { errorMessage } from '../services/api'
import type {
  Card, DashboardData, FinancialGoal, Transaction
} from '../types'

export type Draft =
  | { kind: 'budget' }
  | { kind: 'category'; item?: DashboardData['categories'][number] }
  | { kind: 'limit'; categoryId?: number }
  | { kind: 'transaction'; item?: Transaction; pending?: boolean }
  | { kind: 'card'; item?: Card }
  | { kind: 'goal'; item?: FinancialGoal }

interface Props {
  draft: Draft
  api: AxiosInstance
  month: string
  data: DashboardData
  cards: Card[]
  onClose: () => void
  onSaved: () => void
}

export default function DashboardForms({
  draft, api, month, data, cards, onClose, onSaved
}: Props) {
  const transaction = draft.kind === 'transaction' ? draft.item : undefined
  const now = new Date()

const today = [
  now.getFullYear(),
  String(now.getMonth() + 1).padStart(2, '0'),
  String(now.getDate()).padStart(2, '0')
].join('-')

const defaultDate = month === today.slice(0, 7)
  ? today
  : `${month}-01`

  const [type, setType] = useState(transaction?.type || 'EXPENSE')
  const [method, setMethod] = useState(transaction?.paymentMethod || 'PIX')
  const [status, setStatus] = useState(
    transaction?.status ||
    (draft.kind === 'transaction' && draft.pending ? 'PENDING' : 'CONFIRMED')
  )

  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    function keydown(event: KeyboardEvent) {
      if (event.key === 'Escape' && !busy) onClose()
    }
    window.addEventListener('keydown', keydown)
    return () => window.removeEventListener('keydown', keydown)
  }, [onClose, busy])

  const titles = {
    budget: 'Editar orçamento',
    category: 'Categoria',
    limit: 'Limite mensal',
    transaction: 'Novo lançamento',
    card: 'Cartão',
    goal: 'Meta financeira'
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const text = (key: string) => String(form.get(key) || '')
    const number = (key: string) => Number(text(key))

    setBusy(true)
    setError('')

    try {
      switch (draft.kind) {
        case 'budget':
          await api.put('/budgets/' + month, {
            monthlyIncome: number('income'),
            reservedAmount: number('reserve')
          })
          break

        case 'category': {
          const payload = {
            name: text('name'),
            color: text('color')
          }
          if (draft.item) {
            await api.put('/categories/' + draft.item.categoryId, payload)
          } else {
            await api.post('/categories', payload)
          }
          break
        }

        case 'limit':
          await api.put(
            '/budgets/' + month + '/categories/' + number('categoryId'),
            { limitAmount: number('limit') }
          )
          break

        case 'transaction': {
          const payload = {
            description: text('description'),
            amount: number('amount'),
            type,
            categoryId: text('categoryId') ? number('categoryId') : null,
            paymentMethod: method,
            cardId: method === 'CREDIT' ? number('cardId') : null,
            transactionDate: text('date'),
            dueDate: status === 'PENDING' ? text('dueDate') : null,
            status
          }
          if (draft.item) {
            await api.put('/transactions/' + draft.item.id, payload)
          } else {
            await api.post('/transactions', payload)
          }
          break
        }

        case 'card': {
          const payload = {
            name: text('name'),
            lastFour: text('lastFour'),
            closingDay: number('closingDay'),
            dueDay: number('dueDay')
          }
          if (draft.item) {
            await api.put('/cards/' + draft.item.id, payload)
          } else {
            await api.post('/cards', payload)
          }
          break
        }

        case 'goal': {
          const payload = {
            name: text('name'),
            targetAmount: number('target'),
            savedAmount: number('saved'),
            targetDate: text('targetDate') || null
          }
          if (draft.item) {
            await api.put('/goals/' + draft.item.id, payload)
          } else {
            await api.post('/goals', payload)
          }
          break
        }
      }
      onSaved()
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="modal-backdrop">
      <section
        className="modal-panel"
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-title"
      >
        <div className="section-heading">
          <h2 id="modal-title">
            {draft.kind === 'transaction' && draft.item
              ? 'Editar lançamento'
              : titles[draft.kind]}
          </h2>
          <button className="icon-button" aria-label="Fechar"
            disabled={busy} onClick={onClose}>
            <X size={22} />
          </button>
        </div>

        <form onSubmit={submit}>

          {draft.kind === 'budget' && <>
            <label>Renda mensal (R$)
              <input name="income" type="number" min="0" step="0.01"
                required defaultValue={data.monthlyIncome} />
            </label>
            <label>Valor reservado (R$)
              <input name="reserve" type="number" min="0" step="0.01"
                required defaultValue={data.reservedAmount} />
            </label>
          </>}

          {draft.kind === 'category' && <>
            <label>Nome
              <input name="name" required maxLength={100}
                defaultValue={draft.item?.name} />
            </label>
            <label>Cor da categoria
              <input name="color" type="color"
                defaultValue={draft.item?.color || '#E8BFCC'} />
            </label>
          </>}

          {draft.kind === 'limit' && <>
            <label>Categoria
              <select name="categoryId" required
                defaultValue={draft.categoryId || ''}>
                <option value="">Selecione</option>
                {data.categories.map(c => (
                  <option key={c.categoryId} value={c.categoryId}>{c.name}</option>
                ))}
              </select>
            </label>
            <label>Limite mensal (R$)
              <input name="limit" type="number" min="0" step="0.01"
                required defaultValue={
                  data.categories.find(c => c.categoryId === draft.categoryId)
                    ?.limit ?? ''
                } />
            </label>
          </>}

          {draft.kind === 'transaction' && <>
            <label>Tipo
              <select value={type} onChange={e => {
                setType(e.target.value as typeof type)
                setMethod('PIX')
              }}>
                <option value="EXPENSE">Despesa</option>
                <option value="INCOME">Receita extra</option>
              </select>
            </label>
            <label>Descrição
              <input name="description" required maxLength={255}
                defaultValue={transaction?.description} />
            </label>
            <label>Valor (R$)
              <input name="amount" type="number" min="0.01" step="0.01"
                required defaultValue={transaction?.amount} />
            </label>
            <label>Categoria
              <select name="categoryId" required={type === 'EXPENSE'}
                defaultValue={transaction?.categoryId || ''}>
                <option value="">Selecione</option>
                {data.categories.map(c => (
                  <option key={c.categoryId} value={c.categoryId}>{c.name}</option>
                ))}
              </select>
            </label>
            <label>Forma de pagamento
              <select value={method}
                onChange={e => setMethod(e.target.value as typeof method)}>
                <option value="PIX">Pix</option>
                <option value="CASH">Dinheiro</option>
                <option value="DEBIT">Débito</option>
                {type === 'EXPENSE' && <option value="CREDIT">Crédito</option>}
              </select>
            </label>
            {method === 'CREDIT' && (
              <label>Cartão
                <select name="cardId" required defaultValue={transaction?.cardId || ''}>
                  <option value="">Selecione um cartão</option>
                  {cards.map(c => (
                    <option key={c.id} value={c.id}>{c.name} •••• {c.lastFour}</option>
                  ))}
                </select>
              </label>
            )}
            <label>Data
              <input name="date" type="date" required
                defaultValue={transaction?.transactionDate || defaultDate} />
            </label>
            <label>Status
              <select value={status}
                onChange={e => setStatus(e.target.value as typeof status)}>
                <option value="CONFIRMED">Confirmado</option>
                <option value="PENDING">Pendente</option>
              </select>
            </label>
            {status === 'PENDING' && (
              <label>Vencimento
                <input name="dueDate" type="date" required
                  defaultValue={transaction?.dueDate || defaultDate} />
              </label>
            )}
          </>}

          {draft.kind === 'card' && <>
            <label>Nome do cartão
              <input name="name" required maxLength={100}
                defaultValue={draft.item?.name} />
            </label>
            <label>Últimos quatro dígitos
              <input name="lastFour" required inputMode="numeric"
                pattern="[0-9]{4}" maxLength={4}
                defaultValue={draft.item?.lastFour} />
            </label>
            <label>Dia de fechamento
              <input name="closingDay" type="number" min="1" max="31"
                required defaultValue={draft.item?.closingDay || 3} />
            </label>
            <label>Dia de vencimento
              <input name="dueDay" type="number" min="1" max="31"
                required defaultValue={draft.item?.dueDay || 10} />
            </label>
          </>}

          {draft.kind === 'goal' && <>
            <label>Nome da meta
              <input name="name" required maxLength={100}
                defaultValue={draft.item?.name} />
            </label>
            <label>Valor objetivo (R$)
              <input name="target" type="number" min="0.01" step="0.01"
                required defaultValue={draft.item?.targetAmount} />
            </label>
            <label>Valor acumulado (R$)
              <input name="saved" type="number" min="0" step="0.01"
                required defaultValue={draft.item?.savedAmount || 0} />
            </label>
            <label>Data objetivo (opcional)
              <input name="targetDate" type="date"
                defaultValue={draft.item?.targetDate || ''} />
            </label>
          </>}

          {error && <p role="alert" className="error-message">{error}</p>}

          <button className="primary-button" disabled={busy}>
            {busy ? 'Salvando...' : 'Salvar'}
          </button>

        </form>
      </section>
    </div>
  )
}
