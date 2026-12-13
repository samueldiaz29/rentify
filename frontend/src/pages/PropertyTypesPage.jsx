import { useEffect, useState } from 'react'
import { propertyTypeService } from '../services/propertyTypeService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'

export default function PropertyTypesPage({ session }) {
  const [types, setTypes] = useState([])
  const [description, setDescription] = useState('')
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  async function loadTypes() {
    setLoading(true)
    try { setTypes(await propertyTypeService.list(session)); setError('') }
    catch (reason) { setError(reason.message) }
    finally { setLoading(false) }
  }

  useEffect(() => {
    let active = true
    propertyTypeService.list(session).then(result => { if (active) setTypes(result) })
      .catch(reason => { if (active) setError(reason.message) })
      .finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [session])

  function startEdit(type) { setEditingId(type.id); setDescription(type.description); setError(''); setNotice('') }
  function resetForm() { setEditingId(null); setDescription('') }

  async function handleSubmit(event) {
    event.preventDefault()
    const value = description.trim()
    if (!value) return
    setSaving(true); setError(''); setNotice('')
    try {
      if (editingId) await propertyTypeService.update(session, editingId, value)
      else await propertyTypeService.create(session, value)
      resetForm()
      setNotice(editingId ? 'Tipo actualizado correctamente.' : 'Tipo creado correctamente.')
      await loadTypes()
    } catch (reason) { setError(reason.message) }
    finally { setSaving(false) }
  }

  async function removeType(type) {
    if (!window.confirm(`¿Eliminar el tipo “${type.description}”?`)) return
    setError(''); setNotice('')
    try { await propertyTypeService.delete(session, type.id); setNotice('Tipo eliminado correctamente.'); await loadTypes() }
    catch (reason) { setError(reason.message) }
  }

  return <section>
    <div className="section-heading"><div><p className="eyebrow-blue">CONFIGURACIÓN DE CATÁLOGOS</p><h1>Tipos de inmueble</h1><p className="page-description">Administra las opciones disponibles al registrar un inmueble.</p></div></div>
    <Notice error>{error}</Notice><Notice>{notice}</Notice>
    <form className="content-card property-type-form" onSubmit={handleSubmit}><div><h2>{editingId ? 'Editar tipo' : 'Nuevo tipo de inmueble'}</h2><p>El identificador se genera automáticamente.</p></div><label htmlFor="property-type-name">Nombre del tipo</label><div className="property-type-entry"><input id="property-type-name" required maxLength="100" placeholder="Ej. Departamento" value={description} onChange={event => setDescription(event.target.value)} /><Button className="primary" disabled={saving}>{saving ? 'Guardando…' : editingId ? 'Actualizar tipo' : 'Agregar tipo'}</Button>{editingId && <Button type="button" onClick={resetForm}>Cancelar</Button>}</div></form>
    <article className="table-card property-type-table"><div className="table-top"><div><h2>Catálogo de tipos</h2><p>{types.length} tipos disponibles para asignar</p></div></div><div className="table-scroll"><table><thead><tr><th>Tipo de inmueble</th><th>Acciones</th></tr></thead><tbody>{loading ? <tr><td colSpan="2" className="empty-state">Cargando tipos…</td></tr> : types.length ? types.map(type => <tr key={type.id}><td><b>{type.description}</b></td><td><div className="actions"><button title="Editar" aria-label={`Editar ${type.description}`} onClick={() => startEdit(type)}>✎</button><button title="Eliminar" aria-label={`Eliminar ${type.description}`} onClick={() => removeType(type)}>⌫</button></div></td></tr>) : <tr><td colSpan="2" className="empty-state">No hay tipos registrados. Agrega uno para poder registrar inmuebles.</td></tr>}</tbody></table></div></article>
  </section>
}
