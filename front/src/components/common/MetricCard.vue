<template>
  <component
    :is="clickable ? 'button' : 'div'"
    class="metric-card"
    :class="[
      `metric-card--${variant}`,
      `metric-card--${resolvedColor}`,
      {
        'metric-card--clickable': clickable,
        'metric-card--alert': alert && variant === 'stat',
        'metric-card--loading': loading,
      },
    ]"
    :type="clickable ? 'button' : undefined"
    :disabled="disabled"
    :tabindex="clickable ? 0 : undefined"
    @click="handleClick"
    @keydown.enter="handleClick"
    @keydown.space.prevent="handleClick"
  >
    <template v-if="loading">
      <div class="metric-card-skeleton">
        <div v-if="variant === 'stat'" class="skel-icon" />
        <div class="skel-label" />
        <div class="skel-value" />
        <div v-if="variant === 'stat'" class="skel-action" />
      </div>
    </template>
    <template v-else>
      <div
        v-if="icon && variant === 'stat'"
        class="metric-icon"
        :style="{ background: computedIconBg, color: computedIconColor }"
      >
        <component :is="icon" />
      </div>
      <div class="metric-body">
        <div class="metric-label">{{ label }}</div>
        <div class="metric-value-row">
          <span class="metric-value" :style="{ color: computedValueColor }">
            {{ formattedValue }}
            <small v-if="unit" class="metric-unit">{{ unit }}</small>
          </span>
          <span v-if="trend !== undefined" class="metric-trend" :class="trendDirection">
            <span class="trend-arrow">{{ trendArrow }}</span>
            <span class="trend-delta">{{ formattedTrend }}</span>
          </span>
        </div>
      </div>
      <div v-if="variant === 'stat' && actionText" class="metric-action">
        {{ actionText }}
        <RightOutlined />
      </div>
      <div v-if="variant === 'detail' && $slots.default" class="metric-detail">
        <slot />
      </div>
    </template>
  </component>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { RightOutlined } from '@ant-design/icons-vue'
import type { Component } from 'vue'

type ColorTheme = 'cyan' | 'green' | 'amber' | 'red' | 'neutral' | 'info'

const props = withDefaults(
  defineProps<{
    variant?: 'stat' | 'compact' | 'detail'
    label: string
    value?: number | string
    unit?: string
    icon?: Component
    iconBg?: string
    iconColor?: string
    colorTheme?: ColorTheme
    valueColor?: string
    clickable?: boolean
    disabled?: boolean
    alert?: boolean
    actionText?: string
    trend?: number
    trendUnit?: string
    loading?: boolean
    formatValue?: 'number' | 'percent' | 'minutes' | 'currency' | 'raw'
  }>(),
  {
    variant: 'stat',
    formatValue: 'number',
  },
)

const emit = defineEmits<{ click: [] }>()

const colorMap: Record<ColorTheme, { bg: string; color: string }> = {
  cyan: { bg: 'var(--fsd-accent-selected)', color: 'var(--fsd-accent)' },
  green: { bg: 'var(--fsd-success-bg)', color: 'var(--fsd-success)' },
  amber: { bg: 'var(--fsd-warning-bg)', color: 'var(--fsd-warning)' },
  red: { bg: 'var(--fsd-error-bg)', color: 'var(--fsd-error)' },
  neutral: { bg: 'var(--fsd-neutral-bg)', color: 'var(--fsd-text-secondary)' },
  info: { bg: 'var(--fsd-neutral-bg)', color: 'var(--fsd-text-secondary)' },
}

const resolvedColor = computed(() => {
  if (props.valueColor) return 'custom'
  return props.colorTheme || 'neutral'
})

const computedIconBg = computed(() => props.iconBg || colorMap[props.colorTheme || 'neutral'].bg)
const computedIconColor = computed(
  () => props.iconColor || colorMap[props.colorTheme || 'neutral'].color,
)

const computedValueColor = computed(() => {
  if (props.valueColor) return props.valueColor
  if (props.alert) return colorMap.red.color
  return undefined
})

const formattedValue = computed(() => {
  if (props.value === undefined || props.value === null || props.value === '-') return '-'
  const num = typeof props.value === 'string' ? parseFloat(props.value) : props.value
  if (isNaN(num)) return String(props.value)

  switch (props.formatValue) {
    case 'percent':
      return num.toFixed(1)
    case 'minutes':
      return Math.round(num).toString()
    case 'currency':
      return num.toLocaleString('zh-CN', {
        style: 'currency',
        currency: 'CNY',
        minimumFractionDigits: 0,
        maximumFractionDigits: 0,
      })
    case 'raw':
      return String(props.value)
    default:
      return num >= 1000 ? num.toLocaleString('zh-CN') : num.toString()
  }
})

const trendDirection = computed(() => {
  if (props.trend === undefined || props.trend === null) return ''
  return props.trend > 0 ? 'trend-up' : props.trend < 0 ? 'trend-down' : 'trend-flat'
})

const trendArrow = computed(() => {
  if (props.trend === undefined || props.trend === null) return ''
  return props.trend > 0 ? '↑' : props.trend < 0 ? '↓' : '→'
})

const formattedTrend = computed(() => {
  if (props.trend === undefined || props.trend === null) return ''
  const abs = Math.abs(props.trend)
  const suffix = props.trendUnit || ''
  if (props.formatValue === 'percent') return `${abs.toFixed(1)}%`
  if (abs >= 1000) return `${abs.toLocaleString('zh-CN')}${suffix}`
  return `${abs}${suffix}`
})

function handleClick() {
  if (!props.clickable || props.loading) return
  emit('click')
}
</script>

<style scoped lang="less">
.metric-card {
  position: relative;
  width: 100%;
  padding: 20px;
  overflow: hidden;
  text-align: left;
  font-family: inherit;
  color: inherit;
  background: var(--fsd-gradient-card);
  border: 1px solid var(--fsd-border);
  border-radius: var(--fsd-radius-lg);
  box-shadow: var(--fsd-shadow-card);
  transition:
    border-color var(--fsd-transition-base),
    box-shadow var(--fsd-transition-base),
    transform var(--fsd-transition-base);

  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 2px;
    background: var(--fsd-gradient-accent);
    opacity: 0.55;
    transition: opacity var(--fsd-transition-base);
  }

  &--clickable {
    cursor: pointer;

    &:hover:not(:disabled) {
      transform: translateY(-2px);
      border-color: var(--fsd-accent-border);
      box-shadow: var(--fsd-shadow-glow);

      &::before {
        opacity: 1;
      }
    }

    &:active:not(:disabled) {
      transform: translateY(0) scale(0.995);
      background: var(--fsd-surface-hover);
    }

    &:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    &:focus-visible {
      outline: 2px solid var(--fsd-accent-strong);
      outline-offset: 2px;
    }
  }

  &--alert {
    border-color: rgba(251, 113, 133, 0.4);

    &::before {
      background: linear-gradient(90deg, #fb7185, #f43f5e);
      opacity: 1;
    }
  }

  &--loading {
    pointer-events: none;
  }
}

/* ── Variant: stat ───────────────────────────────────── */
.metric-card--stat {
  display: flex;
  flex-direction: column;
  min-height: 154px;

  .metric-value {
    font-family: var(--fsd-font-display);
    font-size: 34px;
    font-weight: 800;
    letter-spacing: -0.04em;
    line-height: 1;
    font-variant-numeric: tabular-nums;
  }
}

.metric-icon {
  width: 46px;
  height: 46px;
  border-radius: 13px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  margin-bottom: 16px;
  flex-shrink: 0;
  box-shadow: 0 0 0 1px rgba(126, 166, 255, 0.12) inset;
}

.metric-action {
  margin-top: auto;
  padding-top: 14px;
  font-size: 12px;
  font-weight: 500;
  color: var(--fsd-text-tertiary);
  display: flex;
  align-items: center;
  gap: 4px;
  transition:
    color var(--fsd-transition-fast),
    gap var(--fsd-transition-fast);

  .metric-card--clickable:hover & {
    color: var(--fsd-accent-strong);
    gap: 8px;
  }
}

/* ── Variant: compact ────────────────────────────────── */
.metric-card--compact {
  padding: 16px 18px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  border-radius: var(--fsd-radius-md);

  .metric-value {
    font-family: var(--fsd-font-display);
    font-size: 26px;
    font-weight: 700;
    letter-spacing: -0.03em;
    line-height: 1.15;
    font-variant-numeric: tabular-nums;
  }
}

/* ── Variant: detail ─────────────────────────────────── */
.metric-card--detail {
  padding: 18px 20px;

  .metric-value {
    font-family: var(--fsd-font-display);
    font-size: 30px;
    font-weight: 700;
    letter-spacing: -0.03em;
    line-height: 1.15;
    margin-top: 4px;
    font-variant-numeric: tabular-nums;
  }
}

.metric-detail {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-top: 12px;
  border-top: 1px solid var(--fsd-border-split);
}

/* ── Shared ──────────────────────────────────────────── */
.metric-body {
  position: relative;
  z-index: 0;
}

.metric-label {
  font-size: 13px;
  color: var(--fsd-text-secondary);
  margin-bottom: 8px;
  font-weight: 500;
  letter-spacing: 0.01em;
}

.metric-value-row {
  display: flex;
  align-items: baseline;
  gap: 10px;
  flex-wrap: wrap;
}

.metric-unit {
  font-size: 0.48em;
  font-weight: 500;
  opacity: 0.72;
  margin-left: 3px;
}

/* ── Trend ───────────────────────────────────────────── */
.metric-trend {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 2px 7px;
  border-radius: var(--fsd-radius-full);
  font-size: 12px;
  font-weight: 600;
  font-family: var(--fsd-font-mono);

  &.trend-up {
    color: var(--fsd-success);
    background: var(--fsd-success-bg);
  }
  &.trend-down {
    color: var(--fsd-error);
    background: var(--fsd-error-bg);
  }
  &.trend-flat {
    color: var(--fsd-text-tertiary);
    background: var(--fsd-neutral-bg);
  }
}

.trend-arrow {
  font-size: 12px;
}

/* ── Skeleton ────────────────────────────────────────── */
.metric-card-skeleton {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.skel-icon,
.skel-label,
.skel-value,
.skel-action {
  background: linear-gradient(
    90deg,
    rgba(126, 166, 255, 0.06) 25%,
    rgba(126, 166, 255, 0.14) 37%,
    rgba(126, 166, 255, 0.06) 63%
  );
  background-size: 300% 100%;
  animation: fsd-shimmer 1.6s linear infinite;
}

.skel-icon {
  width: 46px;
  height: 46px;
  border-radius: 13px;
}

.skel-label {
  height: 14px;
  width: 60%;
  border-radius: 4px;
}

.skel-value {
  height: 36px;
  width: 45%;
  border-radius: 8px;
}

.skel-action {
  height: 12px;
  width: 35%;
  margin-top: 12px;
  border-radius: 4px;
}
</style>
