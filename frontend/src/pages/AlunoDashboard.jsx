import { useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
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
    <div className="app-page">
      <Topbar />
      <nav className="tabs" aria-label="Navegação do aluno">
        {TABS.map((item) => <button key={item.key} className={tab === item.key ? 'active' : ''} onClick={() => setTab(item.key)}>{item.label}</button>)}
      </nav>
      <div className="container">
        <AnimatePresence mode="wait">
          <motion.div key={tab} initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} exit={{ opacity: 0, y: -6 }} transition={{ duration: 0.22 }}>
            {tab === 'atividades' && <AtividadesTab />}
            {tab === 'historico' && <HistoricoTab />}
          </motion.div>
        </AnimatePresence>
      </div>
    </div>
  );
}
