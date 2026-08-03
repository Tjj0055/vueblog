import router from "./router";

// 路由判断登录 根据路由配置文件的参数
router.beforeEach((to, from, next) => {

  if (!to.matched.some(record => record.meta.requireAuth)) { // 判断该路由是否需要登录权限
    next()
    return
  }

  const token = localStorage.getItem("token")

  if (!token) {
    next({path: '/login'})
    return
  }

  if (to.path === '/login') {
    // 已登录时不再进入登录页，回到博客列表
    next({path: '/blogs'})
    return
  }

  next()
})

// 导航被拦截/重复跳转时Vue Router会抛出Promise异常，这里统一记录而不是让它静默丢失
const wrapNavigation = (method) => {
  const original = router[method]
  router[method] = function (location, onResolve, onReject) {
    if (onResolve || onReject) {
      return original.call(this, location, onResolve, onReject)
    }
    const result = original.call(this, location)
    if (!result || typeof result.catch !== 'function') {
      return result
    }
    return result.catch(err => {
      if (err && err.name !== 'NavigationDuplicated') {
        console.error('路由跳转失败', err)
      }
      return err
    })
  }
}

wrapNavigation('push')
wrapNavigation('replace')
