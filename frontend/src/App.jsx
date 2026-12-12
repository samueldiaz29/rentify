import { useEffect, useState } from 'react'
import AuthForm from './components/AuthForm'
import BrandPanel from './components/BrandPanel'
import WelcomePanel from './components/WelcomePanel'
import './App.css'

function readSession() {
  try {
    return JSON.parse(localStorage.getItem('rentify.session') || 'null')
  } catch {
    return null
  }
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
    setPath(nextPath)
  }

  function handleAuthenticated() {
    setSession(readSession())
    navigate('/dashboard')
  }

  function handleLogout() {
    setSession(null)
    navigate('/login')
  }

  if (path === '/dashboard' && session?.token) {
    return <div className="app-shell"><BrandPanel /><WelcomePanel session={session} onLogout={handleLogout} /></div>
  }

  const isRegister = path === '/register'
  return <div className="app-shell">
    <BrandPanel />
    <AuthForm key={isRegister ? 'register' : 'login'} isRegister={isRegister} onAuthenticated={handleAuthenticated} />
  </div>
}
