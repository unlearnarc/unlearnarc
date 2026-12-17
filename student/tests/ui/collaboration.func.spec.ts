import { test, expect, type Page } from '@playwright/test';

const skill = { id: 'react', name: 'React', level: 'BEGINNER' };
const owner = { id: 'owner', name: 'Idea Owner', profileToken: 'shared-token' };
const learner = { id: 'learner', name: 'Teammate', profileToken: null };
const idea = { id: 'campus', title: 'Campus learning app', description: 'Build a shared learning space.', goal: 'LEARNING', status: 'OPEN', owner, skills: [skill], createdAt: '2026-06-01T12:00:00Z' };
function paged(content: unknown[]) { return { content, last: true, totalElements: content.length }; }
async function setup(page: Page, asOwner = true) {
  await page.addInitScript((role) => {
    localStorage.setItem('ua_user_token', 'ui-test-session');
    localStorage.setItem('ua_user', JSON.stringify({ id: role, name: role, email: `${role}@example.test` }));
    localStorage.setItem('i18nextLng', 'en');
  }, asOwner ? 'owner' : 'learner');
  let request: null | { id: string; person: typeof learner; status: string; message: string } = asOwner ? { id: 'request', person: learner, status: 'REQUESTED', message: 'I can build the UI' } : null;
  const updates: unknown[] = [];
  let seen = false;
  await page.route('**/api/v1/**', async route => {
    const url = new URL(route.request().url()); const path = url.pathname.replace('/api/v1', ''); const method = route.request().method();
    let data: unknown = null;
    if (path === '/user-auth/me') data = { id: asOwner ? 'owner' : 'learner', name: 'Student', email: 'student@example.test' };
    else if (path === '/skills') data = [skill];
    else if (path === '/collaborate/profile') data = method === 'PUT' ? route.request().postDataJSON() : { available: false, skillIds: [] };
    else if (path === '/collaborate/notifications/unread') data = seen ? 0 : 1;
    else if (path === '/collaborate/notifications') data = paged([{ id: 'notice', ideaId: idea.id, message: 'A new idea matches your collaboration skills', seen, createdAt: idea.createdAt }]);
    else if (path.endsWith('/notice/read')) seen = true;
    else if (path === '/collaborate/ideas') data = method === 'POST' ? { ...idea, ...route.request().postDataJSON() } : paged([idea]);
    else if (path === '/collaborate/ideas/campus') data = { idea, owner: asOwner, teamMember: asOwner || request?.status === 'ACCEPTED', myRequest: asOwner ? null : request?.status, members: request ? [request] : [] };
    else if (path.endsWith('/requests/request')) { if (request) request.status = route.request().postDataJSON().status; }
    else if (path.endsWith('/requests')) request = { id: 'request', person: learner, status: 'REQUESTED', message: route.request().postDataJSON().message };
    else if (path.endsWith('/updates')) {
      if (method === 'POST') updates.unshift({ id: 'update', author: asOwner ? owner : learner, ...route.request().postDataJSON(), createdAt: idea.createdAt });
      else data = paged(updates);
    }
    await route.fulfill({ json: { success: true, data, message: 'OK' } });
  });
}

test('owner reviews a teammate and shares a private project update', async ({ page }) => {
  await setup(page);
  await page.goto('/collaborate');
  await expect(page.getByRole('heading', { name: 'Collaborate', exact: true })).toBeVisible();
  await page.getByRole('link', { name: 'Explore idea' }).click();
  await expect(page.getByText('I can build the UI')).toBeVisible();
  await page.getByRole('button', { name: 'Accept Teammate', exact: true }).click();
  await expect(page.getByText('Join request reviewed', { exact: true })).toBeVisible();
  await page.getByRole('link', { name: 'Open team workspace' }).click();
  await page.getByRole('textbox', { name: 'Team update', exact: true }).fill('Agreed on roles and built the first prototype.');
  await page.getByRole('textbox', { name: /Repository, task board/ }).fill('https://example.test/demo');
  await page.getByRole('button', { name: 'Share with team' }).click();
  await expect(page.getByText('Agreed on roles and built the first prototype.', { exact: true })).toBeVisible();
  await expect(page.getByRole('link', { name: /Open shared project link/ })).toHaveAttribute('href', 'https://example.test/demo');
});

test('student declares catalog skills, posts an idea, and reads notifications', async ({ page }) => {
  await setup(page, false);
  await page.goto('/collaborate/skills');
  await page.getByRole('checkbox', { name: 'Notify me about ideas matching my skills' }).check();
  await page.getByRole('checkbox', { name: /React/ }).check();
  const save = page.waitForRequest(r => r.url().endsWith('/collaborate/profile') && r.method() === 'PUT');
  await page.getByRole('button', { name: 'Save collaboration preferences' }).click();
  expect((await save).postDataJSON()).toEqual({ available: true, skillIds: ['react'] });
  await page.getByRole('link', { name: 'Post an idea' }).click();
  await page.getByRole('textbox', { name: 'Idea title' }).fill('Student project');
  await page.getByRole('textbox', { name: 'What would you like to build?' }).fill('Build and learn together.');
  await page.getByRole('checkbox', { name: /React/ }).check();
  await page.getByRole('button', { name: 'Publish idea' }).click();
  await expect(page).toHaveURL(/collaborate\/ideas\/campus$/);
  await page.getByRole('link', { name: /Notifications/ }).click();
  await expect(page.getByText('A new idea matches your collaboration skills')).toBeVisible();
  await page.getByRole('button', { name: 'Mark as read' }).click();
  await expect(page.getByRole('button', { name: 'Mark as read' })).toHaveCount(0);
});

test('nonmember cannot access workspace and can request to join', async ({ page }) => {
  await setup(page, false);
  await page.goto('/collaborate/ideas/campus/workspace');
  await expect(page.getByText('Only the owner and accepted teammates can access this workspace.')).toBeVisible();
  await page.getByRole('link', { name: 'View idea and request to join' }).click();
  await page.getByRole('textbox', { name: 'Introduce yourself to the idea owner' }).fill('I can help build React components.');
  await page.getByRole('button', { name: 'Request to join', exact: true }).click();
  await expect(page.getByText('Your request: requested')).toBeVisible();
  await expect(page.getByRole('link', { name: 'Open team workspace' })).toHaveCount(0);
});
