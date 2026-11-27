import { createContext, useContext, useEffect, useState } from 'react'
import { api, getToken, setToken } from './api'

const Ctx = createContext(null)
export const useAuth = () => useContext(Ctx)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return getToken() ? JSON.parse(localStorage.getItem('ca_user')) : null } catch { return null }
  })
  useEffect(() => {
    const out = () => setUser(null)
    window.addEventListener('ca-logout', out)
    return () => window.removeEventListener('ca-logout', out)
  }, [])
  const done = (res) => { setToken(res.token); localStorage.setItem('ca_user', JSON.stringify(res.user)); setUser(res.user) }
  return (
    <Ctx.Provider value={{
      user, isAdmin: user?.role === 'ADMIN',
      login: async (b) => done(await api.login(b)),
      register: async (b) => done(await api.register(b)),
      logout: () => { setToken(null); localStorage.removeItem('ca_user'); setUser(null) },
    }}>{children}</Ctx.Provider>
  )
}
