import { useEffect, useState } from 'react'
import { propertyService } from '../services/propertyService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'
import PropertyInfo from '../components/properties/PropertyInfo'
import PropertyStatusCard from '../components/properties/PropertyStatusCard'
import { getPropertyAddress } from '../utils/property'

export default function PropertyDetailPage({ session, id, navigate }) {
  const [property, setProperty] = useState(null)
  const [error, setError] = useState('')
  const [deleting, setDeleting] = useState(false)
  useEffect(() => {
    let active = true
    propertyService.get(session, id).then(result => { if (active) setProperty(result) }).catch(reason => { if (active) setError(reason.message) })
    return () => { active = false }
  }, [session, id])

  async function deleteProperty() {
    if (!window.confirm('¿Estás seguro de eliminar este inmueble?')) return
    setDeleting(true)
    try { await propertyService.delete(session, id); navigate('/inmuebles') }
    catch (reason) { setError(reason.message); setDeleting(false) }
  }

  if (error) return <><Button onClick={() => navigate('/inmuebles')}>← Volver a inmuebles</Button><Notice error>{error}</Notice></>
  if (!property) return <div className="loading-card">Cargando ficha del inmueble…</div>
  return <section><Button className="back-button" onClick={() => navigate('/inmuebles')}>← Volver a inmuebles</Button><div className="detail-heading"><div><p className="eyebrow-blue">FICHA DE INMUEBLE</p><h1>{property.name}</h1><p className="page-description">{getPropertyAddress(property)}</p></div><div className="heading-actions"><Button className="primary" onClick={() => navigate(`/inmuebles/${id}/editar`)}>Editar inmueble</Button><Button className="danger-outline" disabled={deleting} onClick={deleteProperty}>{deleting ? 'Eliminando…' : 'Eliminar'}</Button></div></div><Notice error>{error}</Notice><div className="detail-grid"><PropertyInfo property={property} /><aside><PropertyStatusCard status={property.status} /><article className="content-card related-card"><h2>Relacionados</h2><p>{property.currentTenant ? `Inquilino actual: ${property.currentTenant}` : 'Sin registros vinculados aún'}</p></article></aside></div></section>
}
