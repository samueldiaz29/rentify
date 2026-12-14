import { useEffect, useState } from 'react'
import { contractService } from '../services/contractService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'
import ContractFilters from '../components/contracts/ContractFilters'
import ContractTable from '../components/contracts/ContractTable'
import { formatContractAmount } from '../utils/contract'

function ContractMetrics({ data }) {
  return <div className="kpi-grid"><article className="kpi-card"><span>Contratos activos</span><strong>{data?.activeCount ?? '—'}</strong><small>Vigentes hoy</small></article><article className="kpi-card"><span>Por vencer</span><strong>{data?.expiringCount ?? '—'}</strong><small>En los próximos 60 días</small></article><article className="kpi-card"><span>Renta mensual activa</span><strong>{data ? formatContractAmount(data.activeMonthlyRent) : '—'}</strong><small>Suma de contratos activos</small></article></div>
}

export default function ContractsPage({ session, navigate }) {
  const [data, setData] = useState(null)
  const [filters, setFilters] = useState([])
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState(() => new URLSearchParams(window.location.search).get('status') || '')
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice] = useState(() => {
    const query = new URLSearchParams(window.location.search)
    const type = query.get('notice')
    if (type === 'created') return `Contrato ${query.get('reference') || ''} registrado correctamente.`
    if (type === 'updated') return 'Contrato actualizado correctamente.'
    return ''
  })

  useEffect(() => {
    let active = true
    contractService.list(session, { page, size: 10, search, status })
      .then(pageData => { if (active) { setData(pageData); setError('') } })
      .catch(reason => { if (active) setError(reason.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [session, page, search, status])

  useEffect(() => {
    let active = true
    contractService.options(session).then(options => { if (active) setFilters(options.filters || []) })
      .catch(reason => { if (active) setError(reason.message) })
    return () => { active = false }
  }, [session])

  function updateSearch(value) { setLoading(true); setPage(0); setSearch(value) }
  function updateStatus(value) { setLoading(true); setPage(0); setStatus(value) }
  const contracts = data?.content || []
  const totalPages = data?.totalPages || 0
  return <section><div className="section-heading"><div><p className="eyebrow-blue">GESTIÓN DE ALQUILERES</p><h1>Contratos</h1><p className="page-description">Consulta vigencias, condiciones y próximos vencimientos.</p></div><Button className="primary" onClick={() => navigate('/contratos/nuevo')}>＋ Nuevo contrato</Button></div><Notice error>{error}</Notice><Notice>{notice}</Notice><ContractMetrics data={data} /><article className="table-card"><div className="table-top"><div><h2>Directorio de contratos</h2><p>El estado efectivo se calcula con las fechas y el estado del contrato</p></div><ContractFilters search={search} status={status} filters={filters} onSearchChange={updateSearch} onStatusChange={updateStatus} /></div><ContractTable contracts={contracts} filters={filters} loading={loading} error={error} onView={contract => navigate(`/contratos/${contract.id}`)} onEdit={contract => navigate(`/contratos/${contract.id}/editar`)} /><div className="tenant-pagination"><span>{data?.totalElements ? `${data.totalElements} contratos · Página ${page + 1} de ${Math.max(totalPages, 1)}` : '0 contratos'}</span><div><Button disabled={page <= 0 || loading} onClick={() => { setLoading(true); setPage(value => Math.max(0, value - 1)) }}>Anterior</Button><Button disabled={page + 1 >= totalPages || loading} onClick={() => { setLoading(true); setPage(value => value + 1) }}>Siguiente</Button></div></div></article></section>
}
