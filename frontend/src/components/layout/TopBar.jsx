export default function TopBar({ title, session }) {
  return <header className="topbar"><div className="breadcrumbs"><span>Rentify</span><i>/</i><b>{title}</b></div><div className="top-actions"><button className="notice-button" aria-label="Avisos">♧</button><span className="top-avatar">{(session.fullName || 'R').slice(0, 1).toUpperCase()}</span><span className="top-user">{session.fullName || 'Usuario'}</span></div></header>
}
