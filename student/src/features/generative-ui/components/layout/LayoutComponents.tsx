import React, { useState } from 'react';
import { clsx } from 'clsx';
import type { ContainerProps, GridProps, StackProps, TabsProps } from '../../types/ui.types';

const GAP_MAP = { sm: 'gap-2.5', md: 'gap-4', lg: 'gap-6' } as const;
const PAD_MAP = { none: 'p-0', sm: 'p-3', md: 'p-5', lg: 'p-7' } as const;

export const Container: React.FC<ContainerProps & { children?: React.ReactNode }> = ({
  title,
  padding = 'md',
  gap = 'md',
  variant = 'default',
  children,
}) => (
  <section
    className={clsx(
      'rounded-[14px] border flex flex-col',
      PAD_MAP[padding],
      GAP_MAP[gap],
      variant === 'highlight' && 'bg-primary-50/40 border-primary-300',
      variant === 'subtle' && 'bg-surface-soft border-border',
      variant === 'default' && 'bg-surface border-border',
    )}
  >
    {title && <h3 className="text-base font-semibold text-text-primary">{title}</h3>}
    {children}
  </section>
);

export const Grid: React.FC<GridProps & { children?: React.ReactNode }> = ({
  columns = 2,
  gap = 'md',
  children,
}) => {
  const colClass =
    columns === 1 ? 'grid-cols-1'
    : columns === 3 ? 'grid-cols-1 md:grid-cols-3'
    : columns === 4 ? 'grid-cols-1 sm:grid-cols-2 lg:grid-cols-4'
    : 'grid-cols-1 md:grid-cols-2';
  return <div className={clsx('grid', colClass, GAP_MAP[gap])}>{children}</div>;
};

export const Stack: React.FC<StackProps & { children?: React.ReactNode }> = ({
  direction = 'vertical',
  gap = 'md',
  children,
}) => (
  <div
    className={clsx(
      'flex',
      direction === 'horizontal' ? 'flex-row flex-wrap items-stretch' : 'flex-col',
      GAP_MAP[gap],
    )}
  >
    {children}
  </div>
);

export const Tabs: React.FC<TabsProps & { children?: React.ReactNode }> = ({
  tabs,
  defaultTab,
  children,
}) => {
  const [active, setActive] = useState(defaultTab && tabs.some(t => t.id === defaultTab) ? defaultTab : tabs[0]?.id ?? '');
  const items = React.Children.toArray(children);
  const activeIdx = Math.max(0, tabs.findIndex(t => t.id === active));

  return (
    <div className="space-y-3">
      <div role="tablist" className="flex flex-wrap gap-1.5 border-b border-border pb-2">
        {tabs.map((tab) => (
          <button
            key={tab.id}
            type="button"
            role="tab"
            aria-selected={tab.id === active}
            onClick={() => setActive(tab.id)}
            className={clsx(
              'px-3 py-1.5 rounded-[8px] text-xs font-semibold transition',
              tab.id === active
                ? 'bg-primary-500 text-white'
                : 'text-text-secondary hover:bg-surface-soft hover:text-text-primary',
            )}
          >
            {tab.label}
          </button>
        ))}
      </div>
      <div role="tabpanel">{items[activeIdx] ?? items}</div>
    </div>
  );
};
