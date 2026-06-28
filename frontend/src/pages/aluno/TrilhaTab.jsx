import { useEffect, useState } from 'react';
import api from '../../api/client';
import { useNotification } from '../../components/NotificationProvider';
export default function TrilhaTab() {
  const [data, setData] = useState(null); const [erro, setErro] = useState(''); const { notify } = useNotification();
  function carregar() { api.get('/inteligencia/trilha').then((r) => setData(r.data)).catch((e) => setErro(e.response?.data?.message || 'Erro ao gerar trilha')); }
  useEffect(carregar, []);
  async function status(tagId, value) {
    try {
      await api.put(`/inteligencia/trilha/${tagId}`, { status: value });
      setData((current) => ({ ...current, etapas: current.etapas.filter((item) => item.tagId !== tagId) }));
      notify(value === 'ACEITA' ? 'Sugestão aceita e removida da trilha.' : 'Sugestão ignorada e removida da trilha.');
    } catch (e) {
      setErro(e.response?.data?.message || 'Não foi possível atualizar a sugestão.');
    }
  }
  const pendentes = data?.etapas.filter((item) => item.status === 'PENDENTE') || [];
  return <div><div className="card ai-hero"><span className="ai-mark">✦</span><div><span className="eyebrow subtle">Recomendação inteligente</span><h3>Minha trilha personalizada</h3><p>{data?.resumo || 'Analisando seu histórico...'}</p></div></div>{erro && <div className="error-box">{erro}</div>}<div className="trail-list">{pendentes.map((item) => <article className="trail-item status-pendente" key={item.tagId}><span className="trail-number">{item.prioridade}</span><div><div className="material-meta"><span>{item.tagNome}</span><span>{item.desempenho.toFixed(0)}% de desempenho</span></div><h3>{item.recomendacao}</h3>{item.materiais.length > 0 && <div className="trail-materials">{item.materiais.map((m) => <a href={m.url} target="_blank" rel="noreferrer" key={m.id}>↗ {m.titulo}</a>)}</div>}<div className="actions"><button onClick={() => status(item.tagId, 'ACEITA')}>Aceitar sugestão</button><button className="secondary" onClick={() => status(item.tagId, 'IGNORADA')}>Ignorar</button></div></div></article>)}</div>{data && pendentes.length === 0 && <div className="card empty-state"><strong>Nenhuma sugestão pendente</strong><span>Você já decidiu sobre todas as recomendações da sua trilha.</span></div>}</div>;
}
