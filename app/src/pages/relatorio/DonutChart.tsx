import { STATUS_COLORS } from './constants';

interface DonutChartProps {
  byStatus: Record<string, number>;
  total: number;
}

export default function DonutChart({ byStatus, total }: DonutChartProps) {
  const done = byStatus['DONE'] ?? 0;
  const inProg = byStatus['IN_PROGRESS'] ?? 0;
  const todo = byStatus['TODO'] ?? 0;
  const safeTotal = total || 1;

  const donePct = (done / safeTotal) * 100;
  const inProgPct = (inProg / safeTotal) * 100;
  const todoPct = (todo / safeTotal) * 100;

  const inProgOffset = donePct;
  const todoOffset = donePct + inProgPct;

  return (
    <div className="rel-donut-section">
      <h3 className="rel-section-title">Progresso</h3>

      <div className="rel-donut-wrap">
        <svg className="rel-donut" viewBox="0 0 36 36">
          <circle className="rel-donut-bg" cx="18" cy="18" r="15.9155" />
          {donePct > 0 && (
            <circle className="rel-donut-seg" cx="18" cy="18" r="15.9155"
              stroke={STATUS_COLORS.DONE} strokeDasharray={`${donePct} ${100 - donePct}`}
              strokeDashoffset="0" />
          )}
          {inProgPct > 0 && (
            <circle className="rel-donut-seg" cx="18" cy="18" r="15.9155"
              stroke={STATUS_COLORS.IN_PROGRESS} strokeDasharray={`${inProgPct} ${100 - inProgPct}`}
              strokeDashoffset={`${-inProgOffset}`} />
          )}
          {todo > 0 && (
            <circle className="rel-donut-seg" cx="18" cy="18" r="15.9155"
              stroke={STATUS_COLORS.TODO} strokeDasharray={`${todoPct} ${100 - todoPct}`}
              strokeDashoffset={`${-todoOffset}`} />
          )}
        </svg>
        <div className="rel-donut-center">
          {Math.round((done / safeTotal) * 100)}%
        </div>
      </div>

      <div className="rel-donut-legend">
        <span className="rel-legend-item"><span className="rel-legend-dot" style={{ background: STATUS_COLORS.DONE }} /> Concluído</span>
        <span className="rel-legend-item"><span className="rel-legend-dot" style={{ background: STATUS_COLORS.IN_PROGRESS }} /> Em Progresso</span>
        <span className="rel-legend-item"><span className="rel-legend-dot" style={{ background: STATUS_COLORS.TODO }} /> A Fazer</span>
      </div>
    </div>
  );
}
