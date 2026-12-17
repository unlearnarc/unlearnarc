import { test, expect } from '@playwright/test';

test('focus preference persists, blocks leaderboard requests and keeps a private rest-friendly journal', async ({ page }) => {
  await page.addInitScript(() => {
    localStorage.setItem('ua_user_token', 'contract');
    localStorage.setItem('ua_user', JSON.stringify({ id: 'learner', name: 'Learner' }));
    localStorage.setItem('i18nextLng', 'en');
  });
  let focus = true;
  let entries: { date: string; restDay: boolean; reflection: string }[] = [];
  let rankRequests = 0;
  await page.route('**/api/v1/**', async route => {
    const path = new URL(route.request().url()).pathname;
    let data: unknown = [];
    if (path.includes('/leaderboard')) rankRequests++;
    if (path.endsWith('/user-auth/me')) data = { id: 'learner', name: 'Learner', points: 120, focusOwnProgress: focus };
    if (path.endsWith('/learning-preferences')) { focus = route.request().postDataJSON().focusOwnProgress; data = { focusOwnProgress: focus }; }
    if (path.endsWith('/learning-days/today')) {
      entries = [{ date: '2026-01-10', ...route.request().postDataJSON() }]; data = entries[0];
    } else if (path.endsWith('/learning-days')) data = entries;
    if (path.endsWith('/sharing')) data = { token: null };
    if (path.endsWith('/streak/ping')) data = { currentStreak: 3, longestStreak: 9 };
    await route.fulfill({ json: { success: true, data } });
  });
  await page.goto('/leaderboard');
  const toggle = page.getByRole('switch', { name: 'Focus on my own progress' });
  await expect(toggle).toHaveAttribute('aria-checked', 'true');
  expect(rankRequests).toBe(0);
  await page.goto('/profile');
  await page.getByLabel('What did you learn today?').fill('Learned binary search with my team');
  await page.getByRole('button', { name: 'Save learning day' }).click();
  await expect(page.getByRole('list', { name: 'Learning and rest calendar' })).toContainText('Learned binary search with my team');
  await page.getByRole('button', { name: 'Take a rest day' }).click();
  await expect(page.getByRole('list', { name: 'Learning and rest calendar' })).toContainText('Rest day');
  await toggle.click();
  await expect(toggle).toHaveAttribute('aria-checked', 'false');
  await page.reload();
  await expect(toggle).toHaveAttribute('aria-checked', 'false');
});
