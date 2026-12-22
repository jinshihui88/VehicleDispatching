import { readFile } from 'node:fs/promises'
import { fileURLToPath } from 'node:url'
import path from 'node:path'

/**
 * Aurora Command（极光指挥中枢）视觉基线校验。
 * 守护设计令牌双源同步、对比度、关键组件契约与受保护的行为边界。
 */
const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..')
const read = (file) => readFile(path.join(root, file), 'utf8')

const files = {
  css: await read('src/styles/tokens.css'),
  ts: await read('src/config/tokens.ts'),
  theme: await read('src/config/theme.ts'),
  global: await read('src/styles/global.less'),
  legacy: await read('src/styles/theme.less'),
  app: await read('src/App.vue'),
  policy: await read('src/config/visualPolicy.ts'),
}

const sharedUiPaths = [
  'src/components/common/PageContainer.vue',
  'src/components/common/MetricCard.vue',
  'src/components/common/MetricStrip.vue',
  'src/components/common/MetricPanel.vue',
  'src/components/common/QueryToolbar.vue',
  'src/components/common/QueryFilterCard.vue',
  'src/components/common/SkeletonLoader.vue',
  'src/components/common/BackToTop.vue',
  'src/components/common/StatusBadge.vue',
  'src/components/demo/DemoModePanel.vue',
  'src/components/layout/SidebarContent.vue',
  'src/components/layout/NavMenuBadgeIcon.vue',
  'src/components/brand/UserAvatar.vue',
  'src/components/mobile/MobileTabBar.vue',
  'src/components/mobile/MerchantHomePanel.vue',
  'src/components/park/ParkDeliveryOrderModal.vue',
  'src/layouts/BasicLayout.vue',
]
const sharedUi = (await Promise.all(sharedUiPaths.map(read))).join('\n')

const pagePaths = [
  'src/views/workbench/OperationsCockpit.vue',
  'src/views/dashboard/Index.vue',
  'src/views/analytics/Index.vue',
  'src/views/auth/Login.vue',
  'src/views/vehicle/Tracking.vue',
  'src/views/vehicle/List.vue',
  'src/views/order/List.vue',
  'src/views/order/Detail.vue',
  'src/views/gis/ParkOverview.vue',
  'src/views/system/SystemHealth.vue',
]
const pages = (await Promise.all(pagePaths.map(read))).join('\n')

let assertions = 0
const failures = []

function check(condition, message) {
  assertions += 1
  if (!condition) failures.push(message)
}

function includes(source, value, message) {
  check(source.includes(value), message)
}

function cssVariable(name) {
  return files.css
    .match(new RegExp(`--${name}:\\s*([^;]+);`, 'i'))?.[1]
    .trim()
    .toLowerCase()
}

function luminance(hex) {
  const value = hex.replace('#', '')
  const channels = [0, 2, 4].map((i) => Number.parseInt(value.slice(i, i + 2), 16) / 255)
  const linear = channels.map((c) => (c <= 0.04045 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4))
  return linear.reduce((sum, c, i) => sum + c * [0.2126, 0.7152, 0.0722][i], 0)
}

function contrast(fg, bg) {
  const [a, b] = [luminance(fg), luminance(bg)].sort((x, y) => y - x)
  return (a + 0.05) / (b + 0.05)
}

// ── 1. Policy contract ─────────────────────────────────────
for (const value of [
  "id: 'aurora-command'",
  'designVariance: 6',
  'motionIntensity: 4',
  'visualDensity: 7',
  "accentUsage: ['selected', 'action', 'realtime', 'insight']",
  "'api-contract'",
  "'permission'",
  "'business-flow'",
  "'map-business-rule'",
]) {
  includes(files.policy, value, `visualPolicy.ts is missing: ${value}`)
}

// ── 2. CSS / TS palette synchronization ────────────────────
for (const [cssName, cssValue, tsValue, label] of [
  ['fsd-surface-page', '#050914', "page: '#050914'", 'page surface'],
  ['fsd-surface-workspace', '#0a1120', "workspace: '#0A1120'", 'workspace surface'],
  ['fsd-surface-raised', '#0f1a30', "raised: '#0F1A30'", 'raised surface'],
  ['fsd-accent', '#4d8dff', "primary: '#4D8DFF'", 'interaction accent'],
  ['fsd-action-primary', '#2f6feb', "action: '#2F6FEB'", 'primary action'],
  ['fsd-cyan', '#38e1e8', "base: '#38E1E8'", 'realtime cyan'],
  ['fsd-success', '#34d399', "success: '#34D399'", 'success semantic'],
  ['fsd-warning', '#fbbf24', "warning: '#FBBF24'", 'warning semantic'],
  ['fsd-error', '#fb7185', "error: '#FB7185'", 'error semantic'],
]) {
  check(cssVariable(cssName) === cssValue, `tokens.css has an invalid ${label}`)
  includes(files.ts, tsValue, `tokens.ts has an invalid ${label}`)
}

for (const [name, expected] of [
  ['--fsd-design-variance', '6'],
  ['--fsd-motion-intensity', '4'],
  ['--fsd-visual-density', '7'],
]) {
  check(new RegExp(`${name}:\\s*${expected};`).test(files.css), `Missing CSS control ${name}: ${expected}`)
}

// ── 3. Shape / elevation / motion contract ─────────────────
for (const [name, expected] of [
  ['fsd-radius-sm', '8px'],
  ['fsd-radius-md', '12px'],
  ['fsd-radius-lg', '16px'],
  ['fsd-radius-xl', '20px'],
  ['fsd-anim-pulse-glow', 'fsd-pulse-glow 2.4s ease-in-out infinite'],
]) {
  check(cssVariable(name) === expected, `tokens.css has an invalid ${name}`)
}

check(files.css.includes('--fsd-gradient-action: linear-gradient('), 'Missing primary action gradient token')
check(files.css.includes('--fsd-gradient-card: linear-gradient('), 'Missing card gradient token')
check(/--fsd-grid-line:/i.test(files.css), 'Missing grid-line token')
check(/--fsd-surface-glass:/i.test(files.css), 'Missing glass surface token')

for (const match of files.css.matchAll(/--fsd-duration-[a-z-]+:\s*(\d+)ms/g)) {
  const value = Number(match[1])
  check(value >= 120 && value <= 320, `Motion duration is outside 120-320ms: ${match[0]}`)
}

// ── 4. Foundation visual signatures ────────────────────────
includes(files.global, 'backdrop-filter: blur(20px) saturate(150%)', 'Header is missing glass blur')
includes(files.global, 'background: var(--fsd-gradient-action) !important;', 'Primary buttons are missing the Aurora action gradient')
includes(files.global, 'background-image:', 'Canvas is missing the aurora / grid background')
includes(files.global, '.ant-table-wrapper {', 'Tables are missing the elevated shell')
includes(files.global, 'ant-table-cell-fix-right', 'Fixed table columns are missing an opaque surface')
includes(files.theme, 'algorithm: darkAlgorithm', 'Theme must remain dark-first')
includes(files.legacy, '@primary-color: #4d8dff;', 'Less compatibility palette was not updated')

// ── 5. Shared component visual contract ────────────────────
includes(files.policy, 'root.dataset.visualPolicy', 'visualPolicy must be applied to the root node')
includes(sharedUi, 'role="search"', 'QueryToolbar must expose a search landmark')
includes(sharedUi, 'page-title-area', 'PageContainer must expose the page title accent block')
includes(sharedUi, 'var(--fsd-gradient-card)', 'Shared surfaces must consume the card gradient token')
includes(sharedUi, '.fsd-status--normal', 'StatusBadge must style the healthy semantic')
includes(sharedUi, 'sidebar-logo__title', 'Sidebar brand block is missing')
includes(sharedUi, 'backdrop-filter: blur(20px) saturate(150%)', 'Layout chrome is missing glass treatment')
includes(pages, '.ops-cockpit', 'Operations workbench styles are missing')
includes(pages, 'linear-gradient(120deg, #7fb0ff', 'Login showcase is missing its gradient headline')
includes(pages, '.pulse-metric', 'Workbench pulse metrics are missing')
includes(pages, '.metric-card', 'Metric card contract is missing')

// ── 6. Legacy palette must not leak back ───────────────────
for (const legacyHex of ['#56b9c8', '#7fd1dd', '#08090c', '#0e1116', '#151a21', '#67c587', '#eb7474']) {
  check(!files.css.toLowerCase().includes(legacyHex), `Legacy palette color leaked into tokens.css: ${legacyHex}`)
  check(!files.global.toLowerCase().includes(legacyHex), `Legacy palette color leaked into global.less: ${legacyHex}`)
}

// ── 7. WCAG AA contrast ────────────────────────────────────
check(contrast('#FFFFFF', '#2F6FEB') >= 4.5, 'Primary action text does not meet WCAG AA')
check(contrast('#7FB0FF', '#0A1120') >= 4.5, 'Accent strong text does not meet WCAG AA on workspace')
for (const surface of ['#050914', '#0A1120', '#0F1A30']) {
  check(contrast('#E8EEFB', surface) >= 4.5, `Primary text does not meet WCAG AA on ${surface}`)
  check(contrast('#A3B4D4', surface) >= 4.5, `Secondary text does not meet WCAG AA on ${surface}`)
  check(contrast('#7C90B4', surface) >= 4.5, `Tertiary text does not meet WCAG AA on ${surface}`)
}
for (const [fg, label] of [
  ['#34D399', 'success'],
  ['#FBBF24', 'warning'],
  ['#FB7185', 'error'],
]) {
  check(contrast(fg, '#0F1A30') >= 4.5, `${label} semantic text does not meet WCAG AA on raised surface`)
}

if (failures.length > 0) {
  console.error('Visual baseline check failed:')
  failures.forEach((failure) => console.error(`- ${failure}`))
  process.exitCode = 1
} else {
  console.log(`Visual baseline check passed (${assertions} assertions).`)
}
