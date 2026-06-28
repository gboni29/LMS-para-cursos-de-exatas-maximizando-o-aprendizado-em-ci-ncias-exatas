import { useEffect, useState } from 'react';
import api from '../../api/client';
import { useNotification } from '../../components/NotificationProvider';

const EMPTY = { nome: '', codigo: '', ementa: '', cargaHoraria: '' };

export default function DisciplinasTab() {
  const { notify, confirmAction } = useNotification();
  const [disciplinas, setDisciplinas] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [erro, setErro] = useState('');
  const [matriculaEmail, setMatriculaEmail] = useState({});

  function carregar() {
    api.get('/disciplinas').then((res) => setDisciplinas(res.data)).catch(() => {});
  }

  useEffect(carregar, []);

  function handleChange(field, value) {
    setForm((f) => ({ ...f, [field]: value }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    const payload = { ...form, cargaHoraria: Number(form.cargaHoraria) };
    try {
      if (editingId) {
        await api.put(`/disciplinas/${editingId}`, payload);
      } else {
        await api.post('/disciplinas', payload);
      }
      setForm(EMPTY);
      setEditingId(null);
      carregar();
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao salvar disciplina');
    }
  }

  function editar(d) {
    setEditingId(d.id);
    setForm({ nome: d.nome, codigo: d.codigo, ementa: d.ementa, cargaHoraria: String(d.cargaHoraria) });
  }

  function cancelarEdicao() {
    setEditingId(null);
    setForm(EMPTY);
    setErro('');
  }

  async function excluir(id) {
    const confirmed = await confirmAction({ title: 'Excluir disciplina?', message: 'Esta ação removerá a disciplina permanentemente.', confirmLabel: 'Excluir' });
    if (!confirmed) return;
    setErro('');
    try {
      await api.delete(`/disciplinas/${id}`);
      carregar();
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao excluir disciplina');
    }
  }

  async function publicar(id) {
    setErro('');
    try {
      await api.post(`/disciplinas/${id}/publicar`);
      carregar();
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao publicar disciplina');
    }
  }

  async function matricular(id) {
    setErro('');
    const email = matriculaEmail[id];
    if (!email) return;
    try {
      await api.post(`/disciplinas/${id}/matricular`, { email });
      setMatriculaEmail((m) => ({ ...m, [id]: '' }));
      notify('Aluno matriculado com sucesso!', 'success');
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao matricular aluno');
    }
  }

  return (
    <div>
      <div className="card">
        <h3>{editingId ? 'Editar disciplina' : 'Nova disciplina'}</h3>
        {erro && <div className="error-box">{erro}</div>}
        <form onSubmit={handleSubmit}>
          <div className="grid-2">
            <div className="field">
              <label>Nome *</label>
              <input value={form.nome} onChange={(e) => handleChange('nome', e.target.value)} required />
            </div>
            <div className="field">
              <label>Código *</label>
              <input value={form.codigo} onChange={(e) => handleChange('codigo', e.target.value)} required />
            </div>
          </div>
          <div className="field">
            <label>Ementa *</label>
            <textarea rows={3} value={form.ementa} onChange={(e) => handleChange('ementa', e.target.value)} required />
          </div>
          <div className="field" style={{ maxWidth: 200 }}>
            <label>Carga horária (h) *</label>
            <input type="number" min="1" value={form.cargaHoraria} onChange={(e) => handleChange('cargaHoraria', e.target.value)} required />
          </div>
          <div className="actions">
            <button type="submit">{editingId ? 'Salvar alterações' : 'Criar disciplina'}</button>
            {editingId && <button type="button" className="secondary" onClick={cancelarEdicao}>Cancelar</button>}
          </div>
        </form>
      </div>

      <div className="card">
        <h3>Minhas disciplinas</h3>
        {disciplinas.length === 0 && <p className="muted">Nenhuma disciplina criada ainda.</p>}
        {disciplinas.map((d) => (
          <div className="list-item" key={d.id} style={{ flexDirection: 'column', alignItems: 'stretch' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div>
                <strong>{d.nome}</strong> <span className="muted">({d.codigo})</span>{' '}
                <span className={`badge ${d.status.toLowerCase()}`}>{d.status}</span>
                <div className="muted">{d.ementa}</div>
                <div className="muted">Carga horária: {d.cargaHoraria}h</div>
              </div>
              <div className="actions">
                {d.status === 'RASCUNHO' && (
                  <>
                    <button className="secondary" onClick={() => editar(d)}>Editar</button>
                    <button className="danger" onClick={() => excluir(d.id)}>Excluir</button>
                    <button onClick={() => publicar(d.id)}>Publicar</button>
                  </>
                )}
              </div>
            </div>
            {d.status === 'PUBLICADA' && (
              <div style={{ marginTop: 8, display: 'flex', gap: 8, alignItems: 'flex-end' }}>
                <div className="field" style={{ flex: 1, marginBottom: 0 }}>
                  <label>Matricular aluno (e-mail)</label>
                  <input
                    placeholder="aluno1@lms.com"
                    value={matriculaEmail[d.id] || ''}
                    onChange={(e) => setMatriculaEmail((m) => ({ ...m, [d.id]: e.target.value }))}
                  />
                </div>
                <button className="secondary" onClick={() => matricular(d.id)}>Matricular</button>
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
