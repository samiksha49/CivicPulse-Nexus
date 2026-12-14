import { useState } from 'react'
import SchemeList from './SchemeList'
import EnrollForm from './EnrollForm'
import BeneficiaryTable from './BeneficiaryTable'
import Disbursements from './Disbursements'

export default function WelfareHome() {
  const [selectedId, setSelectedId] = useState(null)
  const [tab, setTab] = useState('beneficiaries')
  const [refreshKey, setRefreshKey] = useState(0)
  const refresh = () => setRefreshKey(v => v + 1)
  return <div>
    <div className="page-heading"><div><h1>Welfare Management</h1><p>Manage schemes, verify eligibility, enroll beneficiaries and approve payments.</p></div></div>
    <SchemeList onSelect={id => { setSelectedId(id); setTab('beneficiaries') }} selectedId={selectedId} />
    {selectedId && <>
      <div className="section-head m3-selected-head"><h2>Selected scheme #{selectedId}</h2><button className="secondary" onClick={() => setSelectedId(null)}>Clear selection</button></div>
      <div className="subnav"><button className={tab === 'beneficiaries' ? 'selected' : ''} onClick={() => setTab('beneficiaries')}>Beneficiaries</button><button className={tab === 'enroll' ? 'selected' : ''} onClick={() => setTab('enroll')}>Eligibility & Enroll</button><button className={tab === 'payments' ? 'selected' : ''} onClick={() => setTab('payments')}>Disbursements</button></div>
      {tab === 'beneficiaries' && <BeneficiaryTable schemeId={selectedId} refreshKey={refreshKey} />}
      {tab === 'enroll' && <EnrollForm schemeId={selectedId} onEnrolled={refresh} />}
      {tab === 'payments' && <Disbursements schemeId={selectedId} />}
    </>}
    {!selectedId && <p className="muted m3-hint">Select a scheme card to view its beneficiaries, check eligibility or manage payments.</p>}
  </div>
}
