import { useState } from 'react'
import Sidebar from './Sidebar'
import TopBar from './TopBar'
import DashboardPage from '../../pages/DashboardPage'
import PropertiesPage from '../../pages/PropertiesPage'
import PropertyDetailPage from '../../pages/PropertyDetailPage'
import PropertyFormPage from '../../pages/PropertyFormPage'
import PropertyTypesPage from '../../pages/PropertyTypesPage'
import TenantsPage from '../../pages/TenantsPage'
import TenantDetailPage from '../../pages/TenantDetailPage'
import TenantFormPage from '../../pages/TenantFormPage'

function resolveRoute(path) {
  const cleanPath = path.replace(/\/$/, '') || '/dashboard'
  const editMatch = cleanPath.match(/^\/inmuebles\/([^/]+)\/editar$/)
  const detailMatch = cleanPath.match(/^\/inmuebles\/([^/]+)$/)
  const tenantEditMatch = cleanPath.match(/^\/inquilinos\/([^/]+)\/editar$/)
  const tenantDetailMatch = cleanPath.match(/^\/inquilinos\/([^/]+)$/)
  if (cleanPath === '/inmuebles') return { page: 'properties', title: 'Inmuebles', activeSection: '/inmuebles' }
  if (cleanPath === '/inmuebles/nuevo') return { page: 'create-property', title: 'Inmuebles', activeSection: '/inmuebles' }
  if (cleanPath === '/tipos-inmueble') return { page: 'property-types', title: 'Tipos de inmueble', activeSection: '/tipos-inmueble' }
  if (cleanPath === '/inquilinos') return { page: 'tenants', title: 'Inquilinos', activeSection: '/inquilinos' }
  if (cleanPath === '/inquilinos/nuevo') return { page: 'create-tenant', title: 'Inquilinos', activeSection: '/inquilinos' }
  if (tenantEditMatch) return { page: 'edit-tenant', id: tenantEditMatch[1], title: 'Inquilinos', activeSection: '/inquilinos' }
  if (tenantDetailMatch) return { page: 'tenant-detail', id: tenantDetailMatch[1], title: 'Inquilinos', activeSection: '/inquilinos' }
  if (editMatch) return { page: 'edit-property', id: editMatch[1], title: 'Inmuebles', activeSection: '/inmuebles' }
  if (detailMatch) return { page: 'property-detail', id: detailMatch[1], title: 'Inmuebles', activeSection: '/inmuebles' }
  return { page: 'dashboard', title: 'Panel general', activeSection: '/dashboard' }
}

function PageContent({ route, session, navigate }) {
  switch (route.page) {
    case 'properties': return <PropertiesPage session={session} navigate={navigate} />
    case 'create-property': return <PropertyFormPage session={session} navigate={navigate} />
    case 'property-types': return <PropertyTypesPage session={session} navigate={navigate} />
    case 'tenants': return <TenantsPage session={session} navigate={navigate} />
    case 'create-tenant': return <TenantFormPage session={session} navigate={navigate} />
    case 'edit-tenant': return <TenantFormPage session={session} id={route.id} editing navigate={navigate} />
    case 'tenant-detail': return <TenantDetailPage session={session} id={route.id} navigate={navigate} />
    case 'edit-property': return <PropertyFormPage session={session} id={route.id} editing navigate={navigate} />
    case 'property-detail': return <PropertyDetailPage session={session} id={route.id} navigate={navigate} />
    default: return <DashboardPage session={session} navigate={navigate} />
  }
}

export default function MainLayout({ path, session, navigate, onLogout }) {
  const [menuOpen, setMenuOpen] = useState(false)
  const route = resolveRoute(path)
  return <div className="private-shell">
    <button className="mobile-menu-button" onClick={() => setMenuOpen(open => !open)} aria-label="Abrir menú">☰</button>
    <Sidebar activeSection={route.activeSection} session={session} onNavigate={navigate} onLogout={onLogout} open={menuOpen} onClose={() => setMenuOpen(false)} />
    <main className="private-main"><TopBar title={route.title} session={session} /><div className="page-content"><PageContent route={route} session={session} navigate={navigate} /></div></main>
  </div>
}
