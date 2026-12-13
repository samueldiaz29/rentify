import { effectiveStatusClass, formatContractAmount, formatContractDate } from '../../utils/contract'

export default function ContractTable({ contracts, filters, loading, error, onView, onEdit }) {
  const labels = Object.fromEntries(filters.map(option => [option.value, option.label]))
  return <div className="table-scroll"><table><thead><tr><th>Contrato</th><th>Inquilino</th><th>Inicio</th><th>Vencimiento</th><th>Renta mensual</th><th>Estado</th><th>Acciones</th></tr></thead><tbody>
    {loading && !contracts.length ? <tr><td colSpan="7" className="empty-state">Cargando contratos…</td></tr> : contracts.length ? contracts.map(contract => <tr key={contract.id}>
      <td><div className="property-cell"><span className="contract-icon">▤</span><span><b>{contract.reference}</b><small>{contract.propertyName}</small></span></div></td><td>{contract.tenantName}</td><td>{formatContractDate(contract.startDate)}</td><td>{formatContractDate(contract.endDate)}</td><td>{formatContractAmount(contract.monthlyRent)}</td><td><span className={`status-pill ${effectiveStatusClass(contract.effectiveStatus)}`}>{labels[contract.effectiveStatus] || contract.effectiveStatus}</span></td><td><div className="actions"><button title="Ver detalle" aria-label={`Ver contrato ${contract.reference}`} onClick={() => onView(contract)}>◉</button><button title="Editar" aria-label={`Editar contrato ${contract.reference}`} onClick={() => onEdit(contract)}>✎</button></div></td>
    </tr>) : <tr><td colSpan="7" className="empty-state">{error ? 'No se pudieron cargar los contratos.' : 'No hay contratos registrados'}</td></tr>}
  </tbody></table></div>
}
