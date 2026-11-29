const { chromium } = require('playwright');
const path = require('path');
const fs = require('fs');

const BASE = process.env.BASE || 'http://localhost:5173';
const SHOTS = path.join(__dirname, 'shots');
fs.mkdirSync(SHOTS, { recursive: true });

async function start(name, { mobile = false } = {}) {
  const browser = await chromium.launch({ channel: 'chrome', headless: true });
  const context = await browser.newContext(mobile
    ? { viewport: { width: 390, height: 844 }, deviceScaleFactor: 1, isMobile: true, hasTouch: true }
    : { viewport: { width: 1366, height: 860 } });
  const page = await context.newPage();
  const problems = [];
  page.on('console', (m) => { if (m.type() === 'error') problems.push(`[console] ${m.text().slice(0, 300)}`); });
  page.on('pageerror', (e) => problems.push(`[pageerror] ${e.message.slice(0, 300)}`));
  page.on('response', (r) => {
    const u = r.url();
    if (u.includes('/api/') && r.status() >= 400) problems.push(`[http ${r.status()}] ${r.request().method()} ${u.replace(BASE, '')}`);
  });
  const results = [];
  const step = async (label, fn) => {
    const t0 = Date.now();
    try {
      await fn();
      results.push(`PASS ${label} (${Date.now() - t0}ms)`);
    } catch (e) {
      results.push(`FAIL ${label}: ${e.message.split('\n')[0].slice(0, 250)}`);
      await shot(`FAIL-${label}`).catch(() => {});
    }
  };
  const shot = async (label) => page.screenshot({ path: path.join(SHOTS, `${name}-${label.replace(/[^\w-]+/g, '_')}.png`), fullPage: false });
  const finish = async () => {
    await browser.close();
    console.log(results.join('\n'));
    console.log('--- problems ---');
    console.log([...new Set(problems)].join('\n') || '(none)');
  };
  return { browser, context, page, step, shot, finish, problems, BASE };
}

async function login(page, username, password) {
  await page.goto(`${module.exports.BASE}/login`);
  await page.fill('input[name="username"]', username);
  await page.fill('input[name="password"]', password);
  await page.click('button[type="submit"]');
  await page.waitForURL(/\/(teacher|student)\/dashboard/, { timeout: 15000 });
}

module.exports = { start, login, BASE };
