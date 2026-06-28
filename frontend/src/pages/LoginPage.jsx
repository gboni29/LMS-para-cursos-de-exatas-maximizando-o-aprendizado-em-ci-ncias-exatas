import { useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import ThemeToggle from '../components/ThemeToggle';

const ease = [0.22, 1, 0.36, 1];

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

  function fillDemoAccount(type) {
    setEmail(type === 'professor' ? 'professor@lms.com' : 'aluno1@lms.com');
    setSenha('senha123');
    setErro('');
  }

  return (
    <main className="login-page">
      <div className="login-glow login-glow-one" />
      <div className="login-glow login-glow-two" />
      <div className="login-theme"><ThemeToggle /></div>

      <section className="login-shell">
        <motion.div className="login-story" initial={{ opacity: 0, x: -28 }} animate={{ opacity: 1, x: 0 }} transition={{ duration: 0.75, ease }}>
          <div className="login-brand"><span className="brand-mark large">∑</span><span>Conecta Exatas</span></div>
          <div className="story-content">
            <span className="eyebrow">Conhecimento em movimento</span>
            <h1>O ponto de encontro entre quem ensina e quem quer ir além.</h1>
            <p>Disciplinas, atividades e resultados em um espaço feito para aproximar professores e alunos.</p>
            <div className="connection-card">
              <div className="avatar-stack" aria-hidden="true"><span>AG</span><span>AB</span><span>BS</span></div>
              <div><strong>Uma jornada compartilhada</strong><small>Acompanhe, pratique e evolua em conjunto.</small></div>
            </div>
          </div>
          <div className="formula formula-one">x² + y²</div>
          <div className="formula formula-two">∫ f(x) dx</div>
          <div className="formula formula-three">Δ = b² − 4ac</div>
        </motion.div>

        <motion.div className="login-panel" initial={{ opacity: 0, y: 24, scale: 0.98 }} animate={{ opacity: 1, y: 0, scale: 1 }} transition={{ duration: 0.65, delay: 0.12, ease }}>
          <div className="login-card">
            <div className="login-heading">
              <span className="mobile-brand">∑ Conecta Exatas</span>
              <h2>Que bom ter você aqui.</h2>
              <p>Entre para continuar sua jornada de aprendizagem.</p>
            </div>
            <AnimatePresence initial={false}>
              {erro && <motion.div className="error-box" initial={{ opacity: 0, height: 0 }} animate={{ opacity: 1, height: 'auto' }} exit={{ opacity: 0, height: 0 }}>{erro}</motion.div>}
            </AnimatePresence>
            <form onSubmit={handleSubmit}>
              <div className="field">
                <label htmlFor="email">E-mail</label>
                <input id="email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="seu@email.com" autoComplete="email" required />
              </div>
              <div className="field">
                <label htmlFor="senha">Senha</label>
                <input id="senha" type="password" value={senha} onChange={(e) => setSenha(e.target.value)} placeholder="Sua senha" autoComplete="current-password" required />
              </div>
              <motion.button className="login-submit" type="submit" disabled={loading} whileHover={{ y: -2 }} whileTap={{ scale: 0.98 }}>
                {loading ? <><span className="spinner" /> Entrando...</> : <>Entrar <span aria-hidden="true">→</span></>}
              </motion.button>
            </form>
            <div className="demo-area">
              <span>Experimentar com uma conta de demonstração</span>
              <div className="demo-buttons">
                <button type="button" className="demo-button" onClick={() => fillDemoAccount('professor')}><span>✦</span><div><strong>Professor</strong><small>Gerenciar turmas</small></div></button>
                <button type="button" className="demo-button" onClick={() => fillDemoAccount('aluno')}><span>↗</span><div><strong>Aluno</strong><small>Realizar atividades</small></div></button>
              </div>
              <small className="demo-hint">As contas de teste usam a senha <strong>senha123</strong>.</small>
            </div>
          </div>
        </motion.div>
      </section>
    </main>
  );
}
