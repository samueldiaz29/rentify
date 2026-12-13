export const tenantStatusLabels = {
  ACTIVE: 'Activo',
  WITHOUT_CONTRACT: 'Sin contrato activo',
  INACTIVE: 'Inactivo',
}

export function getTenantStatusLabel(status) {
  return tenantStatusLabels[status] || 'Sin contrato activo'
}

export function getTenantStatusClass(status) {
  if (status === 'ACTIVE') return 'occupied'
  if (status === 'INACTIVE') return 'inactive'
  return 'available'
}

export function formatDate(date) {
  if (!date) return '—'
  return new Intl.DateTimeFormat('es-PE', { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date(`${date}T00:00:00`))
}

export function contactChannelLabel(channel) {
  return { EMAIL: 'Correo electrónico', PHONE: 'Teléfono', OTHER: 'Otro' }[channel] || 'Sin preferencia'
}
