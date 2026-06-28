import { useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import Topbar from '../components/Topbar';
import DisciplinasTab from './professor/DisciplinasTab';
import TagsTab from './professor/TagsTab';
import QuestoesTab from './professor/QuestoesTab';
import QuestionariosTab from './professor/QuestionariosTab';
import SimuladosTab from './professor/SimuladosTab';
import MateriaisTab from './MateriaisTab';
import ProgressoTurmaTab from './professor/ProgressoTurmaTab';
import FeedbacksTab from './professor/FeedbacksTab';
import RelatorioIaTab from './professor/RelatorioIaTab';

const TABS = [
  { key: 'disciplinas', label: 'Disciplinas' },
  { key: 'tags', label: 'Tags' },
  { key: 'questoes', label: 'Banco de Questões' },
  { key: 'questionarios', label: 'Questionários' },
  { key: 'simulados', label: 'Simulados' },
  { key: 'materiais', label: 'Materiais' },
  { key: 'progresso', label: 'Progresso' },
  { key: 'feedbacks', label: 'Feedbacks' },
  { key: 'inteligencia', label: 'Análise IA ✦' },
];

export default function ProfessorDashboard() {
  const [tab, setTab] = useState('disciplinas');

  return (
    <div className="app-page">
      <Topbar />
      <nav className="tabs" aria-label="Navegação do professor">
        {TABS.map((item) => <button key={item.key} className={tab === item.key ? 'active' : ''} onClick={() => setTab(item.key)}>{item.label}</button>)}
      </nav>
      <div className="container">
        <AnimatePresence mode="wait">
          <motion.div key={tab} initial={{ opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} exit={{ opacity: 0, y: -6 }} transition={{ duration: 0.22 }}>
            {tab === 'disciplinas' && <DisciplinasTab />}
            {tab === 'tags' && <TagsTab />}
            {tab === 'questoes' && <QuestoesTab />}
            {tab === 'questionarios' && <QuestionariosTab />}
            {tab === 'simulados' && <SimuladosTab />}
            {tab === 'materiais' && <MateriaisTab />}
            {tab === 'progresso' && <ProgressoTurmaTab />}
            {tab === 'feedbacks' && <FeedbacksTab />}
            {tab === 'inteligencia' && <RelatorioIaTab />}
          </motion.div>
        </AnimatePresence>
      </div>
    </div>
  );
}
