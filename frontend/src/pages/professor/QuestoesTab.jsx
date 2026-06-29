import { useEffect, useState } from 'react';
import api from '../../api/client';
import { useNotification } from '../../components/NotificationProvider';
import { getApiErrorMessage } from '../../api/apiError';

const EMPTY = {
  enunciado: '', alternativaA: '', alternativaB: '', alternativaC: '', alternativaD: '',
  gabarito: 'A', justificativa: '', disciplinaId: '', tagIds: [],
};

export default function QuestoesTab() {
  const { confirmAction } = useNotification();
  const [disciplinas, setDisciplinas] = useState([]);
  const [tags, setTags] = useState([]);
  const [questoes, setQuestoes] = useState([]);
  const [filtroDisciplina, setFiltroDisciplina] = useState('');
  const [filtroTag, setFiltroTag] = useState('');
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [erro, setErro] = useState('');

  useEffect(() => {
    api.get('/disciplinas').then((res) => setDisciplinas(res.data)).catch(() => {});
    api.get('/tags').then((res) => setTags(res.data)).catch(() => {});
  }, []);

  function carregar() {
    const params = {};
    if (filtroDisciplina) params.disciplinaId = filtroDisciplina;
    if (filtroTag) params.tagId = filtroTag;
    api.get('/questoes', { params }).then((res) => setQuestoes(res.data)).catch(() => {});
  }

  useEffect(carregar, [filtroDisciplina, filtroTag]);

  function handleChange(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  function toggleTag(tagId) {
    setForm((f) => ({
      ...f,
      tagIds: f.tagIds.includes(tagId) ? f.tagIds.filter((t) => t !== tagId) : [...f.tagIds, tagId],
    }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    const payload = {
      ...form,
      enunciado: form.enunciado.trim(),
      alternativaA: form.alternativaA.trim(),
      alternativaB: form.alternativaB.trim(),
      alternativaC: form.alternativaC.trim(),
      alternativaD: form.alternativaD.trim(),
      justificativa: form.justificativa.trim(),
      disciplinaId: Number(form.disciplinaId),
      tagIds: form.tagIds.map(Number),
    };
    try {
      if (editingId) {
        await api.put(`/questoes/${editingId}`, payload);
      } else {
        await api.post('/questoes', payload);
      }
      setForm(EMPTY);
      setEditingId(null);
      setFiltroDisciplina('');
      setFiltroTag('');
      const response = await api.get('/questoes');
      setQuestoes(response.data);
    } catch (err) {
      setErro(getApiErrorMessage(err, 'Erro ao salvar questão'));
    }
  }

  function editar(q) {
    setEditingId(q.id);
    setForm({
      enunciado: q.enunciado, alternativaA: q.alternativaA, alternativaB: q.alternativaB,
      alternativaC: q.alternativaC, alternativaD: q.alternativaD, gabarito: q.gabarito,
      justificativa: q.justificativa || '', disciplinaId: String(q.disciplinaId),
      tagIds: q.tags.map((t) => t.id),
    });
  }

  function cancelarEdicao() {
    setEditingId(null);
    setForm(EMPTY);
    setErro('');
  }

  async function excluir(id) {
    const confirmed = await confirmAction({ title: 'Excluir questão?', message: 'Esta questão será removida permanentemente.', confirmLabel: 'Excluir' });
    if (!confirmed) return;
    try {
      await api.delete(`/questoes/${id}`);
      carregar();
    } catch (err) {
      setErro(getApiErrorMessage(err, 'Erro ao excluir questão'));
    }
  }

  return (
    <div>
      <div className="card">
        <h3>{editingId ? 'Editar questão' : 'Nova questão de múltipla escolha'}</h3>
        {erro && <div className="error-box">{erro}</div>}
        <form onSubmit={handleSubmit}>
          <div className="field">
            <label>Disciplina *</label>
            <select value={form.disciplinaId} onChange={(e) => handleChange('disciplinaId', e.target.value)} required>
              <option value="">Selecione...</option>
              {disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome} ({d.codigo})</option>)}
            </select>
          </div>
          <div className="field">
            <label>Enunciado *</label>
            <textarea rows={2} value={form.enunciado} onChange={(e) => handleChange('enunciado', e.target.value)} required />
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Alternativa A *</label>
              <input value={form.alternativaA} onChange={(e) => handleChange('alternativaA', e.target.value)} required />
            </div>
            <div className="field">
              <label>Alternativa B *</label>
              <input value={form.alternativaB} onChange={(e) => handleChange('alternativaB', e.target.value)} required />
            </div>
            <div className="field">
              <label>Alternativa C *</label>
              <input value={form.alternativaC} onChange={(e) => handleChange('alternativaC', e.target.value)} required />
            </div>
            <div className="field">
              <label>Alternativa D *</label>
              <input value={form.alternativaD} onChange={(e) => handleChange('alternativaD', e.target.value)} required />
            </div>
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Gabarito *</label>
              <select value={form.gabarito} onChange={(e) => handleChange('gabarito', e.target.value)} required>
                <option value="A">A</option>
                <option value="B">B</option>
                <option value="C">C</option>
                <option value="D">D</option>
              </select>
            </div>
          </div>
          <div className="field">
            <label>Justificativa (gabarito comentado)</label>
            <textarea rows={2} value={form.justificativa} onChange={(e) => handleChange('justificativa', e.target.value)} />
          </div>
          <div className="field">
            <label>Tags de conteúdo</label>
            <div>
              {tags.map((t) => (
                <label key={t.id} style={{ display: 'inline-flex', alignItems: 'center', gap: 4, marginRight: 12, fontWeight: 400, width: 'auto' }}>
                  <input type="checkbox" style={{ width: 'auto' }} checked={form.tagIds.includes(t.id)} onChange={() => toggleTag(t.id)} />
                  {t.nome}
                </label>
              ))}
              {tags.length === 0 && <span className="muted">Nenhuma tag cadastrada. Crie tags na aba "Tags".</span>}
            </div>
          </div>
          <div className="actions">
            <button type="submit">{editingId ? 'Salvar alterações' : 'Adicionar questão'}</button>
            {editingId && <button type="button" className="secondary" onClick={cancelarEdicao}>Cancelar</button>}
          </div>
        </form>
      </div>

      <div className="card">
        <h3>Banco de questões</h3>
        <div className="grid-2" style={{ marginBottom: 12 }}>
          <div className="field" style={{ marginBottom: 0 }}>
            <label>Filtrar por disciplina</label>
            <select value={filtroDisciplina} onChange={(e) => setFiltroDisciplina(e.target.value)}>
              <option value="">Todas</option>
              {disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome}</option>)}
            </select>
          </div>
          <div className="field" style={{ marginBottom: 0 }}>
            <label>Filtrar por tag</label>
            <select value={filtroTag} onChange={(e) => setFiltroTag(e.target.value)}>
              <option value="">Todas</option>
              {tags.map((t) => <option key={t.id} value={t.id}>{t.nome}</option>)}
            </select>
          </div>
        </div>

        {questoes.length === 0 && <p className="muted">Nenhuma questão encontrada.</p>}
        {questoes.map((q) => (
          <div className="list-item" key={q.id} style={{ alignItems: 'flex-start' }}>
            <div>
              <strong>{q.enunciado}</strong>
              <div className="muted">{q.disciplinaNome} — Gabarito: {q.gabarito}</div>
              <div style={{ marginTop: 4 }}>
                {q.tags.map((t) => <span className="tag-chip" key={t.id}>{t.nome}</span>)}
              </div>
            </div>
            <div className="actions">
              <button className="secondary" onClick={() => editar(q)}>Editar</button>
              <button className="danger" onClick={() => excluir(q.id)}>Excluir</button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
