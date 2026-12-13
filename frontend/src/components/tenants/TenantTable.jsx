import { formatDate, getTenantStatusClass, getTenantStatusLabel } from '../../utils/tenant'

export default function TenantTable({ tenants, loading, error, onView, onEdit }) {
  return <div className="table-scroll"><table><thead><tr><th>Nombre</th><th>Email</th><th>Inmueble</th><th>Teléfono</th><th>Inicio</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>
    {loading && !tenants.length ? <tr><td colSpan="7" className="empty-state">Cargando inquilinos…</td></tr> : tenants.length ? tenants.map(tenant => <tr key={tenant.id}>
      <td><div className="property-cell"><span className="tenant-avatar">{tenant.fullName.slice(0, 1).toUpperCase()}</span><span><b>{tenant.fullName}</b></span></div></td><td>{tenant.email || '—'}</td><td>{tenant.currentPropertyName || 'Sin contrato activo'}</td><td>{tenant.phone || '—'}</td><td>{formatDate(tenant.contractStartDate)}</td><td><span className={`status-pill ${getTenantStatusClass(tenant.status)}`}>{getTenantStatusLabel(tenant.status)}</span></td>
      <td><div className="actions"><button title="Ver ficha" aria-label={`Ver ficha de ${tenant.fullName}`} onClick={() => onView(tenant)}>◉</button><button title="Editar" aria-label={`Editar ${tenant.fullName}`} onClick={() => onEdit(tenant)}>✎</button></div></td>
    </tr>) : <tr><td colSpan="7" className="empty-state">{error ? 'No se pudieron cargar los inquilinos.' : 'No hay inquilinos registrados'}</td></tr>}
  </tbody></table></div>
}
