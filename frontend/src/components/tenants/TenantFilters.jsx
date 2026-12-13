export default function TenantFilters({ search, status, statuses = [], onSearchChange, onStatusChange }) {
  return <div className="filters"><input aria-label="Buscar inquilino" placeholder="Buscar nombre, email, teléfono o inmueble" value={search} onChange={event => onSearchChange(event.target.value)} /><select aria-label="Filtrar inquilinos por estado" value={status} onChange={event => onStatusChange(event.target.value)}><option value="">Todos los estados</option>{statuses.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}</select></div>
}
