import { STATUS_LABEL, isFinal } from '../util'

/** One cell per test case: passed (green), the test that failed (red), not run (grey). Hidden tests show no data. */
export default function Lanes({ s }) {
  const total = s.total || 0
  const failed = s.status !== 'ACCEPTED' && isFinal(s.status) && s.status !== 'INTERNAL_ERROR' ? s.passed : -1
  return (
    <div className={`result ${s.status}`} role="status" aria-live="polite">
      <div className="result-head">
        <b>{STATUS_LABEL[s.status]}</b>
        {isFinal(s.status) && total > 0 && <span>{s.passed}/{total} tests passed</span>}
        {s.timeMs != null && <span>{s.timeMs} ms</span>}
        {s.memoryKb != null && <span>{(s.memoryKb / 1024).toFixed(1)} MB</span>}
      </div>
      {total > 0 && (
        <div className="lanes" aria-hidden="true">
          {Array.from({ length: total }, (_, i) => (
            <i key={i} className={i < s.passed ? 'pass' : i === failed ? 'fail' : isFinal(s.status) ? 'skip' : 'pending'} />
          ))}
        </div>
      )}
      {!isFinal(s.status) && <p className="meta">Judging your code…</p>}
      {s.message && <pre className="message">{s.message}</pre>}
    </div>
  )
}
