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

// 隐藏侧边栏路由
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
    // 核心优化：匹配全套九种主题色
    currentNavTheme() {
      const themeMap = {
        'theme-tech':     { bgColor: 'transparent', textColor: 'rgba(255,255,255,0.85)', activeColor: '#38BDF8' },
        'theme-business': { bgColor: 'transparent', textColor: 'rgba(255,255,255,0.9)',  activeColor: '#ffffff' },
        'theme-organic':  { bgColor: 'transparent', textColor: 'rgba(255,255,255,0.9)',  activeColor: '#A7F3D0' },
        'theme-cyber':    { bgColor: 'transparent', textColor: 'rgba(139, 92, 246, 0.8)', activeColor: '#8B5CF6' },
        'theme-morandi':  { bgColor: 'transparent', textColor: 'rgba(255,255,255,0.9)',  activeColor: '#ffffff' },
        'theme-warm':     { bgColor: 'transparent', textColor: '#1e293b',                activeColor: '#000000' },
        'theme-monochrome':{ bgColor: 'transparent', textColor: 'rgba(255,255,255,0.9)', activeColor: '#ffffff' },
        'theme-light':    { bgColor: 'transparent', textColor: '#666666',                activeColor: this.theme },
        'theme-dark':     { bgColor: 'transparent', textColor: 'rgba(255,255,255,0.8)',  activeColor: this.theme }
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
/* 注意：为了覆盖 Element 弹出层，这里不加 scoped */

.topmenu-el-menu.el-menu--horizontal {
  border-bottom: none !important;
  height: 50px;
  display: flex;
  align-items: center;
  background-color: transparent !important;

  /* 1. 基础状态：强制所有菜单项继承父级定义的动态 textColor */
  .el-menu-item,
  .el-submenu__title {
    height: 50px !important;
    line-height: 50px !important;
    padding: 0 16px !important;
    background-color: transparent !important;
    color: inherit !important; // 关键：继承 el-menu 绑定的 text-color
    font-size: 14px; // 统一字号
    font-family: inherit !important; // 强制字体统一
    transition: all 0.3s;

    i, .svg-icon {
      color: inherit !important; // 图标也跟随文字颜色
      margin-right: 5px;
      vertical-align: middle;
    }

    &:hover {
      background-color: rgba(255, 255, 255, 0.12) !important;
    }
  }

  /* 2. 激活状态（包含首页被选中时） */
  .el-menu-item.is-active,
  .el-submenu.is-active .el-submenu__title {
    /* 默认激活态为白色（深色主题下） */
    color: #ffffff !important;
    border-bottom: 2px solid #ffffff !important;
    font-weight: 600 !important;

    i, .svg-icon {
      color: #ffffff !important;
    }
  }

  /* 3. 针对不同主题的特殊覆盖（修正首页和文字不一致） */

  // 浅色主题：强制变黑
  &.theme-light, .theme-light & {
    .el-menu-item, .el-submenu__title {
      color: #666 !important;
      &.is-active {
        color: var(--theme) !important;
        border-bottom-color: var(--theme) !important;
      }
    }
  }

  // 暖阳主题：强制黑色
  &.theme-warm, .theme-warm & {
    .el-menu-item, .el-submenu__title {
      color: #1e293b !important;
      &.is-active {
        color: #000 !important;
        border-bottom-color: #000 !important;
      }
    }
  }

  // 科技/深色主题：增强对比度
  &.theme-tech, &.theme-dark, &.theme-business {
    .el-menu-item:not(.is-active), .el-submenu__title:not(.is-active) {
      color: rgba(255, 255, 255, 0.8) !important;
    }
  }
}

/* 4. 修复“更多”弹出框内的字体 */
.el-menu--horizontal .el-menu .el-menu-item {
  color: #666 !important; // 弹出框背景通常是白的，所以字要黑
  &.is-active {
    color: var(--theme) !important;
    background-color: rgba(0,0,0,0.05) !important;
  }
}
</style>
