import { useEffect, useState } from 'react';
import api from '../api/client';

export default function MaterialCard({ material, onDelete }) {
  const [pdfUrl, setPdfUrl] = useState(null);
  const isInternalPdf = material.tipo === 'PDF' && material.url.startsWith('/materiais/');

  useEffect(() => {
    if (!isInternalPdf) return undefined;
    let objectUrl;
    api.get(material.url, { responseType: 'blob' }).then((response) => {
      objectUrl = URL.createObjectURL(response.data);
      setPdfUrl(objectUrl);
    });
    return () => { if (objectUrl) URL.revokeObjectURL(objectUrl); };
  }, [isInternalPdf, material.url]);

  const viewUrl = isInternalPdf ? pdfUrl : material.url;
  return (
    <article className="material-card">
      <div className="material-meta"><span className={`material-type type-${material.tipo.toLowerCase()}`}>{material.tipo}</span><span>{material.disciplinaNome}</span></div>
      <h3>{material.titulo}</h3>
      <p>{material.descricao || 'Sem descrição.'}</p>
      <div>{material.tags.map((tag) => <span className="tag-chip" key={tag.id}>{tag.nome}</span>)}</div>
      {material.tipo === 'VIDEO' && <div className="media-frame"><iframe src={material.url} title={material.titulo} allowFullScreen /></div>}
      {material.tipo === 'PDF' && viewUrl && <div className="pdf-frame"><iframe src={viewUrl} title={`PDF: ${material.titulo}`} /></div>}
      <div className="actions material-actions">
        {material.tipo === 'LINK' && <a className="button-link" href={material.url} target="_blank" rel="noreferrer">Abrir link ↗</a>}
        {material.tipo === 'PDF' && viewUrl && <a className="button-link secondary-link" href={viewUrl} target="_blank" rel="noreferrer">Abrir PDF</a>}
        {onDelete && <button className="danger" onClick={() => onDelete(material)}>Excluir</button>}
      </div>
    </article>
  );
}
