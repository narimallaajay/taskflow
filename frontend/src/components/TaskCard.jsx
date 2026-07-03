const PRIORITY_CLASS = {
  LOW: 'prio-low',
  MEDIUM: 'prio-medium',
  HIGH: 'prio-high',
}

const STATUS_OPTIONS = [
  { label: 'To Do', value: 'TODO' },
  { label: 'In Progress', value: 'IN_PROGRESS' },
  { label: 'Done', value: 'DONE' },
]

export default function TaskCard({ task, onEdit, onDelete, onStatusChange }) {
  const isOverdue =
    task.dueDate && task.status !== 'DONE' && new Date(task.dueDate) < new Date().setHours(0, 0, 0, 0)

  return (
    <div className={`task-card status-${task.status.toLowerCase()}`}>
      <div className="task-card-head">
        <span className={`badge ${PRIORITY_CLASS[task.priority]}`}>{task.priority}</span>
        <div className="task-actions">
          <button className="icon-btn" onClick={onEdit} title="Edit">✎</button>
          <button className="icon-btn danger" onClick={onDelete} title="Delete">🗑</button>
        </div>
      </div>

      <h3 className={task.status === 'DONE' ? 'done-title' : ''}>{task.title}</h3>
      {task.description && <p className="task-desc">{task.description}</p>}

      <div className="task-card-foot">
        {task.dueDate && (
          <span className={`due ${isOverdue ? 'overdue' : ''}`}>
            📅 {task.dueDate}
          </span>
        )}
        <select
          className="status-select"
          value={task.status}
          onChange={(e) => onStatusChange(e.target.value)}
        >
          {STATUS_OPTIONS.map((o) => (
            <option key={o.value} value={o.value}>{o.label}</option>
          ))}
        </select>
      </div>
    </div>
  )
}
