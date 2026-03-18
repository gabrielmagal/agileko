interface BarItem {
  key: string;
  label: string;
  count: number;
  color: string;
}

interface BarChartProps {
  title: string;
  items: BarItem[];
}

export default function BarChart({ title, items }: BarChartProps) {
  const max = Math.max(...items.map(i => i.count), 1);

  return (
    <div className="rel-section">
      <h3 className="rel-section-title">{title}</h3>
      <div className="rel-bars">
        {items.map(({ key, label, count, color }) => {
          const pct = max > 0 ? (count / max) * 100 : 0;
          return (
            <div key={key} className="rel-bar-row">
              <span className="rel-bar-label">{label}</span>
              <div className="rel-bar-track">
                <div
                  className="rel-bar-fill"
                  style={{ width: `${pct}%`, background: color }}
                />
              </div>
              <span className="rel-bar-value">{count}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
}
