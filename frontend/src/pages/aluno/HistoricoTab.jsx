import { useEffect, useState } from 'react';
import api from '../../api/client';
import submissoesApi from '../../api/submissoesClient';
import { useAuth } from '../../auth/AuthContext';
import Relatorio from './Relatorio';

export default function HistoricoTab() {
  const { user } = useAuth();
  const [historico, setHistorico] = useState([]);
  const [erro, setErro] = useState('');
  const [relatorio, setRelatorio] = useState(null);

  useEffect(() => {
    Promise.all([api.get('/aluno/atividades'), submissoesApi.get(`/submissoes/aluno/${user.id}`)])
      .then(([atividades, submissoes]) => {
        const titulos = new Map(atividades.data.map((a) => [`${a.tipo}-${a.id}`, a.titulo]));
        setHistorico(submissoes.data.filter((s) => s.status === 'CORRIGIDA').map((s) => ({
          ...s,
          titulo: titulos.get(`${s.tipoAtividade}-${s.atividadeId}`) || `${s.tipoAtividade} #${s.atividadeId}`,
        })));
      })
      .catch((err) => setErro(err.response?.data?.message || 'Erro ao carregar histórico'));
  }, [user.id]);

  async function verRelatorio(item) {
    setErro('');
    try {
      const res = await submissoesApi.get(`/submissoes/${item.submissaoId}/resultado`);
      setRelatorio({ ...res.data, titulo: item.titulo });
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao carregar relatório');
    }
  }

  if (relatorio) return <Relatorio relatorio={relatorio} onVoltar={() => setRelatorio(null)} />;

  return (
    <div className="card">
      <h3>Histórico de atividades</h3>
      {erro && <div className="error-box">{erro}</div>}
      {historico.length === 0 && <p className="muted">Nenhuma atividade entregue ainda.</p>}
      {historico.map((h) => (
        <div className="list-item" key={h.submissaoId}>
          <div>
            <strong>{h.titulo}</strong>{' '}
            <span className="badge entregue">{h.status}</span>
            <div className="muted">Nota: {h.nota?.toFixed(1)}/10 ({h.percentualAcertos?.toFixed(1)}%)</div>
            <div className="muted">Enviado em: {h.dataFinalizacao ? new Date(h.dataFinalizacao).toLocaleString('pt-BR') : '-'}</div>
          </div>
          <div className="actions"><button className="secondary" onClick={() => verRelatorio(h)}>Ver relatório</button></div>
        </div>
      ))}
    </div>
  );
}
