export type PaymentMethod = 'PIX' | 'CASH' | 'DEBIT' | 'CREDIT'
export type TransactionType = 'INCOME' | 'EXPENSE'
export type TransactionStatus = 'PENDING' | 'CONFIRMED'
export type Theme = 'rose' | 'blue'

export interface User {
  id: number
  name: string
  email: string
}

export interface LoginResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
}

export interface Category {
  id: number
  name: string
  color: string
}

export interface CategorySummary {
  categoryId: number
  name: string
  color: string
  spent: number
  limit: number | null
  remaining: number | null
  percentage: number | null
}

export interface DashboardData {
  month: string
  monthlyIncome: number
  extraIncome: number
  totalIncome: number
  totalExpenses: number
  remaining: number
  reservedAmount: number
  pendingExpenses: number
  freeAmount: number
  dailyAvailable: number
  usedPercentage: number | null
  daysRemaining: number
  expensesByPaymentMethod: Record<PaymentMethod, number>
  categories: CategorySummary[]
}

export interface Card {
  id: number
  name: string
  lastFour: string
  closingDay: number
  dueDay: number
  cycleStart: string
  closingDate: string
  dueDate: string
  currentInvoice: number
}

export interface Reminder {
  type: 'BILL' | 'CARD_CLOSING' | 'CARD_DUE'
  title: string
  date: string
  amount: number
  daysRemaining: number
  transactionId: number | null
  cardId: number | null
}

export interface FinancialGoal {
  id: number
  name: string
  targetAmount: number
  savedAmount: number
  remainingAmount: number
  percentage: number
  targetDate: string | null
  completed: boolean
}

export interface Transaction {
  id: number
  categoryId: number | null
  cardId: number | null
  description: string
  amount: number
  type: TransactionType
  paymentMethod: PaymentMethod | null
  transactionDate: string
  dueDate: string | null
  status: TransactionStatus
}
