import { formatDate } from '../../utils/tenant'

export default function TenantContracts({ contracts }) {
  return <article className="content-card tenant-contracts"><h2>Relaciones contractuales</h2>{contracts.length ? <div className="tenant-contract-list">{contracts.map(contract => <div className="tenant-contract-item" key={contract.id}><span className={`status-pill ${contract.active ? 'occupied' : 'available'}`}>{contract.active ? 'Vigente' : 'Histórico'}</span><strong>{contract.propertyName || 'Inmueble'}</strong><small>{formatDate(contract.startDate)} – {formatDate(contract.endDate)}</small></div>)}</div> : <p className="tenant-empty-relations">Sin contratos vinculados. El inquilino está sin asignar.</p>}</article>
}
