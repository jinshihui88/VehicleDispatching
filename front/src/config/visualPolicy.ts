/**
 * Visual-only redesign contract.
 * This policy is intentionally independent from routes, permissions and data.
 */

export const visualPolicy = {
  id: 'aurora-command',
  label: 'Aurora Command · 极光指挥中枢',
  controls: {
    designVariance: 6,
    motionIntensity: 4,
    visualDensity: 7,
  },
  accentUsage: ['selected', 'action', 'realtime', 'insight'] as const,
  semanticUsage: {
    error: ['risk', 'failure', 'offline'],
    warning: ['attention', 'degraded', 'pending'],
    success: ['healthy', 'completed', 'online'],
  },
  containerUsage: ['independent-reading', 'draggable', 'overlay'] as const,
  prohibitedDecoration: ['decorative-shimmer', 'cartoon-illustration', 'rainbow-gradient'] as const,
  protectedBoundaries: [
    'url',
    'route-name',
    'api-contract',
    'permission',
    'business-flow',
    'analytics-event',
    'map-business-rule',
  ] as const,
} as const

export function applyVisualPolicy(root: HTMLElement): void {
  root.dataset.visualPolicy = visualPolicy.id
  root.dataset.designVariance = String(visualPolicy.controls.designVariance)
  root.dataset.motionIntensity = String(visualPolicy.controls.motionIntensity)
  root.dataset.visualDensity = String(visualPolicy.controls.visualDensity)
}
