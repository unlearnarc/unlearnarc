import { test, expect } from '@playwright/test';

for (const existingEmpty of [false, true]) {
  test(`new learner starts enrolled-course practice${existingEmpty ? ' from empty session' : ' before generation'}`, async ({ page }) => {
    await page.addInitScript(() => {
      localStorage.setItem('ua_user_token', 'daily-ui-contract');
      localStorage.setItem('ua_user', JSON.stringify({ id: 'daily-student', name: 'Learner', email: 'learner@example.test' }));
      localStorage.setItem('i18nextLng', 'en');
      localStorage.setItem('ua_tour_seen_daily-student', '1');
    });
    const empty = { id: 'starter', learningDate: '2025-03-10', timeZone: 'UTC', status: 'GENERATED', questions: [], notices: ['No eligible questions are available.'], correctCount: 0, incorrectCount: 0 };
    let current: any = existingEmpty ? empty : null;
    let starterRequests = 0;
    await page.route('**/api/v1/**', async route => {
      const url = new URL(route.request().url());
      if (url.pathname.endsWith('/daily-quiz/today') && route.request().method() === 'POST') {
        expect(url.searchParams.get('enrolledEasy')).toBe('true');
        starterRequests++;
        current = { ...empty, notices: ['Starter practice uses easy questions from beginner topics in your enrolled courses.'], questions: [{ id: 'item', topicId: 'topic', topicName: 'Introduction', difficulty: 'EASY', questionType: 'MCQ', text: 'Choose the first step', selectionExplanation: 'We are still assessing your understanding of this concept.', options: [{ id: 'a', text: 'Read the problem' }, { id: 'b', text: 'Skip the problem' }], selectedAnswerIds: [] }] };
      }
      if (url.pathname.endsWith('/start')) current = { ...current, status: 'IN_PROGRESS', startedAt: '2025-03-10T12:00:00Z' };
      const data = url.pathname.endsWith('/user-auth/me') ? { id: 'daily-student', name: 'Learner', email: 'learner@example.test' }
        : url.pathname.endsWith('/insights') ? []
        : url.pathname.endsWith('/history') ? { content: [], last: true }
        : url.pathname.includes('/daily-quiz/') ? current : [];
      await route.fulfill({ json: { success: true, data } });
    });
    await page.goto('/daily-quiz');
    await page.getByRole('button', { name: 'Quiz from enrolled courses', exact: true }).click();
    await expect(page.getByRole('button', { name: 'Start quiz', exact: true })).toBeVisible();
    expect(starterRequests).toBe(1);
    await page.getByRole('button', { name: 'Start quiz', exact: true }).click();
    await expect(page.getByRole('radio', { name: 'Read the problem' })).toBeVisible();
    expect(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth)).toBe(true);
  });
}
