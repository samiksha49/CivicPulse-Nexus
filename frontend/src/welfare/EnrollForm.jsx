import { useState } from 'react'
import api, { errText } from '../api/client'

export default function EnrollForm({ schemeId, onEnrolled }) {
  const [citizenId, setCitizenId] = useState('')
  const [income, setIncome] = useState('')
  const [result, setResult] = useState(null)
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const body = { citizenId: Number(citizenId), declaredIncome: Number(income) }
  async function check() {
    setBusy(true); setMessage(''); setResult(null)
    try { const { data } = await api.post(`/api/welfare/schemes/${schemeId}/eligibility`, body); setResult(data) }
    catch (e) { setMessage(errText(e)) } finally { setBusy(false) }
  }
  async function enroll() {
    setBusy(true); setMessage('')
    try { const { data } = await api.post(`/api/welfare/schemes/${schemeId}/enroll`, body); setMessage(`Saved: ${data.citizenName} is ${data.status}`); setResult(null); setCitizenId(''); setIncome(''); onEnrolled?.() }
    catch (e) { setMessage(errText(e)) } finally { setBusy(false) }
  }
  return <section className="panel">
    <h3>Eligibility verification and enrollment</h3>
    <div className="m3-form-row">
      <label>Citizen ID<input value={citizenId} onChange={e => setCitizenId(e.target.value)} inputMode="numeric" placeholder="Enter Citizen ID" /></label>
      <label>Annual income<input value={income} onChange={e => setIncome(e.target.value)} inputMode="decimal" placeholder="Enter annual income" /></label>
    </div>
    <div className="m3-actions"><button onClick={check} disabled={busy || !citizenId || income === ''}>Check eligibility</button><button onClick={enroll} disabled={busy || !result?.eligible}>Enroll beneficiary</button></div>
    {result && <div className={result.eligible ? 'success' : 'error'}><b>{result.eligible ? 'ELIGIBLE' : 'NOT ELIGIBLE'}</b>{result.reasons?.length > 0 && <ul>{result.reasons.map(reason => <li key={reason}>{reason}</li>)}</ul>}</div>}
    {message && <p className="m3-message">{message}</p>}
  </section>
}
