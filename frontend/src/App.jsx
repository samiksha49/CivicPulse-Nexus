import { useState } from 'react'
import Dashboard from './components/Dashboard.jsx'
import Citizens from './components/Citizens.jsx'
import Grievances from './components/Grievances.jsx'
import ServiceManagement from './components/ServiceManagement.jsx'
const MENU = [{key:'dashboard',label:'Dashboard'},{key:'citizens',label:'Citizens'},{key:'services',label:'Services'},{key:'grievances',label:'Grievances'},{key:'permits',label:'Permits'},{key:'budget',label:'Budget'},{key:'reports',label:'Reports'}]
export default function App() {
 const [page,setPage]=useState('dashboard')
 return <div className="app">
  <header className="topbar"><div className="brand">CivicPulse Nexus</div><div className="subtitle">Milestones 1 & 2 · Smart Governance Platform</div><div className="admin">Municipal Admin</div></header>
  <div className="layout"><nav className="sidebar">{MENU.map(m=><button key={m.key} className={page===m.key?'active':''} onClick={()=>setPage(m.key)}>{m.label}</button>)}</nav>
   <main className="content">{page==='dashboard'&&<Dashboard onNavigate={setPage}/>}{page==='citizens'&&<Citizens/>}{page==='grievances'&&<Grievances/>}{(page==='services'||page==='permits')&&<ServiceManagement initialTab={page==='permits'?'permits':'overview'}/>}{(page==='budget'||page==='reports')&&<section className="panel"><h2>{page==='budget'?'Budget Management':'Reports & Analytics'}</h2><p className="muted">Planned for a later milestone. This module is shown for the unified CivicPulse navigation.</p></section>}</main>
  </div>
  <footer> CivicPulse Nexus · Smart Governance Platform · Milestones 1 & 2</footer>
 </div>
}
