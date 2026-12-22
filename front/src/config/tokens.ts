/**
 * VehicleDispatching operational design tokens — Aurora Command（极光指挥中枢）.
 * Keep values synchronized with src/styles/tokens.css.
 */

export const visualControls = {
  designVariance: 6,
  motionIntensity: 4,
  visualDensity: 7,
} as const

export const surface = {
  page: '#050914',
  workspace: '#0A1120',
  raised: '#0F1A30',
  overlay: '#101D36',
  status: '#0B1528',
  hover: '#152441',
  active: '#1B2E52',
  glass: 'rgba(10, 19, 38, 0.72)',
  glassStrong: 'rgba(12, 22, 44, 0.88)',
} as const

export const bg = {
  deep: surface.page,
  base: surface.workspace,
  elevated: surface.raised,
  hover: surface.hover,
  active: surface.active,
  spotlight: surface.status,
} as const

export const text = {
  primary: '#E8EEFB',
  secondary: '#A3B4D4',
  tertiary: '#7C90B4',
  heading: '#F6F9FF',
  muted: '#5E7396',
  onAction: '#FFFFFF',
} as const

export const border = {
  base: 'rgba(126, 166, 255, 0.14)',
  active: 'rgba(126, 166, 255, 0.3)',
  split: 'rgba(126, 166, 255, 0.08)',
  strong: 'rgba(126, 166, 255, 0.44)',
  glow: 'rgba(77, 141, 255, 0.5)',
} as const

export const accent = {
  primary: '#4D8DFF',
  strong: '#7FB0FF',
  muted: '#3D6FD1',
  deep: '#2B55A6',
  selected: 'rgba(77, 141, 255, 0.14)',
  selectedSubtle: 'rgba(77, 141, 255, 0.07)',
  selectedBorder: 'rgba(77, 141, 255, 0.42)',
  action: '#2F6FEB',
  actionHover: '#3D7CF4',
  actionActive: '#2860D2',

  // Compatibility aliases. Flat state fills, not glow effects.
  glow: 'rgba(77, 141, 255, 0.14)',
  glowBg: 'rgba(77, 141, 255, 0.14)',
  glowBorder: 'rgba(77, 141, 255, 0.42)',
  subtle: 'rgba(77, 141, 255, 0.07)',
} as const

export const cyan = {
  base: '#38E1E8',
  strong: '#7BF0F4',
  soft: 'rgba(56, 225, 232, 0.12)',
  border: 'rgba(56, 225, 232, 0.4)',
} as const

export const violet = {
  base: '#8B7CFF',
  soft: 'rgba(139, 124, 255, 0.14)',
} as const

export const semantic = {
  success: '#34D399',
  warning: '#FBBF24',
  error: '#FB7185',
  info: accent.strong,
} as const

export const semanticSurface = {
  success: 'rgba(52, 211, 153, 0.12)',
  warning: 'rgba(251, 191, 36, 0.12)',
  error: 'rgba(251, 113, 133, 0.12)',
  neutral: 'rgba(163, 180, 212, 0.08)',
} as const

export const guardPalette = {
  accent: '#5E7FB8',
  success: '#3F9E86',
  warning: '#C79A3E',
  error: '#C4606F',
  info: '#8395B5',
} as const

export const risk = {
  critical: semantic.error,
  warning: semantic.warning,
  active: accent.primary,
  normal: semantic.success,
  muted: text.muted,
} as const

export const gradient = {
  card: 'linear-gradient(160deg, rgba(25, 44, 84, 0.62) 0%, rgba(11, 21, 42, 0.92) 100%)',
  panel:
    'linear-gradient(155deg, rgba(30, 52, 98, 0.5) 0%, rgba(12, 23, 46, 0.6) 60%, rgba(9, 17, 36, 0.85) 100%)',
  accent: 'linear-gradient(135deg, #4D8DFF 0%, #38BDF8 100%)',
  action: 'linear-gradient(135deg, #3B82F6 0%, #2F6FEB 58%, #2861D8 100%)',
  sidebar: 'linear-gradient(180deg, #091124 0%, #060C1B 56%, #050A15 100%)',
} as const

export const space = {
  1: '4px',
  2: '8px',
  3: '12px',
  4: '16px',
  5: '20px',
  6: '24px',
  8: '32px',
  10: '40px',
  12: '48px',
  16: '64px',
} as const

export const radius = {
  xs: '6px',
  sm: '8px',
  md: '12px',
  lg: '16px',
  xl: '20px',
  xxl: '24px',
  full: '9999px',
} as const

export const fontSize = {
  xs: '12px',
  sm: '13px',
  base: '14px',
  md: '15px',
  lg: '18px',
  xl: '22px',
  xxl: '28px',
} as const

export const lineHeight = {
  tight: '1.2',
  snug: '1.35',
  normal: '1.5',
  relaxed: '1.65',
} as const

export const fontWeight = {
  regular: 400,
  medium: 500,
  semibold: 600,
  bold: 700,
  extrabold: 800,
} as const

export const fontFamily = {
  sans: "'Geist', 'Plus Jakarta Sans', 'PingFang SC', 'Microsoft YaHei', 'Noto Sans SC', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif",
  mono: "'Geist Mono', 'JetBrains Mono', 'Fira Code', 'Cascadia Code', 'Consolas', monospace",
  display: "'Plus Jakarta Sans', 'Geist', 'PingFang SC', 'Microsoft YaHei', 'Noto Sans SC', sans-serif",
} as const

export const shadow = {
  card: '0 1px 0 rgba(255, 255, 255, 0.04) inset, 0 18px 40px -26px rgba(0, 0, 0, 0.85)',
  elevated: '0 28px 70px -18px rgba(0, 0, 0, 0.82), 0 0 0 1px rgba(126, 166, 255, 0.08)',
  glow: '0 0 0 1px rgba(77, 141, 255, 0.28), 0 10px 36px -10px rgba(47, 111, 235, 0.42)',
  soft: '0 8px 24px -14px rgba(0, 0, 0, 0.6)',
  popover: '0 24px 60px -16px rgba(0, 0, 0, 0.85), 0 0 0 1px rgba(126, 166, 255, 0.1)',
  focus: '0 0 0 3px rgba(77, 141, 255, 0.35)',
} as const

export const ease = {
  out: 'cubic-bezier(0.22, 1, 0.36, 1)',
  in: 'cubic-bezier(0.4, 0, 1, 1)',
  inOut: 'cubic-bezier(0.65, 0, 0.35, 1)',
  bounce: 'cubic-bezier(0.34, 1.36, 0.64, 1)',
  spring: 'cubic-bezier(0.34, 1.36, 0.64, 1)',
} as const

export const duration = {
  fast: '140ms',
  base: '200ms',
  normal: '240ms',
  slow: '320ms',
} as const

export const controlHeight = {
  sm: '34px',
  md: '42px',
  lg: '48px',
} as const

export const zIndex = {
  dropdown: 1050,
  sticky: 1020,
  modal: 1000,
  drawer: 990,
  popover: 980,
  tooltip: 970,
  toast: 1060,
  header: 100,
  fab: 90,
} as const
