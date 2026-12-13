export default function ContractFilters({ search, status, filters, onSearchChange, onStatusChange }) {
  return <div className="filters"><input aria-label="Buscar contrato" placeholder="Buscar referencia, inmueble o inquilino" value={search} onChange={event => onSearchChange(event.target.value)} /><select aria-label="Filtrar contratos por estado" value={status} onChange={event => onStatusChange(event.target.value)}><option value="">Todos los estados</option>{filters.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}</select></div>
}
