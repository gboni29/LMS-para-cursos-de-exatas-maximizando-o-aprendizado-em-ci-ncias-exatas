import { useEffect, useState } from 'react';
import submissoesApi from '../../api/submissoesClient';
import { getApiErrorMessage } from '../../api/apiError';
import { useNotification } from '../../components/NotificationProvider';

export default function FeedbacksTab() {
  const [items, setItems] = useState([]);
  const [selected, setSelected] = useState(null);
  const [geral, setGeral] = useState('');
  const [porQuestao, setPorQuestao] = useState({});
  const [erro, setErro] = useState('');
  const { notify } = useNotification();

  function carregar() {
    submissoesApi.get('/professor/submissoes')
      .then((response) => setItems(response.data))
      .catch((error) => setErro(getApiErrorMessage(error, 'Erro ao carregar respostas')));
  }

  useEffect(() => {
    submissoesApi.get('/professor/submissoes')
      .then((response) => setItems(response.data))
      .catch((error) => setErro(getApiErrorMessage(error, 'Erro ao carregar respostas')));
  }, []);

  function editar(item) {
    setSelected(item);
    setGeral(item.feedbackGeral || '');
    setPorQuestao(Object.fromEntries(item.respostas.map((resposta) =>
      [resposta.questaoId, resposta.feedback || ''])));
  }

  async function publicar() {
    try {
      await submissoesApi.put(`/professor/submissoes/${selected.id}/feedback`, {
        feedbackGeral: geral,
        feedbackPorQuestao: porQuestao,
      });
      notify('Feedback publicado e aluno notificado.');
      setSelected(null);
      carregar();
    } catch (error) {
      setErro(getApiErrorMessage(error, 'Erro ao publicar feedback'));
    }
  }

  if (selected) {
    return (
      <div>
        <button className="secondary back-button" onClick={() => setSelected(null)}>← Voltar</button>
        <div className="card">
          <h3>Feedback para {selected.alunoNome}</h3>
          <p className="muted">
            {selected.atividade} · Nota {selected.nota?.toFixed(1)}/10 ({selected.percentualAcertos?.toFixed(1)}%)
          </p>
          <div className="field">
            <label>Feedback geral da atividade</label>
            <textarea rows="4" value={geral} onChange={(event) => setGeral(event.target.value)}
              placeholder="Oriente o aluno sobre padrões, próximos passos e pontos fortes..." />
          </div>
          {selected.respostas.map((resposta, index) => (
            <div className={`feedback-question ${resposta.correta ? 'is-correct' : 'is-wrong'}`}
              key={resposta.questaoId}>
              <strong>Questão {index + 1}: {resposta.enunciado}</strong>
              <span>Resposta: {resposta.resposta || 'não respondida'} · {resposta.correta ? 'Correta' : 'Incorreta'}</span>
              <textarea rows="2" value={porQuestao[resposta.questaoId] || ''}
                onChange={(event) => setPorQuestao({ ...porQuestao, [resposta.questaoId]: event.target.value })}
                placeholder="Feedback específico desta questão" />
            </div>
          ))}
          {erro && <div className="error-box">{erro}</div>}
          <button onClick={publicar}>Publicar feedback</button>
        </div>
      </div>
    );
  }

  return (
    <div className="card">
      <h3>Feedbacks personalizados</h3>
      <p className="muted">Revise atividades enviadas e oriente cada aluno individualmente.</p>
      {erro && <div className="error-box">{erro}</div>}
      {items.length === 0 ? (
        <div className="empty-state"><strong>Nenhuma atividade enviada</strong><span>Os envios dos alunos aparecerão aqui.</span></div>
      ) : items.map((item) => (
        <div className="list-item" key={item.id}>
          <div>
            <strong>{item.alunoNome}</strong>
            <div>{item.atividade}</div>
            <span className="muted">
              {new Date(item.dataEnvio).toLocaleString('pt-BR')} · Nota {item.nota?.toFixed(1)}/10 ({item.percentualAcertos?.toFixed(1)}%)
            </span>
          </div>
          <div className="actions">
            {item.feedbackGeral && <span className="badge entregue">Feedback enviado</span>}
            <button className="secondary" onClick={() => editar(item)}>
              {item.feedbackGeral ? 'Editar' : 'Adicionar'} feedback
            </button>
          </div>
        </div>
      ))}
    </div>
  );
}
