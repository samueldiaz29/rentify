export default function PropertyFilters({ search, status, statuses = [], onSearchChange, onStatusChange }) {
  return <div className="filters"><input aria-label="Buscar inmueble" placeholder="Buscar por nombre o dirección" value={search} onChange={event => onSearchChange(event.target.value)} /><select aria-label="Filtrar por estado" value={status} onChange={event => onStatusChange(event.target.value)}><option value="">Todos los estados</option>{statuses.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}</select></div>
}
