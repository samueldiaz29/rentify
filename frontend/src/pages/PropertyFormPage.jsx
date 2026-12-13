import { useEffect, useState } from 'react'
import { propertyService } from '../services/propertyService'
import { propertyTypeService } from '../services/propertyTypeService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'
import PropertyForm from '../components/properties/PropertyForm'

const emptyForm = { name: '', typeId: '', addressLine: '', postalCode: '', city: '', region: '', areaM2: '', bedrooms: '', bathrooms: '', status: '' }

function toFormValues(property) {
  return { name: property.name || '', typeId: property.typeId || '', addressLine: property.addressLine || '', postalCode: property.postalCode || '', city: property.city || '', region: property.region || '', areaM2: property.areaM2 ?? '', bedrooms: property.bedrooms ?? '', bathrooms: property.bathrooms ?? '', status: property.status || 'AVAILABLE' }
}

function toPayload(values) {
  return {
    name: values.name.trim(), typeId: values.typeId.trim(), addressLine: values.addressLine.trim(),
    postalCode: values.postalCode || null, city: values.city || null, region: values.region || null,
    areaM2: values.areaM2 === '' ? null : Number(values.areaM2),
    bedrooms: values.bedrooms === '' ? null : Number(values.bedrooms),
    bathrooms: values.bathrooms === '' ? null : Number(values.bathrooms), status: values.status,
  }
}

export default function PropertyFormPage({ session, id, editing = false, navigate }) {
  const [values, setValues] = useState(emptyForm)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [loadingProperty, setLoadingProperty] = useState(editing)
  const [propertyTypes, setPropertyTypes] = useState([])
  const [statuses, setStatuses] = useState([])
  const [loadingTypes, setLoadingTypes] = useState(true)

  useEffect(() => {
    if (!editing) return undefined
    let active = true
    propertyService.get(session, id).then(property => { if (active) setValues(toFormValues(property)) })
      .catch(reason => { if (active) setError(reason.message) })
      .finally(() => { if (active) setLoadingProperty(false) })
    return () => { active = false }
  }, [editing, id, session])

  useEffect(() => {
    let active = true
    Promise.all([propertyTypeService.list(session), propertyService.options(session)]).then(([types, options]) => {
      if (!active) return
      setPropertyTypes(types)
      setStatuses(options.statuses || [])
      setValues(current => ({ ...current, status: current.status || options.statuses?.[0]?.value || '' }))
    })
      .catch(reason => { if (active) setError(reason.message) })
      .finally(() => { if (active) setLoadingTypes(false) })
    return () => { active = false }
  }, [session])

  function handleChange(event) {
    const { name, value } = event.target
    setValues(current => ({ ...current, [name]: value }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      if (editing) await propertyService.update(session, id, toPayload(values))
      else await propertyService.create(session, toPayload(values))
      navigate('/inmuebles')
    } catch (reason) { setError(reason.message) }
    finally { setLoading(false) }
  }

  const heading = editing ? 'Editar inmueble' : 'Registrar inmueble'
  return <section><Button className="back-button" onClick={() => navigate('/inmuebles')}>← Volver a inmuebles</Button><div className="section-heading form-heading"><div><p className="eyebrow-blue">{editing ? 'EDITAR INMUEBLE' : 'NUEVO INMUEBLE'}</p><h1>{heading}</h1></div></div><Notice error>{error}</Notice>{loadingTypes ? <div className="loading-card">Cargando opciones del inmueble…</div> : loadingProperty ? <div className="loading-card">Cargando inmueble…</div> : <form className="content-card property-form" onSubmit={handleSubmit}><PropertyForm values={values} onChange={handleChange} propertyTypes={propertyTypes} statuses={statuses} loadingTypes={loadingTypes} /><div className="form-footer"><Button type="button" onClick={() => navigate('/inmuebles')}>Cancelar</Button><Button type="submit" className="primary" disabled={loading || loadingTypes || !propertyTypes.length || !statuses.length}>{loading ? 'Guardando…' : editing ? 'Actualizar inmueble' : 'Guardar inmueble'}</Button></div></form>}</section>
}
