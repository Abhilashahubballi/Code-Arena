import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import CodeMirror from '@uiw/react-codemirror'
import { python } from '@codemirror/lang-python'
import { cpp } from '@codemirror/lang-cpp'
import { java } from '@codemirror/lang-java'
import { javascript } from '@codemirror/lang-javascript'
import { api } from '../api'
import { useAuth } from '../auth'
import { STARTERS, isFinal, STATUS_LABEL, when } from '../util'
import Lanes from './Lanes'

const EXT = { python: [python()], cpp: [cpp()], c: [cpp()], java: [java()], javascript: [javascript()], go: [] }
const dark = window.matchMedia('(prefers-color-scheme: dark)').matches

export default function ProblemPage() {
  const { slug } = useParams()
  const [params] = useSearchParams()
  const contestId = params.get('contest') ? Number(params.get('contest')) : null
  const { user } = useAuth()
  const nav = useNavigate()
  const [problem, setProblem] = useState(null)
  const [langs, setLangs] = useState([])
  const [lang, setLang] = useState(() => localStorage.getItem('ca_lang') || 'python')
  const [code, setCode] = useState('')
  const [result, setResult] = useState(null)
  const [history, setHistory] = useState([])
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const poll = useRef(null)

  useEffect(() => { api.languages().then(setLangs).catch(() => {}) }, [])
  useEffect(() => {
    setProblem(null); setResult(null); setError('')
    api.problem(slug).then((p) => {
      setProblem(p)
      setCode(localStorage.getItem(`ca_code_${p.id}_${lang}`) || STARTERS[lang])
      if (user) api.mySubmissions(p.id).then(setHistory).catch(() => {})
    }).catch((e) => setError(e.message))
    return () => clearTimeout(poll.current)
  }, [slug])

  const changeLang = (l) => {
    if (problem) localStorage.setItem(`ca_code_${problem.id}_${lang}`, code)
    setLang(l); localStorage.setItem('ca_lang', l)
    setCode(problem ? localStorage.getItem(`ca_code_${problem.id}_${l}`) || STARTERS[l] : STARTERS[l])
  }
  const edit = (v) => { setCode(v); if (problem) localStorage.setItem(`ca_code_${problem.id}_${lang}`, v) }

  async function submit() {
    if (!user) return nav('/signin')
    setBusy(true); setError('')
    try {
      let s = await api.submit({ problemId: problem.id, contestId, language: lang, sourceCode: code })
      setResult(s)
      const started = Date.now()
      const tick = async () => {
        try { s = await api.submission(s.id); setResult(s) } catch { /* keep polling */ }
        if (!isFinal(s.status) && Date.now() - started < 180_000) poll.current = setTimeout(tick, 1000)
        else { setBusy(false); api.mySubmissions(problem.id).then(setHistory).catch(() => {}) }
      }
      poll.current = setTimeout(tick, 800)
    } catch (e) { setError(e.message); setBusy(false) }
  }

  if (error && !problem) return <main><p className="error">{error}</p></main>
  if (!problem) return <main><p className="empty">Loading…</p></main>
  return (
    <div className="split">
      <section className="pane statement">
        {contestId && <p className="notice">Contest mode. <Link to={`/contests/${contestId}`}>Back to the contest</Link></p>}
        <h1>{problem.title}</h1>
        <p className="meta"><span className={`diff ${problem.difficulty}`}>{problem.difficulty.toLowerCase()}</span> · {problem.timeLimitMs} ms · {Math.round(problem.memoryLimitKb / 1024)} MB</p>
        <div className="text">{problem.statement}</div>
        {problem.samples.map((s, i) => (
          <div className="sample" key={i}>
            <h3>Sample {i + 1}</h3>
            <div className="io"><div><span className="meta">Input</span><pre>{s.input}</pre></div><div><span className="meta">Output</span><pre>{s.expectedOutput}</pre></div></div>
          </div>
        ))}
        {history.length > 0 && (
          <>
            <h3>Your recent submissions</h3>
            <ul className="history">
              {history.slice(0, 8).map((h) => (
                <li key={h.id}><span className={`dot ${h.status}`} />{STATUS_LABEL[h.status]} · {h.language} · {when(h.createdAt)}</li>
              ))}
            </ul>
          </>
        )}
      </section>
      <section className="pane editor">
        <div className="row spread">
          <select value={lang} onChange={(e) => changeLang(e.target.value)} aria-label="Language" style={{ width: 'auto' }}>
            {langs.map((l) => <option key={l.key} value={l.key}>{l.label}</option>)}
          </select>
          <button className="primary" disabled={busy} onClick={submit}>{busy ? 'Judging…' : 'Submit'}</button>
        </div>
        <CodeMirror value={code} height="46vh" theme={dark ? 'dark' : 'light'} extensions={EXT[lang] || []} onChange={edit}
          basicSetup={{ lineNumbers: true, foldGutter: false }} />
        {error && <p className="error" role="alert">{error}</p>}
        {result && <Lanes s={result} />}
      </section>
    </div>
  )
}
