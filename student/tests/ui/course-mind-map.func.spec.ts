import { test, expect, type Page } from '@playwright/test';

async function setup(page: Page, enrolled = true) {
  let mapCalls = 0;
  await page.addInitScript(() => {
    localStorage.setItem('ua_user_token', 'map-test');
    localStorage.setItem('ua_user', JSON.stringify({ id: 'learner', name: 'Alex' }));
    localStorage.setItem('i18nextLng', 'en');
  });
  await page.route('**/api/v1/**', async route => {
    const path = new URL(route.request().url()).pathname.replace('/api/v1', '');
    let data: unknown = [];
    if (path === '/user-auth/me') data = { id: 'learner', name: 'Alex' };
    else if (path === '/courses/map') data = { id: 'map', name: 'Data Structures', level: 'BEGINNER', topicsCount: 3 };
    else if (path.endsWith('/status')) data = { enrolled };
    else if (path.endsWith('/mind-map')) {
      mapCalls++;
      if (!enrolled) return route.fulfill({ status: 404, json: { message: 'Enrolled course not found' } });
      data = {
        courseId: 'map', courseName: 'Data Structures', completed: false, totalTopics: 3, completedTopics: 1,
        topics: [
          { topicId: 'arrays', name: 'Arrays', completed: true, lastScore: 20 },
          { topicId: 'trees', name: 'Trees', completed: false, lastScore: 60 },
          { topicId: 'graphs', name: 'Graphs', completed: false, lastScore: null },
        ],
      };
    }
    await route.fulfill({ json: { data } });
  });
  return () => mapCalls;
}

test('enrolled course opens one bulk map and shows stats only on interaction', async ({ page }) => {
  const calls = await setup(page);
  await page.goto('/courses/map');
  await page.getByRole('link', { name: 'Open Mind Map' }).click();
  await expect(page.getByRole('heading', { name: 'Course mind map' })).toBeVisible();
  await expect(page.getByText('1/3 topics completed')).toBeVisible();
  const arrays = page.getByRole('button', { name: 'Arrays' });
  await expect(page.getByRole('tooltip')).toHaveCount(0);
  await arrays.focus();
  await expect(page.getByRole('tooltip')).toContainText('Completed');
  await expect(page.getByRole('tooltip')).toContainText('Last quiz: 20%');
  await arrays.press('Escape');
  await page.getByRole('button', { name: 'Trees' }).click();
  await expect(page.locator('#topic-stat-trees')).toContainText('Not completed');
  await expect(page.locator('#topic-stat-trees')).toContainText('Last quiz: 60%');
  await page.getByRole('button', { name: 'Graphs' }).click();
  await expect(page.locator('#topic-stat-graphs')).toContainText('Not attempted');
  expect(calls()).toBe(1);
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth)).toBe(true);
});

test('unenrolled course has no button and direct access shows an error', async ({ page }) => {
  await setup(page, false);
  await page.goto('/courses/map');
  await expect(page.getByRole('button', { name: /Start learning Data Structures/i })).toBeVisible();
  await expect(page.getByRole('link', { name: 'Open Mind Map' })).toHaveCount(0);
  await page.goto('/courses/map/mind-map');
  await expect(page.getByRole('alert')).toContainText('Mind map unavailable');
  await expect(page.getByRole('button', { name: 'Arrays' })).toHaveCount(0);
});

test('empty enrolled course renders an empty map', async ({ page }) => {
  await setup(page);
  await page.route('**/enrollments/course/map/mind-map', route => route.fulfill({ json: { data: {
    courseId: 'map', courseName: 'Empty course', completed: false, totalTopics: 0, completedTopics: 0, topics: [],
  } } }));
  await page.goto('/courses/map/mind-map');
  await expect(page.getByText('No topics have been added yet.')).toBeVisible();
  await expect(page.getByText('Course completed', { exact: true })).toHaveCount(0);
});
