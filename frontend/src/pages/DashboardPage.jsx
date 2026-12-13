export default function DashboardPage({ session, navigate }) {
  return <section className="welcome-view"><p className="eyebrow-blue">RESUMEN DE CARTERA</p><h1>Hola, {session.fullName || 'bienvenido'}</h1><p className="page-description">Bienvenido a tu espacio de gestión inmobiliaria.</p><button className="quick-card" onClick={() => navigate('/inmuebles')}><span className="quick-icon">⌂</span><span><strong>Gestionar inmuebles</strong><small>Consulta y administra tu cartera de propiedades</small></span><b>→</b></button></section>
}
