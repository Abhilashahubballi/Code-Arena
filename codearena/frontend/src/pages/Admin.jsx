import { useEffect, useState } from 'react'
import { api } from '../api'

const blankProblem = { slug: '', title: '', statement: '', difficulty: 'EASY', timeLimitMs: 2000, memoryLimitKb: 262144, published: false,
  tests: [{ input: '', expectedOutput: '', sample: true }] }
const blankContest = { title: '', description: '', kind: 'CONTEST', startsAt: '', endsAt: '', durationMinutes: 90, published: false, problems: [] }

export default function Admin() {
  const [problems, setProblems] = useState([])
  const [p, setP] = useState(blankProblem)
  const [c, setC] = useState(blankContest)
  const [msg, setMsg] = useState({ ok: true, text: '' })
  const load = () => api.adminProblems().then(setProblems).catch((e) => setMsg({ ok: false, text: e.message }))
  useEffect(() => { load() }, [])
  const report = (ok, text) => setMsg({ ok, text })

  const setTest = (i, k, v) => setP({ ...p, tests: p.tests.map((t, j) => (j === i ? { ...t, [k]: v } : t)) })

  async function saveProblem(e) {
    e.preventDefault()
    try { await api.createProblem({ ...p, timeLimitMs: Number(p.timeLimitMs), memoryLimitKb: Number(p.memoryLimitKb) }); setP(blankProblem); load(); report(true, 'Problem saved.') }
    catch (err) { report(false, err.message) }
  }
  async function saveContest(e) {
    e.preventDefault()
    if (c.problems.length === 0) return report(false, 'Pick at least one problem for the contest.')
    try {
      await api.createContest({ ...c, startsAt: new Date(c.startsAt).toISOString(), endsAt: new Date(c.endsAt).toISOString(),
        durationMinutes: c.kind === 'ASSESSMENT' ? Number(c.durationMinutes) : null })
      setC(blankContest); report(true, 'Contest saved.')
    } catch (err) { report(false, err.message) }
  }
  const toggleProblem = (id) => setC({ ...c, problems: c.problems.some((x) => x.problemId === id)
    ? c.problems.filter((x) => x.problemId !== id) : [...c.problems, { problemId: id, points: 100 }] })

  return (
    <>
      <h1>Admin</h1>
      {msg.text && <p className={msg.ok ? 'ok' : 'error'} role="status">{msg.text}</p>}

      <h2>Problems</h2>
      <table className="table">
        <thead><tr><th scope="col">ID</th><th scope="col">Title</th><th scope="col">Status</th><th scope="col"><span className="sr">Action</span></th></tr></thead>
        <tbody>{problems.map((x) => (
          <tr key={x.id}><td>{x.id}</td><td>{x.title}</td><td>{x.published ? 'Published' : 'Hidden'}</td>
            <td><button onClick={() => api.setProblemPublished(x.id, !x.published).then(load)}>{x.published ? 'Hide' : 'Publish'}</button></td></tr>
        ))}</tbody>
      </table>

      <h2>New problem</h2>
      <form className="card" onSubmit={saveProblem}>
        <div className="row">
          <label>Title<input required value={p.title} onChange={(e) => setP({ ...p, title: e.target.value })} /></label>
          <label>Slug (lowercase-with-dashes)<input required pattern="[a-z0-9]+(-[a-z0-9]+)*" value={p.slug} onChange={(e) => setP({ ...p, slug: e.target.value })} /></label>
          <label>Difficulty<select value={p.difficulty} onChange={(e) => setP({ ...p, difficulty: e.target.value })}><option>EASY</option><option>MEDIUM</option><option>HARD</option></select></label>
        </div>
        <label>Statement (plain text)<textarea required rows={8} value={p.statement} onChange={(e) => setP({ ...p, statement: e.target.value })} /></label>
        <div className="row">
          <label>Time limit (ms)<input type="number" min="100" max="10000" value={p.timeLimitMs} onChange={(e) => setP({ ...p, timeLimitMs: e.target.value })} /></label>
          <label>Memory limit (KB)<input type="number" min="16384" max="512000" value={p.memoryLimitKb} onChange={(e) => setP({ ...p, memoryLimitKb: e.target.value })} /></label>
          <label className="check"><input type="checkbox" checked={p.published} onChange={(e) => setP({ ...p, published: e.target.checked })} /> Publish now</label>
        </div>
        <h3>Test cases</h3>
        {p.tests.map((t, i) => (
          <div className="row" key={i}>
            <label>Input<textarea rows={3} value={t.input} onChange={(e) => setTest(i, 'input', e.target.value)} /></label>
            <label>Expected output<textarea rows={3} value={t.expectedOutput} onChange={(e) => setTest(i, 'expectedOutput', e.target.value)} /></label>
            <label className="check"><input type="checkbox" checked={t.sample} onChange={(e) => setTest(i, 'sample', e.target.checked)} /> Show as sample</label>
            {p.tests.length > 1 && <button type="button" onClick={() => setP({ ...p, tests: p.tests.filter((_, j) => j !== i) })}>Remove</button>}
          </div>
        ))}
        <div className="row">
          <button type="button" onClick={() => setP({ ...p, tests: [...p.tests, { input: '', expectedOutput: '', sample: false }] })}>Add test case</button>
          <button className="primary">Save problem</button>
        </div>
      </form>

      <h2>New contest or assessment</h2>
      <form className="card" onSubmit={saveContest}>
        <div className="row">
          <label>Title<input required value={c.title} onChange={(e) => setC({ ...c, title: e.target.value })} /></label>
          <label>Type<select value={c.kind} onChange={(e) => setC({ ...c, kind: e.target.value })}><option value="CONTEST">Contest (shared clock)</option><option value="ASSESSMENT">Assessment (personal timer)</option></select></label>
          {c.kind === 'ASSESSMENT' && <label>Minutes per candidate<input type="number" min="1" max="1440" value={c.durationMinutes} onChange={(e) => setC({ ...c, durationMinutes: e.target.value })} /></label>}
        </div>
        <label>Description<textarea rows={3} value={c.description} onChange={(e) => setC({ ...c, description: e.target.value })} /></label>
        <div className="row">
          <label>Opens<input type="datetime-local" required value={c.startsAt} onChange={(e) => setC({ ...c, startsAt: e.target.value })} /></label>
          <label>Closes<input type="datetime-local" required value={c.endsAt} onChange={(e) => setC({ ...c, endsAt: e.target.value })} /></label>
          <label className="check"><input type="checkbox" checked={c.published} onChange={(e) => setC({ ...c, published: e.target.checked })} /> Publish now</label>
        </div>
        <h3>Problems and points</h3>
        {problems.map((x) => {
          const sel = c.problems.find((y) => y.problemId === x.id)
          return (
            <div className="row" key={x.id}>
              <label className="check"><input type="checkbox" checked={!!sel} onChange={() => toggleProblem(x.id)} /> {x.title}</label>
              {sel && <input aria-label={`Points for ${x.title}`} type="number" min="1" style={{ width: 90 }} value={sel.points}
                onChange={(e) => setC({ ...c, problems: c.problems.map((y) => (y.problemId === x.id ? { ...y, points: Number(e.target.value) } : y)) })} />}
            </div>
          )
        })}
        <button className="primary">Save contest</button>
      </form>
    </>
  )
}
