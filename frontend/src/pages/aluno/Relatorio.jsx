export default function Relatorio({ relatorio, onVoltar }) {
  const r = relatorio;
  return (
    <div>
      <div className="card">
        <div className="actions" style={{ justifyContent: 'space-between' }}>
          <h3>Relatório — {r.titulo}</h3>
          <button className="secondary" onClick={onVoltar}>Voltar</button>
        </div>
        <p><strong>Nota:</strong> {r.nota?.toFixed(1)}%</p>
        <p className="muted">Enviado em: {r.dataEnvio ? new Date(r.dataEnvio).toLocaleString('pt-BR') : '-'}</p>
      </div>

      <div className="card">
        <h3>Desempenho por tag</h3>
        {r.percentuaisPorTag.length === 0 && <p className="muted">Nenhuma tag associada às questões desta atividade.</p>}
        {r.percentuaisPorTag.map((t) => (
          <div key={t.tagId} style={{ marginBottom: 10 }}>
            <div className="muted">{t.tagNome} — {t.acertos}/{t.totalQuestoes} ({t.percentualAcerto.toFixed(0)}%)</div>
            <div className="progress-bar-track">
              <div className="progress-bar-fill" style={{ width: `${t.percentualAcerto}%` }} />
            </div>
          </div>
        ))}
      </div>

      <div className="card">
        <h3>Gabarito comentado</h3>
        {(r.itens || r.itensErrados).map((q) => (
          <div className={`question-block correction-item ${q.correta ? 'correct' : 'wrong-selected'}`} key={q.questaoId}>
            <strong>{q.enunciado}</strong>
            <div style={{ marginTop: 6 }}>
              <span className={`badge ${q.correta ? 'entregue' : 'destaque'}`}>Sua resposta: {q.respostaAluno || '(não respondida)'}</span>{' '}
              <span className="badge entregue">Gabarito: {q.gabarito}</span>
            </div>
            <p style={{ marginTop: 6 }}>{q.justificativa}</p>
            {q.feedbackProfessor && <div className="teacher-feedback"><strong>Feedback do professor</strong><p>{q.feedbackProfessor}</p></div>}
            <div>
              {q.tags.map((t) => <span className="tag-chip" key={t}>{t}</span>)}
            </div>
          </div>
        ))}
      </div>

      {r.feedbackGeral && <div className="card teacher-feedback general"><h3>Feedback do professor</h3><p>{r.feedbackGeral}</p></div>}

      <div className="card">
        <h3>Sugestões de estudo</h3>
        {r.sugestoes.length === 0 && <p className="muted">Nenhuma sugestão — bom desempenho em todas as tags!</p>}
        {r.sugestoes.map((s) => (
          <div className="list-item" key={s.tagId} style={{ flexDirection: 'column', alignItems: 'stretch' }}>
            <div>
              <strong>{s.tagNome}</strong>{' '}
              <span className="muted">— taxa de erro: {s.taxaErro.toFixed(0)}%</span>
            </div>
            {s.materiais.length === 0 ? (
              <p className="muted">Nenhum material disponível para este tópico ainda.</p>
            ) : (
              <ul>
                {s.materiais.map((m) => (
                  <li key={m.id}>
                    <a href={m.url} target="_blank" rel="noreferrer">{m.titulo}</a>
                  </li>
                ))}
              </ul>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
