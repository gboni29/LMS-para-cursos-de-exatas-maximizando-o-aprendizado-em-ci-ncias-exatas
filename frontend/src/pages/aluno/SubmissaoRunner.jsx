import { useEffect, useState } from 'react';
import api from '../../api/client';
import Relatorio from './Relatorio';
import { useNotification } from '../../components/NotificationProvider';

export default function SubmissaoRunner({ tipo, atividadeId, titulo, onSair }) {
  const { confirmAction } = useNotification();
  const [submissao, setSubmissao] = useState(null);
  const [relatorio, setRelatorio] = useState(null);
  const [respostas, setRespostas] = useState({});
  const [erro, setErro] = useState('');
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    iniciar();
    // A inicialização deve ocorrer somente ao abrir a atividade.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function iniciar() {
    setCarregando(true);
    try {
      const res = await api.post('/submissoes/iniciar', { tipo, atividadeId });
      setSubmissao(res.data);
      setRespostas(res.data.respostas || {});
      if (res.data.status === 'ENVIADO') {
        const rel = await api.get(`/submissoes/${res.data.id}/relatorio`);
        setRelatorio(rel.data);
      }
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao iniciar atividade');
    } finally {
      setCarregando(false);
    }
  }

  async function responder(questaoId, letra) {
    setRespostas((r) => ({ ...r, [questaoId]: letra }));
    try {
      await api.put(`/submissoes/${submissao.id}/respostas`, { questaoId, resposta: letra });
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao salvar resposta');
      iniciar();
    }
  }

  async function finalizar() {
    const confirmed = await confirmAction({ title: 'Enviar respostas?', message: 'Após o envio, não será possível alterar suas respostas.', confirmLabel: 'Finalizar e enviar', tone: 'primary' });
    if (!confirmed) return;
    setErro('');
    try {
      const res = await api.post(`/submissoes/${submissao.id}/finalizar`);
      setRelatorio(res.data);
      setSubmissao((s) => ({ ...s, status: 'ENVIADO' }));
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao finalizar');
    }
  }

  if (carregando) return <div className="card">Carregando...</div>;
  if (erro && !submissao) return <div className="error-box">{erro}</div>;

  if (relatorio) {
    return <Relatorio relatorio={relatorio} onVoltar={onSair} />;
  }

  return (
    <div>
      <div className="card">
        <div className="actions" style={{ justifyContent: 'space-between' }}>
          <h3>{titulo}</h3>
          <button className="secondary" onClick={onSair}>Voltar</button>
        </div>
        {erro && <div className="error-box">{erro}</div>}
        {submissao?.prazoEntrega && (
          <p className="muted">Prazo de entrega: {new Date(submissao.prazoEntrega).toLocaleString('pt-BR')}. Suas respostas são salvas automaticamente.</p>
        )}
      </div>

      {submissao?.questoes.map((q, idx) => (
        <div className="card question-block" key={q.id}>
          <strong>Questão {idx + 1}.</strong> {q.enunciado}
          {['A', 'B', 'C', 'D'].map((letra) => (
            <div
              key={letra}
              className={`option-row ${respostas[q.id] === letra ? 'selected' : ''}`}
              onClick={() => responder(q.id, letra)}
            >
              <input type="radio" readOnly checked={respostas[q.id] === letra} />
              <span><strong>{letra})</strong> {q[`alternativa${letra}`]}</span>
            </div>
          ))}
        </div>
      ))}

      <div className="card">
        <div className="actions">
          <button onClick={finalizar}>Finalizar e enviar</button>
          <button className="secondary" onClick={onSair}>Salvar e continuar depois</button>
        </div>
      </div>
    </div>
  );
}
