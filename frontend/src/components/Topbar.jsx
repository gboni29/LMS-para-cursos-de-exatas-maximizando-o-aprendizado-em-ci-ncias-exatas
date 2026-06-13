import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function Topbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login');
  }

  return (
    <div className="topbar">
      <div className="title">LMS Ciências Exatas</div>
      <div className="user">
        <span>{user?.nome} ({user?.role === 'PROFESSOR' ? 'Professor' : 'Aluno'})</span>
        <button className="secondary" onClick={handleLogout}>Sair</button>
      </div>
    </div>
  );
}
