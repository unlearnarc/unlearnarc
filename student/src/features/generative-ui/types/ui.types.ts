export const SUPPORTED_COMPONENT_TYPES = [
  'container',
  'grid',
  'stack',
  'tabs',
  'study-plan',
  'lesson-card',
  'flashcard',
  'topic-card',
  'quiz',
  'mcq',
  'progress',
  'streak-card',
  'activity-chart',
  'task-list',
  'timer',
  'markdown',
  'code-block',
  'video-card',
] as const;

export type UIComponentType = (typeof SUPPORTED_COMPONENT_TYPES)[number];

export interface ContainerProps {
  title?: string;
  padding?: 'none' | 'sm' | 'md' | 'lg';
  gap?: 'sm' | 'md' | 'lg';
  variant?: 'default' | 'highlight' | 'subtle';
}

export interface GridProps {
  columns?: number;
  gap?: 'sm' | 'md' | 'lg';
}

export interface StackProps {
  direction?: 'vertical' | 'horizontal';
  gap?: 'sm' | 'md' | 'lg';
}

export interface TabsProps {
  defaultTab?: string;
  tabs: { id: string; label: string }[];
}

export interface ProgressProps {
  label: string;
  value: number;
  max: number;
  variant?: 'default' | 'compact' | 'circular';
}

export interface StudyPlanDay {
  day: number;
  title: string;
  durationMinutes: number;
  focus?: string;
  completed?: boolean;
}

export interface StudyPlanProps {
  title: string;
  days: StudyPlanDay[];
}

export interface LessonCardProps {
  title: string;
  description: string;
  duration: string;
  level?: 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED';
  resourceRef?: string;
  actionId?: string;
  link?: string;
}

export interface FlashcardProps {
  front: string;
  back: string;
  hint?: string;
}

export interface TopicCardProps {
  title: string;
  summary?: string;
  status?: 'pending' | 'in_progress' | 'completed';
  resourceRef?: string;
  actionId?: string;
  link?: string;
}

export interface QuizQuestion {
  id: string;
  question: string;
  options: string[];
  correctIndex: number;
  explanation?: string;
}

export interface QuizProps {
  title?: string;
  actionId?: string;
  link?: string;
  questions: QuizQuestion[];
}

export interface McqProps {
  question: string;
  options: string[];
  correctIndex: number;
  explanation?: string;
}

export interface StreakCardProps {
  streak: number;
  label: string;
  bestStreak?: number;
}

export interface ActivityChartProps {
  title?: string;
  chartType?: 'bar' | 'line';
  data: { label: string; value: number }[];
}

export interface TaskItem {
  id: string;
  label: string;
  completed?: boolean;
  actionId?: string;
}

export interface TaskListProps {
  title: string;
  tasks: TaskItem[];
}

export interface TimerProps {
  label?: string;
  durationMinutes: number;
}

export interface MarkdownProps {
  content: string;
}

export interface CodeBlockProps {
  title?: string;
  language: string;
  code: string;
}

export interface VideoCardProps {
  title: string;
  description?: string;
  videoId: string;
}

export interface UINode<T extends UIComponentType = UIComponentType> {
  id: string;
  type: T;
  props: Record<string, unknown>;
  children: UINode[];
}

export interface GeneratedUI {
  schemaVersion: '1.0';
  uiId?: string;
  title: string;
  description?: string;
  layout: UINode;
}

export interface WorkspaceSummary {
  id: string;
  title: string;
  currentVersion: number;
  status: string;
  createdAt: string;
  updatedAt: string;
}

export interface WorkspaceDetail {
  id: string;
  title: string;
  currentVersion: number;
  status: string;
  specification: GeneratedUI;
  state: Record<string, unknown>;
  createdAt: string;
  updatedAt: string;
}
