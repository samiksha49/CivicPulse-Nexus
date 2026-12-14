import { useEffect, useState } from 'react'
import api, { errText } from '../api/client'
import { money } from '../utils/money'

const colors = { HEALTHY: '#2e9b75', WATCH: '#d49b2b', CRITICAL: '#c34b55' }
export default function BudgetDashboard() {
  const [year, setYear] = useState('2026-27')
  const [report, setReport] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  async function load() {
    setLoading(true); setError('')
    try { const { data } = await api.get('/api/budgets/report', { params: { fiscalYear: year } }); setReport(data) }
    catch (e) { setError(errText(e)); setReport(null) } finally { setLoading(false) }
  }
  useEffect(() => { load() }, [year])
  return <div>
    <div className="page-heading"><div><h1>Budget Tracking & Utilization</h1><p>Department allocations, recorded expenses and utilization alerts.</p></div><label className="m3-year">Fiscal year<select value={year} onChange={e => setYear(e.target.value)}><option>2026-27</option><option>2025-26</option><option>2027-28</option></select></label></div>
    {loading && <p className="muted">Loading budget report...</p>}{error && <p className="error">{error}</p>}
    {report && <>
      <div className="m3-budget-kpis"><div className="stat"><span className="stat-label">Total allocated</span><div className="stat-value">{money(report.totalAllocated)}</div></div><div className="stat"><span className="stat-label">Total spent</span><div className="stat-value">{money(report.totalSpent)}</div></div><div className="stat"><span className="stat-label">Overall utilization</span><div className="stat-value">{report.overallPercent}%</div></div></div>
      <section className="panel"><h3>Department utilization</h3><div className="table-wrap"><table><thead><tr><th>Department</th><th>Allocated</th><th>Spent</th><th>Remaining</th><th>Utilization</th><th>Status</th></tr></thead><tbody>
        {report.rows.map(row => <tr key={row.budgetId}><td>{row.department}</td><td>{money(row.allocated)}</td><td>{money(row.spent)}</td><td>{money(row.remaining)}</td><td><div className="m3-util"><div className="m3-progress"><span style={{ width: `${Math.min(100, Number(row.utilizationPercent))}%`, background: colors[row.status] }} /></div><b>{row.utilizationPercent}%</b></div></td><td><span className={`m3-status ${row.status.toLowerCase()}`}>{row.status}</span></td></tr>)}
        {!report.rows.length && <tr><td colSpan="6" className="empty">No budgets found for this fiscal year.</td></tr>}
      </tbody></table></div></section>
    </>}
  </div>
}
