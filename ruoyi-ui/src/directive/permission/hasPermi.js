 /**
 * v-hasPermi 操作权限处理
 * Copyright (c) 2019 ruoyi
 */

import store from '@/store'

const checkPermission = (value) => {
  const all_permission = "*:*:*";
  const permissions = store.getters && store.getters.permissions

  if (value && value instanceof Array && value.length > 0) {
    const permissionFlag = value
    return permissions.some(permission => {
      return all_permission === permission || permissionFlag.includes(permission)
    })
  } else {
    throw new Error(`请设置操作权限标签值`)
  }
}

export default {
  bind(el, binding, vnode) {
    if (!checkPermission(binding.value)) {
      el.style.display = 'none'
    }
  },
  inserted(el, binding, vnode) {
    if (!checkPermission(binding.value)) {
      el.style.display = 'none'
    }
  },
  update(el, binding, vnode) {
    if (!checkPermission(binding.value)) {
      el.style.display = 'none'
    } else {
      el.style.display = ''
    }
  }
}
