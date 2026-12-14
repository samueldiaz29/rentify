import { useEffect, useState } from 'react'
import { reportService } from '../services/reportService'
import Notice from '../components/ui/Notice'
import Button from '../components/ui/Button'

const currentPeriod = () => {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
}
const monthName = value => new Intl.DateTimeFormat('es-PE', { month: 'long', year: 'numeric' })
  .format(new Date(`${value}-01T12:00:00`))
const amount = (value, currency) => new Intl.NumberFormat('es-PE', {
  style: 'currency', currency, maximumFractionDigits: 2,
}).format(Number(value) || 0)
const count = value => new Intl.NumberFormat('es-PE').format(Number(value) || 0)
const percentage = value => new Intl.NumberFormat('es-PE', { maximumFractionDigits: 1 }).format(Number(value) || 0)
const dateLabel = value => value ? new Intl.DateTimeFormat('es-PE', {
  dateStyle: 'medium', timeZone: 'UTC',
}).format(new Date(`${value}T00:00:00Z`)) : '—'

function MetricCard({ title, value, detail, tone }) {
  return <article className="report-kpi"><span>{title}</span><strong className={tone || ''}>{value}</strong><small>{detail}</small></article>
}

function ReportSkeleton() {
  return <div className="report-skeleton" role="status" aria-label="Cargando reporte"><div /><div /><div /><div /></div>
}

function ReportBar({ label, value, maximum, currency, variant }) {
  const width = maximum > 0 ? Math.min(100, Math.max(0, Number(value) / maximum * 100)) : 0
  return <div className="report-bar-row"><div className="report-bar-label"><span>{label}</span><strong>{amount(value, currency)}</strong></div><div className="report-bar-track" aria-hidden="true"><span className={variant} style={{ width: `${width}%` }} /></div></div>
}

function ReceivableRows({ heading, items, category, currency }) {
  if (!items.length) return null
  return <div className="report-receivable-group"><h3>{heading}</h3>{items.map(item => <div className="report-receivable-row" key={item.paymentId}>
    <span><strong>{category}</strong><small>{item.concept} · {item.propertyName}</small><small>Vence {dateLabel(item.dueDate)}</small></span><b>{amount(item.amount, currency)}</b>
  </div>)}</div>
}

export default function ReportsPage({ session, navigate }) {
  const [period, setPeriod] = useState(currentPeriod)
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [retry, setRetry] = useState(0)

  useEffect(() => {
    let active = true
    setLoading(true)
    setData(null)
    setError('')
    reportService.get(session, period)
      .then(value => { if (active) setData(value) })
      .catch(reason => { if (active) setError(reason.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [session, period, retry])

  const currency = data?.currencyCode
  const income = data?.income
  const occupancy = data?.occupancy
  const receivable = Number(income?.pendingAmount || 0) + Number(income?.overdueAmount || 0)
  const maximum = Math.max(Number(income?.expected) || 0, Number(income?.collected) || 0, receivable)
  const paymentPeriod = `${period}-01`
  const paymentHref = `/pagos?period=${encodeURIComponent(paymentPeriod)}`

  return <section className="reports-view">
    <header className="reports-heading"><div><p className="eyebrow-blue">ANÁLISIS DE CARTERA</p><h1>Reportes</h1><p className="page-description">Consulta ingresos, saldos y ocupación de la cartera.</p></div>
      <label className="report-period-picker"><span aria-hidden="true">▦</span><span className="sr-only">Período del reporte</span><input type="month" value={period} onChange={event => event.target.value && setPeriod(event.target.value)} /></label>
    </header>
    {error && !data && <div className="report-error"><Notice error>{error}</Notice><Button onClick={() => setRetry(value => value + 1)}>Reintentar</Button></div>}
    {loading && !data ? <ReportSkeleton /> : data && <>
      <p className="report-cutoff">Corte al {dateLabel(data.asOfDate)} · Importes en {currency} ({data.currencySymbol})</p>
      <div className="reports-kpis">
        <MetricCard title="Ingresos cobrados" value={amount(income.collected, currency)} detail={`De ${amount(income.expected, currency)} previstos`} />
        <MetricCard title="Saldo por cobrar" value={amount(receivable, currency)} detail={`${amount(income.pendingAmount, currency)} pendientes · ${amount(income.overdueAmount, currency)} vencidos`} tone="report-amber" />
        <MetricCard title="Ocupación" value={`${percentage(occupancy.occupancyPercent)} %`} detail={`${count(occupancy.occupied)} de ${count(occupancy.total)} inmuebles ocupados`} tone="report-blue" />
      </div>

      <div className="reports-columns"><article className="content-card report-income-card">
        <header className="report-card-heading"><div><h2>Cobrado frente a previsto</h2><p>{monthName(data.period)} · Importes en {currency}</p></div><span className="currency-tag">{currency} · {data.currencySymbol}</span></header>
        <div className="report-bars"><ReportBar label="Previsto" value={income.expected} maximum={maximum} currency={currency} variant="expected" /><ReportBar label="Cobrado" value={income.collected} maximum={maximum} currency={currency} variant="collected" /><ReportBar label="Saldo por cobrar" value={receivable} maximum={maximum} currency={currency} variant="receivable" /></div>
        <Button onClick={() => navigate(paymentHref)}>Consultar historial</Button>
      </article>

      <div className="reports-side-cards"><article className="content-card report-occupancy-card"><header className="report-card-heading"><div><h2>Ocupación por estado</h2><p>Inmuebles habilitados al corte</p></div></header>
        <div className="report-count-row"><span>Ocupados</span><strong>{count(occupancy.occupied)}</strong></div><div className="report-count-row"><span>Disponibles</span><strong>{count(occupancy.available)}</strong></div>
        <Button onClick={() => navigate('/inmuebles?status=OCCUPIED')}>Ver inmuebles ocupados</Button>
      </article>
      <article className="content-card report-receivables-card"><header className="report-card-heading"><div><h2>Pagos por cobrar</h2><p>{count(income.pendingCount)} pendientes · {count(income.overdueCount)} vencidos</p></div></header>
        {data.pendingItems.length || data.overdueItems.length ? <div className="report-receivables-list"><ReceivableRows heading="Pendientes" items={data.pendingItems} category="Pendiente" currency={currency} /><ReceivableRows heading="Vencidos" items={data.overdueItems} category="Vencido" currency={currency} />{(income.pendingCount > data.pendingItems.length || income.overdueCount > data.overdueItems.length) && <small className="report-preview-note">Se muestran hasta cinco conceptos por estado.</small>}</div> : <p className="report-no-receivables">No hay pagos pendientes ni vencidos en este período.</p>}
        <Button onClick={() => navigate(`${paymentHref}&status=ATRASADO`)}>Ver pagos vencidos</Button>
      </article></div></div>
    </>}
  </section>
}
