import { useEffect, useState } from 'react'
import api, { errText } from '../api/client'
import { money } from '../utils/money'

export default function SchemeList({ onSelect, selectedId }) {
  const [schemes, setSchemes] = useState([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  useEffect(() => {
    let live = true
    async function load() {
      try {
        const { data } = await api.get('/api/welfare/schemes')
        const withSummary = await Promise.all(data.map(async (scheme) => {
          const summary = await api.get(`/api/welfare/schemes/${scheme.id}/summary`)
          return { ...scheme, summary: summary.data }
        }))
        if (live) setSchemes(withSummary)
      } catch (e) { if (live) setError(errText(e)) }
      finally { if (live) setLoading(false) }
    }
    load()
    return () => { live = false }
  }, [])
  if (loading) return <p className="muted">Loading welfare schemes...</p>
  if (error) return <p className="error">{error}</p>
  if (!schemes.length) return <p className="empty">No welfare schemes found.</p>
  return <div className="m3-scheme-grid">
    {schemes.map(({ id, name, department, status, summary }) => (
      <button type="button" className={`m3-scheme-card ${selectedId === id ? 'selected' : ''}`} key={id} onClick={() => onSelect(id)}>
        <h3>{name}</h3><small>{department} Department · {status}</small>
        <div className="m3-kpis">
          <span><b>{summary.beneficiaries.toLocaleString()}</b><small>Beneficiaries</small></span>
          <span><b>{money(summary.allocated)}</b><small>Allocated</small></span>
          <span><b>{money(summary.disbursed)}</b><small>Disbursed</small></span>
          <span><b>{summary.utilizationPercent}%</b><small>Utilized</small></span>
        </div>
        <div className="m3-progress"><span style={{ width: `${Math.min(100, Number(summary.utilizationPercent))}%` }} /></div>
      </button>
    ))}
  </div>
}
