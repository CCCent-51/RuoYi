import router from './router'
import store from './store'
import { Message } from 'element-ui'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import {clearPending} from "@/utils/request";

NProgress.configure({ showSpinner: false })

// 白名单（登录、注册等）
const whiteList = ['/login', '/register']
// 授权访问白名单（未激活时允许访问的路径）
const licenseWhiteList = ['/index', '/', '/login', '/register']

router.beforeEach(async (to, from, next) => {
  clearPending();

  NProgress.start()

  if (getToken()) {
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else {
      try {
        // 1. 先加载用户信息和路由（系统正常运行的基础）
        if (store.getters.roles.length === 0) {
          try {
            await store.dispatch('GetInfo')
            const accessRoutes = await store.dispatch('GenerateRoutes')
            router.addRoutes(accessRoutes)
            next({ ...to, replace: true })
            return
          } catch (error) {
            await store.dispatch('LogOut')
            next('/login')
            return
          }
        }

        // 2. 然后检查授权状态
        await store.dispatch('license/getActivationDetail')

        const isActivated = store.state.license.isActivated

        // 3. 核心逻辑：如果未激活，且访问的不是首页相关路径，强制回首页
        if (!isActivated && !licenseWhiteList.includes(to.path)) {
          Message.error('系统未激活，请在首页完成授权')
          next({ path: '/index' })
          NProgress.done()
          return
        }

        next()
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
