import { describe, expect, it } from 'vitest';
import { validateGeneratedUI } from './NodeValidator';
import { javaMultithreadingFixture } from '../fixtures/javaMultithreading';

describe('NodeValidator', () => {
  it('accepts the valid Java multithreading workspace fixture', () => {
    const res = validateGeneratedUI(javaMultithreadingFixture);
    expect(res.valid).toBe(true);
    expect(res.errors).toEqual([]);
  });

  it('rejects unknown component types', () => {
    const bad = {
      ...javaMultithreadingFixture,
      layout: { id: 'x', type: 'script-tag', props: {}, children: [] },
    };
    const res = validateGeneratedUI(bad);
    expect(res.valid).toBe(false);
  });

  it('rejects ProgressBar where value > max', () => {
    const bad = {
      schemaVersion: '1.0',
      title: 'Test',
      layout: {
        id: 'p1',
        type: 'progress',
        props: { label: 'Progress', value: 120, max: 100 },
        children: [],
      },
    };
    const res = validateGeneratedUI(bad);
    expect(res.valid).toBe(false);
    expect(res.errors.some((e) => e.includes('Progress value must be <= max'))).toBe(true);
  });

  it('rejects duplicate node IDs', () => {
    const bad = {
      schemaVersion: '1.0',
      title: 'Test',
      layout: {
        id: 'root',
        type: 'stack',
        props: { direction: 'vertical' },
        children: [
          { id: 'dup', type: 'markdown', props: { content: 'A' }, children: [] },
          { id: 'dup', type: 'markdown', props: { content: 'B' }, children: [] },
        ],
      },
    };
    const res = validateGeneratedUI(bad);
    expect(res.valid).toBe(false);
    expect(res.errors.some((e) => e.includes('Duplicate node id'))).toBe(true);
  });

  it('rejects trees deeper than 8 levels', () => {
    let node: any = { id: 'leaf', type: 'markdown', props: { content: 'hi' }, children: [] };
    for (let i = 0; i < 9; i++) {
      node = { id: `c-${i}`, type: 'container', props: {}, children: [node] };
    }
    const res = validateGeneratedUI({ schemaVersion: '1.0', title: 'Deep', layout: node });
    expect(res.valid).toBe(false);
    expect(res.errors.some((e) => e.includes('Maximum tree depth'))).toBe(true);
  });
});
