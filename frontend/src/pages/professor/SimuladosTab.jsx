import { useEffect, useState } from 'react';
import api from '../../api/client';
import { useNotification } from '../../components/NotificationProvider';
import { getApiErrorMessage } from '../../api/apiError';

const EMPTY = { titulo: '', disciplinaIds: [], questaoIds: [], dataDisponibilizacao: '', prazoEntrega: '' };

export default function SimuladosTab() {
  const { confirmAction } = useNotification();
  const [disciplinas, setDisciplinas] = useState([]);
  const [tags, setTags] = useState([]);
  const [filtroTag, setFiltroTag] = useState('');
  const [questoes, setQuestoes] = useState([]);
  const [simulados, setSimulados] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [erro, setErro] = useState('');
  const [reuseDisciplina, setReuseDisciplina] = useState({});

  useEffect(() => {
    api.get('/disciplinas').then((res) => setDisciplinas(res.data)).catch(() => {});
    api.get('/tags').then((res) => setTags(res.data)).catch(() => {});
    carregar();
  }, []);

  function carregar() {
    api.get('/simulados').then((res) => setSimulados(res.data)).catch(() => {});
  }

  useEffect(() => {
    api.get('/questoes', { params: { tagId: filtroTag || undefined } })
      .then((res) => setQuestoes(res.data))
      .catch((err) => setErro(getApiErrorMessage(err, 'Erro ao carregar questões')));
  }, [filtroTag]);

  function handleChange(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  function toggleDisciplina(id) {
    setForm((f) => ({
      ...f,
      disciplinaIds: f.disciplinaIds.includes(id) ? f.disciplinaIds.filter((d) => d !== id) : [...f.disciplinaIds, id],
    }));
  }

  function toggleQuestao(id) {
    setForm((f) => ({
      ...f,
      questaoIds: f.questaoIds.includes(id) ? f.questaoIds.filter((q) => q !== id) : [...f.questaoIds, id],
    }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    if (form.disciplinaIds.length === 0) {
      setErro('Selecione ao menos uma disciplina para o simulado.');
      return;
    }
    if (form.questaoIds.length === 0) {
      setErro('Selecione ao menos uma questão. O enunciado precisa ser salvo antes na aba Banco de Questões.');
      return;
    }
    const payload = {
      titulo: form.titulo.trim(),
      disciplinaIds: form.disciplinaIds.map(Number),
      questaoIds: form.questaoIds.map(Number),
      dataDisponibilizacao: form.dataDisponibilizacao || null,
      prazoEntrega: form.prazoEntrega || null,
    };
    try {
      if (editingId) {
        await api.put(`/simulados/${editingId}`, payload);
      } else {
        await api.post('/simulados', payload);
      }
      setForm(EMPTY);
      setEditingId(null);
      carregar();
    } catch (err) {
      setErro(getApiErrorMessage(err, 'Erro ao salvar simulado'));
    }
  }

  function editar(s) {
    setEditingId(s.id);
    setForm({
      titulo: s.titulo,
      disciplinaIds: s.disciplinas.map((d) => d.id),
      questaoIds: s.questoes.map((q) => q.id),
      dataDisponibilizacao: s.dataDisponibilizacao?.slice(0, 16) || '',
      prazoEntrega: s.prazoEntrega?.slice(0, 16) || '',
    });
  }

  function cancelarEdicao() {
    setEditingId(null);
    setForm(EMPTY);
    setErro('');
  }

  async function excluir(id) {
    const confirmed = await confirmAction({ title: 'Excluir simulado?', message: 'Esta ação não poderá ser desfeita.', confirmLabel: 'Excluir' });
    if (!confirmed) return;
    try {
      await api.delete(`/simulados/${id}`);
      carregar();
    } catch (err) {
      setErro(getApiErrorMessage(err, 'Erro ao excluir simulado'));
    }
  }

  async function publicar(id) {
    try {
      await api.post(`/simulados/${id}/publicar`);
      carregar();
    } catch (err) {
      setErro(getApiErrorMessage(err, 'Erro ao publicar simulado'));
    }
  }

  async function reutilizar(id) {
    const disciplinaId = reuseDisciplina[id];
    if (!disciplinaId) return;
    try {
      await api.post(`/simulados/${id}/disciplinas`, { disciplinaId: Number(disciplinaId) });
      carregar();
    } catch (err) {
      setErro(getApiErrorMessage(err, 'Erro ao reutilizar simulado'));
    }
  }

  return (
    <div>
      <div className="card">
        <h3>{editingId ? 'Editar simulado' : 'Novo simulado'}</h3>
        <p className="muted">Monte um simulado selecionando questões do banco, filtrando por tag de conteúdo.</p>
        {erro && <div className="error-box">{erro}</div>}
        <form onSubmit={handleSubmit}>
          <div className="field">
            <label>Título *</label>
            <input value={form.titulo} onChange={(e) => handleChange('titulo', e.target.value)} required />
          </div>
          <div className="field">
            <label>Disciplinas / turmas onde será aplicado *</label>
            {disciplinas.map((d) => (
              <label key={d.id} style={{ display: 'inline-flex', alignItems: 'center', gap: 4, marginRight: 12, fontWeight: 400, width: 'auto' }}>
                <input type="checkbox" style={{ width: 'auto' }} checked={form.disciplinaIds.includes(d.id)} onChange={() => toggleDisciplina(d.id)} />
                {d.nome}
              </label>
            ))}
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Data de disponibilização</label>
              <input type="datetime-local" value={form.dataDisponibilizacao} onChange={(e) => handleChange('dataDisponibilizacao', e.target.value)} />
            </div>
            <div className="field">
              <label>Prazo de entrega</label>
              <input type="datetime-local" value={form.prazoEntrega} onChange={(e) => handleChange('prazoEntrega', e.target.value)} />
            </div>
          </div>
          <div className="field">
            <label>Filtrar banco de questões por tag</label>
            <select value={filtroTag} onChange={(e) => setFiltroTag(e.target.value)}>
              <option value="">Todas as tags</option>
              {tags.map((t) => <option key={t.id} value={t.id}>{t.nome}</option>)}
            </select>
          </div>
          <div className="field">
            <label>Questões selecionadas: {form.questaoIds.length}</label>
            {questoes.map((q) => (
              <label key={q.id} style={{ display: 'flex', alignItems: 'flex-start', gap: 8, fontWeight: 400, marginBottom: 6 }}>
                <input type="checkbox" style={{ width: 'auto', marginTop: 4 }} checked={form.questaoIds.includes(q.id)} onChange={() => toggleQuestao(q.id)} />
                <span>
                  {q.enunciado} <span className="muted">({q.disciplinaNome})</span>{' '}
                  {q.tags.map((t) => <span className="tag-chip" key={t.id}>{t.nome}</span>)}
                </span>
              </label>
            ))}
            {questoes.length === 0 && <p className="muted">Nenhuma questão encontrada para este filtro.</p>}
          </div>
          <div className="actions">
            <button type="submit">{editingId ? 'Salvar alterações' : 'Salvar como rascunho'}</button>
            {editingId && <button type="button" className="secondary" onClick={cancelarEdicao}>Cancelar</button>}
          </div>
        </form>
      </div>

      <div className="card">
        <h3>Simulados</h3>
        {simulados.length === 0 && <p className="muted">Nenhum simulado criado.</p>}
        {simulados.map((s) => (
          <div className="list-item" key={s.id} style={{ flexDirection: 'column', alignItems: 'stretch' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div>
                <strong>{s.titulo}</strong> <span className={`badge ${s.status.toLowerCase()}`}>{s.status}</span>
                <div className="muted">{s.questoes.length} questão(ões) — Turmas: {s.disciplinas.map((d) => d.nome).join(', ') || '-'}</div>
              </div>
              <div className="actions">
                {s.status === 'RASCUNHO' && (
                  <>
                    <button className="secondary" onClick={() => editar(s)}>Editar</button>
                    <button className="danger" onClick={() => excluir(s.id)}>Excluir</button>
                    <button onClick={() => publicar(s.id)}>Publicar</button>
                  </>
                )}
              </div>
            </div>
            <div style={{ marginTop: 8, display: 'flex', gap: 8, alignItems: 'flex-end' }}>
              <div className="field" style={{ flex: 1, marginBottom: 0 }}>
                <label>Reutilizar em outra disciplina/turma</label>
                <select value={reuseDisciplina[s.id] || ''} onChange={(e) => setReuseDisciplina((m) => ({ ...m, [s.id]: e.target.value }))}>
                  <option value="">Selecione...</option>
                  {disciplinas.filter((d) => !s.disciplinas.some((sd) => sd.id === d.id)).map((d) => (
                    <option key={d.id} value={d.id}>{d.nome}</option>
                  ))}
                </select>
              </div>
              <button className="secondary" onClick={() => reutilizar(s.id)}>Adicionar</button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
