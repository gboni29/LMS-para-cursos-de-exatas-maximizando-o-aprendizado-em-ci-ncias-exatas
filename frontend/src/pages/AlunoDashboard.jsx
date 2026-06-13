import { useState } from 'react';
import Topbar from '../components/Topbar';
import AtividadesTab from './aluno/AtividadesTab';
import HistoricoTab from './aluno/HistoricoTab';

const TABS = [
  { key: 'atividades', label: 'Minhas Atividades' },
  { key: 'historico', label: 'Histórico' },
];

export default function AlunoDashboard() {
  const [tab, setTab] = useState('atividades');

  return (
    <div>
      <Topbar />
      <div className="tabs">
        {TABS.map((t) => (
          <button key={t.key} className={tab === t.key ? 'active' : ''} onClick={() => setTab(t.key)}>
            {t.label}
          </button>
        ))}
      </div>
      <div className="container">
        {tab === 'atividades' && <AtividadesTab />}
        {tab === 'historico' && <HistoricoTab />}
      </div>
    </div>
  );
}
