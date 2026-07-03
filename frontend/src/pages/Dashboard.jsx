import { useEffect, useState, useCallback } from 'react'
import { useAuth } from '../context/AuthContext.jsx'
import { taskApi } from '../services/api'
import StatsBar from '../components/StatsBar.jsx'
import TaskCard from '../components/TaskCard.jsx'
import TaskForm from '../components/TaskForm.jsx'

const STATUS_FILTERS = [
  { label: 'All', value: '' },
  { label: 'To Do', value: 'TODO' },
  { label: 'In Progress', value: 'IN_PROGRESS' },
  { label: 'Done', value: 'DONE' },
]

export default function Dashboard() {
  const { user, logout } = useAuth()
  const [tasks, setTasks] = useState([])
  const [stats, setStats] = useState({ total: 0, todo: 0, inProgress: 0, done: 0 })
  const [filter, setFilter] = useState('')
  const [loading, setLoading] = useState(true)
  const [showForm, setShowForm] = useState(false)
  const [editing, setEditing] = useState(null)

  const load = useCallback(async () => {
    setLoading(true)
    try {
      const params = filter ? { status: filter } : {}
      const [tasksRes, statsRes] = await Promise.all([
        taskApi.list(params),
        taskApi.stats(),
      ])
      setTasks(tasksRes.data.content || [])
      setStats(statsRes.data)
    } catch {
      // interceptor handles auth errors
    } finally {
      setLoading(false)
    }
  }, [filter])

  useEffect(() => {
    load()
  }, [load])

  const handleSave = async (data) => {
    if (editing) {
      await taskApi.update(editing.id, data)
    } else {
      await taskApi.create(data)
    }
    setShowForm(false)
    setEditing(null)
    load()
  }

  const handleDelete = async (id) => {
    if (!confirm('Delete this task?')) return
    await taskApi.remove(id)
    load()
  }

  const handleStatusChange = async (task, status) => {
    await taskApi.update(task.id, { ...task, status })
    load()
  }

  const openEdit = (task) => {
    setEditing(task)
    setShowForm(true)
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="brand">
          <span className="brand-mark">✓</span>
          <h1>TaskFlow</h1>
        </div>
        <div className="topbar-right">
          <span className="greeting">Hi, {user?.fullName || user?.username}</span>
          <button className="btn-ghost" onClick={logout}>Logout</button>
        </div>
      </header>

      <main className="container">
        <StatsBar stats={stats} />

        <div className="toolbar">
          <div className="filters">
            {STATUS_FILTERS.map((f) => (
              <button
                key={f.value}
                className={`chip ${filter === f.value ? 'chip-active' : ''}`}
                onClick={() => setFilter(f.value)}
              >
                {f.label}
              </button>
            ))}
          </div>
          <button
            className="btn-primary"
            onClick={() => { setEditing(null); setShowForm(true) }}
          >
            + New Task
          </button>
        </div>

        {loading ? (
          <div className="empty">Loading…</div>
        ) : tasks.length === 0 ? (
          <div className="empty">
            <p>No tasks yet.</p>
            <button className="btn-primary" onClick={() => setShowForm(true)}>
              Create your first task
            </button>
          </div>
        ) : (
          <div className="task-grid">
            {tasks.map((task) => (
              <TaskCard
                key={task.id}
                task={task}
                onEdit={() => openEdit(task)}
                onDelete={() => handleDelete(task.id)}
                onStatusChange={(status) => handleStatusChange(task, status)}
              />
            ))}
          </div>
        )}
      </main>

      {showForm && (
        <TaskForm
          initial={editing}
          onSave={handleSave}
          onClose={() => { setShowForm(false); setEditing(null) }}
        />
      )}
    </div>
  )
}
