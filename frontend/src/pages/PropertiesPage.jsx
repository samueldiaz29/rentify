import { useEffect, useState } from 'react'
import { propertyService } from '../services/propertyService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'
import DeletePropertyDialog from '../components/properties/DeletePropertyDialog'
import PropertyFilters from '../components/properties/PropertyFilters'
import PropertyTable from '../components/properties/PropertyTable'

function PropertyMetrics({ data }) {
  const total = data?.totalElements ?? '—'
  const occupied = data?.occupiedCount ?? '—'
  const available = data?.availableCount ?? '—'
  const occupancy = data?.totalElements ? `${Math.round(data.occupiedCount * 100 / data.totalElements)}% de ocupación` : '0% de ocupación'
  return <div className="kpi-grid"><article className="kpi-card"><span>Total de inmuebles</span><strong>{total}</strong><small>En tu cartera</small></article><article className="kpi-card"><span>Ocupados</span><strong>{occupied}</strong><small>{occupancy}</small></article><article className="kpi-card"><span>Disponibles</span><strong>{available}</strong><small>Listo para alquilar</small></article></div>
}

export default function PropertiesPage({ session, navigate }) {
  const [data, setData] = useState(null)
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState(() => new URLSearchParams(window.location.search).get('status') || '')
  const [statuses, setStatuses] = useState([])
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [deleting, setDeleting] = useState(null)
  const [deleteLoading, setDeleteLoading] = useState(false)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true
    propertyService.list(session, { page: 0, size: 100, search, status })
      .then(result => { if (active) setData(result) })
      .catch(reason => { if (active) setError(reason.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [session, search, status])

  useEffect(() => {
    let active = true
    propertyService.options(session).then(options => { if (active) setStatuses(options.statuses || []) }).catch(reason => { if (active) setError(reason.message) })
    return () => { active = false }
  }, [session])

  async function reload() {
    setLoading(true)
    setError('')
    try { setData(await propertyService.list(session, { page: 0, size: 100, search, status })) }
    catch (reason) { setError(reason.message) }
    finally { setLoading(false) }
  }

  async function confirmDelete() {
    if (!deleting) return
    setDeleteLoading(true)
    try {
      await propertyService.delete(session, deleting.id)
      setDeleting(null)
      setNotice('Inmueble eliminado correctamente.')
      await reload()
    } catch (reason) {
      setError(reason.message)
      setDeleting(null)
    } finally { setDeleteLoading(false) }
  }

  const properties = data?.content || []
  return <section>
    <div className="section-heading"><div><p className="eyebrow-blue">GESTIÓN DE ALQUILERES</p><h1>Inmuebles</h1><p className="page-description">Consulta la disponibilidad y los datos de cada propiedad.</p></div><Button className="primary" onClick={() => navigate('/inmuebles/nuevo')}>＋ Nuevo inmueble</Button></div>
    <Notice error>{error}</Notice><Notice>{notice}</Notice>
    <PropertyMetrics data={data} />
    <article className="table-card"><div className="table-top"><div><h2>Cartera de inmuebles</h2><p>Propiedades registradas en tu cuenta</p></div><PropertyFilters search={search} status={status} statuses={statuses} onSearchChange={setSearch} onStatusChange={setStatus} /></div>
      <PropertyTable properties={properties} total={data?.totalElements} loading={loading} error={error} onView={property => navigate(`/inmuebles/${property.id}`)} onEdit={property => navigate(`/inmuebles/${property.id}/editar`)} onDelete={setDeleting} />
    </article>
    <DeletePropertyDialog property={deleting} loading={deleteLoading} onCancel={() => setDeleting(null)} onConfirm={confirmDelete} />
  </section>
}
