<template>
  <div class="login-page">
    <div class="login-shell">
      <section class="login-showcase">
        <div class="showcase-brand">
          <div class="brand-mark">
            <VehicleDispatchingLogo :size="42" />
          </div>
          <div class="brand-copy">
            <strong>VehicleDispatching</strong>
            <span>无人车调度平台</span>
          </div>
        </div>

        <div class="showcase-copy">
          <span class="showcase-eyebrow"><i class="eyebrow-dot" />AV DISPATCH COMMAND</span>
          <h2>让每一台无人车<br /><em>都行驶在最优路线上</em></h2>
          <p>实时调度、车队监控、运营分析一屏掌控，为园区短驳提供稳定可靠的调度中枢。</p>
        </div>

        <div class="showcase-orbit" aria-hidden="true">
          <span class="orbit-ring orbit-ring--1" />
          <span class="orbit-ring orbit-ring--2" />
          <span class="orbit-ring orbit-ring--3" />
          <span class="orbit-core" />
          <span class="orbit-node orbit-node--a" />
          <span class="orbit-node orbit-node--b" />
          <span class="orbit-node orbit-node--c" />
        </div>

        <div class="showcase-stats">
          <div class="stat-item">
            <strong>实时</strong>
            <span>车队遥测</span>
          </div>
          <div class="stat-item">
            <strong>智能</strong>
            <span>自动派单</span>
          </div>
          <div class="stat-item">
            <strong>全域</strong>
            <span>园区可视</span>
          </div>
        </div>
      </section>

      <section class="login-card animate-fade-in-up">
        <div class="login-brand">
          <div class="brand-icon brand-icon--mobile">
            <VehicleDispatchingLogo :size="46" />
          </div>
          <span class="login-eyebrow">运营控制台登录</span>
          <h1>欢迎回来</h1>
          <p>找家纺网 · 叠石桥 L1 无人车短驳调度</p>
        </div>

        <a-form layout="vertical" :model="form" @finish="handleLogin">
          <a-form-item
            label="用户名"
            name="username"
            :rules="[{ required: true, message: '请输入用户名' }]"
          >
            <a-input
              v-model:value="form.username"
              size="large"
              placeholder="请输入用户名"
              autocomplete="username"
            >
              <template #prefix><UserOutlined /></template>
            </a-input>
          </a-form-item>

          <a-form-item
            label="密码"
            name="password"
            :rules="[{ required: true, message: '请输入密码' }]"
          >
            <a-input-password
              v-model:value="form.password"
              size="large"
              placeholder="请输入密码"
              autocomplete="current-password"
            >
              <template #prefix><LockOutlined /></template>
            </a-input-password>
          </a-form-item>

          <a-form-item
            v-if="needsTotp"
            label="验证码"
            name="totpCode"
            :rules="[{ required: true, message: '请输入 6 位验证码' }]"
          >
            <a-input
              v-model:value="form.totpCode"
              size="large"
              maxlength="6"
              placeholder="Authenticator 验证码"
            />
          </a-form-item>

          <a-button
            type="primary"
            html-type="submit"
            size="large"
            block
            :loading="authStore.loading"
            class="login-btn"
          >
            登录控制台
          </a-button>
        </a-form>

        <div class="login-footnote">
          <span class="footnote-dot" />
          <span>安全连接 · 操作全程留痕审计</span>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import { UserOutlined, LockOutlined } from '@ant-design/icons-vue'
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

const needsTotp = ref(false)

/**
 * 校验 redirect 参数是否安全：仅允许相对路径（以 / 开头且不以 // 开头）或同源 URL，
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

async function handleLogin() {
  try {
    const result = await authStore.login(
      form.username,
      form.password,
      needsTotp.value ? form.totpCode : undefined,
    )
    if (result.data.requiresTotp && !result.data.token) {
      needsTotp.value = true
      message.info('请输入 Authenticator 验证码')
      return
    }
    message.success('登录成功')
    const redirect = (route.query.redirect as string) || '/workbench'
    router.replace(isSafeRedirect(redirect) ? redirect : '/workbench')
  } catch {
    message.error('登录失败，请检查账号密码或验证码')
    if (needsTotp.value) {
      form.totpCode = ''
    }
  }
}
</script>

<style scoped lang="less">
.login-page {
  position: relative;
  min-height: 100vh;
  min-height: 100dvh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px;
  overflow: hidden;
  background-color: var(--fsd-surface-page);
  background-image:
    radial-gradient(900px 600px at 12% 8%, rgba(56, 104, 255, 0.26), transparent 62%),
    radial-gradient(760px 520px at 88% 92%, rgba(56, 225, 232, 0.14), transparent 60%),
    linear-gradient(var(--fsd-grid-line) 1px, transparent 1px),
    linear-gradient(90deg, var(--fsd-grid-line) 1px, transparent 1px);
  background-size:
    auto,
    auto,
    48px 48px,
    48px 48px;
}

.login-shell {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(380px, 0.92fr);
  width: min(1080px, 100%);
  min-height: 620px;
  border: 1px solid var(--fsd-border);
  border-radius: 28px;
  background: linear-gradient(155deg, rgba(19, 36, 72, 0.72) 0%, rgba(8, 16, 34, 0.92) 58%, rgba(6, 12, 26, 0.96) 100%);
  box-shadow:
    0 1px 0 rgba(255, 255, 255, 0.06) inset,
    0 48px 120px -40px rgba(0, 0, 0, 0.9),
    0 0 0 1px rgba(126, 166, 255, 0.05);
  overflow: hidden;
}

.login-showcase {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 28px;
  padding: 44px 44px 40px;
  border-right: 1px solid var(--fsd-border-split);
  background:
    radial-gradient(420px 320px at 88% 18%, rgba(77, 141, 255, 0.24), transparent 68%),
    radial-gradient(320px 280px at 12% 88%, rgba(56, 225, 232, 0.12), transparent 66%);
  overflow: hidden;

  &::after {
    content: '';
    position: absolute;
    inset: 0;
    background: linear-gradient(transparent 96%, rgba(126, 166, 255, 0.05) 96%),
      linear-gradient(90deg, transparent 96%, rgba(126, 166, 255, 0.05) 96%);
    background-size: 36px 36px;
    mask-image: radial-gradient(circle at 70% 40%, #000 0%, transparent 78%);
    -webkit-mask-image: radial-gradient(circle at 70% 40%, #000 0%, transparent 78%);
    pointer-events: none;
  }
}

.showcase-brand {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-mark {
  display: flex;
  border-radius: 12px;
  box-shadow: 0 10px 26px -8px rgba(47, 111, 235, 0.75);

  svg {
    display: block;
    border-radius: 12px;
  }
}

.brand-copy {
  display: flex;
  flex-direction: column;
  line-height: 1.2;

  strong {
    font-family: var(--fsd-font-display);
    font-size: 16px;
    font-weight: 700;
    color: var(--fsd-text-heading);
    letter-spacing: -0.01em;
  }

  span {
    font-size: 11px;
    color: var(--fsd-text-tertiary);
    letter-spacing: 0.16em;
    margin-top: 4px;
  }
}

.showcase-copy {
  position: relative;
  z-index: 1;
  margin-top: 8px;

  h2 {
    margin: 16px 0 0;
    font-family: var(--fsd-font-display);
    font-size: clamp(28px, 3vw, 38px);
    font-weight: 800;
    line-height: 1.22;
    letter-spacing: -0.035em;
    color: var(--fsd-text-heading);

    em {
      font-style: normal;
      background: linear-gradient(120deg, #7fb0ff 0%, #38bdf8 55%, #38e1e8 100%);
      -webkit-background-clip: text;
      background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }

  p {
    max-width: 420px;
    margin: 18px 0 0;
    color: var(--fsd-text-secondary);
    font-size: 14px;
    line-height: 1.75;
  }
}

.showcase-eyebrow {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 5px 12px;
  border: 1px solid var(--fsd-accent-border);
  border-radius: var(--fsd-radius-full);
  background: rgba(77, 141, 255, 0.1);
  color: var(--fsd-accent-strong);
  font-family: var(--fsd-font-mono);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.12em;
}

.eyebrow-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--fsd-cyan);
  box-shadow: 0 0 10px rgba(56, 225, 232, 0.9);
  animation: var(--fsd-anim-pulse-glow);
}

.showcase-orbit {
  position: relative;
  z-index: 1;
  align-self: center;
  width: 220px;
  height: 220px;
  margin: 4px 0;
}

.orbit-ring {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  border: 1px solid rgba(126, 166, 255, 0.18);
}

.orbit-ring--1 {
  inset: 24px;
  border-color: rgba(126, 166, 255, 0.26);
}

.orbit-ring--2 {
  inset: 56px;
  border-style: dashed;
  border-color: rgba(56, 225, 232, 0.32);
  animation: login-spin 26s linear infinite;
}

.orbit-ring--3 {
  inset: 84px;
  border-color: rgba(126, 166, 255, 0.32);
  background: radial-gradient(circle, rgba(77, 141, 255, 0.16), transparent 70%);
}

.orbit-core {
  position: absolute;
  inset: 96px;
  border-radius: 50%;
  background: var(--fsd-gradient-accent);
  box-shadow: 0 0 36px rgba(77, 141, 255, 0.85);
}

.orbit-node {
  position: absolute;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: var(--fsd-cyan);
  box-shadow: 0 0 14px rgba(56, 225, 232, 0.9);
}

.orbit-node--a {
  top: 26px;
  left: 50%;
  transform: translateX(-50%);
}

.orbit-node--b {
  bottom: 58px;
  left: 30px;
}

.orbit-node--c {
  top: 92px;
  right: 18px;
  background: var(--fsd-accent-strong);
  box-shadow: 0 0 14px rgba(127, 176, 255, 0.9);
}

@keyframes login-spin {
  to {
    transform: rotate(360deg);
  }
}

.showcase-stats {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-top: auto;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 14px 14px 13px;
  border: 1px solid var(--fsd-border);
  border-radius: var(--fsd-radius-md);
  background: rgba(9, 18, 36, 0.55);

  strong {
    font-family: var(--fsd-font-display);
    font-size: 18px;
    font-weight: 700;
    color: var(--fsd-text-heading);
    letter-spacing: -0.02em;
  }

  span {
    font-size: 12px;
    color: var(--fsd-text-tertiary);
  }
}

.login-card {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 48px 48px 40px;
  background: linear-gradient(180deg, rgba(10, 19, 38, 0.55) 0%, rgba(7, 14, 28, 0.86) 100%);
}

.login-brand {
  text-align: left;
  margin-bottom: 30px;

  .brand-icon {
    display: inline-flex;
    margin-bottom: 18px;
    border-radius: var(--fsd-radius-md);
  }

  .brand-icon svg {
    width: 46px;
    height: 46px;
    display: block;
    border-radius: var(--fsd-radius-md);
  }

  .brand-icon--mobile {
    display: none;
  }

  h1 {
    margin: 8px 0 0;
    font-family: var(--fsd-font-display);
    font-size: 28px;
    font-weight: 800;
    letter-spacing: -0.03em;
    color: var(--fsd-text-heading);
  }

  p {
    margin: 10px 0 0;
    font-size: 13px;
    color: var(--fsd-text-tertiary);
    letter-spacing: 0.01em;
    line-height: 1.6;
  }
}

.login-eyebrow {
  display: inline-block;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.12em;
  color: var(--fsd-accent-strong);
}

.login-btn {
  margin-top: 10px;
  height: 50px !important;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.06em;
  border-radius: var(--fsd-radius-md) !important;
}

.login-footnote {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid var(--fsd-border-split);
  font-size: 12px;
  color: var(--fsd-text-tertiary);
}

.footnote-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--fsd-success);
  box-shadow: 0 0 8px rgba(52, 211, 153, 0.8);
}

@media (max-width: 960px) {
  .login-page {
    padding: 20px;
  }

  .login-shell {
    grid-template-columns: 1fr;
    width: min(440px, 100%);
    min-height: auto;
  }

  .login-showcase {
    display: none;
  }

  .login-card {
    padding: 36px 28px 30px;
  }

  .login-brand .brand-icon--mobile {
    display: inline-flex;
  }
}
</style>
