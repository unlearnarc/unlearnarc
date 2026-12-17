import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowUpRight, BookOpen, CalendarDays, CheckCircle2, Clock, RotateCw } from 'lucide-react';
import { clsx } from 'clsx';
import type { FlashcardProps, LessonCardProps, StudyPlanProps, TopicCardProps } from '../../types/ui.types';

export const StudyPlan: React.FC<StudyPlanProps> = ({ title, days }) => (
  <div className="card p-5 space-y-3">
    <div className="flex items-center gap-2">
      <CalendarDays size={18} className="text-primary-500" aria-hidden="true" />
      <h3 className="text-base font-semibold text-text-primary">{title}</h3>
    </div>
    <div className="space-y-2">
      {days.map((d) => (
        <div
          key={d.day}
          className="flex items-start justify-between gap-3 p-3 rounded-[10px] border border-border bg-bg-soft"
        >
          <div className="min-w-0">
            <div className="flex items-center gap-2">
              <span className="text-xs font-bold px-2 py-0.5 rounded-full bg-primary-50 text-primary-500">
                Day {d.day}
              </span>
              <span className="text-sm font-medium text-text-primary">{d.title}</span>
            </div>
            {d.focus && <p className="text-xs text-text-secondary mt-1">{d.focus}</p>}
          </div>
          <span className="text-xs text-text-muted shrink-0 flex items-center gap-1">
            <Clock size={12} aria-hidden="true" /> {d.durationMinutes} min
          </span>
        </div>
      ))}
    </div>
  </div>
);

export const LessonCard: React.FC<LessonCardProps & {
  completedActions?: Record<string, boolean>;
  onAction?: (actionId: string) => void;
}> = ({ title, description, duration, level, actionId, link, completedActions, onAction }) => {
  const done = actionId ? !!completedActions?.[actionId] : false;
  return (
    <div className="card p-4 flex flex-col justify-between gap-3">
      <div>
        <div className="flex items-center justify-between gap-2 mb-1.5">
          <span className="inline-flex items-center gap-1.5 text-xs font-semibold text-primary-500">
            <BookOpen size={14} aria-hidden="true" /> {level ?? 'LESSON'}
          </span>
          <span className="text-xs text-text-muted flex items-center gap-1">
            <Clock size={12} aria-hidden="true" /> {duration}
          </span>
        </div>
        <h4 className="text-sm font-semibold text-text-primary">{title}</h4>
        <p className="text-xs text-text-secondary mt-1 leading-relaxed">{description}</p>
      </div>
      {(actionId && onAction) || link ? (
        <div className="flex flex-wrap items-center gap-2">
          {actionId && onAction && (
            <button
              type="button"
              onClick={() => onAction(actionId)}
              disabled={done}
              className={clsx(
                'flex-1 py-2 px-3 rounded-[8px] text-xs font-semibold transition flex items-center justify-center gap-1.5',
                done
                  ? 'bg-success/15 text-success cursor-default'
                  : 'bg-primary-500 text-white hover:opacity-90',
              )}
            >
              <CheckCircle2 size={14} aria-hidden="true" />
              {done ? 'Completed' : 'Mark Complete'}
            </button>
          )}
          {link && (
            <Link to={link} className="btn-secondary text-xs py-2 px-3 inline-flex items-center gap-1">
              Open <ArrowUpRight size={13} aria-hidden="true" />
            </Link>
          )}
        </div>
      ) : null}
    </div>
  );
};

export const Flashcard: React.FC<FlashcardProps> = ({ front, back, hint }) => {
  const [flipped, setFlipped] = useState(false);
  return (
    <button
      type="button"
      onClick={() => setFlipped((v) => !v)}
      className="card p-5 text-left w-full hover:border-primary-300 transition space-y-2"
    >
      <div className="flex items-center justify-between text-[11px] font-semibold uppercase tracking-wide text-text-muted">
        <span>{flipped ? 'Answer' : 'Flashcard'}</span>
        <span className="inline-flex items-center gap-1 text-primary-500">
          <RotateCw size={12} aria-hidden="true" /> Flip
        </span>
      </div>
      <p className="text-sm font-medium text-text-primary leading-relaxed">
        {flipped ? back : front}
      </p>
      {!flipped && hint && (
        <p className="text-xs text-text-muted">Hint: {hint}</p>
      )}
    </button>
  );
};

export const TopicCard: React.FC<TopicCardProps & {
  completedActions?: Record<string, boolean>;
  onAction?: (actionId: string) => void;
}> = ({ title, summary, status = 'pending', actionId, link, completedActions, onAction }) => {
  const effectiveStatus = actionId && completedActions?.[actionId] ? 'completed' : status;
  return (
    <div className="card p-4 flex items-center justify-between gap-3">
      <div className="min-w-0">
        <div className="flex items-center gap-2">
          <h4 className="text-sm font-semibold text-text-primary">{title}</h4>
          <span
            className={clsx(
              'text-[10px] font-semibold px-2 py-0.5 rounded-full uppercase',
              effectiveStatus === 'completed' ? 'bg-success/15 text-success'
              : effectiveStatus === 'in_progress' ? 'bg-warning/15 text-warning'
              : 'bg-surface-soft text-text-muted',
            )}
          >
            {effectiveStatus.replace('_', ' ')}
          </span>
        </div>
        {summary && <p className="text-xs text-text-secondary mt-1">{summary}</p>}
      </div>
      <div className="flex items-center gap-2 shrink-0">
        {link && (
          <Link to={link} className="btn-ghost text-xs inline-flex items-center gap-1">
            Open <ArrowUpRight size={13} aria-hidden="true" />
          </Link>
        )}
        {actionId && onAction && effectiveStatus !== 'completed' && (
          <button
            type="button"
            onClick={() => onAction(actionId)}
            className="btn-secondary text-xs shrink-0"
          >
            Complete
          </button>
        )}
      </div>
    </div>
  );
};
