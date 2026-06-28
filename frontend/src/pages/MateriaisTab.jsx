import { useEffect, useState } from 'react';
import api from '../api/client';
import { useAuth } from '../auth/AuthContext';
import { useNotification } from '../components/NotificationProvider';
import MaterialCard from '../components/MaterialCard';

const EMPTY = { titulo: '', descricao: '', disciplinaId: '', tagIds: [], tipo: 'LINK', url: '', arquivo: null };

export default function MateriaisTab() {
  const { user } = useAuth();
  const professor = user?.role === 'PROFESSOR';
  const { notify, confirmAction } = useNotification();
  const [materiais, setMateriais] = useState([]);
  const [disciplinas, setDisciplinas] = useState([]);
  const [tags, setTags] = useState([]);
  const [filtros, setFiltros] = useState({ disciplinaId: '', tagId: '' });
  const [form, setForm] = useState(EMPTY);
  const [erro, setErro] = useState('');
  const { disciplinaId, tagId } = filtros;

  function carregar() {
    const params = Object.fromEntries(Object.entries(filtros).filter(([, value]) => value));
    api.get('/materiais', { params }).then((res) => setMateriais(res.data)).catch((err) => setErro(err.response?.data?.message || 'Erro ao carregar materiais'));
  }

  useEffect(() => {
    api.get(professor ? '/disciplinas' : '/aluno/disciplinas').then((res) => setDisciplinas(res.data)).catch(() => {});
    api.get('/tags').then((res) => setTags(res.data)).catch(() => {});
  }, [professor]);
  useEffect(() => {
    const params = Object.fromEntries(Object.entries({ disciplinaId, tagId }).filter(([, value]) => value));
    api.get('/materiais', { params }).then((res) => setMateriais(res.data)).catch((err) => setErro(err.response?.data?.message || 'Erro ao carregar materiais'));
  }, [disciplinaId, tagId]);

  function toggleTag(id) {
    setForm((current) => ({ ...current, tagIds: current.tagIds.includes(id) ? current.tagIds.filter((tagId) => tagId !== id) : [...current.tagIds, id] }));
  }

  async function salvar(event) {
    event.preventDefault(); setErro('');
    const data = new FormData();
    data.append('titulo', form.titulo); data.append('descricao', form.descricao); data.append('disciplinaId', form.disciplinaId);
    form.tagIds.forEach((id) => data.append('tagIds', id)); data.append('tipo', form.tipo);
    if (form.tipo === 'PDF') data.append('arquivo', form.arquivo); else data.append('url', form.url);
    try {
      await api.post('/materiais', data);
      setForm(EMPTY); notify('Material publicado com sucesso.'); carregar();
    } catch (err) { setErro(err.response?.data?.message || 'Erro ao publicar material'); }
  }

  async function excluir(material) {
    if (!await confirmAction({ title: 'Excluir material?', message: `“${material.titulo}” deixará de estar disponível para os alunos.`, confirmLabel: 'Excluir' })) return;
    await api.delete(`/materiais/${material.id}`); notify('Material excluído.'); carregar();
  }

  return <div>
    {professor && <div className="card">
      <h3>Novo material de estudo</h3><p className="muted">Centralize PDFs, links e vídeos por disciplina e tópico.</p>
      {erro && <div className="error-box">{erro}</div>}
      <form onSubmit={salvar}>
        <div className="grid-2"><div className="field"><label>Título *</label><input value={form.titulo} onChange={(e) => setForm({ ...form, titulo: e.target.value })} required /></div>
          <div className="field"><label>Disciplina *</label><select value={form.disciplinaId} onChange={(e) => setForm({ ...form, disciplinaId: e.target.value })} required><option value="">Selecione</option>{disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome}</option>)}</select></div></div>
        <div className="field"><label>Descrição</label><textarea rows="2" value={form.descricao} onChange={(e) => setForm({ ...form, descricao: e.target.value })} /></div>
        <div className="grid-2"><div className="field"><label>Tipo *</label><select value={form.tipo} onChange={(e) => setForm({ ...form, tipo: e.target.value, url: '', arquivo: null })}><option value="LINK">Link externo</option><option value="VIDEO">Vídeo em embed</option><option value="PDF">PDF (até 20 MB)</option></select></div>
          <div className="field"><label>{form.tipo === 'PDF' ? 'Arquivo PDF *' : 'URL *'}</label>{form.tipo === 'PDF' ? <input type="file" accept="application/pdf,.pdf" onChange={(e) => setForm({ ...form, arquivo: e.target.files[0] })} required /> : <input type="url" value={form.url} placeholder={form.tipo === 'VIDEO' ? 'https://www.youtube.com/embed/...' : 'https://...'} onChange={(e) => setForm({ ...form, url: e.target.value })} required />}</div></div>
        <div className="field"><label>Tags *</label><div className="check-grid">{tags.map((tag) => <label key={tag.id} className="check-option"><input type="checkbox" checked={form.tagIds.includes(tag.id)} onChange={() => toggleTag(tag.id)} /> {tag.nome}</label>)}</div></div>
        <button>Publicar material</button>
      </form>
    </div>}
    <div className="card"><div className="section-heading"><div><h3>Biblioteca de materiais</h3><p className="muted">Filtre por turma ou conteúdo.</p></div><div className="filter-row"><select value={filtros.disciplinaId} onChange={(e) => setFiltros({ ...filtros, disciplinaId: e.target.value })}><option value="">Todas as disciplinas</option>{disciplinas.map((d) => <option key={d.id} value={d.id}>{d.nome}</option>)}</select><select value={filtros.tagId} onChange={(e) => setFiltros({ ...filtros, tagId: e.target.value })}><option value="">Todas as tags</option>{tags.map((tag) => <option key={tag.id} value={tag.id}>{tag.nome}</option>)}</select></div></div>
      {!professor && erro && <div className="error-box">{erro}</div>}
      {materiais.length === 0 ? <div className="empty-state"><strong>Nenhum material encontrado</strong><span>Experimente alterar os filtros.</span></div> : <div className="material-grid">{materiais.map((material) => <MaterialCard key={material.id} material={material} onDelete={professor ? excluir : null} />)}</div>}
    </div>
  </div>;
}
