import { useState } from 'react'
import Dashboard from './components/Dashboard.jsx'
import Citizens from './components/Citizens.jsx'
import Grievances from './components/Grievances.jsx'
import ServiceManagement from './components/ServiceManagement.jsx'
import WelfareHome from './welfare/WelfareHome.jsx'
import BudgetDashboard from './budget/BudgetDashboard.jsx'
import keycloak from './auth/keycloak.js'

const MENU = [
  { key: 'dashboard', label: 'Dashboard' }, { key: 'citizens', label: 'Citizens' },
  { key: 'services', label: 'Services' }, { key: 'grievances', label: 'Grievances' },
  { key: 'permits', label: 'Permits' }, { key: 'welfare', label: 'Welfare' },
  { key: 'budget', label: 'Budget' }, { key: 'reports', label: 'Reports' }
]
export default function App() {
  const [page, setPage] = useState('dashboard')
  return <div className="app">
    <header className="topbar"><div className="brand">CivicPulse Nexus</div><div className="subtitle">Smart Governance Platform · Milestones 1, 2 & 3</div>
      <div className="admin">{keycloak.authenticated ? (keycloak.tokenParsed?.preferred_username || 'Signed in') : 'Guest'}</div>
      {keycloak.authenticated ? <button className="secondary" onClick={() => keycloak.logout()}>Logout</button> : <button className="secondary" onClick={() => keycloak.login()}>Sign in</button>}
    </header>
    <div className="layout"><nav className="sidebar">{MENU.map(m => <button key={m.key} className={page === m.key ? 'active' : ''} onClick={() => setPage(m.key)}>{m.label}</button>)}</nav>
      <main className="content">
        {page === 'dashboard' && <Dashboard onNavigate={setPage} />}
        {page === 'citizens' && <Citizens />}
        {page === 'grievances' && <Grievances />}
        {(page === 'services' || page === 'permits') && <ServiceManagement initialTab={page === 'permits' ? 'permits' : 'overview'} />}
        {page === 'welfare' && <WelfareHome />}
        {page === 'budget' && <BudgetDashboard />}
        {page === 'reports' && <section className="panel"><h2>Reports & Analytics</h2><p className="muted">Use the Budget screen for department utilization and the Dashboard for grievance metrics.</p></section>}
      </main>
    </div>
    <footer>CivicPulse Nexus · Citizen, Grievance, Certificate, Permit, Welfare & Budget Management</footer>
  </div>
}
