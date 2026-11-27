import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'

export default function Problems() {
  const [difficulty, setDifficulty] = useState('')
  const [list, setList] = useState(null)
  const [error, setError] = useState('')
  useEffect(() => { api.problems(difficulty).then(setList).catch((e) => setError(e.message)) }, [difficulty])
  return (
    <>
      <div className="row spread">
        <h1>Problems</h1>
        <select value={difficulty} onChange={(e) => setDifficulty(e.target.value)} aria-label="Difficulty" style={{ width: 'auto' }}>
          <option value="">All difficulties</option><option value="EASY">Easy</option><option value="MEDIUM">Medium</option><option value="HARD">Hard</option>
        </select>
      </div>
      {error && <p className="error">{error}</p>}
      {!list && !error && <p className="empty">Loading problems…</p>}
      {list?.length === 0 && <p className="empty">No problems here yet.</p>}
      {list?.length > 0 && (
        <table className="table">
          <thead><tr><th scope="col"><span className="sr">Solved</span></th><th scope="col">Title</th><th scope="col">Difficulty</th></tr></thead>
          <tbody>
            {list.map((p) => (
              <tr key={p.id}>
                <td className="solved">{p.solved ? <span title="Solved" aria-label="Solved">✔</span> : ''}</td>
                <td><Link to={`/problems/${p.slug}`}>{p.title}</Link></td>
                <td><span className={`diff ${p.difficulty}`}>{p.difficulty.toLowerCase()}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}
