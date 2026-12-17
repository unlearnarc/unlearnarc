import React, { useMemo } from 'react';
import { AlertTriangle } from 'lucide-react';
import { validateGeneratedUI } from './NodeValidator';
import { ComponentRenderer } from './ComponentRenderer';

interface UIRendererProps {
  specification: unknown;
  completedActions?: Record<string, boolean>;
  onAction?: (actionId: string) => void;
}

export const UIRenderer: React.FC<UIRendererProps> = ({
  specification,
  completedActions,
  onAction,
}) => {
  const validation = useMemo(() => validateGeneratedUI(specification), [specification]);

  if (!validation.valid || !validation.data) {
    return (
      <div role="alert" className="card p-5 border-danger/40 bg-danger-soft space-y-2">
        <div className="flex items-center gap-2 text-danger font-semibold text-sm">
          <AlertTriangle size={16} aria-hidden="true" />
          Invalid Generative UI Specification
        </div>
        <ul className="list-disc pl-5 text-xs text-danger space-y-1">
          {validation.errors.slice(0, 6).map((err, i) => (
            <li key={i}>{err}</li>
          ))}
        </ul>
      </div>
    );
  }

  const doc = validation.data;

  return (
    <main className="space-y-5">
      <header className="space-y-1">
        <h2 className="text-xl sm:text-2xl font-bold text-text-primary">{doc.title}</h2>
        {doc.description && (
          <p className="text-sm text-text-secondary">{doc.description}</p>
        )}
      </header>
      <ComponentRenderer
        node={doc.layout}
        completedActions={completedActions}
        onAction={onAction}
      />
    </main>
  );
};
