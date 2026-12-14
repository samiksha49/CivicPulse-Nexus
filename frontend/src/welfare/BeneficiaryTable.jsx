import { useEffect, useState } from 'react'
import api, { errText } from '../api/client'

export default function BeneficiaryTable({ schemeId, refreshKey }) {
  const [page, setPage] = useState(0)
  const [status, setStatus] = useState('')
  const [data, setData] = useState({ content: [], totalPages: 0, totalElements: 0 })
  const [message, setMessage] = useState('')
  const [loading, setLoading] = useState(false)
  async function load() {
    setLoading(true); setMessage('')
    try { const response = await api.get('/api/welfare/beneficiaries', { params: { schemeId, page, size: 10, ...(status ? { status } : {}) } }); setData(response.data) }
    catch (e) { setMessage(errText(e)) } finally { setLoading(false) }
  }
  useEffect(() => { load() }, [schemeId, page, status, refreshKey])
  async function change(id, action) {
    try { await api.put(`/api/welfare/beneficiaries/${id}/${action}`); await load() }
    catch (e) { setMessage(errText(e)) }
  }
  return <section className="panel">
    <div className="section-head"><h3>Beneficiary management ({data.totalElements || 0})</h3><select value={status} onChange={e => { setStatus(e.target.value); setPage(0) }}><option value="">All statuses</option>{['ELIGIBLE','ACTIVE','SUSPENDED','REJECTED'].map(s => <option key={s}>{s}</option>)}</select></div>
    {message && <p className="error">{message}</p>}
    {loading ? <p className="muted">Loading beneficiaries...</p> : <div className="table-wrap"><table><thead><tr><th>ID</th><th>Citizen</th><th>Citizen ID</th><th>Income</th><th>Status</th><th>Reason</th><th>Action</th></tr></thead><tbody>
      {data.content?.map(b => <tr key={b.id}><td>{b.id}</td><td>{b.citizenName}</td><td>{b.citizenId}</td><td>{Number(b.declaredIncome).toLocaleString()}</td><td>{b.status}</td><td>{b.rejectionReason || '—'}</td><td>{b.status === 'ELIGIBLE' || b.status === 'SUSPENDED' ? <button onClick={() => change(b.id, 'activate')}>Activate</button> : b.status === 'ACTIVE' ? <button className="warn" onClick={() => change(b.id, 'suspend')}>Suspend</button> : '—'}</td></tr>)}
      {!data.content?.length && <tr><td colSpan="7" className="empty">No beneficiaries found.</td></tr>}
    </tbody></table></div>}
    <div className="m3-pager"><button className="secondary" disabled={page <= 0} onClick={() => setPage(p => p - 1)}>Previous</button><span>Page {page + 1} of {Math.max(1, data.totalPages || 1)}</span><button className="secondary" disabled={page + 1 >= (data.totalPages || 0)} onClick={() => setPage(p => p + 1)}>Next</button></div>
  </section>
}
