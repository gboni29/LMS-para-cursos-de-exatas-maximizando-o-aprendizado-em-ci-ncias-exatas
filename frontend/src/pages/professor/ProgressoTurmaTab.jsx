import { useEffect, useState } from 'react';
import api from '../../api/client';
import ProgressChart from '../../components/ProgressChart';
import StudentProgressView from '../../components/StudentProgressView';

export default function ProgressoTurmaTab() {
  const [data, setData] = useState(null); const [individual, setIndividual] = useState(null);
  const [disciplinas, setDisciplinas] = useState([]); const [simulados, setSimulados] = useState([]); const [tags, setTags] = useState([]);
  const [filtros, setFiltros] = useState({ disciplinaId: '', simuladoId: '', tagId: '' }); const [erro, setErro] = useState('');
  const { disciplinaId, simuladoId, tagId } = filtros;
  useEffect(() => { api.get('/disciplinas').then((r) => setDisciplinas(r.data)); api.get('/simulados').then((r) => setSimulados(r.data)); api.get('/tags').then((r) => setTags(r.data)); }, []);
  useEffect(() => { const params = Object.fromEntries(Object.entries({ disciplinaId, simuladoId, tagId }).filter(([, v]) => v)); api.get('/progresso/turma', { params }).then((r) => setData(r.data)).catch((e) => setErro(e.response?.data?.message || 'Erro ao carregar turma')); }, [disciplinaId, simuladoId, tagId]);
  async function abrirAluno(id) { try { setIndividual((await api.get(`/progresso/alunos/${id}`)).data); } catch (e) { setErro(e.response?.data?.message || 'Sem acesso aos dados do aluno'); } }
  if (individual) return <><button className="secondary back-button" onClick={() => setIndividual(null)}>← Voltar à turma</button><StudentProgressView data={individual} /></>;
  return <div>{erro && <div className="error-box">{erro}</div>}<div className="card"><div className="section-heading"><div><h3>Progresso da turma</h3><p className="muted">Identifique padrões coletivos e aprofunde a visão por aluno.</p></div></div><div className="filter-row three"><select value={filtros.disciplinaId} onChange={(e) => setFiltros({ ...filtros, disciplinaId: e.target.value })}><option value="">Todas as disciplinas</option>{disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome}</option>)}</select><select value={filtros.simuladoId} onChange={(e) => setFiltros({ ...filtros, simuladoId: e.target.value })}><option value="">Todos os simulados</option>{simulados.map((s) => <option key={s.id} value={s.id}>{s.titulo}</option>)}</select><select value={filtros.tagId} onChange={(e) => setFiltros({ ...filtros, tagId: e.target.value })}><option value="">Todas as tags</option>{tags.map((t) => <option key={t.id} value={t.id}>{t.nome}</option>)}</select></div></div>
    <div className="card"><h3>Tendências por tópico</h3><ProgressChart points={data?.tendencias} /></div>
    <div className="grid-2"><div className="card"><h3>Média por aluno</h3>{data?.alunos.length === 0 && <div className="empty-state">Sem dados para os filtros.</div>}{data?.alunos.map((a) => <button className="student-row" key={a.alunoId} onClick={() => abrirAluno(a.alunoId)}><span><strong>{a.alunoNome}</strong><small>{a.atividades} atividade(s)</small></span><b>{a.media.toFixed(1)}% →</b></button>)}</div><div className="card"><h3>Taxa por conteúdo</h3>{data?.desempenhoPorTag.map((t) => <div className="tag-performance" key={t.tagId}><span>{t.tagNome}</span><div className="progress-bar-track"><div className="progress-bar-fill" style={{ width: `${t.percentual}%` }} /></div><strong>{t.percentual.toFixed(0)}%</strong></div>)}</div></div>
  </div>;
}
