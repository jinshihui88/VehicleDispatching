<template>
  <div class="mobile-login-page">
    <div class="hero-glow" aria-hidden="true" />
    <div class="mobile-login-shell">
      <div class="brand-block">
        <div class="brand-icon">
          <VehicleDispatchingLogo :size="50" />
        </div>
        <h1 class="brand-title">无人车调度平台</h1>
      </div>

      <main class="login-main">
        <form class="login-form" novalidate @submit.prevent="handleLogin">
          <div v-if="errorMessage" class="error-banner" role="alert">
            <ExclamationCircleOutlined />
            <span>{{ errorMessage }}</span>
          </div>

          <label class="field">
            <span class="field-label">用户名</span>
            <span class="field-control">
              <UserOutlined class="field-icon" />
              <input
                v-model.trim="form.username"
                type="text"
                name="username"
                autocomplete="username"
                maxlength="64"
                placeholder="请输入用户名"
                @input="errorMessage = ''"
              />
            </span>
          </label>

          <label class="field">
            <span class="field-label">密码</span>
            <span class="field-control">
              <LockOutlined class="field-icon" />
              <input
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                name="password"
                autocomplete="current-password"
                maxlength="128"
                placeholder="请输入密码"
                @input="errorMessage = ''"
              />
              <button
                type="button"
                class="field-toggle"
                :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                @click="showPassword = !showPassword"
              >
                <EyeInvisibleOutlined v-if="showPassword" />
                <EyeOutlined v-else />
              </button>
            </span>
          </label>

          <label v-if="needsTotp" class="field">
            <span class="field-label">动态验证码</span>
            <span class="field-control">
              <SafetyCertificateOutlined class="field-icon" />
              <input
                v-model.trim="form.totpCode"
                type="text"
                name="totpCode"
                inputmode="numeric"
                pattern="[0-9]*"
                maxlength="6"
                autocomplete="one-time-code"
                placeholder="请输入 6 位动态验证码"
                @input="errorMessage = ''"
              />
            </span>
          </label>

          <button type="submit" class="submit-btn" :disabled="authStore.loading">
            <LoadingOutlined v-if="authStore.loading" />
            <span>{{ authStore.loading ? '登录中…' : '登录' }}</span>
          </button>
        </form>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  ExclamationCircleOutlined,
  EyeInvisibleOutlined,
  EyeOutlined,
  LoadingOutlined,
  LockOutlined,
  SafetyCertificateOutlined,
  UserOutlined,
} from '@ant-design/icons-vue'
import VehicleDispatchingLogo from '@/components/brand/VehicleDispatchingLogo.vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const form = reactive({
  username: '',
  password: '',
  totpCode: '',
})

const showPassword = ref(false)
const needsTotp = ref(false)
const errorMessage = ref('')

const DEFAULT_REDIRECT = '/mobile/order'

/**
 * 校验 redirect 参数是否安全：仅允许站内相对路径（以 / 开头且不以 // 开头）或同源 URL，
 * 拒绝外部域名 URL，防止开放重定向漏洞。
 */
function isSafeRedirect(redirect: string): boolean {
  if (!redirect) return false
  if (redirect.startsWith('/') && !redirect.startsWith('//')) return true
  try {
    const url = new URL(redirect, window.location.origin)
    return url.origin === window.location.origin
  } catch {
    return false
  }
}

function resolveRedirect(): string {
  const target = (route.query.redirect as string) || ''
  return isSafeRedirect(target) ? target : DEFAULT_REDIRECT
}

async function handleLogin() {
  errorMessage.value = ''
  if (!form.username) {
    errorMessage.value = '请输入用户名'
    return
  }
  if (!form.password) {
    errorMessage.value = '请输入密码'
    return
  }
  if (needsTotp.value && !/^\d{6}$/.test(form.totpCode)) {
    errorMessage.value = '请输入 6 位数字验证码'
    return
  }

  try {
    const result = await authStore.login(
      form.username,
      form.password,
      needsTotp.value ? form.totpCode : undefined,
      { skipErrorToast: true },
    )
    if (result.data.requiresTotp && !result.data.token) {
      needsTotp.value = true
      form.totpCode = ''
      errorMessage.value = '请输入动态验证码完成二次验证'
      return
    }
    message.success('登录成功')
    router.replace(resolveRedirect())
  } catch (err) {
    // 登录接口的 ADMIN_AUTH_FAILED 会被全局拦截器统一译成"登录已失效"，
    // 这里优先取后端原始文案（如"用户名或密码错误"），避免误导正在输入账号的用户。
    const apiError = err as Error & { rawMessage?: string }
    errorMessage.value =
      apiError.rawMessage ||
      (err instanceof Error ? err.message : '登录失败，请检查账号密码或验证码')
    if (needsTotp.value) {
      form.totpCode = ''
    }
  }
}

onMounted(async () => {
  if (!authStore.token) return
  const ok = await authStore.ensureAuth()
  if (ok) {
    router.replace(resolveRedirect())
  }
})
</script>

<style scoped lang="less">
.mobile-login-page {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  min-height: 100dvh;
  padding: calc(var(--fsd-space-8) + env(safe-area-inset-top, 0px))
    var(--fsd-space-4)
    calc(var(--fsd-space-8) + env(safe-area-inset-bottom, 0px));
  overflow: hidden;
  background: linear-gradient(150deg, #0a1836 0%, #133572 52%, #1b4ca3 100%);
  color: #172027;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Helvetica Neue', sans-serif;
}

.hero-glow {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(260px 200px at 88% 12%, rgba(56, 225, 232, 0.26), transparent 68%),
    radial-gradient(320px 240px at 10% 90%, rgba(77, 141, 255, 0.32), transparent 68%);
  pointer-events: none;
}

.mobile-login-shell {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  width: min(100%, 420px);
  margin: 0 auto;
}

.brand-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32px;
  text-align: center;
}

.brand-icon {
  display: inline-flex;
  padding: 6px;
  border: 1px solid rgba(255, 255, 255, 0.24);
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.12);
  box-shadow: 0 14px 32px -10px rgba(0, 0, 0, 0.45);

  svg {
    display: block;
    border-radius: 14px;
  }
}

.brand-title {
  margin: 18px 0 0;
  color: #ffffff;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 0.01em;
}

.login-main {
  width: 100%;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding: 24px 20px 22px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 20px;
  background: #ffffff;
  box-shadow: 0 24px 60px -24px rgba(3, 10, 28, 0.65);
}

.error-banner {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 10px 12px;
  border: 1px solid rgba(225, 75, 75, 0.3);
  border-radius: var(--fsd-radius-sm);
  background: rgba(225, 75, 75, 0.08);
  color: #b42318;
  font-size: 13px;
  line-height: 1.5;
}

.field {
  display: flex;
  flex-direction: column;
  gap: var(--fsd-space-2);
}

.field-label {
  font-size: 13px;
  font-weight: 600;
  color: #172027;
}

.field-control {
  display: flex;
  align-items: center;
  gap: var(--fsd-space-2);
  min-height: var(--fsd-touch-target-min);
  padding: 0 var(--fsd-space-3);
  border: 1px solid #dbe1e5;
  border-radius: 10px;
  background: #ffffff;
  transition:
    border-color 0.16s ease,
    box-shadow 0.16s ease;

  &:focus-within {
    border-color: #2f6feb;
    box-shadow: 0 0 0 3px rgba(47, 111, 235, 0.14);
  }
}

.field-icon {
  color: #7f8a92;
  font-size: 15px;
  flex-shrink: 0;
}

.field-control input {
  flex: 1;
  min-width: 0;
  height: 42px;
  border: 0;
  outline: 0;
  background: transparent;
  color: #172027;
  font-size: 15px;

  &::placeholder {
    color: #94a0a8;
  }

  &:-webkit-autofill,
  &:-webkit-autofill:hover,
  &:-webkit-autofill:focus {
    -webkit-text-fill-color: #172027;
    -webkit-box-shadow: 0 0 0 1000px #ffffff inset;
    transition: background-color 5000s ease-in-out 0s;
  }
}

.field-toggle {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 32px;
  min-height: var(--fsd-touch-target-min);
  border: 0;
  background: transparent;
  color: #5f6c76;
  font-size: 15px;
  cursor: pointer;
}

.submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  min-height: 50px;
  margin-top: 4px;
  border: 0;
  border-radius: 10px;
  background: var(--fsd-gradient-action);
  box-shadow: 0 10px 22px -12px rgba(47, 111, 235, 0.75);
  color: #ffffff;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.06em;
  cursor: pointer;

  &:active:not(:disabled) {
    filter: brightness(0.94);
  }

  &:focus-visible {
    outline: 2px solid #2f6feb;
    outline-offset: 2px;
  }

  &:disabled {
    opacity: 0.65;
    cursor: not-allowed;
  }
}
</style>
