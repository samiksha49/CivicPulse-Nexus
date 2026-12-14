import { useEffect, useState } from 'react'
import api, { errText } from '../api/client'
import keycloak from '../auth/keycloak'
import { money } from '../utils/money'

export default function Disbursements({ schemeId }) {
  const [rows, setRows] = useState([])
  const [beneficiaryId, setBeneficiaryId] = useState('')
  const [period, setPeriod] = useState(new Date().toISOString().slice(0, 7))
  const [compliance, setCompliance] = useState(null)
  const [message, setMessage] = useState('')
  const canApprove = keycloak.hasRealmRole?.('COMMISSIONER')
  async function load() {
    try { const { data } = await api.get('/api/welfare/disbursements', { params: { schemeId } }); setRows(data) }
    catch (e) { setMessage(errText(e)) }
  }
  useEffect(() => { load() }, [schemeId])
  const body = () => ({ beneficiaryId: Number(beneficiaryId), paymentPeriod: period })
  async function check() { setMessage(''); try { const { data } = await api.post('/api/welfare/disbursements/compliance', body()); setCompliance(data) } catch (e) { setMessage(errText(e)) } }
  async function create() { setMessage(''); try { await api.post('/api/welfare/disbursements', body()); setMessage('Payment created with PENDING status.'); setCompliance(null); await load() } catch (e) { setMessage(errText(e)) } }
  async function approve(id) { setMessage(''); try { await api.put(`/api/welfare/disbursements/${id}/approve`); setMessage('Payment approved. Budget update will arrive through Kafka.'); await load() } catch (e) { setMessage(errText(e)) } }
  return <section className="panel">
    <h3>Fund disbursement and compliance</h3>
    <div className="m3-form-row"><label>Beneficiary ID<input value={beneficiaryId} onChange={e => setBeneficiaryId(e.target.value)} placeholder="Beneficiary ID" /></label><label>Payment period<input value={period} onChange={e => setPeriod(e.target.value)} placeholder="YYYY-MM" pattern="\d{4}-(0[1-9]|1[0-2])" /></label></div>
    <div className="m3-actions"><button className="secondary" onClick={check} disabled={!beneficiaryId}>Compliance check</button><button onClick={create} disabled={!beneficiaryId}>Create PENDING payment</button></div>
    {compliance && <p className={compliance.compliant ? 'success' : 'error'}>{compliance.compliant ? 'Compliant: payment can be created.' : compliance.violations.join(' · ')}</p>}
    {message && <p className="m3-message">{message}</p>}
    <div className="table-wrap"><table><thead><tr><th>ID</th><th>Beneficiary</th><th>Period</th><th>Amount</th><th>Status</th><th>Reference</th><th>Action</th></tr></thead><tbody>
      {rows.map(d => <tr key={d.id}><td>{d.id}</td><td>{d.beneficiaryId}</td><td>{d.paymentPeriod}</td><td>{money(d.amount)}</td><td>{d.status}</td><td>{d.reference || '—'}</td><td>{canApprove && d.status === 'PENDING' ? <button onClick={() => approve(d.id)}>Approve</button> : '—'}</td></tr>)}
      {!rows.length && <tr><td colSpan="7" className="empty">No payments for this scheme yet.</td></tr>}
    </tbody></table></div>
  </section>
}
