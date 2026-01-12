<template>
  <el-menu
    :default-active="activeMenu"
    mode="horizontal"
    @select="handleSelect"
    :background-color="currentNavTheme.bgColor"
    :text-color="currentNavTheme.textColor"
    :active-text-color="currentNavTheme.activeColor"
    :class="['topmenu-el-menu', sideTheme]"
  >
    <template v-for="(item, index) in topMenus">
      <el-menu-item :style="{'--theme': theme}" :index="item.path" :key="index" v-if="index < visibleNumber">
        <svg-icon
          v-if="item.meta && item.meta.icon && item.meta.icon !== '#'"
          :icon-class="item.meta.icon"/>
        {{ item.meta.title }}
      </el-menu-item>
    </template>

    <el-submenu :style="{'--theme': theme}" index="more" :key="visibleNumber" v-if="topMenus.length > visibleNumber">
      <template slot="title">更多菜单</template>
      <template v-for="(item, index) in topMenus">
        <el-menu-item
          :index="item.path"
          :key="index"
          v-if="index >= visibleNumber">
          <svg-icon
            v-if="item.meta && item.meta.icon && item.meta.icon !== '#'"
            :icon-class="item.meta.icon"/>
          {{ item.meta.title }}
        </el-menu-item>
      </template>
    </el-submenu>
  </el-menu>
</template>

<script>
import { constantRoutes } from "@/router"
import { isHttp } from "@/utils/validate"

const hideList = ['/index', '/user/profile']

export default {
  data() {
    return {
      visibleNumber: 5,
      currentIndex: undefined
    }
  },
  computed: {
    theme() {
      return this.$store.state.settings.theme
    },
    sideTheme() {
      return this.$store.state.settings.sideTheme;
    },
    // --- 适配 5 种主题的核心配置 ---
    currentNavTheme() {
      const themeMap = {
        'theme-light':    { bgColor: 'transparent', textColor: '#666666',                activeColor: this.theme },
        'theme-morandi':  { bgColor: 'transparent', textColor: 'rgba(255,255,255,0.9)',  activeColor: '#ffffff' },
        'theme-twilight': { bgColor: 'transparent', textColor: 'rgba(255,255,255,0.9)',  activeColor: '#ffffff' },
        'theme-cyber':    { bgColor: 'transparent', textColor: 'rgba(139, 92, 246, 0.8)', activeColor: '#8B5CF6' },
        'theme-dark':     { bgColor: 'transparent', textColor: 'rgba(255,255,255,0.8)',  activeColor: '#ffffff' }
      };
      return themeMap[this.sideTheme] || themeMap['theme-light'];
    },
    topMenus() {
      let topMenus = []
      this.routers.map((menu) => {
        if (menu.hidden !== true) {
          if (menu.path === '/' && menu.children) {
            topMenus.push(menu.children[0])
          } else {
            topMenus.push(menu)
          }
        }
      })
      return topMenus
    },
    routers() {
      return this.$store.state.permission.topbarRouters
    },
    childrenMenus() {
      var childrenMenus = []
      this.routers.map((router) => {
        for (var item in router.children) {
          if (router.children[item].parentPath === undefined) {
            if(router.path === "/") {
              router.children[item].path = "/" + router.children[item].path
            } else {
              if(!isHttp(router.children[item].path)) {
                router.children[item].path = router.path + "/" + router.children[item].path
              }
            }
            router.children[item].parentPath = router.path
          }
          childrenMenus.push(router.children[item])
        }
      })
      return constantRoutes.concat(childrenMenus)
    },
    activeMenu() {
      const path = this.$route.path
      let activePath = path
      if (path !== undefined && path.lastIndexOf("/") > 0 && hideList.indexOf(path) === -1) {
        const tmpPath = path.substring(1, path.length)
        if (!this.$route.meta.link) {
          activePath = "/" + tmpPath.substring(0, tmpPath.indexOf("/"))
          this.$store.dispatch('app/toggleSideBarHide', false)
        }
      } else if(!this.$route.children) {
        activePath = path
        this.$store.dispatch('app/toggleSideBarHide', true)
      }
      this.activeRoutes(activePath)
      return activePath
    },
  },
  beforeMount() {
    window.addEventListener('resize', this.setVisibleNumber)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.setVisibleNumber)
  },
  mounted() {
    this.setVisibleNumber()
  },
  methods: {
    setVisibleNumber() {
      const width = document.body.getBoundingClientRect().width / 3
      this.visibleNumber = parseInt(width / 85)
    },
    handleSelect(key, keyPath) {
      this.currentIndex = key
      const route = this.routers.find(item => item.path === key)
      if (isHttp(key)) {
        window.open(key, "_blank")
      } else if (!route || !route.children) {
        const routeMenu = this.childrenMenus.find(item => item.path === key)
        if (routeMenu && routeMenu.query) {
          let query = JSON.parse(routeMenu.query)
          this.$router.push({ path: key, query: query })
        } else {
          this.$router.push({ path: key })
        }
        this.$store.dispatch('app/toggleSideBarHide', true)
      } else {
        this.activeRoutes(key)
        this.$store.dispatch('app/toggleSideBarHide', false)
      }
    },
    activeRoutes(key) {
      var routes = []
      if (this.childrenMenus && this.childrenMenus.length > 0) {
        this.childrenMenus.map((item) => {
          if (key == item.parentPath || (key == "index" && "" == item.path)) {
            routes.push(item)
          }
        })
      }
      if(routes.length > 0) {
        this.$store.commit("SET_SIDEBAR_ROUTERS", routes)
      } else {
        this.$store.dispatch('app/toggleSideBarHide', true)
      }
    }
  },
}
</script>

<style lang="scss">
/* 强制覆盖 Element 默认样式 */
.topmenu-el-menu.el-menu--horizontal {
  border-bottom: none !important;
  height: 50px;
  background-color: transparent !important;

  .el-menu-item,
  .el-submenu__title {
    height: 50px !important;
    line-height: 50px !important;
    padding: 0 16px !important;
    background-color: transparent !important;
    transition: all 0.3s;
    font-size: 14px;

    i, .svg-icon {
      color: inherit !important;
      margin-right: 5px;
      vertical-align: middle;
    }

    &:hover {
      background-color: rgba(255, 255, 255, 0.1) !important;
    }
  }

  /* 激活态统一样式（边框） */
  .el-menu-item.is-active,
  .el-submenu.is-active .el-submenu__title {
    border-bottom: 2px solid currentColor !important;
    font-weight: 600 !important;
  }

  /* --- 特殊主题微调 --- */

  // 1. 极简纯白主题下，悬浮不应是白色背景
  &.theme-light {
    .el-menu-item:hover, .el-submenu__title:hover {
      background-color: rgba(0, 0, 0, 0.04) !important;
      color: var(--theme) !important;
    }
  }

  // 2. 赛博主题增加文字阴影感
  &.theme-cyber {
    .el-menu-item.is-active {
      text-shadow: 0 0 8px rgba(139, 92, 246, 0.6);
    }
  }
}

/* 更多菜单弹出框适配 */
.el-menu--horizontal {
  .el-menu {
    .el-menu-item, .el-submenu__title {
      background-color: #ffffff !important;
      color: #666 !important;
      height: 40px !important;
      line-height: 40px !important;

      &:hover {
        background-color: #f5f7fa !important;
        color: var(--theme) !important;
      }

      &.is-active {
        color: var(--theme) !important;
        background-color: rgba(0, 0, 0, 0.02) !important;
      }
    }
  }
}
</style>
