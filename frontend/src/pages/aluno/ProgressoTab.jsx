import { useEffect, useState } from 'react';
import api from '../../api/client';
import StudentProgressView from '../../components/StudentProgressView';
export default function ProgressoTab() {
  const [data, setData] = useState(null); const [erro, setErro] = useState('');
  useEffect(() => { api.get('/progresso/meu').then((res) => setData(res.data)).catch((err) => setErro(err.response?.data?.message || 'Erro ao carregar progresso')); }, []);
  return <>{erro && <div className="error-box">{erro}</div>}<StudentProgressView data={data} /></>;
}
