import { useEffect, useState } from 'react'
import { tenantService } from '../services/tenantService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'
import TenantFilters from '../components/tenants/TenantFilters'
import TenantTable from '../components/tenants/TenantTable'

function TenantMetrics({ data }) {
  return <div className="kpi-grid tenant-kpi-grid"><article className="kpi-card"><span>Inquilinos registrados</span><strong>{data?.tenantCount ?? '—'}</strong><small>En tu cartera</small></article><article className="kpi-card"><span>Con contrato activo</span><strong>{data?.activeCount ?? '—'}</strong><small>Relación vigente</small></article><article className="kpi-card"><span>Sin contrato activo</span><strong>{data?.withoutContractCount ?? '—'}</strong><small>Disponibles para asignar</small></article><article className="kpi-card"><span>Contratos por vencer</span><strong>{data?.expiringContractsCount ?? '—'}</strong><small>Durante los próximos 60 días</small></article></div>
}

export default function TenantsPage({ session, navigate }) {
  const [data, setData] = useState(null)
  const [statuses, setStatuses] = useState([])
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('')
  const [page, setPage] = useState(0)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let active = true
    tenantService.list(session, { page, size: 10, search, status })
      .then(result => { if (active) { setData(result); setError('') } })
      .catch(reason => { if (active) setError(reason.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [session, page, search, status])

  useEffect(() => {
    let active = true
    tenantService.options(session, { page: 0, size: 1 }).then(options => { if (active) setStatuses(options.statuses || []) })
      .catch(reason => { if (active) setError(reason.message) })
    return () => { active = false }
  }, [session])

  function updateSearch(value) { setLoading(true); setPage(0); setSearch(value) }
  function updateStatus(value) { setLoading(true); setPage(0); setStatus(value) }
  const tenants = data?.content || []
  const [notice] = useState(() => {
    const value = new URLSearchParams(window.location.search).get('notice')
    return value === 'created' ? 'Inquilino registrado correctamente.' : value === 'updated' ? 'Inquilino actualizado correctamente.' : ''
  })
  const totalPages = data?.totalPages || 0
  return <section>
    <div className="section-heading"><div><p className="eyebrow-blue">GESTIÓN DE ALQUILERES</p><h1>Inquilinos</h1><p className="page-description">Consulta y administra los contactos y sus relaciones contractuales.</p></div><Button className="primary" onClick={() => navigate('/inquilinos/nuevo')}>＋ Nuevo inquilino</Button></div>
    <Notice error>{error}</Notice><Notice>{notice}</Notice><TenantMetrics data={data} />
    <article className="table-card"><div className="table-top"><div><h2>Directorio de inquilinos</h2><p>El estado y el inmueble se calculan desde los contratos vigentes</p></div><TenantFilters search={search} status={status} statuses={statuses} onSearchChange={updateSearch} onStatusChange={updateStatus} /></div>
      <TenantTable tenants={tenants} loading={loading} error={error} onView={tenant => navigate(`/inquilinos/${tenant.id}`)} onEdit={tenant => navigate(`/inquilinos/${tenant.id}/editar`)} />
      <div className="tenant-pagination"><span>{data?.totalElements ? `${data.totalElements} inquilinos · Página ${page + 1} de ${Math.max(totalPages, 1)}` : '0 inquilinos'}</span><div><Button disabled={page <= 0 || loading} onClick={() => { setLoading(true); setPage(value => Math.max(0, value - 1)) }}>Anterior</Button><Button disabled={page + 1 >= totalPages || loading} onClick={() => { setLoading(true); setPage(value => value + 1) }}>Siguiente</Button></div></div>
    </article>
  </section>
}
