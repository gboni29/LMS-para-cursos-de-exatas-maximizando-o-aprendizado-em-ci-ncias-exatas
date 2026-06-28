export default function ProgressChart({ points = [] }) {
  if (!points.length) return <div className="empty-state"><strong>Sem dados de evolução</strong><span>Os pontos aparecerão após as atividades.</span></div>;
  const grouped = points.reduce((result, point) => {
    (result[point.tagNome] ||= []).push(point);
    return result;
  }, {});
  const colors = ['#237a57', '#4385c4', '#d58a2b', '#9b63c6', '#d64f59'];
  return <div className="chart-wrap">
    <svg viewBox="0 0 700 260" role="img" aria-label="Evolução do percentual de acertos por tópico">
      {[0, 25, 50, 75, 100].map((value) => <g key={value}><line x1="48" y1={220 - value * 1.8} x2="680" y2={220 - value * 1.8} className="chart-grid" /><text x="8" y={225 - value * 1.8} className="chart-label">{value}%</text></g>)}
      {Object.entries(grouped).map(([name, values], index) => {
        const coords = values.map((point, pointIndex) => ({ x: 60 + pointIndex * (600 / Math.max(values.length - 1, 1)), y: 220 - point.percentual * 1.8 }));
        return <g key={name}><polyline points={coords.map((p) => `${p.x},${p.y}`).join(' ')} fill="none" stroke={colors[index % colors.length]} strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" />{coords.map((p, i) => <circle key={i} cx={p.x} cy={p.y} r="5" fill={colors[index % colors.length]}><title>{name}: {values[i].percentual.toFixed(0)}%</title></circle>)}</g>;
      })}
    </svg>
    <div className="chart-legend">{Object.keys(grouped).map((name, index) => <span key={name}><i style={{ background: colors[index % colors.length] }} />{name}</span>)}</div>
  </div>;
}
