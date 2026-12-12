import { authService } from '../services/authService'

export default function WelcomePanel({ session, onLogout }) {
  async function handleLogout() {
    try {
      await authService.logout(session)
    } finally {
      localStorage.removeItem('rentify.session')
      onLogout()
    }
  }

  return <main className="form-panel"><section className="auth-card welcome-card">
    <p className="form-eyebrow">ESPACIO DE TRABAJO</p>
    <h2>Hola, {session.fullName}</h2>
    <p className="form-subtitle">Has iniciado sesión en Rentify con {session.email}.</p>
    <button className="submit-button" onClick={handleLogout}>Cerrar sesión <span aria-hidden="true">→</span></button>
  </section></main>
}
