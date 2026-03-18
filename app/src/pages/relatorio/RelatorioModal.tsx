import './RelatorioModal.css';
import { useRelatorioData } from './useRelatorioData';
import {
  STATUS_KEYS, PRIORITY_KEYS,
  STATUS_LABELS, STATUS_COLORS,
  PRIORITY_LABELS, PRIORITY_COLORS,
} from './constants';
import BarChart from './BarChart';
import DonutChart from './DonutChart';

interface Props {
  token: string;
  projetoId: number;
  onClose: () => void;
}

export default function RelatorioModal({ token, projetoId, onClose }: Props) {
  const { data, error, loading } = useRelatorioData(token, projetoId);

  const statusItems = STATUS_KEYS.map(key => ({
    key,
    label: STATUS_LABELS[key] ?? key,
    count: data?.byStatus[key] ?? 0,
    color: STATUS_COLORS[key],
  }));

  const priorityItems = PRIORITY_KEYS.map(key => ({
    key,
    label: PRIORITY_LABELS[key] ?? key,
    count: data?.byPriority[key] ?? 0,
    color: PRIORITY_COLORS[key],
  }));

  return (
    <div className="rel-overlay" onClick={onClose}>
      <div className="rel-card" onClick={e => e.stopPropagation()}>
        <div className="rel-header">
          <h2 className="rel-title">📊 Relatório do Projeto</h2>
          <button className="rel-close" onClick={onClose}>×</button>
        </div>

        {loading && <p className="rel-msg">Carregando…</p>}
        {error && <p className="rel-msg rel-msg--error">{error}</p>}

        {data && (
          <>
            <div className="rel-project-name">{data.projetoNome}</div>

            <div className="rel-stat-total">
              <span className="rel-stat-number">{data.totalTarefas}</span>
              <span className="rel-stat-label">tarefas no total</span>
            </div>

            <div className="rel-sections">
              <BarChart title="Por Status" items={statusItems} />
              <BarChart title="Por Prioridade" items={priorityItems} />
            </div>

            {data.totalTarefas > 0 && (
              <DonutChart byStatus={data.byStatus} total={data.totalTarefas} />
            )}
          </>
        )}
      </div>
    </div>
  );
}
