import { test, expect } from '@playwright/test';

for (const scenario of [
  { score: 60, completed: false },
  { score: 60.01, completed: true },
]) {
  test(`course details show topic completion at ${scenario.score}%`, async ({ page }) => {
    await page.addInitScript(() => {
      localStorage.setItem('ua_user_token', 'completion-test');
      localStorage.setItem('ua_user', JSON.stringify({ id: 'learner', name: 'Alex' }));
      localStorage.setItem('i18nextLng', 'en');
    });
    await page.route('**/api/v1/**', async route => {
      const path = new URL(route.request().url()).pathname.replace('/api/v1', '');
      let data: unknown = [];
      if (path === '/user-auth/me') data = { id: 'learner', name: 'Alex' };
      else if (path === '/courses/completion') data = { id: 'completion', name: 'Completion course', level: 'BEGINNER', topicsCount: 1 };
      else if (path === '/topics/by-course/completion') data = [{ id: 'first', name: 'First topic', topicOrder: 1, level: 'BEGINNER', courseId: 'completion' }];
      else if (path.endsWith('/status')) data = { enrolled: true };
      else if (path.endsWith('/progress')) data = {
        courseId: 'completion', enrolled: true, completed: scenario.completed,
        progressPercent: scenario.completed ? 100 : 0, totalTopics: 1,
        completedTopics: scenario.completed ? 1 : 0, bestCourseScore: 100,
        topics: [{ topicId: 'first', topicName: 'First topic', completed: scenario.completed, bestScore: scenario.score }],
      };
      await route.fulfill({ json: { data } });
    });
    await page.goto('/courses/completion');
    const region = page.getByRole('region', { name: 'Your learning progress' });
    await expect(region.getByRole('heading', { name: scenario.completed ? 'Course completed' : 'Learning progress' })).toBeVisible();
    await expect(region.getByRole('progressbar')).toHaveAttribute('aria-valuenow', scenario.completed ? '100' : '0');
    await expect(page.getByText(`${scenario.completed ? 'Completed' : 'Keep practicing'} · Best quiz: ${scenario.score.toFixed(2)}%`, { exact: true })).toBeVisible();
    await expect(region.getByText(/Exactly 60% does not qualify/)).toBeVisible();
  });
}
