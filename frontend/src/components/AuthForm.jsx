import { useState } from 'react'
import { authService } from '../services/authService'

export default function AuthForm({ isRegister, onAuthenticated }) {
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [phone, setPhone] = useState('')
  const [password, setPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    if (!email.trim() || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) return setError('Escribe un correo electrónico válido.')
    if (isRegister && !fullName.trim()) return setError('Escribe tu nombre completo.')
    if (password.length < (isRegister ? 8 : 1)) return setError(isRegister ? 'La contraseña debe tener al menos 8 caracteres.' : 'Escribe tu contraseña.')
    if (isRegister && password !== confirmPassword) return setError('Las contraseñas no coinciden.')

    setLoading(true)
    try {
      const credentials = isRegister
        ? { fullName: fullName.trim(), email: email.trim(), password, phone: phone.trim() || null }
        : { email: email.trim(), password }
      const result = isRegister ? await authService.register(credentials) : await authService.login(credentials)
      localStorage.setItem('rentify.session', JSON.stringify(result))
      onAuthenticated()
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setLoading(false)
    }
  }

  return <main className="form-panel"><section className="auth-card" aria-labelledby="form-title">
    <p className="form-eyebrow">{isRegister ? 'CREAR CUENTA EN RENTIFY' : 'ACCESO A RENTIFY'}</p>
    <h2 id="form-title">{isRegister ? 'Crear cuenta' : 'Iniciar sesión'}</h2>
    <p className="form-subtitle">{isRegister ? 'Empieza a gestionar tus propiedades e inquilinos hoy.' : 'Accede a tu espacio de gestión de alquileres.'}</p>
    <form onSubmit={handleSubmit} noValidate>
      {error && <div className="error-alert" role="alert"><span aria-hidden="true">!</span>{error}</div>}
      {isRegister && <label>Nombre completo<input autoComplete="name" value={fullName} onChange={e => setFullName(e.target.value)} placeholder="Lucía García" required /></label>}
      <label>Correo electrónico<input type="email" autoComplete="email" value={email} onChange={e => setEmail(e.target.value)} placeholder="lucia@ejemplo.com" required /></label>
      {isRegister && <label>Teléfono <span className="optional">(opcional)</span><input type="tel" autoComplete="tel" value={phone} onChange={e => setPhone(e.target.value)} placeholder="+34 600 000 000" /></label>}
      <label>Contraseña<div className="password-wrap"><input type={showPassword ? 'text' : 'password'} autoComplete={isRegister ? 'new-password' : 'current-password'} value={password} onChange={e => setPassword(e.target.value)} placeholder={isRegister ? 'Al menos 8 caracteres' : '••••••••••'} required /><button className="show-password" type="button" onClick={() => setShowPassword(v => !v)} aria-label={showPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'}>{showPassword ? 'Ocultar' : 'Mostrar'}</button></div></label>
      {isRegister && <label>Confirmar contraseña<input type={showPassword ? 'text' : 'password'} autoComplete="new-password" value={confirmPassword} onChange={e => setConfirmPassword(e.target.value)} placeholder="Repite tu contraseña" required /></label>}
      {!isRegister && <a className="forgot-link" href="mailto:soporte@rentify.es?subject=Recuperar%20contrase%C3%B1a">¿Olvidaste tu contraseña?</a>}
      <button className="submit-button" type="submit" disabled={loading}>{loading ? (isRegister ? 'Registrando...' : 'Entrando...') : (isRegister ? 'Crear cuenta' : 'Entrar al panel')}<span aria-hidden="true">→</span></button>
    </form>
    <p className="switch-view">{isRegister ? '¿Ya tienes cuenta?' : '¿No tienes cuenta?'} <a href={isRegister ? '/login' : '/register'}>{isRegister ? 'Inicia sesión' : 'Regístrate aquí'}</a></p>
  </section></main>
}
