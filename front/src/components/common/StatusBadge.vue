<template>
  <span class="fsd-status" :class="[`fsd-status--${semantic}`, sizeClass]">
    <span v-if="showDot" class="fsd-status-dot"></span>
    <span class="fsd-status-label">{{ label }}</span>
  </span>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import {
  enumLabel,
  orderStatusMap,
  taskStatusMap,
  onlineStatusMap,
  dispatchStatusMap,
  exceptionStatusMap,
  slotStatusMap,
  infraActiveMap,
  ticketStatusMap,
  alertStatusMap,
  healthStatusMap,
  configCheckMap,
  userStatusMap,
  executionStatusMap,
  vehicleHealthMap,
  statusColorToSemantic,
} from '@/constants/statusMap'

const props = withDefaults(
  defineProps<{
    status: string
    type?:
      | 'order'
      | 'task'
      | 'online'
      | 'dispatch'
      | 'exception'
      | 'slot'
      | 'infra'
      | 'ticket'
      | 'alert'
      | 'health'
      | 'config'
      | 'user'
      | 'execution'
      | 'vehicleHealth'
    size?: 'sm' | 'md'
    showDot?: boolean
  }>(),
  {
    type: 'order',
    size: 'md',
    showDot: true,
  },
)

const statusMaps: Record<string, Record<string, { label: string; color: string }>> = {
  order: orderStatusMap,
  task: taskStatusMap,
  online: onlineStatusMap,
  dispatch: dispatchStatusMap,
  exception: exceptionStatusMap,
  slot: slotStatusMap,
  infra: infraActiveMap,
  ticket: ticketStatusMap,
  alert: alertStatusMap,
  health: healthStatusMap,
  config: configCheckMap,
  user: userStatusMap,
  execution: executionStatusMap,
  vehicleHealth: vehicleHealthMap,
}

const config = computed(() => {
  const map = statusMaps[props.type]
  // 未登记的枚举不再原样印英文（§6.4）：中文领头、原值留在括号里给对接方查日志。
  return { label: enumLabel(map, props.status), color: map?.[props.status]?.color ?? 'default' }
})

const label = computed(() => config.value.label)

const semantic = computed(() => statusColorToSemantic(config.value.color))

const sizeClass = computed(() => `fsd-status--${props.size}`)
</script>

<style scoped lang="less">
.fsd-status {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 1px 9px 1px 8px;
  border: 1px solid transparent;
  border-radius: var(--fsd-radius-full);
  font-family: var(--fsd-font-sans);
  font-weight: 600;
  line-height: 20px;
  white-space: nowrap;
}

.fsd-status--sm {
  font-size: 11px;
  padding: 0 8px 0 7px;
  line-height: 19px;
}

.fsd-status--md {
  font-size: 12px;
}

.fsd-status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex-shrink: 0;
  box-shadow: 0 0 0 3px currentColor;
  opacity: 0.92;
}

.fsd-status--critical {
  color: var(--fsd-error);
  background: var(--fsd-error-bg);
  border-color: rgba(251, 113, 133, 0.3);

  .fsd-status-dot {
    background: var(--fsd-error);
    box-shadow: 0 0 8px rgba(251, 113, 133, 0.55);
  }
  .fsd-status-label {
    color: var(--fsd-error);
  }
}

.fsd-status--warning {
  color: var(--fsd-warning);
  background: var(--fsd-warning-bg);
  border-color: rgba(251, 191, 36, 0.3);

  .fsd-status-dot {
    background: var(--fsd-warning);
    box-shadow: 0 0 8px rgba(251, 191, 36, 0.5);
  }
  .fsd-status-label {
    color: var(--fsd-warning);
  }
}

.fsd-status--active {
  color: var(--fsd-accent-strong);
  background: var(--fsd-accent-selected);
  border-color: var(--fsd-accent-border);

  .fsd-status-dot {
    background: var(--fsd-cyan);
    box-shadow: 0 0 8px rgba(56, 225, 232, 0.7);
  }
  .fsd-status-label {
    color: var(--fsd-accent-strong);
  }
}

.fsd-status--normal {
  color: var(--fsd-success);
  background: var(--fsd-success-bg);
  border-color: rgba(52, 211, 153, 0.3);

  .fsd-status-dot {
    background: var(--fsd-success);
    box-shadow: 0 0 8px rgba(52, 211, 153, 0.55);
  }
  .fsd-status-label {
    color: var(--fsd-success);
  }
}

.fsd-status--muted {
  color: var(--fsd-text-tertiary);
  background: var(--fsd-neutral-bg);
  border-color: var(--fsd-border);

  .fsd-status-dot {
    background: var(--fsd-text-muted);
    box-shadow: none;
  }
  .fsd-status-label {
    color: var(--fsd-text-tertiary);
  }
}
</style>
