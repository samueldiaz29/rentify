const API_BASE_URL = (import.meta.env.VITE_API_URL || '/api/v1').replace(/\/$/, '')

async function request(path, session, options = {}) {
  let response
  try {
    response = await fetch(`${API_BASE_URL}/property-types${path}`, {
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

export const propertyTypeService = {
  list: session => request('', session),
  create: (session, description) => request('', session, { method: 'POST', body: JSON.stringify({ description }) }),
  update: (session, id, description) => request(`/${id}`, session, { method: 'PUT', body: JSON.stringify({ description }) }),
  delete: (session, id) => request(`/${id}`, session, { method: 'DELETE' }),
}
