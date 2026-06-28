import { useEffect, useState } from 'react';
import api from '../../api/client';
import { useNotification } from '../../components/NotificationProvider';

export default function TagsTab() {
  const { confirmAction } = useNotification();
  const [tags, setTags] = useState([]);
  const [nome, setNome] = useState('');
  const [editingId, setEditingId] = useState(null);
  const [erro, setErro] = useState('');

  function carregar() {
    api.get('/tags').then((res) => setTags(res.data)).catch(() => {});
  }

  useEffect(carregar, []);

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    try {
      if (editingId) {
        await api.put(`/tags/${editingId}`, { nome });
      } else {
        await api.post('/tags', { nome });
      }
      setNome('');
      setEditingId(null);
      carregar();
    } catch (err) {
      setErro(err.response?.data?.message || 'Erro ao salvar tag');
    }
  }

  function editar(t) {
    setEditingId(t.id);
    setNome(t.nome);
  }

  async function excluir(t) {
    setErro('');
    try {
      await api.delete(`/tags/${t.id}`);
      carregar();
    } catch (err) {
      const data = err.response?.data;
      if (err.response?.status === 409 && data?.confirmacaoNecessaria) {
        const confirmed = await confirmAction({ title: 'Tag em uso', message: `${data.message} Deseja excluir mesmo assim?`, confirmLabel: 'Excluir mesmo assim' });
        if (confirmed) {
          try {
            await api.delete(`/tags/${t.id}?force=true`);
            carregar();
          } catch (err2) {
            setErro(err2.response?.data?.message || 'Erro ao excluir tag');
          }
        }
      } else {
        setErro(data?.message || 'Erro ao excluir tag');
      }
    }
  }

  return (
    <div>
      <div className="card">
        <h3>{editingId ? 'Editar tag' : 'Nova tag de conteúdo'}</h3>
        <p className="muted">Tags representam os conteúdos/tópicos que conectam questões, simulados e materiais.</p>
        {erro && <div className="error-box">{erro}</div>}
        <form onSubmit={handleSubmit} style={{ display: 'flex', gap: 8, alignItems: 'flex-end' }}>
          <div className="field" style={{ flex: 1, marginBottom: 0 }}>
            <label>Nome da tag</label>
            <input value={nome} onChange={(e) => setNome(e.target.value)} required placeholder="Ex: Derivadas" />
          </div>
          <button type="submit">{editingId ? 'Salvar' : 'Criar'}</button>
          {editingId && <button type="button" className="secondary" onClick={() => { setEditingId(null); setNome(''); }}>Cancelar</button>}
        </form>
      </div>

      <div className="card">
        <h3>Tags cadastradas</h3>
        {tags.length === 0 && <p className="muted">Nenhuma tag cadastrada.</p>}
        {tags.map((t) => (
          <div className="list-item" key={t.id}>
            <div>
              <strong>{t.nome}</strong>{' '}
              <span className="muted">— {t.questoesAssociadas} questão(ões) associada(s)</span>
            </div>
            <div className="actions">
              <button className="secondary" onClick={() => editar(t)}>Editar</button>
              <button className="danger" onClick={() => excluir(t)}>Excluir</button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
