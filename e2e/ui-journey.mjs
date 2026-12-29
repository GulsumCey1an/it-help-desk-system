// End-to-end UI journey against a running instance (SC-1 and SC-2 through the browser).
// Usage: BASE_URL=http://localhost:8080 CHROME=/usr/bin/google-chrome node ui-journey.mjs
import { chromium } from 'playwright-core';
import { mkdirSync } from 'node:fs';

const base = process.env.BASE_URL || 'http://localhost:8080';
const out = process.env.SHOT_DIR || 'screenshots';
mkdirSync(out, { recursive: true });

const browser = await chromium.launch({ executablePath: process.env.CHROME || '/usr/bin/google-chrome' });
const page = await browser.newPage({ viewport: { width: 1440, height: 860 } });
const shot = async (name) => { await page.waitForTimeout(300); await page.screenshot({ path: `${out}/${name}.png` }); console.log(`screenshot ${name}`); };
const expect = (cond, msg) => { if (!cond) { throw new Error(`Assertion failed: ${msg}`); } console.log(`ok - ${msg}`); };
const actAs = async (id) => { await page.selectOption('#userSelect', String(id)); await page.waitForTimeout(400); };

try {
  await page.goto(base);
  await page.waitForSelector('#ticketRows tr');
  await actAs(10); // Elif, requester
  expect((await page.textContent('#listTitle')) === 'My tickets', 'requester sees "My tickets"');
  const elifRows = await page.$$eval('#ticketRows tr td:nth-child(7)', (c) => c.map((x) => x.textContent));
  expect(elifRows.length > 0 && elifRows.every((n) => n === 'Elif Demir'), 'requester list contains only own tickets');
  await shot('01-requester-my-tickets');
  expect(await page.isHidden('#escalateBtn'), 'requester has no escalation button (CR-01)');

  await page.click('#navNew');
  await page.fill('#fTitle', '   ');
  await page.fill('#fDescription', 'Projector does not detect the laptop.');
  await page.click('#submitTicket');
  await page.waitForSelector('#formError:not([hidden])');
  expect((await page.textContent('#formError')).includes('Title'), 'blank title is rejected by the server');
  await shot('02-validation-error');

  await page.fill('#fTitle', 'Projector in B-204 shows no signal');
  await page.selectOption('#fCategory', 'HARDWARE');
  await page.selectOption('#fPriority', 'HIGH');
  await page.click('#submitTicket');
  await page.waitForSelector('#drawer:not([hidden])');
  const newId = (await page.textContent('#dId')).trim();
  expect(/^HD-\d{6}$/.test(newId), `new ticket received reference ${newId}`);
  expect((await page.textContent('#dBadges')).includes('Open'), 'new ticket is Open');
  await shot('03-ticket-created-details');

  await actAs(11); // Can, another requester
  const canIds = await page.$$eval('#ticketRows tr', (r) => r.map((x) => x.dataset.id));
  expect(!canIds.includes(newId), 'another requester cannot see the new ticket');

  await actAs(20); // Selin, supervisor
  expect((await page.textContent('#listTitle')) === 'All tickets', 'supervisor sees all tickets');
  await shot('04-supervisor-all-tickets');
  expect(await page.isVisible('#escalateBtn'), 'supervisor can run the escalation check (CR-01)');
  await page.click(`#ticketRows tr[data-id="${newId}"]`);
  await page.waitForSelector('#assignBox:not([hidden])');
  await page.selectOption('#techSelect', '30');
  await shot('05-supervisor-assign-form');
  await page.click('#assignBtn');
  await page.waitForFunction(() => document.querySelector('#dTech').textContent === 'Mert Yildiz');
  expect((await page.textContent('#dBadges')).includes('Assigned'), 'ticket is Assigned after supervisor action');
  await shot('06-ticket-assigned-history');

  await page.selectOption('#cPriority', 'CRITICAL');
  await page.click('#classifyBtn');
  await page.waitForFunction(() => document.querySelector('#dBadges').textContent.includes('Critical'));
  expect(true, 'supervisor raised the priority to Critical');
  await shot('08-supervisor-reclassified');

  await actAs(30); // Mert, technician
  const mertIds = await page.$$eval('#ticketRows tr', (r) => r.map((x) => x.dataset.id));
  expect(mertIds.includes(newId), 'technician sees the ticket assigned to him');
  await shot('07-technician-assigned-tickets');

  // SC-3 through the browser: start, resolve, reopen, resolve again, close (SR-08, SR-09, SR-11, SR-12).
  const open = async (user) => { await actAs(user); await page.click(`#ticketRows tr[data-id="${newId}"]`); await page.waitForSelector('#drawer:not([hidden])'); };
  const waitStatus = (label) => page.waitForFunction((l) => document.querySelector('#dBadges').textContent.includes(l), label, { timeout: 5000 });
  const startAndResolve = async (note) => {
    await open(30);
    await page.click('#startBtn', { timeout: 5000 });
    await waitStatus('In progress');
    await page.fill('#resolutionNote', note);
    await page.click('#resolveBtn');
  };
  await startAndResolve('fixed');
  await page.waitForSelector('#statusError:not([hidden])');
  expect((await page.textContent('#dBadges')).includes('In progress'), 'short resolution note is refused, ticket stays In progress');
  await page.fill('#resolutionNote', 'Replaced HDMI cable and tested output');
  await page.click('#resolveBtn');
  await waitStatus('Resolved');
  expect((await page.textContent('#dResolution')).includes('Replaced HDMI cable'), 'resolution note is shown');
  expect(!(await page.isVisible('#reopenBtn')) && !(await page.isVisible('#closeTicketBtn')), 'technician cannot reopen or close');
  await shot('09-technician-resolved');

  await open(10);
  expect(!(await page.isVisible('#startBtn')) && !(await page.isVisible('#resolveBtn')), 'requester cannot start or resolve');
  await page.click('#reopenBtn');
  await waitStatus('Reopened');
  expect(true, 'requester reopened the ticket');
  await startAndResolve('Replaced the projector input board');
  await waitStatus('Resolved');
  await open(10);
  await page.click('#closeTicketBtn');
  await waitStatus('Closed');
  expect(!(await page.isVisible('#statusBox')), 'closed ticket offers no further status action');
  await shot('10-requester-closed');
  console.log('UI journey passed');
} catch (e) {
  await page.screenshot({ path: `${out}/failure.png` });
  console.error(e.message);
  process.exitCode = 1;
} finally {
  await browser.close();
}
