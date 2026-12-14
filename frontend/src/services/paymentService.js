const API_BASE_URL = (import.meta.env.VITE_API_URL || '/api/v1').replace(/\/$/, '')
async function request(path, session, options = {}) {
  let response
  try { response = await fetch(`${API_BASE_URL}/payments${path}`, { ...options, headers: { Authorization: `${session?.tokenType || 'Bearer'} ${session?.token || ''}`, ...(options.body ? { 'Content-Type': 'application/json' } : {}), ...options.headers } }) }
  catch { throw new Error('No se pudo conectar con el servidor. Inténtalo de nuevo.') }
  if (!response.ok) { const body = await response.json().catch(() => ({})); const error = new Error(body.message || `No se pudo completar la solicitud (${response.status}).`); error.status = response.status; throw error }
  if (response.status === 204) return null
  return response.json()
}
export const paymentService = {
  list: (session, params = {}) => { const query = new URLSearchParams(); Object.entries(params).forEach(([k,v]) => { if (v !== '' && v != null) query.set(k,v) }); return request(`?${query}`,session) },
  options: session => request('/options',session), get:(session,id)=>request(`/${id}`,session),
  create:(session,payload)=>request('',session,{method:'POST',body:JSON.stringify(payload)}),
  charge:(session,id,payload)=>request(`/${id}/charge`,session,{method:'POST',body:JSON.stringify(payload)}),
  reverse:(session,id,payload)=>request(`/${id}/reverse`,session,{method:'POST',body:JSON.stringify(payload)}),
}
