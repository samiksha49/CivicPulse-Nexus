
import { useEffect, useState } from 'react'

const BASE = '/api/v1'

async function req(path, options = {}) {
  const r = await fetch(BASE + path, options)

  if (!r.ok) {
    let d = {}
    try {
      d = await r.json()
    } catch {}
    throw new Error(d.detail || d.message || `Request failed (${r.status})`)
  }

  const ct = r.headers.get('content-type') || ''
  return ct.includes('application/pdf') ? r.blob() : r.json()
}

const json = (method, body) => ({
  method,
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify(body)
})

// Display API timestamps using the browser's local timezone.
const formatDate = value => {
  if (!value) return ''

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return String(value).slice(0, 10)
  }

  return [
    date.getFullYear(),
    String(date.getMonth() + 1).padStart(2, '0'),
    String(date.getDate()).padStart(2, '0')
  ].join('-')
}

const types = [
  ['BIRTH_CERTIFICATE', 'Birth Certificate'],
  ['DEATH_CERTIFICATE', 'Death Certificate'],
  ['INCOME_CERTIFICATE', 'Income Certificate'],
  ['RESIDENCE_CERTIFICATE', 'Residence Certificate'],
  ['TRADE_LICENSE', 'Trade License']
]

const fields = {
  BIRTH_CERTIFICATE: ['childName', 'dateOfBirth', 'placeOfBirth', 'fatherName', 'motherName'],
  DEATH_CERTIFICATE: ['deceasedName', 'dateOfDeath', 'placeOfDeath', 'informantName'],
  INCOME_CERTIFICATE: ['annualIncome', 'occupation', 'purpose'],
  RESIDENCE_CERTIFICATE: ['address', 'ward', 'residingSinceYear'],
  TRADE_LICENSE: ['businessName', 'tradeCategory', 'businessAddress']
}

export default function ServiceManagement({ initialTab = 'overview' }) {
  const [tab, setTab] = useState(initialTab)
  const [apps, setApps] = useState([])
  const [stats, setStats] = useState({})
  const [certs, setCerts] = useState([])
  const [permits, setPermits] = useState([])
  const [citizens, setCitizens] = useState([])
  const [type, setType] = useState(types[0][0])
  const [form, setForm] = useState({})
  const [citizenId, setCitizenId] = useState('')
  const [name, setName] = useState('')
  const [selected, setSelected] = useState('')
  const [docType, setDocType] = useState('ID_PROOF')
  const [file, setFile] = useState(null)
  const [role, setRole] = useState('OFFICER')
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const [history, setHistory] = useState([])
  const [docs, setDocs] = useState([])
  const [comment, setComment] = useState('')

  const load = () =>
    Promise.all([
      req('/applications'),
      req('/dashboard/summary'),
      req('/certificates'),
      req('/permits'),
      fetch('/api/citizens').then(r => r.ok ? r.json() : [])
    ])
      .then(([a, s, c, p, cs]) => {
        setApps(a)
        setStats(s)
        setCerts(c)
        setPermits(p)
        setCitizens(cs)
      })
      .catch(e => setError(e.message))

  useEffect(() => {
    load()
  }, [])

  const choose = async n => {
    setSelected(n)
    setError('')
    setNotice('')

    try {
      const [d, h] = await Promise.all([
        req(`/applications/${n}/documents`),
        req(`/applications/${n}/history`)
      ])
      setDocs(d)
      setHistory(h)
    } catch (e) {
      setError(e.message)
    }
  }

  const submit = async e => {
    e.preventDefault()
    setError('')
    setNotice('')

    try {
      const a = await req(
        '/applications',
        json('POST', {
          citizenId: Number(citizenId),
          applicantName: name,
          serviceType: type,
          formData: form
        })
      )

      setNotice(`Application ${a.application_number} submitted successfully.`)
      setForm({})
      setName('')
      setCitizenId('')
      await load()
      choose(a.application_number)
    } catch (e) {
      setError(e.message)
    }
  }

  const upload = async e => {
    e.preventDefault()

    if (!file || !selected) return

    const fd = new FormData()
    fd.append('file', file)
    fd.append('documentType', docType)

    try {
      await req(`/applications/${selected}/documents`, {
        method: 'POST',
        body: fd
      })

      setNotice('Document uploaded successfully.')
      setFile(null)
      await choose(selected)
    } catch (e) {
      setError(e.message)
    }
  }

  const verify = async (id, status) => {
    try {
      await req(`/documents/${id}/verify`, {
        ...json('PUT', {
          status,
          reason: status === 'REJECTED' ? comment : undefined
        }),
        headers: {
          'Content-Type': 'application/json',
          'X-Role': role
        }
      })

      setNotice(`Document marked ${status}.`)
      await load()
      await choose(selected)
    } catch (e) {
      setError(e.message)
    }
  }

  const decide = async decision => {
    try {
      await req(`/applications/${selected}/decision`, {
        ...json('POST', { decision, comment }),
        headers: {
          'Content-Type': 'application/json',
          'X-Role': role
        }
      })

      setNotice(`Application ${decision.toLowerCase()} action completed.`)
      await load()
      await choose(selected)
    } catch (e) {
      setError(e.message)
    }
  }

  const download = async n => {
    try {
      const b = await req(`/certificates/${n}/download`)
      const u = URL.createObjectURL(b)
      const a = document.createElement('a')
      a.href = u
      a.download = n + '.pdf'
      a.click()
      URL.revokeObjectURL(u)
      setNotice(`Downloaded ${n}.`)
    } catch (e) {
      setError(e.message)
    }
  }

  const renew = async n => {
    try {
      await req(`/permits/${n}/renew`, json('POST', {}))
      setNotice(`${n} renewed for one year.`)
      await load()
    } catch (e) {
      setError(e.message)
    }
  }

  const badge = s => (
    <span className={'badge st-' + String(s || '').replaceAll(' ', '_')}>
      {s}
    </span>
  )

  return (
    <div>
      <div className="page-heading">
        <div>
          <h1>Service Delivery & Approvals</h1>
          <p>Milestone 2 · Certificate and Permit Management</p>
        </div>
        <button className="secondary" onClick={load}>
          Refresh data
        </button>
      </div>

      <div className="subnav">
        {[
          ['overview', 'Overview'],
          ['apply', 'New Application'],
          ['queue', 'Approval Queue'],
          ['certificates', 'Certificates'],
          ['permits', 'Permits & Licenses']
        ].map(([k, v]) => (
          <button
            key={k}
            className={tab === k ? 'selected' : ''}
            onClick={() => {
              setTab(k)
              setError('')
              setNotice('')
            }}
          >
            {v}
          </button>
        ))}
      </div>

      {notice && <div className="success">{notice}</div>}
      {error && <div className="error">{error}</div>}

      {tab === 'overview' && (
        <>
          <div className="stats">
            <div className="stat">
              <span className="stat-label">Applications</span>
              <div className="stat-value">{stats.applications ?? 0}</div>
              <small>All submitted service requests</small>
            </div>

            <div className="stat">
              <span className="stat-label">Pending Verification</span>
              <div className="stat-value">{stats.pending ?? 0}</div>
              <small>Awaiting officer / commissioner</small>
            </div>

            <div className="stat good">
              <span className="stat-label">Certificates Issued</span>
              <div className="stat-value">{stats.certificates ?? 0}</div>
              <small>Generated PDF certificates</small>
            </div>

            <div className="stat">
              <span className="stat-label">Active Permits</span>
              <div className="stat-value">{stats.permits ?? 0}</div>
              <small>Trade license records</small>
            </div>
          </div>

          <section className="panel">
            <div className="section-head">
              <h2>Recent Service Applications</h2>
              <button onClick={() => setTab('apply')}>Create Application</button>
            </div>
            <AppsTable apps={apps} select={choose} selected={selected} badge={badge} />
          </section>
        </>
      )}

      {tab === 'apply' && (
        <>
          <form className="panel form-grid" onSubmit={submit}>
            <div className="wide">
              <h2>Submit Certificate / Permit Application</h2>
              <p className="muted">
                Choose a citizen and service type. Required fields change automatically.
              </p>
            </div>

            <label>
              Citizen
              <select
                required
                value={citizenId}
                onChange={e => {
                  setCitizenId(e.target.value)
                  const c = citizens.find(x => String(x.id) === e.target.value)
                  if (c) setName(c.fullName)
                }}
              >
                <option value="">Select registered citizen</option>
                {citizens.map(c => (
                  <option key={c.id} value={c.id}>
                    {c.fullName} · {c.citizenCode}
                  </option>
                ))}
              </select>
            </label>

            <label>
              Applicant name
              <input required value={name} onChange={e => setName(e.target.value)} />
            </label>

            <label className="wide">
              Service type
              <select
                value={type}
                onChange={e => {
                  setType(e.target.value)
                  setForm({})
                }}
              >
                {types.map(([v, l]) => (
                  <option value={v} key={v}>{l}</option>
                ))}
              </select>
            </label>

            {fields[type].map(f => (
              <label key={f}>
                {f.replaceAll(/([A-Z])/g, ' $1').replace(/^./, x => x.toUpperCase())}
                <input
                  required
                  value={form[f] || ''}
                  type={f.toLowerCase().includes('date') ? 'date' : 'text'}
                  onChange={e => setForm({ ...form, [f]: e.target.value })}
                />
              </label>
            ))}

            <div className="form-actions">
              <button type="submit">Submit Application</button>
            </div>
          </form>

          <p className="muted">
            A citizen must be registered in Milestone 1 before applying.
          </p>
        </>
      )}

      {tab === 'queue' && (
        <div className="work-grid">
          <section className="panel">
            <div className="section-head">
              <h2>Officer / Commissioner Queue</h2>

              <label className="role-select">
                Act as
                <select
                  value={role}
                  onChange={e => setRole(e.target.value)}
                >
                  <option>OFFICER</option>
                  <option>COMMISSIONER</option>
                  <option>ADMIN</option>
                </select>
              </label>
            </div>

            <AppsTable
              apps={apps}
              select={choose}
              selected={selected}
              badge={badge}
            />
          </section>

          <section className="panel detail-panel">
            <h2>Application Details</h2>

            {!selected ? (
              <p className="muted">
                Select an application to review its documents and history.
              </p>
            ) : (
              <>
                <p><b>{selected}</b></p>

                <p>
                  Status: {badge(apps.find(a => a.application_number === selected)?.status)}
                </p>

                <h3>Documents</h3>

                {role !== 'ADMIN' && (
                  <form className="inline" onSubmit={upload}>
                    <select
                      value={docType}
                      onChange={e => setDocType(e.target.value)}
                    >
                      <option>ID_PROOF</option>
                      <option>ADDRESS_PROOF</option>
                      <option>HOSPITAL_RECORD</option>
                      <option>INCOME_PROOF</option>
                      <option>BUSINESS_PROOF</option>
                    </select>

                    <input
                      type="file"
                      accept=".pdf,image/*"
                      onChange={e => setFile(e.target.files[0])}
                    />

                    <button disabled={!file}>Upload</button>
                  </form>
                )}

                {docs.map(d => (
                  <div className="doc-row" key={d.id}>
                    <span>
                      {d.documentType} · {d.originalName} {badge(d.status)}
                    </span>

                    {role === 'OFFICER' && d.status === 'PENDING' && (
                      <span>
                        <button onClick={() => verify(d.id, 'VERIFIED')}>
                          Verify
                        </button>
                        {' '}
                        <button
                          className="danger"
                          onClick={() => verify(d.id, 'REJECTED')}
                        >
                          Reject
                        </button>
                      </span>
                    )}
                  </div>
                ))}

                <label>
                  Decision comment
                  <textarea
                    value={comment}
                    onChange={e => setComment(e.target.value)}
                    placeholder="Add a review note or rejection reason"
                  />
                </label>

                <div className="action-box">
                  {role === 'OFFICER' && (
                    <p className="muted">
                      Officer: Verify the uploaded documents. Once verification
                      is complete, the Commissioner can make the final decision.
                    </p>
                  )}

                  {role === 'COMMISSIONER' && (
                    <>
                      <button onClick={() => decide('APPROVE')}>
                        Approve & Issue Certificate
                      </button>

                      <button
                        className="danger"
                        onClick={() => decide('REJECT')}
                      >
                        Reject Application
                      </button>
                    </>
                  )}

                  {role === 'ADMIN' && (
                    <p className="muted">
                      Admin access: View application details and approval history.
                    </p>
                  )}
                </div>

                <h3>Approval History</h3>

                <ul className="timeline">
                  {history.map((h, i) => (
                    <li key={i}>
                      <b>{h.toStatus}</b>
                      <small>
                        {h.actionBy} · {h.actionRole} · {h.actionAt}
                      </small>
                      <p>{h.comment}</p>
                    </li>
                  ))}
                </ul>
              </>
            )}
          </section>
        </div>
      )}

      {tab === 'certificates' && (
        <section className="panel">
          <h2>Issued Certificates</h2>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Certificate No.</th>
                  <th>Issued To</th>
                  <th>Type</th>
                  <th>Issued At</th>
                  <th>Downloads</th>
                  <th>Actions</th>
                </tr>
              </thead>

              <tbody>
                {certs.map(c => (
                  <tr key={c.certificateNumber}>
                    <td>{c.certificateNumber}</td>
                    <td>{c.issuedTo}</td>
                    <td>{c.serviceType}</td>
                    <td>{String(c.issuedAt).slice(0, 10)}</td>
                    <td>{c.downloadCount}</td>
                    <td>
                      <button onClick={() => download(c.certificateNumber)}>
                        Download PDF
                      </button>
                      {' '}
                      <button
                        className="secondary"
                        onClick={async () => {
                          try {
                            const v = await req(
                              `/certificates/${c.certificateNumber}/verify`
                            )
                            setNotice(`${v.certificateNumber}: ${v.message}`)
                          } catch (e) {
                            setError(e.message)
                          }
                        }}
                      >
                        Verify
                      </button>
                    </td>
                  </tr>
                ))}

                {!certs.length && (
                  <tr>
                    <td colSpan="6" className="empty">
                      No certificates issued yet. Complete an application approval first.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {tab === 'permits' && (
        <section className="panel">
          <h2>Trade Licenses & Permit Tracking</h2>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Permit No.</th>
                  <th>Business</th>
                  <th>Category</th>
                  <th>Valid Until</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {permits.map(p => (
                  <tr key={p.permit_number}>
                    <td>{p.permit_number}</td>
                    <td>{p.business_name}</td>
                    <td>{p.trade_category}</td>
                    <td>{formatDate(p.valid_until)}</td>
                    <td>{badge(p.status)}</td>
                    <td>
                      <button onClick={() => renew(p.permit_number)}>
                        Renew 1 Year
                      </button>
                    </td>
                  </tr>
                ))}

                {!permits.length && (
                  <tr>
                    <td colSpan="6" className="empty">
                      No permits yet. Approve a Trade License application to create one.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </div>
  )
}

function AppsTable({ apps, select, selected, badge }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Application</th>
            <th>Applicant</th>
            <th>Service</th>
            <th>Status</th>
            <th>Certificate</th>
          </tr>
        </thead>

        <tbody>
          {apps.map(a => (
            <tr
              key={a.application_number}
              className={selected === a.application_number ? 'selected' : ''}
              onClick={() => select(a.application_number)}
            >
              <td>{a.application_number}</td>
              <td>{a.applicant_name}</td>
              <td>{a.service_type?.replaceAll('_', ' ')}</td>
              <td>{badge(a.status)}</td>
              <td>{a.certificate_number || '—'}</td>
            </tr>
          ))}

          {!apps.length && (
            <tr>
              <td colSpan="5" className="empty">
                No applications found.
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  )
}
