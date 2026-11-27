import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { STATUS_LABEL, when } from '../util'

export default function MySubmissions() {
  const [list, setList] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => { api.mySubmissions().then(setList).catch((e) => setError(e.message)) }, [])
  if (!list) return <p className="empty">{error || 'Loading…'}</p>
  return (
    <>
      <h1>My submissions</h1>
      {list.length === 0 && <p className="empty">You haven't submitted anything yet. <Link to="/">Pick a problem</Link></p>}
      {list.length > 0 && (
        <table className="table">
          <thead><tr><th scope="col">When</th><th scope="col">Problem</th><th scope="col">Language</th><th scope="col">Result</th><th scope="col">Tests</th></tr></thead>
          <tbody>
            {list.map((s) => (
              <tr key={s.id}>
                <td>{when(s.createdAt)}</td>
                <td><Link to={`/problems/${s.problemSlug}`}>{s.problemTitle}</Link></td>
                <td>{s.language}</td>
                <td><span className={`dot ${s.status}`} />{STATUS_LABEL[s.status]}</td>
                <td>{s.passed}/{s.total}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
