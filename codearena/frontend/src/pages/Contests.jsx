import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { when } from '../util'

const phase = (c) => { const n = Date.now(); return n < new Date(c.startsAt) ? 'Upcoming' : n < new Date(c.endsAt) ? 'Live' : 'Ended' }

export default function Contests() {
  const [list, setList] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => { api.contests().then(setList).catch((e) => setError(e.message)) }, [])
  return (
    <>
      <h1>Contests and assessments</h1>
      {error && <p className="error">{error}</p>}
      {!list && !error && <p className="empty">Loading…</p>}
      {list?.length === 0 && <p className="empty">Nothing scheduled yet.</p>}
      {list?.map((c) => (
        <Link to={`/contests/${c.id}`} className="card contest" key={c.id}>
          <div><h3>{c.title}</h3><p className="meta">{when(c.startsAt)} to {when(c.endsAt)}{c.durationMinutes ? ` · ${c.durationMinutes} min timer` : ''}</p></div>
          <span className={`pill ${phase(c)}`}>{c.kind === 'ASSESSMENT' ? 'Assessment' : 'Contest'} · {phase(c)}</span>
        </Link>
      ))}
    </>
  )
}
