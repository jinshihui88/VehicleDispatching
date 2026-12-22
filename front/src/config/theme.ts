/**
 * VehicleDispatching Design System - Ant Design Vue Theme Tokens
 *
 * CSS 视觉源：src/styles/tokens.css
 * TypeScript 同步源：src/config/tokens.ts
 * 设计语言：Aurora Command · 极光指挥中枢
 * 控制参数：DESIGN_VARIANCE 6 / MOTION_INTENSITY 4 / VISUAL_DENSITY 7
 * 极光蓝承担主操作与选中态，实时青仅用于遥测/在线/实时连接。
 */

import { theme } from 'ant-design-vue'
import {
  bg,
  text,
  border,
  accent,
  semantic,
  shadow,
  ease,
  controlHeight,
  fontFamily,
  fontWeight,
  radius,
  lineHeight,
  space,
  fontSize,
  guardPalette,
} from '@/config/tokens'

const { darkAlgorithm } = theme

// ── Theme Token Configuration ──────────────────────────────
export const themeConfig = {
  algorithm: darkAlgorithm,

  token: {
    // ── Brand (from tokens.ts accent) ────────────────────
    colorPrimary: accent.primary,
    colorPrimaryHover: accent.strong,
    colorPrimaryActive: accent.deep,
    colorPrimaryBg: accent.selected,
    colorPrimaryBgHover: accent.selected,
    colorPrimaryBorder: accent.selectedBorder,
    colorPrimaryText: accent.primary,
    colorPrimaryTextHover: accent.strong,
    colorPrimaryTextActive: accent.muted,

    // ── Semantic (from tokens.ts semantic) ───────────────
    colorSuccess: semantic.success,
    colorWarning: semantic.warning,
    colorError: semantic.error,
    colorInfo: semantic.info,

    // ── Background (from tokens.ts bg) ───────────────────
    colorBgBase: bg.base,
    colorBgContainer: bg.base,
    colorBgElevated: bg.elevated,
    colorBgLayout: bg.deep,
    colorBgSpotlight: bg.spotlight,
    colorBgMask: 'rgba(3, 7, 18, 0.72)',

    // ── Text (from tokens.ts text) ───────────────────────
    colorTextBase: text.primary,
    colorText: text.primary,
    colorTextSecondary: text.secondary,
    colorTextTertiary: text.tertiary,
    colorTextQuaternary: 'rgba(163, 180, 212, 0.5)',

    // ── Border (from tokens.ts border) ───────────────────
    colorBorder: border.base,
    colorBorderSecondary: border.split,
    colorSplit: border.split,

    // ── Typography (from tokens.ts) ──────────────────────
    fontFamily: fontFamily.sans,
    fontFamilyCode: fontFamily.mono,
    fontSize: 14,
    fontSizeSM: 12,
    fontSizeLG: 16,
    fontSizeXL: 22,
    fontSizeHeading1: 28,
    fontSizeHeading2: 22,
    fontSizeHeading3: 18,
    fontSizeHeading4: 16,
    fontSizeHeading5: 14,
    lineHeight: parseFloat(lineHeight.normal),
    fontWeightStrong: fontWeight.semibold,

    // ── Border Radius (from tokens.ts radius) ────────────
    borderRadius: parseInt(radius.md),
    borderRadiusSM: parseInt(radius.sm),
    borderRadiusLG: parseInt(radius.lg),
    borderRadiusXS: parseInt(radius.xs),
    borderRadiusOuter: parseInt(radius.md),

    // ── Spacing / Padding (from tokens.ts space) ─────────
    paddingXS: parseInt(space['1']),
    paddingSM: parseInt(space['2']),
    padding: parseInt(space['3']),
    paddingMD: parseInt(space['4']),
    paddingLG: parseInt(space['6']),
    paddingXL: parseInt(space['8']),
    marginXS: parseInt(space['1']),
    marginSM: parseInt(space['2']),
    margin: parseInt(space['3']),
    marginMD: parseInt(space['4']),
    marginLG: parseInt(space['6']),
    marginXL: parseInt(space['8']),

    // ── Motion (from tokens.ts ease/duration) ────────────
    motionUnit: 0.1,
    motionBase: 0,
    motionEaseOut: ease.out,
    motionEaseIn: ease.in,
    motionEaseInOut: ease.inOut,

    // ── Size (from tokens.ts controlHeight) ──────────────
    controlHeight: parseInt(controlHeight.md),
    controlHeightSM: parseInt(controlHeight.sm),
    controlHeightLG: parseInt(controlHeight.lg),
    controlHeightXS: 24,

    // ── Interactive ──────────────────────────────────────
    wireframe: false,
    lineWidth: 1,
    lineWidthBold: 2,
    controlOutline: accent.selected,
    controlOutlineWidth: 2,
    colorLink: accent.primary,
    colorLinkHover: accent.strong,
    colorLinkActive: accent.muted,
  },

  // ── Component-Specific Tokens ────────────────────────────
  components: {
    Button: {
      colorPrimary: accent.action,
      colorPrimaryHover: accent.actionHover,
      colorPrimaryActive: accent.actionActive,
      primaryColor: text.onAction,
      primaryShadow: '0 8px 22px -8px rgba(47, 111, 235, 0.55)',
      fontWeight: fontWeight.semibold,
      defaultBg: bg.elevated,
      defaultBorderColor: border.base,
      defaultColor: text.primary,
      defaultHoverBorderColor: border.active,
      defaultHoverColor: text.primary,
      defaultHoverBg: bg.hover,
      borderRadius: parseInt(radius.sm),
      borderRadiusSM: parseInt(radius.sm),
      borderRadiusLG: parseInt(radius.sm),
      paddingInline: 20,
      paddingInlineSM: 14,
      paddingInlineLG: 24,
      contentFontSize: parseInt(fontSize.sm),
      contentFontSizeSM: parseInt(fontSize.xs),
      contentFontSizeLG: parseInt(fontSize.base),
      controlHeight: parseInt(controlHeight.md),
      controlHeightSM: parseInt(controlHeight.sm),
      controlHeightLG: parseInt(controlHeight.lg),
    },

    Table: {
      headerBg: bg.elevated,
      headerColor: text.secondary,
      headerSplitColor: border.base,
      rowHoverBg: bg.hover,
      rowSelectedBg: accent.selected,
      rowExpandedBg: bg.elevated,
      borderColor: border.base,
      cellPaddingBlock: 14,
      cellPaddingInline: 12,
      cellPaddingBlockMD: 10,
      cellPaddingInlineMD: 10,
      cellPaddingBlockSM: 8,
      cellPaddingInlineSM: 10,
      fontSize: 13,
      headerFontSizeSM: 12,
      footerBg: bg.base,
    },

    Card: {
      colorBgContainer: bg.elevated,
      colorBorderSecondary: border.base,
      borderRadius: parseInt(radius.lg),
      borderRadiusLG: parseInt(radius.lg),
      padding: 20,
      paddingLG: 24,
      boxShadow: shadow.card,
      boxShadowTertiary: shadow.card,
      headerBg: 'transparent',
      headerFontSize: parseInt(fontSize.lg),
    },

    Menu: {
      darkItemBg: bg.base,
      darkSubMenuItemBg: bg.base,
      darkItemColor: text.secondary,
      darkItemHoverColor: text.primary,
      darkItemHoverBg: bg.hover,
      darkItemSelectedBg: accent.selected,
      darkItemSelectedColor: accent.primary,
      darkGroupTitleColor: text.tertiary,
      darkItemBorderRadius: parseInt(radius.sm),
      itemMarginInline: 8,
      itemMarginBlock: 2,
      itemHeight: 44,
    },

    Input: {
      colorBgContainer: bg.elevated,
      colorBorder: border.base,
      colorText: text.primary,
      colorTextPlaceholder: text.tertiary,
      hoverBorderColor: accent.primary,
      activeBorderColor: accent.primary,
      activeShadow: shadow.focus,
      borderRadius: parseInt(radius.sm),
      borderRadiusSM: parseInt(radius.sm),
      borderRadiusLG: parseInt(radius.sm),
      controlHeight: parseInt(controlHeight.md),
      controlHeightSM: parseInt(controlHeight.sm),
      controlHeightLG: parseInt(controlHeight.lg),
      paddingBlock: 8,
      paddingInline: 12,
    },

    Select: {
      colorBgContainer: bg.elevated,
      colorBorder: border.base,
      hoverBorderColor: accent.primary,
      activeOutlineColor: accent.selected,
      optionSelectedBg: accent.selected,
      optionSelectedColor: accent.strong,
      borderRadius: parseInt(radius.sm),
      controlHeight: parseInt(controlHeight.md),
      selectorBg: bg.elevated,
    },

    Tag: {
      defaultBg: bg.elevated,
      defaultColor: text.secondary,
      borderRadiusSM: parseInt(radius.sm),
      fontSizeSM: 12,
    },

    Modal: {
      colorBgElevated: bg.elevated,
      colorBorder: border.base,
      borderRadiusLG: parseInt(radius.xl),
      headerBg: 'transparent',
      contentBg: bg.elevated,
      titleColor: text.heading,
      titleFontSize: 18,
      boxShadow: shadow.elevated,
    },

    Drawer: {
      colorBgElevated: bg.elevated,
      colorBorder: border.base,
      borderRadiusLG: parseInt(radius.xl),
    },

    Breadcrumb: {
      colorText: text.tertiary,
      lastItemColor: text.primary,
      linkColor: text.secondary,
      linkHoverColor: accent.primary,
      separatorColor: text.tertiary,
    },

    Pagination: {
      colorBgContainer: bg.elevated,
      colorPrimary: accent.primary,
      itemActiveBg: accent.selected,
      itemSize: 32,
    },

    Badge: {
      colorSuccess: semantic.success,
      colorError: semantic.error,
      colorWarning: semantic.warning,
      colorProcessing: accent.primary,
      statusSize: 8,
    },

    Tooltip: {
      colorBgSpotlight: bg.elevated,
      colorTextLightSolid: text.primary,
      borderRadius: parseInt(radius.sm),
    },

    Progress: {
      defaultColor: accent.primary,
      remainingColor: bg.active,
      circleTextColor: text.primary,
    },

    Tabs: {
      colorText: text.secondary,
      itemActiveColor: accent.primary,
      itemHoverColor: text.primary,
      inkBarColor: accent.primary,
      horizontalItemGutter: 32,
    },

    Notification: {
      colorBgElevated: bg.elevated,
      colorText: text.primary,
      colorTextHeading: text.heading,
      borderRadiusLG: parseInt(radius.lg),
    },

    Layout: {
      bodyBg: bg.deep,
      headerBg: bg.base,
      siderBg: bg.base,
      triggerBg: bg.elevated,
      triggerColor: text.secondary,
    },
  },
}

/**
 * Guard Mode — 低对比度值守模式
 * 适合长时间监控场景，减少视觉疲劳
 */
export const guardModeTokens = {
  token: {
    colorPrimary: guardPalette.accent,
    colorSuccess: guardPalette.success,
    colorWarning: guardPalette.warning,
    colorError: guardPalette.error,
    colorInfo: guardPalette.info,
  },
}
