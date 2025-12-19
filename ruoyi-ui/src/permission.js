import router from './router'
import store from './store'
import { Message } from 'element-ui'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'

NProgress.configure({ showSpinner: false })

// 白名单（登录、注册等）
const whiteList = ['/login', '/register']
// 授权访问白名单（未激活时允许访问的路径）
const licenseWhiteList = ['/index', '/', '/login', '/register']

router.beforeEach(async (to, from, next) => {
  NProgress.start()

  if (getToken()) {
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else {
      try {
        // 🚨 每次跳转前确保获取了最新的授权状态
        // getActivationDetail 会设置 state.license.isActivated
        await store.dispatch('license/getActivationDetail')

        const isActivated = store.state.license.isActivated

        // 🚨 核心逻辑：如果未激活，且访问的不是首页相关路径，强制回首页
        if (!isActivated && !licenseWhiteList.includes(to.path)) {
          Message.error('系统未激活，请在首页完成授权')
          next({ path: '/index' })
          NProgress.done()
          return
        }

        // 以下为原有的路由加载逻辑
        // 🚨 修复重复错误：未激活状态下跳过GetInfo调用
        if (isActivated && store.getters.roles.length === 0) {
          try {
            await store.dispatch('GetInfo')
            const accessRoutes = await store.dispatch('GenerateRoutes')
            router.addRoutes(accessRoutes)
            next({ ...to, replace: true })
          } catch (error) {
            await store.dispatch('LogOut')
            next('/login')
          }
        } else {
          next()
        }
      } catch (e) {
        console.error('授权校验流程异常', e)
        next() // 发生异常时建议放行，由 request.js 拦截后续业务请求
      }
    }
  } else {
    if (whiteList.indexOf(to.path) !== -1) {
      next()
    } else {
      next(`/login?redirect=${to.fullPath}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => NProgress.done())
