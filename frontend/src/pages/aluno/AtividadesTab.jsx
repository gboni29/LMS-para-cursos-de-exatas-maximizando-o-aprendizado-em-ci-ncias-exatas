import { useEffect, useState } from 'react';
import api from '../../api/client';
import SubmissaoRunner from './SubmissaoRunner';

export default function AtividadesTab() {
  const [disciplinas, setDisciplinas] = useState([]);
  const [atividades, setAtividades] = useState([]);
  const [erro, setErro] = useState('');
  const [ativo, setAtivo] = useState(null);

  function carregar() {
    api.get('/aluno/disciplinas').then((res) => setDisciplinas(res.data)).catch(() => {});
    api.get('/aluno/atividades').then((res) => setAtividades(res.data)).catch((err) => setErro(err.response?.data?.message || 'Erro ao carregar atividades'));
  }

  useEffect(carregar, []);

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
