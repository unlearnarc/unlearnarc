import { z } from 'zod';
import { SUPPORTED_COMPONENT_TYPES, type UIComponentType } from '../types/ui.types';

export const MAX_TREE_DEPTH = 8;
export const MAX_TOTAL_NODES = 100;

export const propSchemas: Record<UIComponentType, z.ZodTypeAny> = {
  container: z.object({
    title: z.string().max(120).optional(),
    padding: z.enum(['none', 'sm', 'md', 'lg']).optional(),
    gap: z.enum(['sm', 'md', 'lg']).optional(),
    variant: z.enum(['default', 'highlight', 'subtle']).optional(),
  }).strict(),
  grid: z.object({
    columns: z.number().int().min(1).max(4).optional(),
    gap: z.enum(['sm', 'md', 'lg']).optional(),
  }).strict(),
  stack: z.object({
    direction: z.enum(['vertical', 'horizontal']).optional(),
    gap: z.enum(['sm', 'md', 'lg']).optional(),
  }).strict(),
  tabs: z.object({
    defaultTab: z.string().max(64).optional(),
    tabs: z.array(z.object({
      id: z.string().max(64),
      label: z.string().max(60),
    }).strict()).min(1).max(8),
  }).strict(),
  progress: z.object({
    label: z.string().max(100),
    value: z.number().min(0),
    max: z.number().positive(),
    variant: z.enum(['default', 'compact', 'circular']).optional(),
  }).strict().refine((d) => d.value <= d.max, {
    message: 'Progress value must be <= max',
  }),
  'study-plan': z.object({
    title: z.string().max(120),
    days: z.array(z.object({
      day: z.number().int().min(1).max(60),
      title: z.string().max(140),
      durationMinutes: z.number().int().min(5).max(480),
      focus: z.string().max(300).optional(),
      completed: z.boolean().optional(),
    }).strict()).min(1).max(30),
  }).strict(),
  'lesson-card': z.object({
    title: z.string().max(120),
    description: z.string().max(500),
    duration: z.string().max(40),
    level: z.enum(['BEGINNER', 'INTERMEDIATE', 'ADVANCED']).optional(),
    resourceRef: z.string().max(80).optional(),
    actionId: z.string().max(80).optional(),
    link: z.string().regex(/^\/[a-zA-Z0-9_/?=&%-]{1,200}$/).optional(),
  }).strict(),
  flashcard: z.object({
    front: z.string().max(400),
    back: z.string().max(800),
    hint: z.string().max(200).optional(),
  }).strict(),
  'topic-card': z.object({
    title: z.string().max(120),
    summary: z.string().max(400).optional(),
    status: z.enum(['pending', 'in_progress', 'completed']).optional(),
    resourceRef: z.string().max(80).optional(),
    actionId: z.string().max(80).optional(),
    link: z.string().regex(/^\/[a-zA-Z0-9_/?=&%-]{1,200}$/).optional(),
  }).strict(),
  quiz: z.object({
    title: z.string().max(120).optional(),
    actionId: z.string().max(80).optional(),
    link: z.string().regex(/^\/[a-zA-Z0-9_/?=&%-]{1,200}$/).optional(),
    questions: z.array(z.object({
      id: z.string().max(64),
      question: z.string().max(400),
      options: z.array(z.string().max(240)).min(2).max(6),
      correctIndex: z.number().int().min(0).max(5),
      explanation: z.string().max(400).optional(),
    }).strict()).min(1).max(15),
  }).strict(),
  mcq: z.object({
    question: z.string().max(400),
    options: z.array(z.string().max(240)).min(2).max(6),
    correctIndex: z.number().int().min(0).max(5),
    explanation: z.string().max(400).optional(),
  }).strict(),
  'streak-card': z.object({
    streak: z.number().int().min(0).max(3650),
    label: z.string().max(80),
    bestStreak: z.number().int().min(0).max(3650).optional(),
  }).strict(),
  'activity-chart': z.object({
    title: z.string().max(100).optional(),
    chartType: z.enum(['bar', 'line']).optional(),
    data: z.array(z.object({
      label: z.string().max(30),
      value: z.number().min(0),
    }).strict()).min(1).max(31),
  }).strict(),
  'task-list': z.object({
    title: z.string().max(120),
    tasks: z.array(z.object({
      id: z.string().max(64),
      label: z.string().max(200),
      completed: z.boolean().optional(),
      actionId: z.string().max(80).optional(),
    }).strict()).min(1).max(25),
  }).strict(),
  timer: z.object({
    label: z.string().max(100).optional(),
    durationMinutes: z.number().int().min(1).max(180),
  }).strict(),
  markdown: z.object({
    content: z.string().min(1).max(4000),
  }).strict(),
  'code-block': z.object({
    title: z.string().max(100).optional(),
    language: z.string().max(30),
    code: z.string().min(1).max(4000),
  }).strict(),
  'video-card': z.object({
    title: z.string().max(120),
    description: z.string().max(400).optional(),
    videoId: z.string().regex(/^[a-zA-Z0-9_-]{6,20}$/),
  }).strict(),
};

const NodeSchema: z.ZodType<any> = z.lazy(() =>
  z.object({
    id: z.string().regex(/^[a-zA-Z0-9_-]{1,64}$/, 'Invalid node id'),
    type: z.enum(SUPPORTED_COMPONENT_TYPES),
    props: z.record(z.string(), z.unknown()),
    children: z.array(NodeSchema).max(30),
  }).strict()
);

export const GeneratedUISchema = z.object({
  schemaVersion: z.literal('1.0'),
  uiId: z.string().max(64).optional(),
  title: z.string().min(1).max(120),
  description: z.string().max(500).optional(),
  layout: NodeSchema,
}).strict();
