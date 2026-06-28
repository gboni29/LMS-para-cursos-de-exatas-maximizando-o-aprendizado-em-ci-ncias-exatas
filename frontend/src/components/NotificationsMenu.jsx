import { useEffect, useState } from 'react';
import api from '../api/client';
export default function NotificationsMenu() {
  const [open, setOpen] = useState(false); const [items, setItems] = useState([]);
  function carregar() { api.get('/notificacoes').then((r) => setItems(r.data)).catch(() => {}); }
  useEffect(() => {
    carregar();
    const interval = setInterval(carregar, 30000);
    return () => clearInterval(interval);
  }, []);
  async function ler(item) { if (!item.lida) { await api.put(`/notificacoes/${item.id}/ler`); carregar(); } }
  const unread = items.filter((i) => !i.lida).length;
  return <div className="notifications-menu"><button className="theme-toggle compact" onClick={() => setOpen(!open)} aria-label="Notificações">♢{unread > 0 && <b>{unread}</b>}</button>{open && <div className="notifications-popover"><div className="popover-title"><strong>Notificações</strong><span>{unread} nova(s)</span></div>{items.length === 0 ? <p className="muted">Nenhuma notificação.</p> : items.map((item) => <button key={item.id} className={item.lida ? 'read' : ''} onClick={() => ler(item)}><span>{item.mensagem}</span><small>{new Date(item.criadaEm).toLocaleString('pt-BR')}</small></button>)}</div>}</div>;
}
