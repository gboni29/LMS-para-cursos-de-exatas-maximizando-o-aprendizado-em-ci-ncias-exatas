import { useEffect, useState } from 'react';
import api from '../../api/client';
import submissoesApi from '../../api/submissoesClient';
import SubmissaoRunner from './SubmissaoRunner';
import { useAuth } from '../../auth/AuthContext';

export default function AtividadesTab() {
  const { user } = useAuth();
  const [disciplinas, setDisciplinas] = useState([]);
  const [atividades, setAtividades] = useState([]);
  const [erro, setErro] = useState('');
  const [ativo, setAtivo] = useState(null);

  async function carregar() {
    api.get('/aluno/disciplinas').then((res) => setDisciplinas(res.data)).catch(() => {});
    try {
      const [atividadesResponse, submissoesResponse] = await Promise.all([
        api.get('/aluno/atividades'),
        submissoesApi.get(`/submissoes/aluno/${user.id}`),
      ]);
      const porAtividade = new Map();
      submissoesResponse.data.forEach((s) => {
        const chave = `${s.tipoAtividade}-${s.atividadeId}`;
        if (!porAtividade.has(chave)) porAtividade.set(chave, s);
      });
      setAtividades(atividadesResponse.data.map((a) => {
        const submissao = porAtividade.get(`${a.tipo}-${a.id}`);
        return { ...a, status: submissao?.status === 'CORRIGIDA' ? 'ENTREGUE' : a.status.toUpperCase() };
      }));
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao carregar atividades');
    }
  }

  useEffect(() => {
    api.get('/aluno/disciplinas').then((res) => setDisciplinas(res.data)).catch(() => {});
    Promise.all([
      api.get('/aluno/atividades'),
      submissoesApi.get(`/submissoes/aluno/${user.id}`),
    ]).then(([atividadesResponse, submissoesResponse]) => {
      const porAtividade = new Map();
      submissoesResponse.data.forEach((s) => {
        const chave = `${s.tipoAtividade}-${s.atividadeId}`;
        if (!porAtividade.has(chave)) porAtividade.set(chave, s);
      });
      setAtividades(atividadesResponse.data.map((a) => {
        const submissao = porAtividade.get(`${a.tipo}-${a.id}`);
        return { ...a, status: submissao?.status === 'CORRIGIDA' ? 'ENTREGUE' : a.status.toUpperCase() };
      }));
    }).catch((err) => setErro(err.response?.data?.message || 'Erro ao carregar atividades'));
  }, [user.id]);

  if (ativo) {
    return <SubmissaoRunner tipo={ativo.tipo} atividadeId={ativo.id} titulo={ativo.titulo} onSair={() => { setAtivo(null); carregar(); }} />;
  }

  return (
    <div>
      <div className="card">
        <h3>Minhas disciplinas</h3>
        {erro && <div className="error-box">{erro}</div>}
        {disciplinas.length === 0 && <p className="muted">Você ainda não está matriculado em nenhuma disciplina.</p>}
        {disciplinas.map((d) => (
          <div className="list-item" key={d.id}>
            <div>
              <strong>{d.nome}</strong> <span className="muted">({d.codigo})</span>
              <div className="muted">Professor: {d.professorNome}</div>
            </div>
          </div>
        ))}
      </div>

      <div className="card">
        <h3>Atividades</h3>
        {atividades.length === 0 && <p className="muted">Nenhuma atividade disponível.</p>}
        {atividades.map((a) => (
          <div className="list-item" key={`${a.tipo}-${a.id}`}>
            <div>
              <strong>{a.titulo}</strong>{' '}
              <span className={`badge ${a.status.toLowerCase()}`}>{a.status}</span>{' '}
              {a.prazoProximo && <span className="badge destaque">Prazo em até 48h!</span>}
              <div className="muted">{a.disciplinaNome} — {a.tipo === 'QUESTIONARIO' ? 'Questionário' : 'Simulado'}</div>
              <div className="muted">Disponível: {formatar(a.dataDisponibilizacao)} · Prazo: {formatar(a.prazoEntrega)}</div>
            </div>
            <div className="actions">
              {a.status !== 'ENCERRADA' && (
                <button onClick={() => setAtivo(a)}>{a.status === 'ENTREGUE' ? 'Ver resultado' : 'Responder'}</button>
              )}
              {a.status === 'ENTREGUE' && a.status !== 'ENCERRADA' && null}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

function formatar(dt) {
  if (!dt) return '-';
  return new Date(dt).toLocaleString('pt-BR');
}
