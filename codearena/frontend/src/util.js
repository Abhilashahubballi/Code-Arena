export const STARTERS = {
  python: 'import sys\n\ndef main():\n    data = sys.stdin.read().split()\n    print(len(data))\n\nmain()\n',
  cpp: '#include <bits/stdc++.h>\nusing namespace std;\n\nint main() {\n    ios::sync_with_stdio(false);\n    cin.tie(nullptr);\n    return 0;\n}\n',
  java: 'import java.util.*;\n\npublic class Main {\n    public static void main(String[] args) {\n        Scanner in = new Scanner(System.in);\n    }\n}\n',
  c: '#include <stdio.h>\n\nint main(void) {\n    return 0;\n}\n',
  javascript: "const lines = require('fs').readFileSync(0, 'utf8').split('\\n');\n",
  go: 'package main\n\nimport (\n\t"bufio"\n\t"fmt"\n\t"os"\n)\n\nfunc main() {\n\tin := bufio.NewReader(os.Stdin)\n\tvar n int\n\tfmt.Fscan(in, &n)\n}\n',
}
export const STATUS_LABEL = {
  QUEUED: 'Queued', RUNNING: 'Running', ACCEPTED: 'Accepted', WRONG_ANSWER: 'Wrong answer', TIME_LIMIT: 'Time limit exceeded',
  RUNTIME_ERROR: 'Runtime error', COMPILE_ERROR: 'Compile error', INTERNAL_ERROR: 'Judge error',
}
export const isFinal = (s) => s !== 'QUEUED' && s !== 'RUNNING'
export const when = (iso) => new Date(iso).toLocaleString('en-IN', { day: 'numeric', month: 'short', hour: 'numeric', minute: '2-digit' })
export const clock = (ms) => {
  const s = Math.max(0, Math.floor(ms / 1000)); const h = Math.floor(s / 3600); const m = Math.floor((s % 3600) / 60)
  return `${h > 0 ? `${h}:` : ''}${String(m).padStart(h > 0 ? 2 : 1, '0')}:${String(s % 60).padStart(2, '0')}`
}
