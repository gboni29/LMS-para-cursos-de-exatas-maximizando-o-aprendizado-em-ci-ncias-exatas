import { useState } from 'react';
import Topbar from '../components/Topbar';
import DisciplinasTab from './professor/DisciplinasTab';
import TagsTab from './professor/TagsTab';
import QuestoesTab from './professor/QuestoesTab';
import QuestionariosTab from './professor/QuestionariosTab';
import SimuladosTab from './professor/SimuladosTab';

const TABS = [
  { key: 'disciplinas', label: 'Disciplinas' },
  { key: 'tags', label: 'Tags' },
  { key: 'questoes', label: 'Banco de Questões' },
  { key: 'questionarios', label: 'Questionários' },
  { key: 'simulados', label: 'Simulados' },
];

export default function ProfessorDashboard() {
  const [tab, setTab] = useState('disciplinas');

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
        {tab === 'disciplinas' && <DisciplinasTab />}
        {tab === 'tags' && <TagsTab />}
        {tab === 'questoes' && <QuestoesTab />}
        {tab === 'questionarios' && <QuestionariosTab />}
        {tab === 'simulados' && <SimuladosTab />}
      </div>
    </div>
  );
}
