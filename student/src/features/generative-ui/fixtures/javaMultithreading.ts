import type { GeneratedUI } from '../types/ui.types';

export const javaMultithreadingFixture: GeneratedUI = {
  schemaVersion: '1.0',
  uiId: 'fixture-java-multithreading',
  title: 'Your Java Revision Workspace',
  description: 'Personalized 7-day multithreading & synchronization plan',
  layout: {
    id: 'root-stack',
    type: 'stack',
    props: { direction: 'vertical', gap: 'md' },
    children: [
      {
        id: 'weekly-progress',
        type: 'progress',
        props: { label: 'Weekly progress', value: 15, max: 100, variant: 'default' },
        children: [],
      },
      {
        id: 'main-grid',
        type: 'grid',
        props: { columns: 2, gap: 'md' },
        children: [
          {
            id: 'study-plan-1',
            type: 'study-plan',
            props: {
              title: '7-Day Concurrency Plan',
              days: [
                { day: 1, title: 'Thread lifecycle & Runnable', durationMinutes: 30, focus: 'States, start() vs run()' },
                { day: 2, title: 'Synchronization & intrinsic locks', durationMinutes: 60, focus: 'Race conditions, synchronized blocks' },
                { day: 3, title: 'wait/notify & Producer-Consumer', durationMinutes: 45, focus: 'Inter-thread coordination' },
              ],
            },
            children: [],
          },
          {
            id: 'exercise-tasks',
            type: 'task-list',
            props: {
              title: "Today's exercise",
              tasks: [
                { id: 't1', label: 'Understand race conditions', completed: true },
                { id: 't2', label: 'Implement synchronized counter method', completed: false },
                { id: 't3', label: 'Solve practical concurrency problem', completed: false },
              ],
            },
            children: [],
          },
        ],
      },
      {
        id: 'sync-code',
        type: 'code-block',
        props: {
          title: 'Thread-safe Counter Example',
          language: 'java',
          code: 'public class Counter {\n  private int count = 0;\n  public synchronized void increment() {\n    count++;\n  }\n}',
        },
        children: [],
      },
      {
        id: 'sync-quiz',
        type: 'quiz',
        props: {
          title: 'Knowledge check',
          questions: [
            {
              id: 'q1',
              question: 'What does the synchronized keyword guarantee on an instance method?',
              options: [
                'Only one thread can execute it on the same instance at a time',
                'Threads run in parallel without locking',
                'Variables are stored on disk',
              ],
              correctIndex: 0,
              explanation: 'An instance synchronized method acquires the intrinsic monitor lock on `this`.',
            },
          ],
        },
        children: [],
      },
    ],
  },
};
