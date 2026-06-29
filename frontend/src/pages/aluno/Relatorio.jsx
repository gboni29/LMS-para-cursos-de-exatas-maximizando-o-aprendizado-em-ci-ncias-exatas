export default function Relatorio({ relatorio, onVoltar }) {
  const r = relatorio;
  const novoContrato = Array.isArray(r.respostas);
  const desempenhos = novoContrato ? r.desempenhoPorTag : r.percentuaisPorTag;
  const respostas = novoContrato ? r.respostas : (r.itens || r.itensErrados);
  const recomendacoes = novoContrato ? r.recomendacoes : r.sugestoes;
  const dataEnvio = r.dataFinalizacao || r.dataEnvio;

  return (
    <div>
      <div className="card">
        <div className="actions" style={{ justifyContent: 'space-between' }}>
          <h3>Relatório — {r.titulo}</h3>
          <button className="secondary" onClick={onVoltar}>Voltar</button>
        </div>
        <p><strong>Nota:</strong> {r.nota?.toFixed(1)}{novoContrato ? '/10' : '%'}</p>
        {novoContrato && <p><strong>Percentual de acertos:</strong> {r.percentualAcertos?.toFixed(1)}%</p>}
        <p className="muted">Enviado em: {dataEnvio ? new Date(dataEnvio).toLocaleString('pt-BR') : '-'}</p>
      </div>

      <div className="card">
        <h3>Desempenho por tag</h3>
        {desempenhos.length === 0 && <p className="muted">Nenhuma tag associada às questões desta atividade.</p>}
        {desempenhos.map((t) => {
          const percentual = t.percentualAcerto ?? t.percentualAcertos;
          return (
            <div key={t.tagId || t.tag} style={{ marginBottom: 10 }}>
              <div className="muted">{t.tagNome || t.tag} — {t.acertos}/{t.totalQuestoes} ({percentual.toFixed(0)}%)</div>
              <div className="progress-bar-track">
                <div className="progress-bar-fill" style={{ width: `${percentual}%` }} />
              </div>
            </div>
          );
        })}
      </div>

      <div className="card">
        <h3>Gabarito comentado</h3>
        {respostas.map((q) => (
          <div className={`question-block correction-item ${q.correta ? 'correct' : 'wrong-selected'}`} key={q.questaoId}>
            <strong>{q.enunciado}</strong>
            <div style={{ marginTop: 6 }}>
              <span className={`badge ${q.correta ? 'entregue' : 'destaque'}`}>
                Sua resposta: {q.respostaAluno || q.alternativaSelecionada || '(não respondida)'}
              </span>{' '}
              <span className="badge entregue">Gabarito: {q.gabarito || q.alternativaCorreta}</span>
            </div>
            <p style={{ marginTop: 6 }}>{q.justificativa || q.comentarioGabarito}</p>
            {q.feedbackProfessor && <div className="teacher-feedback"><strong>Feedback do professor</strong><p>{q.feedbackProfessor}</p></div>}
            <div>{(q.tags || []).map((tag) => <span className="tag-chip" key={tag}>{tag}</span>)}</div>
          </div>
        ))}
      </div>

      {r.feedbackGeral && <div className="card teacher-feedback general"><h3>Feedback do professor</h3><p>{r.feedbackGeral}</p></div>}

      <div className="card">
        <h3>Sugestões de estudo</h3>
        {recomendacoes.length === 0 && <p className="muted">Nenhuma sugestão — bom desempenho em todas as tags!</p>}
        {novoContrato && recomendacoes.map((recomendacao) => (
          <div className="list-item" key={recomendacao}>{recomendacao}</div>
        ))}
        {!novoContrato && recomendacoes.map((s) => (
          <div className="list-item" key={s.tagId} style={{ flexDirection: 'column', alignItems: 'stretch' }}>
            <div><strong>{s.tagNome}</strong> <span className="muted">— taxa de erro: {s.taxaErro.toFixed(0)}%</span></div>
            {s.materiais.length === 0 ? <p className="muted">Nenhum material disponível para este tópico ainda.</p> : (
              <ul>{s.materiais.map((m) => <li key={m.id}><a href={m.url} target="_blank" rel="noreferrer">{m.titulo}</a></li>)}</ul>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
