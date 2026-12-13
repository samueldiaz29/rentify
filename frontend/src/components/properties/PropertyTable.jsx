import { getPropertyAddress, getPropertyStatusClass, getPropertyStatusLabel } from '../../utils/property'

export default function PropertyTable({ properties, total, loading, error, onView, onEdit, onDelete }) {
  return <>
    <div className="table-scroll"><table><thead><tr><th>Inmueble</th><th>Tipo</th><th>Inquilino</th><th>Renta mensual</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>
      {loading && !properties.length ? <tr><td colSpan="6" className="empty-state">Cargando inmuebles…</td></tr> : properties.length ? properties.map(property => <tr key={property.id}>
        <td><div className="property-cell"><span className="property-icon">⌂</span><span><b>{property.name}</b><small>{getPropertyAddress(property) || 'Sin dirección'}</small></span></div></td>
        <td>{property.type || '—'}</td><td>{property.currentTenant || 'Sin asignar'}</td><td>—</td>
        <td><span className={`status-pill ${getPropertyStatusClass(property.status)}`}>{getPropertyStatusLabel(property.status)}</span></td>
        <td><div className="actions"><button title="Ver detalle" aria-label="Ver detalle" onClick={() => onView(property)}>◉</button><button title="Editar" aria-label="Editar" onClick={() => onEdit(property)}>✎</button><button title="Eliminar" aria-label="Eliminar" onClick={() => onDelete(property)}>⌫</button></div></td>
      </tr>) : <tr><td colSpan="6" className="empty-state">{error ? 'No se pudieron cargar los inmuebles.' : 'No hay inmuebles registrados'}</td></tr>}
    </tbody></table></div><div className="table-foot">{properties.length} de {total ?? 0} registros</div>
  </>
}
