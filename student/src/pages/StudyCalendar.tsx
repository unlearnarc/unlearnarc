import { useEffect, useRef, useState } from 'react';
import { createPortal } from 'react-dom';
import { Link, useNavigate } from 'react-router-dom';
import { Check } from 'lucide-react';
import type { StudyTask } from '../api/studyPlan';

const STUDY_DAYS = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday'];
function shiftStudyDate(date: string, days: number) {
  const d = new Date(`${date}T12:00:00Z`);
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
}
function studyDateLabel(date: string) {
  return new Date(`${date}T12:00:00Z`).toLocaleDateString(undefined, { timeZone: 'UTC', month: 'short', day: 'numeric', weekday: 'short' });
}

export function StudyCalendar({ start, today, tasks, busy, onComplete }: {
  start: string; today: string; tasks: StudyTask[]; busy: boolean; onComplete: (id: string) => void;
}) {
  const navigate = useNavigate();
  const [active, setActive] = useState<{ date: string; left: number; top: number; height: number } | null>(null);
  const closeTimer = useRef<ReturnType<typeof setTimeout> | undefined>(undefined);
  const popup = useRef<HTMLDivElement>(null);
  const trigger = useRef<HTMLButtonElement | null>(null);
  const keepOpen = () => clearTimeout(closeTimer.current);
  const close = () => { keepOpen(); setActive(null); };
  const closeSoon = () => { keepOpen(); closeTimer.current = setTimeout(() => setActive(null), 200); };
  useEffect(() => () => clearTimeout(closeTimer.current), []);
  useEffect(() => {
    const dismiss = (event: Event) => {
      if (event.target instanceof Node && popup.current?.contains(event.target)) return;
      setActive(null);
    };
    const dismissOutside = (event: PointerEvent) => {
      if (event.target instanceof Node && (popup.current?.contains(event.target) || trigger.current?.contains(event.target))) return;
      setActive(null);
    };
    window.addEventListener('resize', dismiss);
    document.addEventListener('pointerdown', dismissOutside);
    return () => {
      window.removeEventListener('resize', dismiss);
      document.removeEventListener('pointerdown', dismissOutside);
    };
  }, []);
  const show = (date: string, element: HTMLButtonElement) => {
    keepOpen();
    trigger.current = element;
    const rect = element.getBoundingClientRect();
    const below = window.innerHeight - rect.bottom - 18;
    const above = rect.top - 18;
    const openBelow = below >= 240 || below >= above;
    const height = Math.max(80, Math.min(340, openBelow ? below : above));
    const width = Math.min(340, window.innerWidth - 24);
    setActive({ date, left: Math.max(12, Math.min(rect.left, window.innerWidth - width - 12)), top: openBelow ? rect.bottom + 6 : Math.max(12, rect.top - height - 6), height });
  };
  const dayTasks = (date: string) => tasks.filter(task => task.scheduledDate === date);
  const launch = (date: string) => {
    const available = dayTasks(date).filter(task => task.available && task.href);
    const task = available.find(task => !task.completedAt) ?? available[0];
    if (task?.href) navigate(task.href);
  };
  const activeTasks = active ? dayTasks(active.date) : [];
  return <>
    <div className="study-calendar" role="group" aria-label="Four-week study calendar">
      {STUDY_DAYS.map(day => <div className="study-weekday" key={day}><abbr title={day}>{day.slice(0, 3)}</abbr></div>)}
      {Array.from({ length: 28 }, (_, i) => {
        const date = shiftStudyDate(start, i);
        const list = dayTasks(date);
        const remaining = list.filter(task => !task.completedAt);
        const done = list.length > 0 && !remaining.length;
        return <button type="button" key={date}
          className={`study-day${date === today ? ' is-today' : ''}${list.length ? ' has-tasks' : ''}${done ? ' is-complete' : ''}${remaining.length && date < today ? ' is-overdue' : ''}`}
          aria-label={`${studyDateLabel(date)}: ${list.length} tasks${done ? ', completed' : ''}`}
          aria-current={date === today ? 'date' : undefined}
          aria-haspopup="dialog" aria-expanded={active?.date === date} aria-controls={active?.date === date ? 'study-day-details' : undefined}
          onMouseEnter={e => show(date, e.currentTarget)} onMouseLeave={closeSoon}
          onFocus={e => show(date, e.currentTarget)} onBlur={e => { if (!popup.current?.contains(e.relatedTarget as Node)) closeSoon(); }}
          onClick={e => show(date, e.currentTarget)} onDoubleClick={() => launch(date)}
          onKeyDown={e => {
            if (e.key === 'Enter') { e.preventDefault(); launch(date); }
            if (e.key === 'Escape') { e.preventDefault(); close(); }
            if (e.key === 'ArrowDown' && active?.date === date) { e.preventDefault(); popup.current?.querySelector<HTMLElement>('a, button')?.focus(); }
          }}>
          <time dateTime={date}>{Number(date.slice(8))}<small>{new Date(`${date}T12:00:00Z`).toLocaleDateString(undefined, { month: 'short', timeZone: 'UTC' })}</small></time>
          <span className="study-day-count">{done ? <Check size={13} aria-hidden="true" /> : null}{list.length ? `${list.length} task${list.length === 1 ? '' : 's'}` : '—'}</span>
          <span className="study-day-dots" aria-hidden="true">{list.slice(0, 4).map(task => <i key={task.id} className={task.completedAt ? 'is-done' : ''} />)}</span>
        </button>;
      })}
    </div>
    {active && createPortal(<div ref={popup} id="study-day-details" role="dialog" aria-label={`Tasks for ${studyDateLabel(active.date)}`}
      className="study-day-popup" style={{ left: active.left, top: active.top, maxHeight: active.height }}
      onMouseEnter={keepOpen} onMouseLeave={closeSoon} onFocus={keepOpen}
      onWheel={event => event.stopPropagation()}
      onBlur={e => { if (!e.currentTarget.contains(e.relatedTarget as Node) && e.relatedTarget !== trigger.current) closeSoon(); }}
      onKeyDown={e => { if (e.key === 'Escape') { e.stopPropagation(); trigger.current?.focus(); close(); } }}>
      <div className="study-popup-header"><strong>{studyDateLabel(active.date)}</strong><button type="button" aria-label="Close day details" onClick={() => { trigger.current?.focus(); close(); }}>×</button></div>
      {activeTasks.length ? <ul className="study-popup-tasks">{activeTasks.map(task => <li key={task.id}>
        <div className="study-task-meta"><span>{task.taskType}{task.revisionInterval > 0 ? ` · Day ${task.revisionInterval}` : ''}</span><span>{task.estimatedMinutes} min</span></div>
        {task.available && task.href ? <Link className="study-task-title" to={task.href}>{task.title}</Link> : <strong>{task.title}</strong>}
        <p>{task.courseName} · {task.activity}</p>
        <p>{task.topicCompleted ? 'Topic completed' : 'Pending'}{typeof task.bestTopicScore === 'number' && Number.isFinite(task.bestTopicScore) && ` · Best quiz: ${task.bestTopicScore.toFixed(2)}%`}</p>
        {!task.available && <p className="text-danger">This lesson is no longer available. Edit preferences to refresh your plan.</p>}
        {task.completedAt ? <span className="study-done"><Check size={14} aria-hidden="true" /> Completed</span> : <button type="button" className="ua-btn ua-btn--primary ua-btn--sm"
          disabled={busy || !task.available || task.scheduledDate > today || (task.taskType === 'Test' && !task.topicCompleted)}
          onClick={() => { onComplete(task.id); close(); }} aria-label={`Complete ${task.taskType.toLowerCase()}: ${task.title}`}>Mark as completed</button>}
      </li>)}</ul> : <p className="study-empty">No tasks scheduled. Enjoy your break.</p>}
      <p className="study-popup-hint">Double-click a day or press Enter to open its first unfinished activity. Select a topic above to open a specific task.</p>
    </div>, document.body)}
  </>;
}
