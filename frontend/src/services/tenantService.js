const API_BASE_URL = (import.meta.env.VITE_API_URL || '/api/v1').replace(/\/$/, '')

async function request(path, session, options = {}) {
  let response
  try {
    response = await fetch(`${API_BASE_URL}/tenants${path}`, {
      ...options,
      headers: {
        Authorization: `${session?.tokenType || 'Bearer'} ${session?.token || ''}`,
        ...(options.body ? { 'Content-Type': 'application/json' } : {}),
        ...options.headers,
      },
    })
  } catch {
    throw new Error('No se pudo conectar con el servidor. Inténtalo de nuevo.')
  }
  if (!response.ok) {
    const body = await response.json().catch(() => ({}))
    throw new Error(body.message || `No se pudo completar la solicitud (${response.status}).`)
  }
  if (response.status === 204) return null
  return response.json()
}

export const tenantService = {
  list: (session, params = {}) => {
    const query = new URLSearchParams()
    Object.entries(params).forEach(([key, value]) => { if (value !== '' && value != null) query.set(key, value) })
    return request(`?${query}`, session)
  },
  options: (session, params = {}) => {
    const query = new URLSearchParams()
    Object.entries(params).forEach(([key, value]) => { if (value !== '' && value != null) query.set(key, value) })
    return request(`/options?${query}`, session)
  },
  get: (session, id) => request(`/${id}`, session),
  create: (session, payload) => request('', session, { method: 'POST', body: JSON.stringify(payload) }),
  update: (session, id, payload) => request(`/${id}`, session, { method: 'PUT', body: JSON.stringify(payload) }),
}
