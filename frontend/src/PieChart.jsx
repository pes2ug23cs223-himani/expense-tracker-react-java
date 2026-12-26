const COLORS = { Food: '#ff6666', Travel: '#66b2ff', Other: '#5cc95c', 'Platform Fee': '#ffb84d' };

export default function PieChart({ expenses }) {
  const totals = {};
  expenses.forEach((e) => { totals[e.category] = (totals[e.category] || 0) + e.amount; });
  const sum = Object.values(totals).reduce((a, b) => a + b, 0);
  if (!sum) return <p>No expenses this month.</p>;

  let start = 0;
  return (
    <div>
      <svg viewBox="0 0 64 64" width="220" role="img" aria-label="Spending by category">
        {Object.entries(totals).map(([name, value]) => {
          const share = (value / sum) * 100;
          const slice = (
            <circle key={name} r="16" cx="32" cy="32" fill="none" stroke={COLORS[name]} strokeWidth="32"
              pathLength="100" strokeDasharray={`${share} ${100 - share}`} strokeDashoffset={-start}
              transform="rotate(-90 32 32)" />
          );
          start += share;
          return slice;
        })}
      </svg>
      {Object.entries(totals).map(([name, value]) => (
        <div key={name}>
          <span style={{ color: COLORS[name] }}>■</span> {name}: ₹{value.toFixed(2)} ({((value / sum) * 100).toFixed(1)}%)
        </div>
      ))}
    </div>
  );
}
