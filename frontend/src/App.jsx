import { useEffect, useState } from 'react'
import AuthForm from './components/AuthForm'
import BrandPanel from './components/BrandPanel'
import MainLayout from './components/layout/MainLayout'
import './App.css'

function readSession() {
  try { return JSON.parse(localStorage.getItem('rentify.session') || 'null') } catch { return null }
}

export default function App() {
  const [path, setPath] = useState(window.location.pathname)
  const [session, setSession] = useState(readSession)
  useEffect(() => {
    const syncPath = () => setPath(window.location.pathname)
    window.addEventListener('popstate', syncPath)
    return () => window.removeEventListener('popstate', syncPath)
  }, [])
  function navigate(nextPath) {
    window.history.pushState({}, '', nextPath)
    setPath(window.location.pathname)
    window.scrollTo(0, 0)
  }
  function handleAuthenticated() { setSession(readSession()); navigate('/dashboard') }
  function handleLogout() {
    localStorage.removeItem('rentify.session')
    setSession(null)
    navigate('/login')
  }
  if (session?.token && path !== '/login' && path !== '/register') {
    return <MainLayout path={path} session={session} navigate={navigate} onLogout={handleLogout} />
  }
  const isRegister = path === '/register'
  return <div className="app-shell"><BrandPanel /><AuthForm key={isRegister ? 'register' : 'login'} isRegister={isRegister} onAuthenticated={handleAuthenticated} /></div>
}
