const API_BASE_URL = (import.meta.env.VITE_API_URL || '/api/v1').replace(/\/$/, '')

async function request(endpoint, payload, options = {}) {
  let response
  try {
    response = await fetch(`${API_BASE_URL}/auth/${endpoint}`, {
      method: options.method || 'POST',
      headers: { 'Content-Type': 'application/json', ...options.headers },
      ...(payload ? { body: JSON.stringify(payload) } : {}),
    })
  } catch {
    throw new Error('No se pudo conectar con el servidor. Comprueba tu conexión e inténtalo de nuevo.')
  }

  const data = await response.json().catch(() => ({}))
  if (!response.ok) {
    throw new Error(data.message || (response.status === 401
      ? 'El correo o la contraseña no son correctos.'
      : 'No se pudo completar la solicitud. Inténtalo de nuevo.'))
  }
  return data
}

export const authService = {
  login: (credentials) => request('login', credentials),
  register: (details) => request('register', details),
  logout: (session) => request('logout', null, {
    headers: { Authorization: `${session.tokenType || 'Bearer'} ${session.token}` },
  }),
}
