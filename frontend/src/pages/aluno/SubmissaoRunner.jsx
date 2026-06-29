import { useEffect, useState } from 'react';
import api from '../../api/client';
import submissoesApi from '../../api/submissoesClient';
import Relatorio from './Relatorio';
import { useNotification } from '../../components/NotificationProvider';
import { useAuth } from '../../auth/AuthContext';

export default function SubmissaoRunner({ tipo, atividadeId, titulo, onSair }) {
  const { confirmAction } = useNotification();
  const { user } = useAuth();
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
      const [atividade, inicio] = await Promise.all([
        api.get(`/aluno/atividades/${tipo}/${atividadeId}`),
        submissoesApi.post('/submissoes/iniciar', { alunoId: user.id, atividadeId, tipoAtividade: tipo }),
      ]);
      const atual = { ...atividade.data, ...inicio.data, id: inicio.data.submissaoId };
      setSubmissao(atual);
      setRespostas(inicio.data.respostas || {});
      if (inicio.data.status === 'CORRIGIDA') {
        const rel = await submissoesApi.get(`/submissoes/${inicio.data.submissaoId}/resultado`);
        setRelatorio({ ...rel.data, titulo: atividade.data.titulo });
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
      await submissoesApi.post(`/submissoes/${submissao.id}/respostas`, {
        questaoId,
        alternativaSelecionada: letra,
      });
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
      const res = await submissoesApi.post(`/submissoes/${submissao.id}/finalizar`);
      setRelatorio({ ...res.data, titulo });
      setSubmissao((s) => ({ ...s, status: 'CORRIGIDA' }));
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
