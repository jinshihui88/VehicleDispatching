/** VehicleDispatching 视觉标识色板（Aurora Command 极光指挥中枢：极光蓝 + 实时青） */
export const BRAND_COLORS = {
  primary: '#4D8DFF',
  primaryDark: '#2F6FEB',
  primaryLight: '#7FB0FF',
  primaryDeep: '#1D4ED8',
  onPrimary: '#FFFFFF',
  textPrimary: '#E8EEFB',
  textSecondary: '#A3B4D4',
} as const

export const BRAND_AVATAR_GRADIENTS = {
  default: `linear-gradient(135deg, ${BRAND_COLORS.primaryLight} 0%, ${BRAND_COLORS.primaryDark} 100%)`,
  admin: `linear-gradient(135deg, ${BRAND_COLORS.primaryLight} 0%, ${BRAND_COLORS.primaryDark} 100%)`,
  operator: 'linear-gradient(135deg, #34D399 0%, #0E9F6E 100%)',
  fieldOps: 'linear-gradient(135deg, #FBBF24 0%, #D97706 100%)',
  viewer: 'linear-gradient(135deg, #94A3B8 0%, #475569 100%)',
} as const
