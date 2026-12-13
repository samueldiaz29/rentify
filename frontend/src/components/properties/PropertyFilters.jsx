export default function PropertyFilters({ search, status, onSearchChange, onStatusChange }) {
  return <div className="filters"><input aria-label="Buscar inmueble" placeholder="Buscar por nombre o dirección" value={search} onChange={event => onSearchChange(event.target.value)} /><select aria-label="Filtrar por estado" value={status} onChange={event => onStatusChange(event.target.value)}><option value="">Todos los estados</option><option value="OCCUPIED">Ocupado</option><option value="AVAILABLE">Disponible</option></select></div>
}
