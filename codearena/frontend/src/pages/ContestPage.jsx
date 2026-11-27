import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../api'
import { useAuth } from '../auth'
import { clock, when } from '../util'

export default function ContestPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const [c, setC] = useState(null)
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')
  const [skew, setSkew] = useState(0)
  const [now, setNow] = useState(Date.now())

  const load = useCallback(() => api.contest(id).then((d) => { setC(d); setSkew(new Date(d.serverTime) - Date.now()) }).catch((e) => setError(e.message)), [id])
  useEffect(() => { load() }, [load])
  useEffect(() => {
    const t = setInterval(() => setNow(Date.now()), 1000)
    const lb = () => api.leaderboard(id).then(setRows).catch(() => {})
    lb(); const l = setInterval(lb, 15000)
    return () => { clearInterval(t); clearInterval(l) }
  }, [id])

  if (error && !c) return <p className="error">{error}</p>
  if (!c) return <p className="empty">Loading…</p>
  const s = c.summary
  const server = now + skew
  const started = server >= new Date(s.startsAt)
  const ended = server >= new Date(s.endsAt)
  const left = c.deadline ? new Date(c.deadline) - server : null

  async function join() { setError(''); try { setC(await api.join(id)) } catch (e) { setError(e.message) } }

  return (
    <>
      <h1>{s.title}</h1>
      <p className="meta">{when(s.startsAt)} to {when(s.endsAt)}{s.durationMinutes ? ` · each candidate gets ${s.durationMinutes} minutes once they start` : ''}</p>
      <p className="desc">{c.description}</p>
      {error && <p className="error" role="alert">{error}</p>}

      {!started && <p className="notice">Starts in {clock(new Date(s.startsAt) - server)}. Problems unlock when it opens.</p>}
      {started && !ended && !c.joined && (user
        ? <button className="primary" onClick={join}>{s.kind === 'ASSESSMENT' ? 'Start assessment' : 'Join contest'}</button>
        : <p><Link to="/signin">Sign in</Link> to take part.</p>)}
      {c.joined && left !== null && <p className="timer" aria-live="off">{left > 0 ? `${clock(left)} left` : 'Time is up'}</p>}

      {c.problems.length > 0 && (
        <>
          <h2>Problems</h2>
          <table className="table">
            <thead><tr><th scope="col">Problem</th><th scope="col">Difficulty</th><th scope="col">Points</th></tr></thead>
            <tbody>
              {c.problems.map((p) => (
                <tr key={p.problemId}>
                  <td>{c.joined ? <Link to={`/problems/${p.slug}?contest=${s.id}`}>{p.title}</Link> : p.title}</td>
                  <td><span className={`diff ${p.difficulty}`}>{p.difficulty.toLowerCase()}</span></td>
                  <td>{p.points}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </>
      )}

      <h2>Leaderboard</h2>
      {rows.length === 0 ? <p className="empty">No scores yet.</p> : (
        <table className="table">
          <thead><tr><th scope="col">#</th><th scope="col">Name</th><th scope="col">Score</th><th scope="col">Solved</th><th scope="col">Penalty (min)</th></tr></thead>
          <tbody>{rows.map((r) => <tr key={r.userId} className={user && r.userId === user.id ? 'me' : ''}><td>{r.rank}</td><td>{r.name}</td><td>{r.score}</td><td>{r.solved}</td><td>{r.penaltyMinutes}</td></tr>)}</tbody>
        </table>
      )}
    </>
  )
}
