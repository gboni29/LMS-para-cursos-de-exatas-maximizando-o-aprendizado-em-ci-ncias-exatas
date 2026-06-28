import { useEffect, useState } from 'react';
import api from '../../api/client';
import { useNotification } from '../../components/NotificationProvider';

const EMPTY = { titulo: '', disciplinaId: '', questaoIds: [], dataDisponibilizacao: '', prazoEntrega: '' };

export default function QuestionariosTab() {
  const { confirmAction } = useNotification();
  const [disciplinas, setDisciplinas] = useState([]);
  const [questoes, setQuestoes] = useState([]);
  const [questionarios, setQuestionarios] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [erro, setErro] = useState('');

  useEffect(() => {
    api.get('/disciplinas').then((res) => setDisciplinas(res.data)).catch(() => {});
    carregar();
  }, []);

  function carregar() {
    api.get('/questionarios').then((res) => setQuestionarios(res.data)).catch(() => {});
  }

  useEffect(() => {
    if (form.disciplinaId) {
      api.get('/questoes', { params: { disciplinaId: form.disciplinaId } }).then((res) => setQuestoes(res.data)).catch(() => {});
    }
  }, [form.disciplinaId]);

  function handleChange(field, value) {
    if (field === 'disciplinaId' && !value) setQuestoes([]);
    setForm((f) => ({ ...f, [field]: value, ...(field === 'disciplinaId' ? { questaoIds: [] } : {}) }));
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
    const payload = { ...form, disciplinaId: Number(form.disciplinaId) };
    try {
      if (editingId) {
        await api.put(`/questionarios/${editingId}`, payload);
      } else {
        await api.post('/questionarios', payload);
      }
      setForm(EMPTY);
      setEditingId(null);
      carregar();
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao salvar questionário');
    }
  }

  function editar(q) {
    setEditingId(q.id);
    setForm({
      titulo: q.titulo,
      disciplinaId: String(q.disciplinaId),
      questaoIds: q.questoes.map((qq) => qq.id),
      dataDisponibilizacao: q.dataDisponibilizacao?.slice(0, 16) || '',
      prazoEntrega: q.prazoEntrega?.slice(0, 16) || '',
    });
  }

  function cancelarEdicao() {
    setEditingId(null);
    setForm(EMPTY);
    setErro('');
  }

  async function excluir(id) {
    const confirmed = await confirmAction({ title: 'Excluir questionário?', message: 'Esta ação não poderá ser desfeita.', confirmLabel: 'Excluir' });
    if (!confirmed) return;
    try {
      await api.delete(`/questionarios/${id}`);
      carregar();
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao excluir questionário');
    }
  }

  async function publicar(id) {
    try {
      await api.post(`/questionarios/${id}/publicar`);
      carregar();
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao publicar questionário');
    }
  }

  return (
    <div>
      <div className="card">
        <h3>{editingId ? 'Editar questionário' : 'Novo questionário'}</h3>
        {erro && <div className="error-box">{erro}</div>}
        <form onSubmit={handleSubmit}>
          <div className="field">
            <label>Título *</label>
            <input value={form.titulo} onChange={(e) => handleChange('titulo', e.target.value)} required />
          </div>
          <div className="field">
            <label>Disciplina *</label>
            <select value={form.disciplinaId} onChange={(e) => handleChange('disciplinaId', e.target.value)} required>
              <option value="">Selecione...</option>
              {disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome} ({d.codigo})</option>)}
            </select>
          </div>
          <div className="grid-2">
            <div className="field">
              <label>Data de disponibilização *</label>
              <input type="datetime-local" value={form.dataDisponibilizacao} onChange={(e) => handleChange('dataDisponibilizacao', e.target.value)} required />
            </div>
            <div className="field">
              <label>Prazo de entrega *</label>
              <input type="datetime-local" value={form.prazoEntrega} onChange={(e) => handleChange('prazoEntrega', e.target.value)} required />
            </div>
          </div>
          <div className="field">
            <label>Questões *</label>
            {!form.disciplinaId && <p className="muted">Selecione uma disciplina para listar as questões disponíveis.</p>}
            {questoes.map((q) => (
              <label key={q.id} style={{ display: 'flex', alignItems: 'flex-start', gap: 8, fontWeight: 400, marginBottom: 6 }}>
                <input type="checkbox" style={{ width: 'auto', marginTop: 4 }} checked={form.questaoIds.includes(q.id)} onChange={() => toggleQuestao(q.id)} />
                <span>{q.enunciado}</span>
              </label>
            ))}
            {form.disciplinaId && questoes.length === 0 && <p className="muted">Nenhuma questão cadastrada para esta disciplina. Cadastre no Banco de Questões.</p>}
          </div>
          <div className="actions">
            <button type="submit">{editingId ? 'Salvar alterações' : 'Criar questionário'}</button>
            {editingId && <button type="button" className="secondary" onClick={cancelarEdicao}>Cancelar</button>}
          </div>
        </form>
      </div>

      <div className="card">
        <h3>Questionários</h3>
        {questionarios.length === 0 && <p className="muted">Nenhum questionário criado.</p>}
        {questionarios.map((q) => (
          <div className="list-item" key={q.id}>
            <div>
              <strong>{q.titulo}</strong> <span className={`badge ${q.status.toLowerCase()}`}>{q.status}</span>
              <div className="muted">{q.disciplinaNome} — {q.questoes.length} questão(ões)</div>
              <div className="muted">Disponível: {formatar(q.dataDisponibilizacao)} · Prazo: {formatar(q.prazoEntrega)}</div>
            </div>
            <div className="actions">
              {q.status === 'RASCUNHO' && (
                <>
                  <button className="secondary" onClick={() => editar(q)}>Editar</button>
                  <button className="danger" onClick={() => excluir(q.id)}>Excluir</button>
                  <button onClick={() => publicar(q.id)}>Publicar</button>
                </>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

function formatar(dt) {
  if (!dt) return '-';
  return new Date(dt).toLocaleString('pt-BR');
}
