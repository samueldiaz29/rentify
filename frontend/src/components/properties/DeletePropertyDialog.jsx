import Button from '../ui/Button'

export default function DeletePropertyDialog({ property, onCancel, onConfirm, loading = false }) {
  if (!property) return null
  return <div className="modal-backdrop" role="presentation"><div className="confirm-modal" role="dialog" aria-modal="true" aria-labelledby="delete-title"><span className="modal-icon">!</span><h2 id="delete-title">¿Estás seguro de eliminar este inmueble?</h2><p>Se eliminará “{property.name}” de tu cartera.</p><div className="modal-actions"><Button onClick={onCancel}>Cancelar</Button><Button className="danger" disabled={loading} onClick={onConfirm}>{loading ? 'Eliminando…' : 'Eliminar inmueble'}</Button></div></div></div>
}
