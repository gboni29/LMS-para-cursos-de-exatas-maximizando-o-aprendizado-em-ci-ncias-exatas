import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function LoginPage() {
  const [email, setEmail] = useState('professor@lms.com');
  const [senha, setSenha] = useState('senha123');
  const [erro, setErro] = useState('');
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    setLoading(true);
    try {
      const user = await login(email, senha);
      navigate(user.role === 'PROFESSOR' ? '/professor' : '/aluno');
    } catch (err) {
      setErro(err.response?.data?.message || 'Não foi possível entrar. Verifique suas credenciais.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <h2>LMS Ciências Exatas</h2>
        <p className="muted" style={{ marginBottom: 16 }}>Entre com seu e-mail e senha.</p>
        {erro && <div className="error-box">{erro}</div>}
        <form onSubmit={handleSubmit}>
          <div className="field">
            <label>E-mail</label>
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </div>
          <div className="field">
            <label>Senha</label>
            <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
          </div>
          <button type="submit" disabled={loading} style={{ width: '100%' }}>
            {loading ? 'Entrando...' : 'Entrar'}
          </button>
        </form>
        <div className="muted" style={{ marginTop: 16 }}>
          <strong>Contas de exemplo</strong> (senha: senha123)<br />
          professor@lms.com<br />
          aluno1@lms.com / aluno2@lms.com / aluno3@lms.com
        </div>
      </div>
    </div>
  );
}
