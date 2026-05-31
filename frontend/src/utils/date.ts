/** 将 API 返回的 dueDate（字符串或 [y,m,d] 数组）规范为 yyyy-MM-dd */
export function normalizeDueDate(value: unknown): string | null {
  if (!value) return null
  if (typeof value === 'string') return value.slice(0, 10)
  if (Array.isArray(value) && value.length >= 3) {
    const [y, m, d] = value
    return `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`
  }
  return null
}

/** 本地日历日期 yyyy-MM-dd（避免 toISOString 的 UTC 偏差） */
export function todayLocal(): string {
  const n = new Date()
  return `${n.getFullYear()}-${String(n.getMonth() + 1).padStart(2, '0')}-${String(n.getDate()).padStart(2, '0')}`
}

export function isOverdueDueDate(value: unknown, status?: string): boolean {
  if (status === 'DONE') return false
  const due = normalizeDueDate(value)
  if (!due) return false
  return due < todayLocal()
}

export function isDueSoonDueDate(value: unknown, status?: string, withinDays = 3): boolean {
  if (status === 'DONE') return false
  const due = normalizeDueDate(value)
  if (!due) return false
  const today = todayLocal()
  if (due < today) return false
  const dueMs = new Date(`${due}T00:00:00`).getTime()
  const todayMs = new Date(`${today}T00:00:00`).getTime()
  const diff = (dueMs - todayMs) / 86400000
  return diff >= 0 && diff <= withinDays
}
