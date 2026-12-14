import { useEffect, useMemo, useState } from 'react'
import { dashboardService } from '../services/dashboardService'
import Notice from '../components/ui/Notice'

const monthKey = date => `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
const monthDate = key => new Date(`${key}-01T00:00:00`)
const periodLabel = (key, options = { month: 'long', year: 'numeric' }) => new Intl.DateTimeFormat('es-PE', options).format(monthDate(key))
const shortDate = value => value ? new Intl.DateTimeFormat('es-PE', { day: 'numeric', month: 'short', year: 'numeric', timeZone: 'UTC' }).format(new Date(`${value}T00:00:00Z`)) : '—'
const moneyFormatter = code => new Intl.NumberFormat('es-PE', { style: 'currency', currency: code, maximumFractionDigits: 2 })
const amount = (value, code) => moneyFormatter(code).format(Number(value) || 0)
const number = value => new Intl.NumberFormat('es-PE', { maximumFractionDigits: 0 }).format(Number(value) || 0)

function IncomeChart({ data, selected, currency }) {
  const max = Math.max(...data.map(point => point.amount), 0)
  return <div className="dashboard-chart"><div className="chart-visual" role="img" aria-label={`Gráfico de barras de ingresos mensuales en ${currency}. ${data.map(item => `${periodLabel(item.period, { month: 'long', year: 'numeric' })}: ${amount(item.amount, currency)}`).join('; ')}`}>
    <div className="chart-y-labels" aria-hidden="true"><span>{amount(max, currency)}</span><span>{amount(max / 2, currency)}</span><span>{amount(0, currency)}</span></div>
    <div className="chart-plot">{data.map(point => <div className="chart-column" key={point.period} title={`${periodLabel(point.period, { month: 'long', year: 'numeric' })}: ${amount(point.amount, currency)}`}>
      <span className={`chart-bar ${point.period === selected ? 'current' : ''}`} style={{ height: `${max ? Math.max(point.amount / max * 100, point.amount ? 4 : 0) : 0}%` }} />
      <small>{periodLabel(point.period, { month: 'short' }).replace('.', '')}</small>
    </div>)}</div>
  </div><table className="sr-only"><caption>Ingresos mensuales en {currency}</caption><thead><tr><th>Período</th><th>Ingreso</th></tr></thead><tbody>{data.map(point => <tr key={point.period}><td>{periodLabel(point.period, { month: 'long', year: 'numeric' })}</td><td>{amount(point.amount, currency)}</td></tr>)}</tbody></table></div>
}

function DashboardSkeleton() {
  return <div className="dashboard-skeleton" role="status" aria-label="Cargando resumen de cartera"><div /><div /><div /><div /></div>
}

export default function DashboardPage({ session, navigate }) {
  const [period, setPeriod] = useState(monthKey(new Date()))
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [retry, setRetry] = useState(0)

  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    setData(null)
    dashboardService.get(session, period).then(result => { if (active) setData(result) })
      .catch(reason => { if (active) setError(reason.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [session, period, retry])

  const chartData = useMemo(() => {
    const byMonth = new Map((data?.monthlyIncome || []).map(item => [item.period, Number(item.amount) || 0]))
    return Array.from({ length: 6 }, (_, index) => {
      const date = monthDate(period)
      date.setMonth(date.getMonth() - (5 - index))
      const key = monthKey(date)
      return { period: key, amount: byMonth.get(key) || 0 }
    })
  }, [data, period])

  const currency = data?.currencyCode
  const symbol = data?.currencySymbol
  const properties = data?.properties || { total: 0, occupied: 0, available: 0, occupancyPercent: 0 }
  const collection = data?.collection || { collected: 0, expected: 0, collectedPercent: 0, pendingAmount: 0, pendingCount: 0, overdueAmount: 0, overdueCount: 0 }
  const totalReceivable = Number(collection.pendingAmount) + Number(collection.overdueAmount)
  const occupancyPercent = Number(properties.occupancyPercent) || 0
  const donutCircumference = 2 * Math.PI * 43
  const periodStart = `${period}-01`
  const soonQuery = `?status=EXPIRING`
  const paymentQuery = `?period=${encodeURIComponent(periodStart)}`
  const rangeLabel = `${periodLabel(chartData[0]?.period || period)} a ${periodLabel(chartData.at(-1)?.period || period)}`

  return <section className="dashboard-view">
    <header className="dashboard-heading"><div><p className="eyebrow-blue">RESUMEN DE CARTERA</p><h1>Hola, {data?.ownerName || session.fullName || 'bienvenido'}</h1><p className="page-description">Resumen actualizado al {new Intl.DateTimeFormat('es-PE', { dateStyle: 'long' }).format(new Date())}.</p></div>
      <label className="period-picker"><span aria-hidden="true">▦</span><span className="sr-only">Período del panel</span><input type="month" value={period} onChange={event => event.target.value && setPeriod(event.target.value)} /></label>
    </header>
    {loading && !data ? <DashboardSkeleton /> : !data ? <div className="dashboard-error"><Notice error>{error || 'No se pudo cargar el panel.'}</Notice><button className="button" onClick={() => setRetry(value => value + 1)}>Reintentar</button></div> : <>
      {error && <Notice error>{error}</Notice>}
      <article className="collection-banner"><div className="collection-copy"><p className="dashboard-eyebrow">SEGUIMIENTO DE COBRO</p>
        <h2>{Number(collection.expected) > 0 ? <>Has cobrado el {number(collection.collectedPercent)} % de la renta de {periodLabel(period)}</> : <>No hay rentas previstas para {periodLabel(period)}</>}</h2>
        <p>Quedan {amount(totalReceivable, currency)} por cobrar en {number(Number(collection.pendingCount) + Number(collection.overdueCount))} alquileres.</p></div>
        <div className="collection-progress"><div className="progress-meta"><span>{amount(collection.collected, currency)} de {amount(collection.expected, currency)}</span><span>{number(collection.collectedPercent)}%</span></div><div className="progress-track" role="progressbar" aria-label="Porcentaje cobrado" aria-valuemin="0" aria-valuemax="100" aria-valuenow={Math.min(100, Number(collection.collectedPercent) || 0)}><span style={{ width: `${Math.min(100, Number(collection.collectedPercent) || 0)}%` }} /></div><button type="button" onClick={() => navigate(`/pagos${paymentQuery}`)}>→ Revisar pagos</button></div>
      </article>

      <div className="dashboard-kpis">
        <button className="dashboard-kpi" onClick={() => navigate('/inmuebles')}><span>Inmuebles</span><strong>{number(properties.total)}</strong><small>{number(properties.occupied)} ocupados · {number(properties.available)} disponibles</small></button>
        <button className="dashboard-kpi" onClick={() => navigate(`/pagos${paymentQuery}`)}><span>Ingresos del mes</span><strong>{amount(collection.collected, currency)}</strong><small className="kpi-green">{number(collection.collectedPercent)} % del total previsto</small></button>
        <button className="dashboard-kpi" onClick={() => navigate(`/pagos${paymentQuery}`)}><span>Saldo por cobrar</span><strong>{amount(totalReceivable, currency)}</strong><small className="kpi-amber">{amount(collection.pendingAmount, currency)} pendiente · {amount(collection.overdueAmount, currency)} vencido</small></button>
        <button className="dashboard-kpi" onClick={() => navigate(`/contratos${soonQuery}`)}><span>Vencen pronto</span><strong>{number(data?.expiringContracts?.length)}</strong><small>En los próximos 60 días</small></button>
      </div>

      <div className="dashboard-visuals"><article className="content-card income-card"><header className="visual-heading"><div><h2>Ingresos mensuales</h2><p>{rangeLabel}</p></div><span className="currency-tag">{currency} · {symbol}</span></header><IncomeChart data={chartData} selected={period} currency={currency} /></article>
        <article className="content-card occupancy-card"><header className="visual-heading"><div><h2>Ocupación de inmuebles</h2><p>Situación de tu cartera</p></div></header><div className="occupancy-content"><div className="donut-wrap" role="img" aria-label={`${number(occupancyPercent)} por ciento de ocupación: ${number(properties.occupied)} ocupados y ${number(properties.available)} disponibles`}><svg viewBox="0 0 100 100" aria-hidden="true"><circle className="donut-track" cx="50" cy="50" r="43" /><circle className="donut-value" cx="50" cy="50" r="43" strokeDasharray={`${donutCircumference * Math.min(100, occupancyPercent) / 100} ${donutCircumference}`} /></svg><strong>{number(occupancyPercent)}<small>%</small></strong></div><div className="occupancy-legend"><span><i className="occupied-dot" />{number(properties.occupied)} ocupados</span><span><i className="available-dot" />{number(properties.available)} disponibles</span></div></div><button className="text-link" onClick={() => navigate('/inmuebles')}>→ Ver inmuebles</button></article>
      </div>

      <article className="content-card expiring-card"><header className="expiring-heading"><div><h2>Próximos vencimientos</h2><p>Contratos que terminan en los próximos 60 días</p></div><button className="text-link" onClick={() => navigate(`/contratos${soonQuery}`)}>→ Ver contratos</button></header>
        {data?.expiringContracts?.length ? <ul>{data.expiringContracts.map(contract => <li key={contract.id}><span className="contract-icon">▤</span><span className="expiring-names"><strong>{contract.propertyName}</strong><small>{contract.tenantName}</small></span><span className="due-badge">{shortDate(contract.endDate)}</span><button className="row-arrow" aria-label={`Ver contrato de ${contract.propertyName}`} onClick={() => navigate(`/contratos/${contract.id}`)}>→</button></li>)}</ul> : <p className="dashboard-empty">No hay contratos próximos a vencer en los siguientes 60 días.</p>}
      </article>
    </>}
  </section>
}
