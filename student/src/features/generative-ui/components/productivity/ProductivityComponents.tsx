import React, { useEffect, useState } from 'react';
import { Check, ListChecks, Pause, Play, RotateCcw, Timer as TimerIcon } from 'lucide-react';
import { clsx } from 'clsx';
import type { TaskListProps, TimerProps } from '../../types/ui.types';

export const TaskList: React.FC<TaskListProps & {
  completedActions?: Record<string, boolean>;
  onAction?: (actionId: string) => void;
}> = ({ title, tasks, completedActions, onAction }) => {
  const [localDone, setLocalDone] = useState<Record<string, boolean>>({});

  return (
    <div className="card p-4 space-y-3">
      <div className="flex items-center gap-2">
        <ListChecks size={17} className="text-primary-500" aria-hidden="true" />
        <h3 className="text-sm font-semibold text-text-primary">{title}</h3>
      </div>
      <div className="space-y-2">
        {tasks.map((task) => {
          const isDone =
            (task.actionId && completedActions?.[task.actionId]) ||
            localDone[task.id] ||
            !!task.completed;
          return (
            <button
              key={task.id}
              type="button"
              role="checkbox"
              aria-checked={isDone}
              onClick={() => {
                setLocalDone((prev) => ({ ...prev, [task.id]: !isDone }));
                if (task.actionId && onAction && !isDone) onAction(task.actionId);
              }}
              className="w-full flex items-center gap-3 p-2.5 rounded-[8px] border border-border bg-bg-soft hover:border-primary-300 transition text-left"
            >
              <span
                className={clsx(
                  'w-4 h-4 rounded-[5px] border flex items-center justify-center shrink-0 transition',
                  isDone ? 'bg-success border-success text-white' : 'border-border bg-surface',
                )}
              >
                {isDone && <Check size={11} strokeWidth={3} aria-hidden="true" />}
              </span>
              <span className={clsx('text-xs', isDone ? 'line-through text-text-muted' : 'text-text-primary')}>
                {task.label}
              </span>
            </button>
          );
        })}
      </div>
    </div>
  );
};

export const Timer: React.FC<TimerProps> = ({ label = 'Focus Timer', durationMinutes }) => {
  const [secondsLeft, setSecondsLeft] = useState(durationMinutes * 60);
  const [running, setRunning] = useState(false);

  useEffect(() => {
    setSecondsLeft(durationMinutes * 60);
    setRunning(false);
  }, [durationMinutes]);

  useEffect(() => {
    if (!running || secondsLeft <= 0) return;
    const id = setInterval(() => setSecondsLeft((s) => Math.max(0, s - 1)), 1000);
    return () => clearInterval(id);
  }, [running, secondsLeft]);

  const mins = String(Math.floor(secondsLeft / 60)).padStart(2, '0');
  const secs = String(secondsLeft % 60).padStart(2, '0');

  return (
    <div className="card p-4 flex items-center justify-between gap-3">
      <div className="flex items-center gap-3">
        <TimerIcon size={18} className="text-primary-500" aria-hidden="true" />
        <div>
          <p className="text-xs text-text-secondary">{label}</p>
          <p className="text-lg font-bold font-mono text-text-primary tabular-nums">{mins}:{secs}</p>
        </div>
      </div>
      <div className="flex items-center gap-1.5">
        <button
          type="button"
          onClick={() => setRunning((r) => !r)}
          className="btn-secondary px-2.5 py-1.5 text-xs"
          aria-label={running ? 'Pause timer' : 'Start timer'}
        >
          {running ? <Pause size={14} /> : <Play size={14} />}
        </button>
        <button
          type="button"
          onClick={() => { setRunning(false); setSecondsLeft(durationMinutes * 60); }}
          className="btn-ghost px-2.5 py-1.5 text-xs"
          aria-label="Reset timer"
        >
          <RotateCcw size={14} />
        </button>
      </div>
    </div>
  );
};
