// 截取无人车智能调度平台全部前台页面，用于软著《软件说明书》插图
// 用法：node scripts/copyright/capture_pages.mjs
import { createRequire } from 'module';
import fs from 'fs';
import path from 'path';

const require = createRequire('D:/project/VehicleDispatching/front/package.json');
const { chromium } = require('playwright');

const BASE = 'http://localhost:5173';
const OUT = 'D:/project/VehicleDispatching/软著材料/截图';
fs.mkdirSync(OUT, { recursive: true });

const PAGES = [
  { file: '01-login', path: '/login', title: '登录页', mobile: false, anon: true },
  { file: '02-mobile-order', path: '/mobile/order', title: '移动端叫车送货', mobile: true },
  { file: '03-mobile-orders', path: '/mobile/orders', title: '移动端我的订单', mobile: true },
  { file: '04-mobile-profile', path: '/mobile/profile', title: '移动端我的', mobile: true },
  { file: '05-workbench', path: '/workbench', title: '调度工作台' },
  { file: '06-dashboard', path: '/dashboard', title: '调度看板' },
  { file: '07-analytics', path: '/analytics', title: '运营分析' },
  { file: '08-analytics-charging', path: '/analytics/charging', title: '充电报表' },
  { file: '09-analytics-custom-report', path: '/analytics/custom-report', title: '自定义报表' },
  { file: '10-analytics-report-history', path: '/analytics/report-history', title: '历史报表' },
  { file: '11-orders', path: '/orders', title: '订单管理' },
  { file: '12-order-detail', path: '/orders/1004', title: '订单详情' },
  { file: '13-tasks', path: '/tasks', title: '调度任务' },
  { file: '14-task-detail', path: '/tasks/2004', title: '任务详情' },
  { file: '15-vehicles', path: '/vehicles', title: '车辆管理' },
  { file: '16-vehicle-tracking', path: '/vehicle-tracking', title: '车辆监控大屏' },
  { file: '17-park-overview', path: '/gis/park-overview', title: '多园区总览' },
  { file: '18-vehicle-detail', path: '/vehicles/3', title: '车辆详情' },
  { file: '19-exceptions', path: '/exceptions', title: '异常任务' },
  { file: '20-infra-parks', path: '/infrastructure/parks', title: '园区管理' },
  { file: '21-infra-stations', path: '/infrastructure/stations', title: '站点管理' },
  { file: '22-infra-parking-slots', path: '/infrastructure/parking-slots', title: '停车位管理' },
  { file: '23-infra-charging-piles', path: '/infrastructure/charging-piles', title: '充电桩管理' },
  { file: '24-infra-swap-cabinets', path: '/infrastructure/swap-cabinets', title: '换电柜管理' },
  { file: '25-infra-road-network', path: '/infrastructure/road-network', title: '路网管理' },
  { file: '26-system-users', path: '/system/users', title: '用户管理' },
  { file: '27-system-operate-logs', path: '/system/operate-logs', title: '操作日志' },
  { file: '28-system-alert-settings', path: '/system/alert-settings', title: '告警设置' },
  { file: '29-system-dispatch-strategy', path: '/system/dispatch-strategy', title: '调度策略' },
  { file: '30-system-report-schedule', path: '/system/report-schedule', title: '定时报表' },
  { file: '31-system-security', path: '/system/security', title: '安全设置' },
  { file: '32-field-ops-tickets', path: '/field-ops/tickets', title: '现场工单' },
  { file: '33-system-integration', path: '/system/integration', title: '外部集成' },
  { file: '34-infra-traffic', path: '/infrastructure/traffic', title: '交通态势' },
  { file: '35-infra-geofences', path: '/infrastructure/geofences', title: '地理围栏' },
  { file: '36-digital-twin', path: '/digital-twin', title: '数字孪生' },
  { file: '37-vertical-routes', path: '/vertical/routes', title: '线路管理' },
  { file: '38-vertical-hub', path: '/vertical/hub', title: '母港分流' },
  { file: '39-vertical-peak-mode', path: '/vertical/peak-mode', title: '高峰预案' },
  { file: '40-vertical-automation-rules', path: '/vertical/automation-rules', title: '自动化规则' },
  { file: '41-vertical-ops-snapshot', path: '/vertical/ops-snapshot', title: '运维快照' },
  { file: '42-system-config-check', path: '/system/config-check', title: '试点配置自检' },
  { file: '43-system-health', path: '/system/health', title: '系统健康' },
  { file: '44-profile', path: '/profile', title: '个人设置' },
];

async function main() {
  const login = await fetch('http://localhost:8080/api/admin/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username: 'admin', password: 'admin123' }),
  }).then((r) => r.json());
  if (!login.success) throw new Error('login failed: ' + JSON.stringify(login));
  const { token, user } = login.data;

  const browser = await chromium.launch({ channel: 'chrome', headless: true });
  const desktopCtx = await browser.newContext({
    viewport: { width: 1440, height: 900 },
    deviceScaleFactor: 1,
    locale: 'zh-CN',
  });
  await desktopCtx.addInitScript(([t, u]) => {
    sessionStorage.setItem('fsd_admin_token', t);
    sessionStorage.setItem('fsd_admin_user', JSON.stringify(u));
  }, [token, user]);

  const mobileCtx = await browser.newContext({
    viewport: { width: 390, height: 844 },
    deviceScaleFactor: 2,
    isMobile: true,
    hasTouch: true,
    locale: 'zh-CN',
  });

  const report = [];
  for (const item of PAGES) {
    const ctx = item.mobile ? mobileCtx : desktopCtx;
    const page = await ctx.newPage();
    const errs = [];
    page.on('response', (r) => { if (r.status() >= 400) errs.push(`${r.status()} ${r.url()}`); });
    page.on('pageerror', (e) => errs.push('PAGEERROR ' + e.message));
    try {
      if (item.anon) {
        await page.goto(BASE + item.path, { waitUntil: 'domcontentloaded', timeout: 30000 });
      } else {
        await page.goto(BASE + item.path, { waitUntil: 'domcontentloaded', timeout: 30000 });
      }
      await page.waitForTimeout(item.mobile ? 4500 : 3500);
      // 等待骨架屏消失（若存在）
      await page.locator('.ant-skeleton').first().waitFor({ state: 'detached', timeout: 4000 }).catch(() => {});
      await page.waitForTimeout(800);
      const url = page.url();
      await page.screenshot({ path: path.join(OUT, item.file + '.png') });
      report.push({ file: item.file, title: item.title, path: item.path, finalUrl: url, errors: [...new Set(errs)].slice(0, 8) });
      console.log(`OK ${item.file} -> ${url} (${errs.length} errors)`);
    } catch (e) {
      report.push({ file: item.file, title: item.title, path: item.path, fatal: String(e) });
      console.log(`FAIL ${item.file}: ${e.message}`);
    }
    await page.close();
  }
  await browser.close();
  fs.writeFileSync(path.join(OUT, '_capture_report.json'), JSON.stringify(report, null, 2), 'utf-8');
  console.log('DONE', report.length);
}

main().catch((e) => { console.error(e); process.exit(1); });
