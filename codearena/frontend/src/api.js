const TOKEN_KEY = 'ca_token'
export const getToken = () => localStorage.getItem(TOKEN_KEY)
export const setToken = (t) => (t ? localStorage.setItem(TOKEN_KEY, t) : localStorage.removeItem(TOKEN_KEY))

async function request(path, { method = 'GET', body } = {}) {
  const headers = {}
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`
  if (body) headers['Content-Type'] = 'application/json'
  const res = await fetch(`/api${path}`, { method, headers, body: body ? JSON.stringify(body) : undefined })
  if (res.status === 401 && token) { setToken(null); window.dispatchEvent(new Event('ca-logout')) }
  if (!res.ok) {
    let msg = 'Something went wrong. Try again.'
    try { msg = (await res.json()).error || msg } catch { /* non-JSON error */ }
    throw new Error(msg)
  }
  return res.status === 204 || res.headers.get('content-length') === '0' ? null : res.json().catch(() => null)
}

export const api = {
  register: (b) => request('/auth/register', { method: 'POST', body: b }),
  login: (b) => request('/auth/login', { method: 'POST', body: b }),
  languages: () => request('/languages'),
  problems: (difficulty) => request(`/problems${difficulty ? `?difficulty=${difficulty}` : ''}`),
  problem: (slug) => request(`/problems/${slug}`),
  submit: (b) => request('/submissions', { method: 'POST', body: b }),
  submission: (id) => request(`/submissions/${id}`),
  mySubmissions: (problemId) => request(`/submissions/mine${problemId ? `?problemId=${problemId}` : ''}`),
  contests: () => request('/contests'),
  contest: (id) => request(`/contests/${id}`),
  join: (id) => request(`/contests/${id}/join`, { method: 'POST' }),
  leaderboard: (id) => request(`/contests/${id}/leaderboard`),
  adminProblems: () => request('/admin/problems'),
  createProblem: (b) => request('/admin/problems', { method: 'POST', body: b }),
  setProblemPublished: (id, v) => request(`/admin/problems/${id}/published?value=${v}`, { method: 'POST' }),
  createContest: (b) => request('/admin/contests', { method: 'POST', body: b }),
  setContestPublished: (id, v) => request(`/admin/contests/${id}/published?value=${v}`, { method: 'POST' }),
}
