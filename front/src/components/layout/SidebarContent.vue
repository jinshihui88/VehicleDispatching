<template>
  <div class="sidebar" :class="{ 'sidebar--collapsed': collapsed }">
    <!-- ════ Logo ════ -->
    <div class="sidebar-logo" :class="{ 'sidebar-logo--collapsed': collapsed }">
      <div class="sidebar-logo__icon">
        <VehicleDispatchingLogo :size="34" />
      </div>
      <Transition name="sidebar-fade">
        <div v-if="!collapsed" class="sidebar-logo__text">
          <span class="sidebar-logo__title">VehicleDispatching</span>
          <span class="sidebar-logo__sub">无人车调度平台</span>
        </div>
      </Transition>
    </div>

    <!-- ════ Navigation ════ -->
    <nav v-if="visibleNavItems.length > 0" class="sidebar-nav">
      <template v-for="item in visibleNavItems" :key="item.key">
        <!-- ── Leaf Item (no children: 调度工作台 / 数字孪生) ── -->
        <button
          v-if="!hasChildren(item)"
          class="nav-item nav-item--leaf"
          :class="{ 'nav-item--active': selectedKeys[0] === item.key }"
          @click="handleNavClick(item.key, item.path)"
        >
          <span class="nav-item__icon">
            <NavMenuBadgeIcon
              v-if="item.badge"
              :badge="item.badge"
              :workbench-badge-count="workbenchBadgeCount"
              :exception-badge-count="exceptionBadgeCount"
            >
              <NavMenuIcon :icon="item.icon" />
            </NavMenuBadgeIcon>
            <NavMenuIcon v-else :icon="item.icon" />
          </span>
          <Transition name="sidebar-fade">
            <span v-if="!collapsed" class="nav-item__label">{{ item.label }}</span>
          </Transition>
          <span v-if="selectedKeys[0] === item.key" class="nav-item__accent" />

          <!-- Collapsed tooltip -->
          <span v-if="collapsed" class="nav-item__tooltip">{{ item.label }}</span>
        </button>

        <!-- ── Group Item (has children) ── -->
        <template v-else>
          <!-- Expanded: group header + items -->
          <template v-if="!collapsed">
            <button
              class="nav-group-header"
              :aria-expanded="expandedGroups.has(item.key)"
              @click="toggleGroup(item.key)"
            >
              <span class="nav-group-header__icon">
                <NavMenuIcon :icon="item.icon" />
              </span>
              <span class="nav-group-header__label">{{ item.label }}</span>
              <span
                class="nav-group-header__arrow"
                :class="{ 'is-open': expandedGroups.has(item.key) }"
              >
                <CaretDownOutlined />
              </span>
            </button>

            <Transition name="sidebar-slide">
              <div v-show="expandedGroups.has(item.key)" class="nav-group-items">
                <template v-for="child in item.children" :key="child.key">
                  <!-- L3 分组（如 配置 → 基础设施 / 运营策略 / 系统管理）：点击展开三级叶子 -->
                  <template v-if="hasChildren(child)">
                    <button
                      class="nav-subgroup-header"
                      :class="{ 'nav-subgroup-header--active': isGroupActive(child) }"
                      :aria-expanded="expandedSubGroups.has(child.key)"
                      @click="toggleSubGroup(child.key)"
                    >
                      <span class="nav-item__label nav-item__label--child">{{ child.label }}</span>
                      <span
                        class="nav-subgroup-arrow"
                        :class="{ 'is-open': expandedSubGroups.has(child.key) }"
                      >
                        <CaretDownOutlined />
                      </span>
                    </button>
                    <Transition name="sidebar-slide">
                      <div v-show="expandedSubGroups.has(child.key)" class="nav-subgroup-items">
                        <button
                          v-for="leaf in child.children || []"
                          :key="leaf.key"
                          class="nav-item nav-item--leaf"
                          :class="{ 'nav-item--active': selectedKeys[0] === leaf.key }"
                          @click="handleNavClick(leaf.key, leaf.path)"
                        >
                          <span class="nav-item__label nav-item__label--grandchild">{{
                            leaf.label
                          }}</span>
                          <NavMenuBadgeIcon
                            v-if="leaf.badge"
                            :badge="leaf.badge"
                            :workbench-badge-count="workbenchBadgeCount"
                            :exception-badge-count="exceptionBadgeCount"
                          />
                          <span v-if="selectedKeys[0] === leaf.key" class="nav-item__accent" />
                        </button>
                      </div>
                    </Transition>
                  </template>

                  <!-- L2 叶子 -->
                  <button
                    v-else
                    class="nav-item"
                    :class="{ 'nav-item--active': selectedKeys[0] === child.key }"
                    @click="handleNavClick(child.key, child.path)"
                  >
                    <span class="nav-item__label nav-item__label--child">{{ child.label }}</span>
                    <NavMenuBadgeIcon
                      v-if="child.badge"
                      :badge="child.badge"
                      :workbench-badge-count="workbenchBadgeCount"
                      :exception-badge-count="exceptionBadgeCount"
                    />
                    <span v-if="selectedKeys[0] === child.key" class="nav-item__accent" />
                  </button>
                </template>
              </div>
            </Transition>
          </template>

          <!-- Collapsed: icon button with popup -->
          <div
            v-else
            class="nav-collapsed-group"
            @mouseenter="openPopup(item.key)"
            @mouseleave="startPopupClose()"
          >
            <button
              class="nav-item nav-item--leaf"
              :class="{ 'nav-item--active': isGroupActive(item) }"
            >
              <span class="nav-item__icon">
                <NavMenuIcon :icon="item.icon" />
              </span>
            </button>

            <!-- Popup panel -->
            <Transition name="popup">
              <div
                v-if="activePopup === item.key"
                class="nav-popup"
                @mouseenter="cancelPopupClose()"
                @mouseleave="startPopupClose()"
              >
                <div class="nav-popup__title">{{ item.label }}</div>
                <div class="nav-popup__items">
                  <template v-for="child in item.children" :key="child.key">
                    <template v-if="hasChildren(child)">
                      <div class="nav-popup__group-title">{{ child.label }}</div>
                      <button
                        v-for="leaf in child.children || []"
                        :key="leaf.key"
                        class="nav-popup__item"
                        :class="{ 'nav-popup__item--active': selectedKeys[0] === leaf.key }"
                        @click="
                          () => {
                            handleNavClick(leaf.key, leaf.path)
                            closePopup()
                          }
                        "
                      >
                        <span class="nav-popup__label">{{ leaf.label }}</span>
                        <NavMenuBadgeIcon
                          v-if="leaf.badge"
                          :badge="leaf.badge"
                          :workbench-badge-count="workbenchBadgeCount"
                          :exception-badge-count="exceptionBadgeCount"
                        />
                      </button>
                    </template>
                    <button
                      v-else
                      class="nav-popup__item"
                      :class="{ 'nav-popup__item--active': selectedKeys[0] === child.key }"
                      @click="
                        () => {
                          handleNavClick(child.key, child.path)
                          closePopup()
                        }
                      "
                    >
                      <span class="nav-popup__label">{{ child.label }}</span>
                      <NavMenuBadgeIcon
                        v-if="child.badge"
                        :badge="child.badge"
                        :workbench-badge-count="workbenchBadgeCount"
                        :exception-badge-count="exceptionBadgeCount"
                      />
                    </button>
                  </template>
                </div>
              </div>
            </Transition>
          </div>
        </template>
      </template>
    </nav>

    <!-- ════ Footer ════ -->
    <div class="sidebar-footer">
      <span class="sidebar-footer__dot" :class="{ online: realtimeConnected }" />
      <Transition name="sidebar-fade">
        <span v-if="!collapsed" class="sidebar-footer__text">
          {{ realtimeConnected ? '实时连接正常' : '连接断开' }}
        </span>
      </Transition>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { CaretDownOutlined } from '@ant-design/icons-vue'
import NavMenuIcon from '@/components/layout/NavMenuIcon.vue'
import NavMenuBadgeIcon from '@/components/layout/NavMenuBadgeIcon.vue'
import VehicleDispatchingLogo from '@/components/brand/VehicleDispatchingLogo.vue'
import { useWorkbenchStore } from '@/stores/workbench'
import { useAuthStore } from '@/stores/auth'
import { useRealtimeStore } from '@/stores/realtime'
import {
  NAV_PARENT_KEY_MAP,
  NAV_PATH_MAP,
  NAVIGATION_TREE,
  filterNavByRole,
  resolveMenuKeyFromPath,
} from '@/config/navigation'
import type { NavItem } from '@/config/navigation'

// ── Props & Emits ─────────────────────────────────────────
defineProps<{
  collapsed: boolean
}>()

const emit = defineEmits<{
  navigate: []
}>()

// ── Stores ────────────────────────────────────────────────
const router = useRouter()
const authStore = useAuthStore()
const workbenchStore = useWorkbenchStore()
const realtimeStore = useRealtimeStore()

// ── Navigation State ──────────────────────────────────────
const visibleNavItems = computed(() => filterNavByRole(NAVIGATION_TREE, authStore.user?.role))
const selectedKeys = ref<string[]>(['workbench'])
const expandedGroups = ref<Set<string>>(new Set())
/** 三级分组（如 配置 → 基础设施）展开状态 */
const expandedSubGroups = ref<Set<string>>(new Set())
const activePopup = ref<string | null>(null)
let popupTimer: ReturnType<typeof setTimeout> | null = null

const workbenchBadgeCount = computed(
  () =>
    workbenchStore.pendingCount +
    workbenchStore.manualPendingCount +
    workbenchStore.openExceptionCount,
)
const exceptionBadgeCount = computed(() => workbenchStore.openExceptionCount)
const realtimeConnected = computed(() => realtimeStore.connected)

// ── Helpers ───────────────────────────────────────────────
function hasChildren(item: NavItem): boolean {
  return (item.children?.length ?? 0) > 0
}

/** 节点自身或其任意后代是否为当前选中项 */
function containsKey(node: NavItem, key: string | undefined): boolean {
  if (!key) return false
  if (node.key === key) return true
  return (node.children || []).some((child) => containsKey(child, key))
}

function isGroupActive(item: NavItem): boolean {
  return containsKey(item, selectedKeys.value[0])
}

// ── Group Expand/Collapse ─────────────────────────────────
function toggleGroup(key: string) {
  const next = new Set(expandedGroups.value)
  if (next.has(key)) {
    next.delete(key)
  } else {
    next.add(key)
  }
  expandedGroups.value = next
}

function toggleSubGroup(key: string) {
  const next = new Set(expandedSubGroups.value)
  if (next.has(key)) {
    next.delete(key)
  } else {
    next.add(key)
  }
  expandedSubGroups.value = next
}

// ── Navigation ────────────────────────────────────────────
function handleNavClick(key: string, path?: string) {
  const resolved = path ?? NAV_PATH_MAP[key]
  if (resolved) {
    router.push(resolved)
    emit('navigate')
  }
}

// ── Collapsed Popup ───────────────────────────────────────
function openPopup(key: string) {
  cancelPopupClose()
  activePopup.value = key
}

function startPopupClose() {
  popupTimer = setTimeout(() => {
    activePopup.value = null
  }, 150)
}

function cancelPopupClose() {
  if (popupTimer) {
    clearTimeout(popupTimer)
    popupTimer = null
  }
}

function closePopup() {
  activePopup.value = null
}

// ── Route sync ────────────────────────────────────────────
watch(
  () => router.currentRoute.value.path,
  (path) => {
    const menuKey = resolveMenuKeyFromPath(path)
    if (!menuKey) return
    selectedKeys.value = [menuKey]

    const parentKey = NAV_PARENT_KEY_MAP[menuKey]
    if (!parentKey) return
    // 三级叶子：parentKey 是 L3 分组，再往上才是 L1 分组（配置 → 基础设施 → 园区管理）
    const grandKey = NAV_PARENT_KEY_MAP[parentKey]
    if (grandKey) {
      if (!expandedSubGroups.value.has(parentKey)) {
        expandedSubGroups.value = new Set([...expandedSubGroups.value, parentKey])
      }
      if (!expandedGroups.value.has(grandKey)) {
        expandedGroups.value = new Set([...expandedGroups.value, grandKey])
      }
    } else if (!expandedGroups.value.has(parentKey)) {
      expandedGroups.value = new Set([...expandedGroups.value, parentKey])
    }
  },
  { immediate: true },
)
</script>

<style scoped lang="less">
/* ═══════════════════════════════════════════════════════════
   Aurora Command Sidebar — 极光指挥中枢导航
   ═══════════════════════════════════════════════════════════ */

.sidebar {
  display: flex;
  flex-direction: column;
  height: 100%;
  position: relative;
  overflow: visible; /* allow popup overflow */
}

/* ── Logo ────────────────────────────────────────────────── */
.sidebar-logo {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  height: var(--fsd-header-height);
  padding: 0 18px;
  gap: 12px;
  border-bottom: 1px solid var(--fsd-border-split);
  overflow: hidden;
  flex-shrink: 0;

  &--collapsed {
    padding: 0;
    justify-content: center;
    gap: 0;
  }
}

.sidebar-logo__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border-radius: var(--fsd-radius-md);
  box-shadow: 0 8px 20px -8px rgba(47, 111, 235, 0.65);

  :deep(svg) {
    width: 36px;
    height: 36px;
    display: block;
    border-radius: var(--fsd-radius-md);
  }
}

.sidebar-logo__text {
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
}

.sidebar-logo__title {
  font-family: var(--fsd-font-display);
  font-size: 14px;
  font-weight: 700;
  letter-spacing: -0.01em;
  line-height: 1.25;
  color: var(--fsd-text-heading);
  white-space: nowrap;
}

.sidebar-logo__sub {
  font-size: 10px;
  color: var(--fsd-text-tertiary);
  letter-spacing: 0.14em;
  margin-top: 3px;
  white-space: nowrap;
}

/* ── Nav Container ───────────────────────────────────────── */
.sidebar-nav {
  position: relative;
  z-index: 1;
  flex: 1;
  overflow-y: auto;
  overflow-x: visible;
  padding: 12px 12px 8px;

  scrollbar-width: thin;
  scrollbar-color: rgba(126, 166, 255, 0.16) transparent;

  &::-webkit-scrollbar {
    width: 4px;
  }
  &::-webkit-scrollbar-track {
    background: transparent;
  }
  &::-webkit-scrollbar-thumb {
    background: rgba(126, 166, 255, 0.16);
    border-radius: 2px;
    &:hover {
      background: rgba(126, 166, 255, 0.3);
    }
  }
}

/* ── Group Header (Expanded) ─────────────────────────────── */
.nav-group-header {
  display: flex;
  align-items: center;
  width: 100%;
  gap: 10px;
  padding: 9px 10px;
  margin-top: 8px;
  border: none;
  border-radius: var(--fsd-radius-sm);
  background: transparent;
  color: var(--fsd-text-tertiary);
  font-family: var(--fsd-font-sans);
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.06em;
  cursor: pointer;
  user-select: none;
  text-align: left;
  transition:
    background-color var(--fsd-transition-fast),
    color var(--fsd-transition-fast);

  &:first-child {
    margin-top: 0;
  }

  &:hover {
    background: rgba(77, 141, 255, 0.08);
    color: var(--fsd-text-primary);
  }

  &:focus-visible {
    outline: 2px solid var(--fsd-accent-strong);
    outline-offset: -2px;
  }
}

.nav-group-header__icon {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  width: 20px;
  height: 20px;
  color: var(--fsd-accent);
  opacity: 0.9;

  :deep(svg) {
    color: inherit;
  }
}

.nav-group-header__label {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.nav-group-header__arrow {
  font-size: 11px;
  color: var(--fsd-text-muted);
  transition: transform var(--fsd-transition-normal) var(--fsd-ease);

  &.is-open {
    transform: rotate(180deg);
  }
}

/* ── Group Items (Expanded sub-list) ─────────────────────── */
.nav-group-items {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 2px 0 4px;
}

/* ── L3 Sub-group (配置 → 基础设施 / 运营策略 / 系统管理) ── */
.nav-subgroup-header {
  display: flex;
  align-items: center;
  width: 100%;
  gap: 8px;
  padding: 8px 10px;
  border: none;
  border-radius: var(--fsd-radius-sm);
  background: transparent;
  color: var(--fsd-text-secondary);
  font-family: var(--fsd-font-sans);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  user-select: none;
  text-align: left;
  transition:
    background-color var(--fsd-transition-base),
    color var(--fsd-transition-base);

  &:hover {
    background: rgba(77, 141, 255, 0.08);
    color: var(--fsd-text-heading);
  }

  &:focus-visible {
    outline: 2px solid var(--fsd-accent-strong);
    outline-offset: -2px;
  }

  &--active {
    color: var(--fsd-text-heading);

    .nav-item__label--child::before {
      background: var(--fsd-cyan);
      box-shadow: 0 0 8px rgba(56, 225, 232, 0.8);
    }
  }
}

.nav-subgroup-arrow {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  font-size: 10px;
  color: var(--fsd-text-muted);
  transition: transform var(--fsd-transition-normal) var(--fsd-ease);

  &.is-open {
    transform: rotate(180deg);
  }
}

.nav-subgroup-items {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 0 0 2px;
}

/* ── Nav Item (Shared) ───────────────────────────────────── */
.nav-item {
  position: relative;
  display: flex;
  align-items: center;
  width: 100%;
  gap: 12px;
  padding: 9px 10px;
  border: 1px solid transparent;
  border-radius: var(--fsd-radius-sm);
  background: transparent;
  color: var(--fsd-text-secondary);
  font-family: var(--fsd-font-sans);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  user-select: none;
  text-align: left;
  overflow: hidden;
  transition:
    background-color var(--fsd-transition-base),
    border-color var(--fsd-transition-base),
    color var(--fsd-transition-base),
    box-shadow var(--fsd-transition-base);

  &--leaf {
    padding: 10px 10px;
    margin-bottom: 2px;
  }

  &:hover {
    background: rgba(77, 141, 255, 0.08);
    color: var(--fsd-text-heading);
  }

  &--active {
    background: linear-gradient(90deg, rgba(77, 141, 255, 0.24) 0%, rgba(77, 141, 255, 0.08) 100%);
    border-color: var(--fsd-accent-border);
    color: var(--fsd-text-heading);
    box-shadow:
      0 1px 0 rgba(255, 255, 255, 0.06) inset,
      0 10px 24px -16px rgba(47, 111, 235, 0.9);

    .nav-item__label--child {
      font-weight: 600;
      color: var(--fsd-accent-strong);
    }

    &:hover {
      background: linear-gradient(90deg, rgba(77, 141, 255, 0.28) 0%, rgba(77, 141, 255, 0.1) 100%);
    }
  }

  &:active {
    background: var(--fsd-bg-active);
  }

  &:focus-visible {
    outline: 2px solid var(--fsd-accent-strong);
    outline-offset: -2px;
  }
}

.nav-item__icon {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;

  :deep(svg) {
    color: var(--fsd-text-secondary);
    transition: color var(--fsd-duration-normal) var(--fsd-ease);
  }

  .nav-item:hover & :deep(svg),
  .nav-item--active & :deep(svg) {
    color: var(--fsd-accent-strong);
  }
}

.nav-item__label {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  line-height: 1.3;

  &--child {
    font-weight: 400;
    padding-left: 14px;
    position: relative;

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 50%;
      width: 5px;
      height: 5px;
      border-radius: 50%;
      transform: translateY(-50%);
      background: var(--fsd-text-muted);
      transition:
        background-color var(--fsd-transition-base),
        box-shadow var(--fsd-transition-base);
    }
  }

  &--grandchild {
    font-size: 12.5px;
    font-weight: 400;
    padding-left: 30px;
    position: relative;

    &::before {
      content: '';
      position: absolute;
      left: 16px;
      top: 50%;
      width: 4px;
      height: 4px;
      border-radius: 50%;
      transform: translateY(-50%);
      background: var(--fsd-text-muted);
      opacity: 0.85;
      transition: background-color var(--fsd-transition-base);
    }
  }
}

.nav-item--active .nav-item__label--grandchild {
  color: var(--fsd-accent-strong);
  font-weight: 600;

  &::before {
    background: var(--fsd-cyan);
    box-shadow: 0 0 8px rgba(56, 225, 232, 0.8);
    opacity: 1;
  }
}

.nav-item--active .nav-item__label--child::before {
  background: var(--fsd-cyan);
  box-shadow: 0 0 8px rgba(56, 225, 232, 0.8);
}

/* Active accent bar */
.nav-item__accent {
  position: absolute;
  left: -1px;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 18px;
  border-radius: 0 3px 3px 0;
  background: var(--fsd-gradient-accent);
  box-shadow: 0 0 10px rgba(77, 141, 255, 0.8);
}

/* ── Collapsed Tooltip (leaf items) ──────────────────────── */
.nav-item__tooltip {
  position: absolute;
  left: calc(100% + 12px);
  top: 50%;
  transform: translateY(-50%);
  padding: 6px 12px;
  background: var(--fsd-surface-glass-strong);
  color: var(--fsd-text-primary);
  font-size: 12px;
  font-weight: 500;
  border: 1px solid var(--fsd-border-active);
  border-radius: var(--fsd-radius-sm);
  white-space: nowrap;
  pointer-events: none;
  z-index: 60;
  opacity: 0;
  transition: opacity var(--fsd-transition-base);
  box-shadow: var(--fsd-shadow-popover);

  .nav-item:hover & {
    opacity: 1;
  }
}

/* ── Collapsed Popup (group items) ───────────────────────── */
.nav-collapsed-group {
  position: relative;
  margin-bottom: 4px;
}

.nav-popup {
  position: absolute;
  left: calc(100% + 10px);
  top: 0;
  min-width: 188px;
  background: var(--fsd-surface-glass-strong);
  backdrop-filter: blur(18px) saturate(150%);
  -webkit-backdrop-filter: blur(18px) saturate(150%);
  border: 1px solid var(--fsd-border-active);
  border-radius: var(--fsd-radius-md);
  padding: 8px;
  z-index: 70;
  box-shadow: var(--fsd-shadow-popover);
  /* 配置分组含 3 个 L3 分组共 21 项，限制高度避免超出视口 */
  max-height: min(70vh, 640px);
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: rgba(126, 166, 255, 0.16) transparent;

  &::-webkit-scrollbar {
    width: 4px;
  }
  &::-webkit-scrollbar-thumb {
    background: rgba(126, 166, 255, 0.16);
    border-radius: 2px;
  }
}

.nav-popup__title {
  padding: 6px 10px 8px;
  font-size: 11px;
  font-weight: 600;
  color: var(--fsd-text-tertiary);
  letter-spacing: 0.06em;
}

.nav-popup__items {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-popup__group-title {
  padding: 8px 10px 4px;
  font-size: 11px;
  font-weight: 600;
  color: var(--fsd-text-tertiary);
  letter-spacing: 0.04em;

  &:first-child {
    padding-top: 4px;
  }
}

.nav-popup__item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding: 8px 10px;
  border: none;
  border-radius: var(--fsd-radius-sm);
  background: transparent;
  color: var(--fsd-text-secondary);
  font-family: var(--fsd-font-sans);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  text-align: left;
  transition:
    background-color var(--fsd-transition-fast),
    color var(--fsd-transition-fast);

  &:hover {
    background: var(--fsd-bg-hover);
    color: var(--fsd-text-primary);
  }

  &--active {
    color: var(--fsd-accent-strong);
    background: var(--fsd-accent-selected);
  }
}

.nav-popup__label {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ── Footer ──────────────────────────────────────────────── */
.sidebar-footer {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 12px 12px;
  padding: 10px 12px;
  border: 1px solid var(--fsd-border);
  border-radius: var(--fsd-radius-md);
  background: rgba(9, 18, 36, 0.55);
  flex-shrink: 0;
  overflow: hidden;
}

.sidebar-footer__dot {
  flex-shrink: 0;
  width: 8px;
  height: 8px;
  border-radius: var(--fsd-radius-full);
  background: var(--fsd-text-tertiary);
  transition: background var(--fsd-duration-normal) var(--fsd-ease);

  &.online {
    background: var(--fsd-live);
    animation: var(--fsd-anim-pulse-glow);
  }
}

.sidebar-footer__text {
  font-size: 12px;
  color: var(--fsd-text-secondary);
  white-space: nowrap;
}

/* ── Transitions ─────────────────────────────────────────── */
.sidebar-fade-enter-active,
.sidebar-fade-leave-active {
  transition:
    opacity var(--fsd-duration-normal) var(--fsd-ease),
    max-width var(--fsd-duration-normal) var(--fsd-ease);
  overflow: hidden;
}
.sidebar-fade-enter-from,
.sidebar-fade-leave-to {
  opacity: 0;
  max-width: 0;
}

.sidebar-slide-enter-active,
.sidebar-slide-leave-active {
  transition:
    opacity var(--fsd-duration-fast) var(--fsd-ease),
    max-height var(--fsd-duration-fast) var(--fsd-ease);
  overflow: hidden;
}
.sidebar-slide-enter-from,
.sidebar-slide-leave-to {
  opacity: 0;
  max-height: 0;
}
.sidebar-slide-enter-to,
.sidebar-slide-leave-from {
  max-height: 800px;
}

.popup-enter-active,
.popup-leave-active {
  transition: opacity var(--fsd-transition-base);
}
.popup-enter-from,
.popup-leave-to {
  opacity: 0;
}

/* ── Collapsed State Overrides ───────────────────────────── */
.sidebar--collapsed {
  overflow: visible;

  .sidebar-nav {
    padding: 10px 8px;
    overflow: visible; /* allow popup to render beyond bounds */
  }

  .nav-item {
    justify-content: center;
    padding: 11px 0;
    gap: 0;

    &:hover {
      transform: none;
    }
  }

  .nav-item__accent {
    left: 50%;
    top: auto;
    bottom: 4px;
    width: 16px;
    height: 2px;
    transform: translateX(-50%);
    border-radius: 2px;
  }

  .sidebar-footer {
    justify-content: center;
    margin: 0 10px 12px;
    padding: 10px 0;
  }
}
</style>
