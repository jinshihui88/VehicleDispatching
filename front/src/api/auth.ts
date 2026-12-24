import request from '@/utils/request'
import type { ApiResponse } from '@/types/api'
import type {
  AdminLoginResult,
  AdminUser,
  AdminUserCreatePayload,
  AdminUserUpdatePayload,
  ChangePasswordPayload,
  RoleTemplate,
  CopyRolePermissionsPayload,
} from '@/types/auth'

interface LoginRequestOptions {
  /** 移动端登录页自行展示错误横幅，避免与全局 toast 重复提示 */
  skipErrorToast?: boolean
}

export function login(
  username: string,
  password: string,
  totpCode?: string,
  options?: LoginRequestOptions,
) {
  return request.post<unknown, ApiResponse<AdminLoginResult>>(
    '/admin/auth/login',
    {
      username,
      password,
      totpCode,
    },
    options,
  )
}

export function enrollTotp() {
  return request.post<unknown, ApiResponse<{ secret: string; otpauthUrl: string }>>('/admin/auth/totp/enroll')
}

export function enableTotp(code: string) {
  return request.post<unknown, ApiResponse<void>>('/admin/auth/totp/enable', { code })
}

export function disableTotp(code: string) {
  return request.post<unknown, ApiResponse<void>>('/admin/auth/totp/disable', { code })
}

export function logout() {
  return request.post<unknown, ApiResponse<void>>('/admin/auth/logout')
}

export function fetchCurrentUser() {
  return request.get<unknown, ApiResponse<AdminUser>>('/admin/auth/me')
}

export function changePassword(payload: ChangePasswordPayload) {
  return request.post<unknown, ApiResponse<void>>('/admin/auth/change-password', payload)
}

export function fetchUsers() {
  return request.get<unknown, ApiResponse<AdminUser[]>>('/admin/users')
}

export function createUser(payload: AdminUserCreatePayload) {
  return request.post<unknown, ApiResponse<AdminUser>>('/admin/users', payload)
}

export function updateUser(userId: number, payload: AdminUserUpdatePayload) {
  return request.put<unknown, ApiResponse<AdminUser>>(`/admin/users/${userId}`, payload)
}

export function disableUser(userId: number) {
  return request.post<unknown, ApiResponse<void>>(`/admin/users/${userId}/disable`)
}

/**
 * V5-S2: 获取角色模板（可选能力探测）。
 * 后端未实现该接口时静默降级为"无角色复制能力"，不弹错误提示、不写入错误中心。
 */
export function fetchRoleTemplates(): Promise<ApiResponse<RoleTemplate[]>> {
  return request.get<unknown, ApiResponse<RoleTemplate[]>>('/admin/auth/role-templates', {
    skipErrorToast: true,
  })
}

/** V5-S2: 复制角色权限 */
export function copyRolePermissions(payload: CopyRolePermissionsPayload): Promise<ApiResponse<void>> {
  return request.post<unknown, ApiResponse<void>>('/admin/auth/copy-role-permissions', payload)
}
