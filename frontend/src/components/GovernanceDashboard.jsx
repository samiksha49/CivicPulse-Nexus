import { useCallback, useEffect, useState } from 'react'
import api from '../api/client'
import '../governance.css'

const money = value => '₹' + Number(value || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 })
const number = value => Number(value || 0).toLocaleString('en-IN')
function Kpi({ label, value, note }) {
  return <article className="gov-kpi"><span>{label}</span><strong>{value}</strong>{note && <small>{note}</small>}</article>
}
export default function GovernanceDashboard() {
  const [summary, setSummary] = useState(null)
  const [departments, setDepartments] = useState([])
  const [trend, setTrend] = useState([])
  const [citizenId, setCitizenId] = useState('')
  const [rating, setRating] = useState('5')
  const [remarks, setRemarks] = useState('')
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const load = useCallback(async () => {
    try {
      const [s, d, t] = await Promise.all([
        api.get('/api/reports/summary'),
        api.get('/api/reports/departments'),
        api.get('/api/reports/trend?days=7')
      ])
      setSummary(s.data); setDepartments(d.data); setTrend(t.data); setError('')
    } catch (e) {
      setError(e.response?.data?.message || 'Reporting Service is not available on port 8087. Start the service and refresh.')
    }
  }, [])

  useEffect(() => {
    load()
    const timer = setInterval(load, 10000)
    return () => clearInterval(timer)
  }, [load])

  const exportCsv = async () => {
    try {
      const response = await api.get('/api/reports/export', { responseType: 'blob' })
      const url = URL.createObjectURL(response.data)
      const link = document.createElement('a')
      link.href = url; link.download = 'department-report.csv'; link.click()
      URL.revokeObjectURL(url)
    } catch { setError('Could not export the report. Check Reporting Service.') }
  }

  const submitFeedback = async event => {
    event.preventDefault(); setBusy(true); setMessage(''); setError('')
    try {
      await api.post('/api/reports/feedback', {
        citizenId: Number(citizenId), rating: Number(rating), remarks: remarks.trim() || null
      })
      setMessage('Thank you. Citizen feedback has been saved.')
      setCitizenId(''); setRemarks(''); await load()
    } catch (e) {
      setError(e.response?.data?.citizenId || e.response?.data?.rating || e.response?.data?.message || 'Feedback could not be saved.')
    } finally { setBusy(false) }
  }

  const maxTrend = Math.max(1, ...trend.map(d => Math.max(d.filed || 0, d.resolved || 0)))
  if (error && !summary) return <section className="panel"><h2>Governance Analytics</h2><p className="error">{error}</p><button onClick={load}>Retry</button></section>
  if (!summary) return <section className="panel"><h2>Governance Analytics</h2><p className="muted">Loading governance data…</p></section>

  return <section className="gov-page">
    <div className="page-heading gov-heading">
      <div><h1>Governance Analytics</h1><p>City-wide performance across grievances, citizen services and welfare.</p></div>
      <div className="gov-actions"><span className="gov-live"><i/> Live · refreshes every 10 seconds</span><button onClick={exportCsv}>Export CSV</button></div>
    </div>
    {error && <p className="error">{error}</p>}
    <div className="gov-kpis">
      <Kpi label="Citizen Satisfaction" value={`${Number(summary.citizenSatisfaction || 0).toFixed(1)} / 5`} note="Average feedback rating"/>
      <Kpi label="Service SLA" value={`${Number(summary.slaCompliancePercent || 0).toFixed(1)}%`} note="Resolved within deadline"/>
      <Kpi label="Revenue Collected" value={money(summary.revenueCollected)} note="Certificate fees"/>
      <Kpi label="Welfare Disbursed" value={money(summary.welfareDisbursed)} note="Paid beneficiary amounts"/>
    </div>
    <div className="gov-secondary">
      <Kpi label="Grievances Filed" value={number(summary.grievancesFiled)}/>
      <Kpi label="Grievances Resolved" value={number(summary.grievancesResolved)}/>
      <Kpi label="Escalated" value={number(summary.grievancesEscalated)}/>
      <Kpi label="Resolution Rate" value={`${Number(summary.resolutionRatePercent || 0).toFixed(1)}%`}/>
      <Kpi label="Average Resolution Time" value={`${Number(summary.averageResolutionHours || 0).toFixed(1)} hrs`}/>
      <Kpi label="Applications Submitted" value={number(summary.applicationsSubmitted)}/>
      <Kpi label="Certificates Issued" value={number(summary.certificatesIssued)}/>
    </div>
    <div className="gov-grid">
      <section className="panel gov-panel">
        <div className="section-head"><h2>Grievance Trend · Last 7 Days</h2></div>
        <div className="gov-trend">
          {trend.map(day => <div className="gov-day" key={day.day}>
            <div className="gov-bars">
              <span className="gov-bar filed" style={{height:`${Math.max(3,(day.filed/maxTrend)*100)}%`}} title={`Filed: ${day.filed}`}/>
              <span className="gov-bar resolved" style={{height:`${Math.max(3,(day.resolved/maxTrend)*100)}%`}} title={`Resolved: ${day.resolved}`}/>
            </div><small>{String(day.day).slice(5)}</small>
          </div>)}
        </div>
        <div className="gov-legend"><span><i className="filed"/> Filed</span><span><i className="resolved"/> Resolved</span></div>
      </section>
      <section className="panel gov-panel">
        <div className="section-head"><h2>Department Performance</h2></div>
        {departments.length === 0 ? <p className="muted">Department results will appear when grievances are resolved.</p> :
          <div className="gov-departments">{departments.map(d => <div className="gov-dept" key={d.department}>
            <div><b>{d.department}</b><span>{Number(d.slaPercent).toFixed(1)}% SLA</span></div>
            <div className="gov-track"><i style={{width:`${Math.min(100,Math.max(0,Number(d.slaPercent)))}%`}}/></div>
            <small>{d.resolved} resolved · {Number(d.averageHours).toFixed(1)} hrs average</small>
          </div>)}</div>}
      </section>
    </div>
    <section className="panel gov-feedback">
      <div><h2>Citizen Feedback</h2><p className="muted">Record a 1–5 star satisfaction rating for a citizen.</p></div>
      <form onSubmit={submitFeedback}>
        <label>Citizen ID<input required type="number" min="1" value={citizenId} onChange={e=>setCitizenId(e.target.value)} placeholder="Enter citizen ID"/></label>
        <label>Rating<select value={rating} onChange={e=>setRating(e.target.value)}>{[5,4,3,2,1].map(n=><option key={n} value={n}>{n} star{n>1?'s':''}</option>)}</select></label>
        <label className="gov-remarks">Remarks<input maxLength="250" value={remarks} onChange={e=>setRemarks(e.target.value)} placeholder="Optional feedback"/></label>
        <button disabled={busy}>{busy?'Saving…':'Submit Feedback'}</button>
      </form>
      {message && <p className="success">{message}</p>}
    </section>
  </section>
}
