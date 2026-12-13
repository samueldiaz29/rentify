export function formatContractDate(value) {
  if (!value) return '—'
  return new Intl.DateTimeFormat('es-PE', { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date(`${value}T00:00:00`))
}

export function formatContractAmount(value) {
  if (value == null) return '—'
  return new Intl.NumberFormat('es-PE', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(value)
}

export function effectiveStatusClass(status) {
  if (status === 'ACTIVE') return 'occupied'
  if (status === 'EXPIRING') return 'expiring'
  if (status === 'EXPIRED' || status === 'TERMINATED' || status === 'CANCELLED') return 'inactive'
  return 'available'
}

