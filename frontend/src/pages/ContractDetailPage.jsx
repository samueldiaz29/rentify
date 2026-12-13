import { useEffect, useState } from 'react'
import { contractService } from '../services/contractService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'
import { effectiveStatusClass, formatContractAmount, formatContractDate } from '../utils/contract'

export default function ContractDetailPage({ session, id, navigate }) {
  const [contract, setContract] = useState(null)
  const [filters, setFilters] = useState([])
  const [error, setError] = useState('')
  useEffect(() => {
    let active = true
    Promise.all([contractService.get(session, id), contractService.options(session)])
      .then(([detail, options]) => { if (active) { setContract(detail); setFilters(options.filters || []) } })
      .catch(reason => { if (active) setError(reason.message) })
    return () => { active = false }
  }, [session, id])

  if (error) return <><Button onClick={() => navigate('/contratos')}>← Volver a contratos</Button><Notice error>{error}</Notice></>
  if (!contract) return <div className="loading-card">Cargando ficha del contrato…</div>
  const statusLabel = filters.find(option => option.value === contract.effectiveStatus)?.label || contract.effectiveStatus
  const rows = [
    ['Referencia', contract.reference], ['Fecha de inicio', formatContractDate(contract.startDate)],
    ['Fecha de vencimiento', formatContractDate(contract.endDate)], ['Renta mensual', formatContractAmount(contract.monthlyRent)],
    ['Fianza', formatContractAmount(contract.depositAmount)], ['Día de pago', contract.paymentDay || 'No especificado'],
  ]
  return <section><Button className="back-button" onClick={() => navigate('/contratos')}>← Volver a contratos</Button><div className="detail-heading"><div><p className="eyebrow-blue">FICHA DE CONTRATO</p><h1>{contract.reference}</h1><p className="page-description">{contract.propertyName}</p></div><div className="heading-actions"><Button className="primary" onClick={() => navigate(`/contratos/${id}/editar`)}>Editar contrato</Button></div></div><div className="detail-grid contract-detail-grid"><article className="content-card"><h2>Condiciones del contrato</h2><div className="detail-rows">{rows.map(([label, value]) => <div key={label}><span>{label}</span><b>{value ?? '—'}</b></div>)}</div></article><aside><article className="status-card"><p>ESTADO EFECTIVO</p><span className={`status-pill ${effectiveStatusClass(contract.effectiveStatus)}`}>{statusLabel}</span><strong>{formatContractAmount(contract.monthlyRent)}</strong><small>Renta mensual pactada</small></article><article className="content-card contract-relations"><h2>Relacionados</h2><button onClick={() => navigate(`/inmuebles/${contract.propertyId}`)}><small>INMUEBLE</small><b>{contract.propertyName}</b><span>{contract.propertyAddress}</span></button><button onClick={() => navigate(`/inquilinos/${contract.tenantId}`)}><small>INQUILINO</small><b>{contract.tenantName}</b><span>{contract.tenantEmail || contract.tenantPhone || 'Ver ficha del inquilino'}</span></button></article></aside></div></section>
}
