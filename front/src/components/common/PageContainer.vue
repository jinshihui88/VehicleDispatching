<template>
  <section class="page-container" :aria-labelledby="titleId">
    <header class="page-header">
      <div class="page-title-area">
        <h1 :id="titleId" class="page-title">{{ title }}</h1>
        <p v-if="subtitle" class="page-subtitle">{{ subtitle }}</p>
      </div>
      <div v-if="$slots.actions" class="page-actions">
        <slot name="actions" />
      </div>
    </header>
    <div class="page-body">
      <slot />
    </div>
  </section>
</template>

<script setup lang="ts">
import { useId } from 'vue'

withDefaults(
  defineProps<{
    title: string
    subtitle?: string
  }>(),
  {
    subtitle: '',
  },
)

const titleId = `page-title-${useId()}`
</script>

<style scoped lang="less">
@mobile-break: 767px;

.page-container {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: var(--fsd-space-5);
}

.page-header {
  position: relative;
  display: flex;
  min-width: 0;
  align-items: flex-end;
  justify-content: space-between;
  gap: var(--fsd-space-5);
  padding-bottom: var(--fsd-space-4);
  border-bottom: 1px solid var(--fsd-border-split);

  &::after {
    content: '';
    position: absolute;
    left: 0;
    bottom: -1px;
    width: 72px;
    height: 2px;
    border-radius: 2px;
    background: var(--fsd-gradient-accent);
    box-shadow: 0 0 14px rgba(77, 141, 255, 0.6);
  }
}

.page-title-area {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: 6px;
  padding-left: 16px;
  position: relative;

  &::before {
    content: '';
    position: absolute;
    left: 0;
    top: 3px;
    bottom: 4px;
    width: 4px;
    border-radius: 4px;
    background: var(--fsd-gradient-accent);
    box-shadow: 0 0 16px rgba(77, 141, 255, 0.55);
  }
}

.page-title {
  margin: 0;
  color: var(--fsd-text-heading);
  font-family: var(--fsd-font-display);
  font-size: var(--fsd-text-xl);
  font-weight: 700;
  line-height: var(--fsd-leading-tight);
  letter-spacing: var(--fsd-tracking-tighter);
}

.page-subtitle {
  margin: 0;
  color: var(--fsd-text-tertiary);
  font-size: var(--fsd-text-sm);
  line-height: var(--fsd-leading-normal);
}

.page-actions {
  display: flex;
  min-width: 0;
  flex: 0 0 auto;
  align-items: center;
  justify-content: flex-end;
  gap: var(--fsd-space-2);
}

.page-body {
  display: flex;
  min-width: 0;
  flex-direction: column;
  gap: var(--fsd-space-4);
}

@media (max-width: @mobile-break) {
  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--fsd-space-3);
  }

  .page-title {
    font-size: 20px;
  }

  .page-actions {
    width: 100%;
    max-width: 100%;
    justify-content: flex-end;
    overflow-x: auto;
    overscroll-behavior-inline: contain;
    scrollbar-width: thin;
  }

  .page-actions :deep(> *) {
    flex: 0 0 auto;
  }
}
</style>
