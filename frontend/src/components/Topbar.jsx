import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import ThemeToggle from './ThemeToggle';
import NotificationsMenu from './NotificationsMenu';

export default function Topbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login');
  }

  return (
    <header className="topbar">
      <div className="brand">
        <span className="brand-mark" aria-hidden="true">∑</span>
        <div>
          <div className="title">Conecta Exatas</div>
          <span className="brand-caption">Aprender é construir junto</span>
        </div>
      </div>
      <div className="user">
        <div className="user-copy">
          <strong>{user?.nome}</strong>
          <span>{user?.role === 'PROFESSOR' ? 'Professor' : 'Aluno'}</span>
        </div>
        <NotificationsMenu />
        <ThemeToggle compact />
        <button className="secondary" onClick={handleLogout}>Sair</button>
      </div>
    </header>
  );
}
