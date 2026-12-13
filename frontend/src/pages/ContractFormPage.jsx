import { useEffect, useState } from 'react'
import { contractService } from '../services/contractService'
import { propertyService } from '../services/propertyService'
import { tenantService } from '../services/tenantService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'
import ContractForm from '../components/contracts/ContractForm'

const emptyValues = { reference: '', propertyId: '', tenantId: '', startDate: '', endDate: '', monthlyRent: '', depositAmount: '0', paymentDay: '', status: '' }

async function loadAllPages(listPage) {
  const first = await listPage(0)
  const records = [...(first.content || [])]
  for (let page = 1; page < first.totalPages; page += 1) {
    const result = await listPage(page)
    records.push(...(result.content || []))
  }
  return records
}

export default function ContractFormPage({ session, id, editing = false, navigate }) {
  const [values, setValues] = useState(emptyValues)
  const [properties, setProperties] = useState([])
  const [tenants, setTenants] = useState([])
  const [statuses, setStatuses] = useState([])
  const [loadingOptions, setLoadingOptions] = useState(true)
  const [loadingContract, setLoadingContract] = useState(editing)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    Promise.all([
      loadAllPages(page => propertyService.list(session, { page, size: 100 })),
      loadAllPages(page => tenantService.options(session, { page, size: 100 })),
      contractService.options(session),
      editing ? Promise.resolve(null) : contractService.generateReference(session),
    ]).then(([propertyList, tenantList, options, generatedReference]) => {
      if (!active) return
      setProperties(propertyList)
      setTenants(tenantList)
      setStatuses(options.statuses || [])
      setValues(current => ({ ...current, reference: current.reference || generatedReference?.reference || '', status: current.status || options.statuses?.find(option => option.value === 'DRAFT')?.value || '' }))
    }).catch(reason => { if (active) setError(reason.message) }).finally(() => { if (active) setLoadingOptions(false) })
    return () => { active = false }
  }, [editing, session])

  useEffect(() => {
    if (!editing) return undefined
    let active = true
    contractService.get(session, id).then(contract => {
      if (!active) return
      setValues({ reference: contract.reference || '', propertyId: contract.propertyId, tenantId: contract.tenantId,
        startDate: contract.startDate, endDate: contract.endDate, monthlyRent: contract.monthlyRent,
        depositAmount: contract.depositAmount ?? '0', paymentDay: contract.paymentDay ?? '', status: contract.status })
    }).catch(reason => { if (active) setError(reason.message) }).finally(() => { if (active) setLoadingContract(false) })
    return () => { active = false }
  }, [editing, id, session])

  function handleChange(event) {
    const { name, value } = event.target
    setValues(current => ({ ...current, [name]: value }))
  }

  async function handleSubmit(event) {
    event.preventDefault(); setError(''); setSaving(true)
    const payload = {
      ...(!editing ? { reference: values.reference.trim() } : {}),
      propertyId: values.propertyId, tenantId: values.tenantId,
      startDate: values.startDate, endDate: values.endDate,
      monthlyRent: Number(values.monthlyRent), depositAmount: Number(values.depositAmount),
      paymentDay: values.paymentDay === '' ? null : Number(values.paymentDay), status: values.status,
    }
    try {
      if (editing) {
        await contractService.update(session, id, payload)
        navigate('/contratos?notice=updated')
      } else {
        const created = await contractService.create(session, payload)
        navigate(`/contratos?notice=created&reference=${encodeURIComponent(created.reference)}`)
      }
    } catch (reason) {
      setError(reason.status === 409 ? `Conflicto de vigencia: ${reason.message}` : reason.message)
    } finally { setSaving(false) }
  }

  const heading = editing ? 'Editar contrato' : 'Registrar contrato'
  return <section><Button className="back-button" onClick={() => navigate('/contratos')}>← Volver a contratos</Button><div className="section-heading form-heading"><div><p className="eyebrow-blue">{editing ? 'ACTUALIZAR CONTRATO' : 'NUEVO CONTRATO'}</p><h1>{heading}</h1><p className="page-description">Completa la relación, vigencia y condiciones de pago.</p></div></div><Notice error>{error}</Notice>{loadingContract || loadingOptions ? <div className="loading-card">Cargando datos del contrato…</div> : <form className="content-card property-form" onSubmit={handleSubmit}><ContractForm values={values} onChange={handleChange} properties={properties} tenants={tenants} statuses={statuses} loadingOptions={loadingOptions} editing={editing} /><div className="form-footer"><Button type="button" onClick={() => navigate('/contratos')}>Cancelar</Button><Button type="submit" className="primary" disabled={saving || !properties.length || !tenants.length || !statuses.length}>{saving ? 'Guardando…' : editing ? 'Actualizar contrato' : 'Guardar contrato'}</Button></div></form>}</section>
}
