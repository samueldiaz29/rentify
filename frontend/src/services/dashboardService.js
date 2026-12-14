const API_BASE_URL = (import.meta.env.VITE_API_URL || '/api/v1').replace(/\/$/, '')

export const dashboardService = {
  get: async (session, period) => {
    let response
    try {
      response = await fetch(`${API_BASE_URL}/dashboard?period=${encodeURIComponent(period)}`, {
        headers: { Authorization: `${session?.tokenType || 'Bearer'} ${session?.token || ''}` },
      })
    } catch {
      throw new Error('No se pudo conectar con el servidor. Inténtalo de nuevo.')
    }
    if (!response.ok) {
      const body = await response.json().catch(() => ({}))
      throw new Error(body.message || `No se pudo cargar el panel (${response.status}).`)
    }
    return response.json()
  },
}
