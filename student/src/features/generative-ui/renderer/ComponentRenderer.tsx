import React from 'react';
import { componentRegistry } from '../registry/componentRegistry';
import type { UINode } from '../types/ui.types';

interface ComponentRendererProps {
  node: UINode;
  completedActions?: Record<string, boolean>;
  onAction?: (actionId: string) => void;
}

class NodeErrorBoundary extends React.Component<
  { nodeId: string; children: React.ReactNode },
  { hasError: boolean }
> {
  constructor(props: { nodeId: string; children: React.ReactNode }) {
    super(props);
    this.state = { hasError: false };
  }

  static getDerivedStateFromError() {
    return { hasError: true };
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="p-3 rounded-[8px] border border-danger/30 bg-danger-soft text-xs text-danger">
          Unable to render component ({this.props.nodeId}).
        </div>
      );
    }
    return this.props.children;
  }
}

export const ComponentRenderer: React.FC<ComponentRendererProps> = ({
  node,
  completedActions,
  onAction,
}) => {
  const Component = componentRegistry[node.type];
  if (!Component) return null;

  return (
    <NodeErrorBoundary nodeId={node.id}>
      <Component
        {...node.props}
        completedActions={completedActions}
        onAction={onAction}
      >
        {node.children?.map((child) => (
          <ComponentRenderer
            key={child.id}
            node={child}
            completedActions={completedActions}
            onAction={onAction}
          />
        ))}
      </Component>
    </NodeErrorBoundary>
  );
};
