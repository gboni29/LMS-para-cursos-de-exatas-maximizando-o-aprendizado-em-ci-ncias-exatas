import { useEffect, useState } from 'react';
import api from '../../api/client';
import Relatorio from './Relatorio';

export default function HistoricoTab() {
  const [historico, setHistorico] = useState([]);
  const [erro, setErro] = useState('');
  const [relatorio, setRelatorio] = useState(null);

  useEffect(() => {
    api.get('/submissoes/historico').then((res) => setHistorico(res.data)).catch((err) => setErro(err.response?.data?.message || 'Erro ao carregar histórico'));
  }, []);

  async function verRelatorio(id) {
    setErro('');
    try {
      const res = await api.get(`/submissoes/${id}/relatorio`);
      setRelatorio(res.data);
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao carregar relatório');
    }
  }

  if (relatorio) {
    return <Relatorio relatorio={relatorio} onVoltar={() => setRelatorio(null)} />;
  }

  return (
    <div className="card">
      <h3>Histórico de atividades</h3>
      {erro && <div className="error-box">{erro}</div>}
      {historico.length === 0 && <p className="muted">Nenhuma atividade entregue ainda.</p>}
      {historico.map((h) => (
        <div className="list-item" key={`${h.tipo}-${h.id}`}>
          <div>
            <strong>{h.titulo}</strong>{' '}
            <span className={`badge ${h.status.toLowerCase()}`}>{h.status}</span>
            <div className="muted">
              Nota: {h.nota?.toFixed(1)}%
              {h.variacao != null && (
                <span> ({h.variacao >= 0 ? '+' : ''}{h.variacao.toFixed(1)}% em relação à anterior)</span>
              )}
            </div>
            <div className="muted">Enviado em: {h.dataEnvio ? new Date(h.dataEnvio).toLocaleString('pt-BR') : '-'}</div>
          </div>
          <div className="actions">
            {h.status === 'ENVIADO' && <button className="secondary" onClick={() => verRelatorio(h.id)}>Ver relatório</button>}
          </div>
        </div>
      ))}
    </div>
  );
}
