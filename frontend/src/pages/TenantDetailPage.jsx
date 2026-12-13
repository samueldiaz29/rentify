import { useEffect, useState } from 'react'
import { tenantService } from '../services/tenantService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'
import TenantInfo from '../components/tenants/TenantInfo'
import TenantContracts from '../components/tenants/TenantContracts'

export default function TenantDetailPage({ session, id, navigate }) {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => {
    let active = true
    tenantService.get(session, id).then(result => { if (active) setData(result) }).catch(reason => { if (active) setError(reason.message) })
    return () => { active = false }
  }, [session, id])

  if (error) return <><Button onClick={() => navigate('/inquilinos')}>← Volver a inquilinos</Button><Notice error>{error}</Notice></>
  if (!data) return <div className="loading-card">Cargando ficha del inquilino…</div>
  const { tenant, contracts } = data
  return <section><Button className="back-button" onClick={() => navigate('/inquilinos')}>← Volver a inquilinos</Button><div className="detail-heading"><div><p className="eyebrow-blue">FICHA DE INQUILINO</p><h1>{tenant.fullName}</h1><p className="page-description">{tenant.email || 'Sin correo electrónico'}{tenant.phone ? ` · ${tenant.phone}` : ''}</p></div><div className="heading-actions"><Button className="primary" onClick={() => navigate(`/inquilinos/${id}/editar`)}>Editar inquilino</Button></div></div><div className="detail-grid tenant-detail-grid"><TenantInfo tenant={tenant} /><aside><TenantContracts contracts={contracts || []} /></aside></div></section>
}
