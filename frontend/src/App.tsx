import { Link, Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import QuestionDetail from './pages/QuestionDetail';
import AskQuestion from './pages/AskQuestion';

export default function App() {
  const { displayName, logout, token } = useAuth();

  return (
    <>
      <header className="app-header">
        <h1>
          <Link to="/" style={{ color: 'inherit' }}>
            Answer Fission
          </Link>
        </h1>
        <nav>
          <Link to="/">Questions</Link>
          {token && <Link to="/ask">Ask</Link>}
          {!token && (
            <>
              <Link to="/login">Log in</Link>
              <Link to="/register">Sign up</Link>
            </>
          )}
          {token && (
            <>
              <span style={{ opacity: 0.9 }}>{displayName}</span>
              <button type="button" className="btn btn-sm" onClick={logout} style={{ background: '#fff', color: '#0b3d5c' }}>
                Log out
              </button>
            </>
          )}
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={token ? <Navigate to="/" replace /> : <Login />} />
          <Route path="/register" element={token ? <Navigate to="/" replace /> : <Register />} />
          <Route path="/ask" element={token ? <AskQuestion /> : <Navigate to="/login" replace />} />
          <Route path="/questions/:id" element={<QuestionDetail />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
    </>
  );
}
