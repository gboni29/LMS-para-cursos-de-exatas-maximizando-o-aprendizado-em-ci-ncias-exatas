import ProgressChart from './ProgressChart';

export default function StudentProgressView({ data }) {
  if (!data) return <div className="card">Carregando progresso...</div>;
  return <div>
    <div className="card"><div className="section-heading"><div><span className="eyebrow subtle">Painel individual</span><h3>Progresso de {data.alunoNome}</h3></div></div>
      <h4>Evolução por tópico</h4><ProgressChart points={data.evolucao} /></div>
    <div className="metric-grid">{data.desempenhoPorTag.map((tag) => <div className={`metric-card ${tag.destaque ? 'metric-alert' : ''}`} key={tag.tagId}><span>{tag.tagNome}</span><strong>{tag.percentual.toFixed(0)}%</strong><small>{tag.acertos}/{tag.total} acertos {tag.destaque && '· precisa de atenção'}</small></div>)}</div>
    <div className="card"><h3>Histórico de simulados</h3>{data.historico.length === 0 ? <div className="empty-state"><strong>Nenhum simulado realizado</strong><span>O histórico e as variações aparecerão aqui.</span></div> : data.historico.map((item) => <div className="list-item" key={item.submissaoId}><div><strong>{item.titulo}</strong><div className="muted">{new Date(item.data).toLocaleString('pt-BR')}</div></div><div className="score-copy"><strong>{item.nota.toFixed(1)}%</strong>{item.variacao != null && <span className={item.variacao >= 0 ? 'trend-up' : 'trend-down'}>{item.variacao >= 0 ? '↑' : '↓'} {Math.abs(item.variacao).toFixed(1)}%</span>}</div></div>)}</div>
  </div>;
}
