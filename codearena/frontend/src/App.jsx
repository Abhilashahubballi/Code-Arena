import { Suspense, lazy } from 'react'
import { Link, NavLink, Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './auth'
import Problems from './pages/Problems'
const ProblemPage = lazy(() => import('./pages/ProblemPage')) // keeps the editor out of the main bundle
import Contests from './pages/Contests'
import ContestPage from './pages/ContestPage'
import MySubmissions from './pages/MySubmissions'
import AuthPage from './pages/AuthPage'
import Admin from './pages/Admin'

function Guard({ children, admin }) {
  const { user, isAdmin } = useAuth()
  if (!user) return <Navigate to="/signin" replace />
  if (admin && !isAdmin) return <Navigate to="/" replace />
  return children
}

export default function App() {
  const { user, isAdmin, logout } = useAuth()
  return (
    <>
      <header className="top">
        <Link to="/" className="brand">CodeArena</Link>
        <nav>
          <NavLink to="/" end>Problems</NavLink>
          <NavLink to="/contests">Contests</NavLink>
          {user && <NavLink to="/submissions">My submissions</NavLink>}
          {isAdmin && <NavLink to="/admin">Admin</NavLink>}
          {user ? <button className="link" onClick={logout}>Sign out ({user.name.split(' ')[0]})</button> : <NavLink to="/signin">Sign in</NavLink>}
        </nav>
      </header>
      <Routes>
        <Route path="/" element={<main><Problems /></main>} />
        <Route path="/problems/:slug" element={<Suspense fallback={<main><p className="empty">Loading editor…</p></main>}><ProblemPage /></Suspense>} />
        <Route path="/contests" element={<main><Contests /></main>} />
        <Route path="/contests/:id" element={<main><ContestPage /></main>} />
        <Route path="/signin" element={<main><AuthPage /></main>} />
        <Route path="/submissions" element={<main><Guard><MySubmissions /></Guard></main>} />
        <Route path="/admin" element={<main><Guard admin><Admin /></Guard></main>} />
        <Route path="*" element={<main><p className="empty">That page doesn't exist. <Link to="/">Browse problems</Link></p></main>} />
      </Routes>
    </>
  )
}
