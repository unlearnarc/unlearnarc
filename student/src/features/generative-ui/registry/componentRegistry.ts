import type React from 'react';
import type { UIComponentType } from '../types/ui.types';
import { Container, Grid, Stack, Tabs } from '../components/layout/LayoutComponents';
import { Flashcard, LessonCard, StudyPlan, TopicCard } from '../components/learning/LearningComponents';
import { Mcq, Quiz } from '../components/assessment/AssessmentComponents';
import { ActivityChart, ProgressBar, StreakCard } from '../components/progress/ProgressComponents';
import { TaskList, Timer } from '../components/productivity/ProductivityComponents';
import { CodeBlock, Markdown, VideoCard } from '../components/content/ContentComponents';

export const componentRegistry: Record<UIComponentType, React.ComponentType<any>> = {
  container: Container,
  grid: Grid,
  stack: Stack,
  tabs: Tabs,
  'study-plan': StudyPlan,
  'lesson-card': LessonCard,
  flashcard: Flashcard,
  'topic-card': TopicCard,
  quiz: Quiz,
  mcq: Mcq,
  progress: ProgressBar,
  'streak-card': StreakCard,
  'activity-chart': ActivityChart,
  'task-list': TaskList,
  timer: Timer,
  markdown: Markdown,
  'code-block': CodeBlock,
  'video-card': VideoCard,
};
