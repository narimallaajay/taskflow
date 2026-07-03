export default function StatsBar({ stats }) {
  const items = [
    { label: 'Total', value: stats.total, cls: 'stat-total' },
    { label: 'To Do', value: stats.todo, cls: 'stat-todo' },
    { label: 'In Progress', value: stats.inProgress, cls: 'stat-progress' },
    { label: 'Done', value: stats.done, cls: 'stat-done' },
  ]
  return (
    <div className="stats-bar">
      {items.map((it) => (
        <div key={it.label} className={`stat-card ${it.cls}`}>
          <span className="stat-value">{it.value}</span>
          <span className="stat-label">{it.label}</span>
        </div>
      ))}
    </div>
  )
}
