import { useEffect, useState } from 'react'
import { tenantService } from '../services/tenantService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'
import TenantForm from '../components/tenants/TenantForm'

const blankTenant = { fullName: '', email: '', phone: '', documentType: '', documentNumber: '', preferredContactChannel: '' }

export default function TenantFormPage({ session, id, editing = false, navigate }) {
  const [values, setValues] = useState(blankTenant)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [loadingTenant, setLoadingTenant] = useState(editing)
  const [loadingOptions, setLoadingOptions] = useState(true)
  const [documentTypes, setDocumentTypes] = useState([])
  const [contactChannels, setContactChannels] = useState([])

  useEffect(() => {
    if (!editing) return undefined
    let active = true
    tenantService.get(session, id).then(result => {
      if (!active) return
      const tenant = result.tenant
      setValues({ fullName: tenant.fullName || '', email: tenant.email || '', phone: tenant.phone || '', documentType: tenant.documentType || '', documentNumber: tenant.documentNumber || '', preferredContactChannel: tenant.preferredContactChannel || '' })
    }).catch(reason => { if (active) setError(reason.message) }).finally(() => { if (active) setLoadingTenant(false) })
    return () => { active = false }
  }, [editing, id, session])

  useEffect(() => {
    let active = true
    tenantService.options(session, { page: 0, size: 1 }).then(options => {
      if (active) { setDocumentTypes(options.documentTypes || []); setContactChannels(options.contactChannels || []) }
    }).catch(reason => { if (active) setError(reason.message) }).finally(() => { if (active) setLoadingOptions(false) })
    return () => { active = false }
  }, [session])

  function handleChange(event) {
    const { name, value } = event.target
    setValues(current => ({ ...current, [name]: value }))
  }

  async function handleSubmit(event) {
    event.preventDefault(); setError(''); setLoading(true)
    const payload = { fullName: values.fullName.trim(), email: values.email.trim() || null, phone: values.phone.trim() || null, documentType: values.documentType || null, documentNumber: values.documentNumber.trim() || null, preferredContactChannel: values.preferredContactChannel || null }
    try {
      if (editing) await tenantService.update(session, id, payload)
      else await tenantService.create(session, payload)
      navigate(`/inquilinos?notice=${editing ? 'updated' : 'created'}`)
    } catch (reason) { setError(reason.message) }
    finally { setLoading(false) }
  }

  const heading = editing ? 'Editar inquilino' : 'Registrar inquilino'
  return <section><Button className="back-button" onClick={() => navigate('/inquilinos')}>← Volver a inquilinos</Button><div className="section-heading form-heading"><div><p className="eyebrow-blue">{editing ? 'ACTUALIZAR CONTACTO' : 'NUEVO CONTACTO'}</p><h1>{heading}</h1><p className="page-description">Datos de contacto del inquilino y su preferencia de comunicación.</p></div></div><Notice error>{error}</Notice>{loadingTenant || loadingOptions ? <div className="loading-card">Cargando datos del inquilino…</div> : <form className="content-card property-form" onSubmit={handleSubmit}><TenantForm values={values} onChange={handleChange} documentTypes={documentTypes} contactChannels={contactChannels} /><div className="form-footer"><Button type="button" onClick={() => navigate('/inquilinos')}>Cancelar</Button><Button type="submit" className="primary" disabled={loading}>{loading ? 'Guardando…' : editing ? 'Actualizar inquilino' : 'Guardar inquilino'}</Button></div></form>}</section>
}
