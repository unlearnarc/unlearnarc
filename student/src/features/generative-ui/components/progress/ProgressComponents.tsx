import React from 'react';
import { BarChart3, Flame } from 'lucide-react';
import type { ActivityChartProps, ProgressProps, StreakCardProps } from '../../types/ui.types';

export const ProgressBar: React.FC<ProgressProps> = ({ label, value, max, variant = 'default' }) => {
  const pct = max > 0 ? Math.min(100, Math.max(0, Math.round((value / max) * 100))) : 0;
  return (
    <div className={variant === 'compact' ? 'card p-3 space-y-1.5' : 'card p-4 space-y-2'}>
      <div className="flex items-center justify-between text-xs">
        <span className="font-semibold text-text-primary">{label}</span>
        <span className="text-text-secondary tabular-nums">
          {value}/{max} ({pct}%)
        </span>
      </div>
      <div
        role="progressbar"
        aria-label={label}
        aria-valuenow={pct}
        aria-valuemin={0}
        aria-valuemax={100}
        className="h-2.5 w-full rounded-full bg-surface-soft overflow-hidden border border-border"
      >
        <div
          className="h-full rounded-full bg-primary-500 transition-all duration-300"
          style={{ width: `${pct}%` }}
        />
      </div>
    </div>
  );
};

export const StreakCard: React.FC<StreakCardProps> = ({ streak, label, bestStreak }) => (
  <div className="card p-4 flex items-center justify-between gap-3">
    <div className="flex items-center gap-3">
      <div className="w-10 h-10 rounded-[10px] bg-warning/15 text-warning flex items-center justify-center shrink-0">
        <Flame size={20} aria-hidden="true" />
      </div>
      <div>
        <p className="text-lg font-bold text-text-primary tabular-nums">{streak} days</p>
        <p className="text-xs text-text-secondary">{label}</p>
      </div>
    </div>
    {typeof bestStreak === 'number' && (
      <span className="text-xs text-text-muted">Best: {bestStreak}d</span>
    )}
  </div>
);

export const ActivityChart: React.FC<ActivityChartProps> = ({ title = 'Activity', data }) => {
  const maxVal = Math.max(1, ...data.map((d) => d.value));
  return (
    <div className="card p-4 space-y-3">
      <div className="flex items-center gap-2">
        <BarChart3 size={16} className="text-primary-500" aria-hidden="true" />
        <h4 className="text-sm font-semibold text-text-primary">{title}</h4>
      </div>
      <div className="flex items-end gap-2 h-28 pt-2">
        {data.map((d) => {
          const h = Math.max(6, Math.round((d.value / maxVal) * 100));
          return (
            <div key={d.label} className="flex-1 flex flex-col items-center gap-1 min-w-0">
              <div className="w-full flex items-end justify-center h-20">
                <div
                  className="w-full max-w-[28px] rounded-t-[6px] bg-primary-500/85"
                  style={{ height: `${h}%` }}
                  title={`${d.label}: ${d.value}`}
                />
              </div>
              <span className="text-[10px] text-text-muted truncate w-full text-center">{d.label}</span>
            </div>
          );
        })}
      </div>
    </div>
  );
};
