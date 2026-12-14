const navGroups = [
  { title: 'GESTIÓN', items: [['⌂', 'Panel general', '/dashboard'], ['▦', 'Inmuebles', '/inmuebles'], ['⌑', 'Tipos de inmueble', '/tipos-inmueble'], ['♙', 'Inquilinos', '/inquilinos'], ['▤', 'Contratos', '/contratos'], ['€', 'Pagos', '/pagos'], ['⚒', 'Mantenimiento'], ['▥', 'Reportes', '/reportes']] },
  { title: 'PREFERENCIAS', items: [['⚙', 'Mi cuenta']] },
]

export default function Sidebar({ activeSection, session, onNavigate, onLogout, open, onClose }) {
  return <>
    {open && <button className="sidebar-scrim" aria-label="Cerrar menú" onClick={onClose} />}
    <aside className={`sidebar ${open ? 'sidebar-open' : ''}`}>
      <div className="side-brand"><span className="brand-home">⌂</span><span><b>Rentify</b><small>GESTIÓN INMOBILIARIA</small></span></div>
      {navGroups.map(group => <div className="nav-group" key={group.title}>
        <p>{group.title}</p>
        {group.items.map(([icon, label, href]) => <button key={label} className={`nav-link ${href === activeSection ? 'active' : ''}`} onClick={() => { if (href) onNavigate(href); onClose() }}><span>{icon}</span>{label}</button>)}
      </div>)}
      <div className="sidebar-user"><span className="user-avatar">{(session.fullName || session.email || 'N').slice(0, 1).toUpperCase()}</span><span><b>{session.fullName || 'Usuario'}</b><small>{session.email || ''}</small></span><button aria-label="Cerrar sesión" title="Cerrar sesión" onClick={onLogout}>↪</button></div>
    </aside>
  </>
}
