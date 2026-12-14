import { useEffect, useState } from 'react'
import { paymentService } from '../services/paymentService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'

const amount = value => new Intl.NumberFormat('es-PE',{style:'currency',currency:'PEN'}).format(value || 0)
const date = value => value ? new Intl.DateTimeFormat('es-PE',{dateStyle:'medium',timeZone:'UTC'}).format(new Date(`${value}T00:00:00Z`)) : '—'
const statusLabel = value => ({PENDIENTE:'Pendiente',PAGADO:'Pagado',ATRASADO:'Vencido',REVERSADO:'Reversado'}[value] || value)
const monthOptions = Array.from({ length: 12 }, (_, index) => ({
  value: String(index + 1).padStart(2, '0'),
  label: new Intl.DateTimeFormat('es-PE', { month: 'long', timeZone: 'UTC' }).format(new Date(Date.UTC(2020, index, 1))),
}))

function initialPeriod() {
  const now = new Date()
  const requested = new URLSearchParams(window.location.search).get('period') || ''
  const match = requested.match(/^(\d{4})-(\d{2})/)
  if (match && Number(match[2]) >= 1 && Number(match[2]) <= 12) return { year: match[1], month: match[2] }
  return { year: String(now.getFullYear()), month: String(now.getMonth() + 1).padStart(2, '0') }
}

export default function PaymentsPage({session,navigate}) {
  const [initial] = useState(initialPeriod)
  const [data,setData]=useState(null),[options,setOptions]=useState({statuses:[],periods:[]}),[search,setSearch]=useState(''),[month,setMonth]=useState(initial.month),[year,setYear]=useState(initial.year),[status,setStatus]=useState(()=>new URLSearchParams(window.location.search).get('status')||''),[page,setPage]=useState(0),[loading,setLoading]=useState(true),[error,setError]=useState('')
  const period = `${year}-${month}-01`
  useEffect(()=>{let active=true;paymentService.options(session).then(value=>{if(active)setOptions(value)}).catch(e=>{if(active)setError(e.message)});return()=>{active=false}},[session])
  useEffect(()=>{let active=true;setLoading(true);paymentService.list(session,{page,size:10,search,period,status}).then(value=>{if(active){setData(value);setError('')}}).catch(e=>{if(active)setError(e.message)}).finally(()=>{if(active)setLoading(false)});return()=>{active=false}},[session,page,search,period,status])
  const clear=()=>{const now=new Date();setSearch('');setMonth(String(now.getMonth()+1).padStart(2,'0'));setYear(String(now.getFullYear()));setStatus('');setPage(0)}
  return <section><div className="section-heading"><div><p className="eyebrow-blue">GESTIÓN DE ALQUILERES</p><h1>Pagos</h1><p className="page-description">Controla obligaciones, vencimientos y cobros registrados manualmente.</p></div><Button className="primary" onClick={()=>navigate('/pagos/nuevo')}>＋ Registrar pago</Button></div><Notice error>{error}</Notice>
    <div className="kpi-grid"><article className="kpi-card"><span>Cobrado</span><strong>{amount(data?.collectedAmount)}</strong><small>{data?.collectedCount ?? '—'} pagos registrados</small></article><article className="kpi-card"><span>Pendiente</span><strong>{amount(data?.pendingAmount)}</strong><small>{data?.pendingCount ?? '—'} obligaciones por vencer</small></article><article className="kpi-card"><span>Vencido</span><strong>{amount(data?.overdueAmount)}</strong><small>{data?.overdueCount ?? '—'} obligaciones vencidas</small></article></div>
    <article className="table-card"><div className="table-top"><div><h2>Historial de obligaciones</h2><p>Los vencimientos se actualizan según la fecha actual.</p></div><div className="filters"><input aria-label="Buscar pagos" placeholder="Buscar concepto, inmueble o inquilino" value={search} onChange={e=>{setPage(0);setSearch(e.target.value)}}/><select aria-label="Filtrar mes" value={month} onChange={e=>{setPage(0);setMonth(e.target.value)}}>{monthOptions.map(option=><option key={option.value} value={option.value}>{option.label}</option>)}</select><select aria-label="Filtrar año" value={year} onChange={e=>{setPage(0);setYear(e.target.value)}}>{Array.from(new Set([String(new Date().getFullYear()), year, ...(options.periods||[]).map(value=>value.slice(0,4))])).sort((a,b)=>Number(b)-Number(a)).map(value=><option key={value} value={value}>{value}</option>)}</select><select aria-label="Filtrar estado" value={status} onChange={e=>{setPage(0);setStatus(e.target.value)}}><option value="">Todos los estados</option>{options.statuses?.map(s=><option key={s.value} value={s.value}>{s.label}</option>)}</select><Button onClick={clear}>Limpiar</Button></div></div>
      <div className="payment-table-wrap"><table className="data-table payment-table"><thead><tr><th>Concepto</th><th>Inmueble</th><th>Importe</th><th>Vencimiento</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>{loading?<tr><td colSpan="6">Cargando pagos…</td></tr>:data?.content?.length?data.content.map(p=><tr key={p.id}><td><b>{p.concept}</b><small>{p.tenantName} · {p.contractReference}</small></td><td>{p.propertyName}</td><td>{amount(p.amountDue)}</td><td>{date(p.dueDate)}</td><td><span className={`status-pill ${p.status==='PAGADO'?'status-active':p.status==='ATRASADO'?'status-expired':p.status==='REVERSADO'?'status-cancelled':'status-draft'}`}>{statusLabel(p.status)}</span></td><td><Button onClick={()=>navigate(`/pagos/${p.id}`)}>Ver detalle</Button>{p.status!=='PAGADO'&&p.status!=='REVERSADO'&&<Button onClick={()=>navigate(`/pagos/${p.id}?charge=1`)}>Registrar cobro</Button>}</td></tr>):<tr><td colSpan="6">No hay obligaciones que coincidan con estos filtros.</td></tr>}</tbody></table></div><div className="tenant-pagination"><span>{data?.totalElements ? `${data.totalElements} registros · Página ${page+1} de ${Math.max(data.totalPages,1)}` : '0 registros'}</span><div><Button disabled={page<=0||loading} onClick={()=>setPage(v=>Math.max(0,v-1))}>Anterior</Button><Button disabled={page+1>=(data?.totalPages||0)||loading} onClick={()=>setPage(v=>v+1)}>Siguiente</Button></div></div>
    </article></section>
}
