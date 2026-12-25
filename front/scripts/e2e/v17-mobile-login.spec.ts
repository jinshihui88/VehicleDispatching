import { expect, test, type Page } from '@playwright/test'

const api = (path: string) => (url: URL) => url.pathname === `/api${path}`

function ok(data: unknown) {
  return { success: true, code: 'OK', message: 'ok', data }
}

function fail(message: string, code = 'ADMIN_AUTH_FAILED') {
  return { success: false, code, message, data: null }
}

const adminUser = { userId: 1, username: 'admin', role: 'ADMIN', displayName: '调度管理员' }

async function mockBaseApis(page: Page) {
  await page.route(api('/admin/auth/me'), route =>
    route.fulfill({ json: ok(adminUser) }),
  )
  await page.route(/^\/api\/admin\/.*/, route => route.fulfill({ json: ok({}) }))
}

test.use({ viewport: { width: 390, height: 844 } })

test.beforeEach(async ({ page }) => {
  await mockBaseApis(page)
})

test('移动端登录页：校验、密码显隐、TOTP 二次验证与登录跳转', async ({ page }) => {
  let loginCalls = 0
  await page.route(api('/admin/auth/login'), async (route) => {
    loginCalls += 1
    const body = route.request().postDataJSON() as {
      username: string
      password: string
      totpCode?: string
    }
    if (body.username !== 'admin' || body.password !== 'secret') {
      return route.fulfill({ json: fail('用户名或密码错误') })
    }
    if (!body.totpCode) {
      return route.fulfill({ json: ok({ requiresTotp: true, token: null }) })
    }
    if (body.totpCode !== '123456') {
      return route.fulfill({ json: fail('验证码错误') })
    }
    return route.fulfill({ json: ok({ requiresTotp: false, token: 'mobile-jwt', user: adminUser }) })
  })

  await page.goto('/mobile/login')

  await expect(page.getByRole('heading', { name: '无人车调度平台' })).toBeVisible()
  await expect(page.getByRole('button', { name: '登录', exact: true })).toBeVisible()

  // 空表单校验
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page.getByRole('alert')).toContainText('请输入用户名')
  expect(loginCalls).toBe(0)

  // 密码显隐
  const passwordInput = page.locator('input[name="password"]')
  await expect(passwordInput).toHaveAttribute('type', 'password')
  await page.getByRole('button', { name: '显示密码' }).click()
  await expect(passwordInput).toHaveAttribute('type', 'text')
  await page.getByRole('button', { name: '隐藏密码' }).click()
  await expect(passwordInput).toHaveAttribute('type', 'password')

  // 错误账号只展示内联错误，不重复弹 toast
  await page.locator('input[name="username"]').fill('admin')
  await passwordInput.fill('wrong')
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page.getByRole('alert')).toContainText('用户名或密码错误')
  await expect(page.locator('.ant-message-error')).toHaveCount(0)

  // 触发 TOTP
  await passwordInput.fill('secret')
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page.locator('input[name="totpCode"]')).toBeVisible()
  await expect(page.getByRole('alert')).toContainText('请输入动态验证码完成二次验证')

  // 错误验证码
  await page.locator('input[name="totpCode"]').fill('000000')
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page.getByRole('alert')).toContainText('验证码错误')

  // 正确验证码 → 登录成功并跳转到移动首页
  await page.locator('input[name="totpCode"]').fill('123456')
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page).toHaveURL(/\/mobile\/order$/)
  expect(await page.evaluate(() => sessionStorage.getItem('fsd_admin_token'))).toBe('mobile-jwt')
})

test('移动端访问受保护页面会进入移动端登录页，登录后按安全 redirect 返回', async ({ page }) => {
  await page.route(api('/admin/auth/login'), route =>
    route.fulfill({ json: ok({ requiresTotp: false, token: 'mobile-jwt', user: adminUser }) }),
  )

  await page.goto('/dashboard')
  await expect(page).toHaveURL(/\/mobile\/login\?redirect=\/dashboard/)
  await expect(page.getByRole('heading', { name: '无人车调度平台' })).toBeVisible()

  await page.locator('input[name="username"]').fill('admin')
  await page.locator('input[name="password"]').fill('secret')
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page).toHaveURL(/\/dashboard$/)
})

test('拒绝外部 redirect，移动端 PC 登录页自动切到移动端登录页', async ({ page }) => {
  await page.route(api('/admin/auth/login'), route =>
    route.fulfill({ json: ok({ requiresTotp: false, token: 'mobile-jwt', user: adminUser }) }),
  )

  await page.goto('/login?redirect=https://evil.example.com')
  await expect(page).toHaveURL(/\/mobile\/login/)

  await page.locator('input[name="username"]').fill('admin')
  await page.locator('input[name="password"]').fill('secret')
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page).toHaveURL(/\/mobile\/order$/)
})

test('移动端「我的」页提供登录与退出入口', async ({ page }) => {
  await page.route(api('/admin/auth/login'), route =>
    route.fulfill({ json: ok({ requiresTotp: false, token: 'mobile-jwt', user: adminUser }) }),
  )
  await page.route(api('/admin/auth/logout'), route => route.fulfill({ json: ok(null) }))

  await page.goto('/mobile/profile')
  await expect(page.getByRole('button', { name: '账号登录' })).toBeVisible()

  await page.getByRole('button', { name: '账号登录' }).click()
  await expect(page).toHaveURL(/\/mobile\/login$/)

  await page.locator('input[name="username"]').fill('admin')
  await page.locator('input[name="password"]').fill('secret')
  await page.getByRole('button', { name: '登录', exact: true }).click()
  await expect(page).toHaveURL(/\/mobile\/order$/)

  await page.goto('/mobile/profile')
  await expect(page.getByRole('heading', { name: '调度管理员' })).toBeVisible()
  await expect(page.getByRole('button', { name: '退出登录' })).toBeVisible()

  await page.getByRole('button', { name: '退出登录' }).click()
  await expect(page).toHaveURL(/\/mobile\/login$/)
  expect(await page.evaluate(() => sessionStorage.getItem('fsd_admin_token'))).toBeNull()
})
