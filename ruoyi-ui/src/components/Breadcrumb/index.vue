<template>
  <el-breadcrumb class="app-breadcrumb" :class="sideTheme" separator="/">
    <transition-group name="breadcrumb">
      <el-breadcrumb-item v-for="(item, index) in levelList" :key="item.path">
        <span v-if="item.redirect === 'noRedirect' || index == levelList.length - 1" class="no-redirect">
          {{ item.meta.title }}
        </span>
        <a v-else @click.prevent="handleLink(item)" class="redirect-link">
          {{ item.meta.title }}
        </a>
      </el-breadcrumb-item>
    </transition-group>
  </el-breadcrumb>
</template>

<script>
export default {
  data() {
    return {
      levelList: null
    }
  },
  watch: {
    $route(route) {
      if (route.path.startsWith('/redirect/')) {
        return
      }
      this.getBreadcrumb()
    }
  },
  computed: {
    // 获取当前的主题名，用于绑定在 class 上
    sideTheme() {
      return this.$store.state.settings.sideTheme;
    }
  },
  created() {
    this.getBreadcrumb()
  },
  methods: {
    getBreadcrumb() {
      let matched = []
      const router = this.$route
      const pathNum = this.findPathNum(router.path)

      if (pathNum > 2) {
        const reg = /\/\w+/gi
        const pathList = router.path.match(reg).map((item, index) => {
          if (index !== 0) item = item.slice(1)
          return item
        })
        this.getMatched(pathList, this.$store.getters.defaultRoutes, matched)
      } else {
        matched = router.matched.filter(item => item.meta && item.meta.title)
      }

      if (!this.isDashboard(matched[0])) {
        matched = [{ path: "/index", meta: { title: "首页" } }].concat(matched)
      }
      this.levelList = matched.filter(item => item.meta && item.meta.title && item.meta.breadcrumb !== false)
    },
    findPathNum(str, char = "/") {
      let index = str.indexOf(char)
      let num = 0
      while (index !== -1) {
        num++
        index = str.indexOf(char, index + 1)
      }
      return num
    },
    getMatched(pathList, routeList, matched) {
      let data = routeList.find(item => item.path == pathList[0] || (item.name += '').toLowerCase() == pathList[0])
      if (data) {
        matched.push(data)
        if (data.children && pathList.length) {
          pathList.shift()
          this.getMatched(pathList, data.children, matched)
        }
      }
    },
    isDashboard(route) {
      const name = route && route.name
      if (!name) return false
      return name.trim() === 'Index'
    },
    handleLink(item) {
      const { redirect, path } = item
      if (redirect) {
        this.$router.push(redirect)
        return
      }
      this.$router.push(path)
    }
  }
}
</script>

<style lang="scss" scoped>
.app-breadcrumb.el-breadcrumb {
  display: inline-block;
  font-size: 14px;
  line-height: 50px;
  margin-left: 8px;

  /* --- 默认/极简纯白主题 (theme-light) --- */
  .no-redirect {
    color: #303133 !important;
    cursor: text;
    font-weight: 600;
  }

  .redirect-link {
    color: #606266 !important;
    font-weight: 400;
    transition: color 0.2s;
    &:hover {
      color: #1890ff !important; // 悬浮时使用主蓝色
    }
  }

  ::v-deep .el-breadcrumb__separator {
    color: #97a8be !important;
  }

  /* --- 深色背景组适配 (包含莫兰迪、暮色紫、赛博、深邃黑) --- */
  &.theme-morandi,
  &.theme-twilight,
  &.theme-cyber,
  &.theme-dark {

    .no-redirect {
      color: #ffffff !important; // 当前页面标题显示纯白
      font-weight: 600;
    }

    .redirect-link {
      color: rgba(255, 255, 255, 0.7) !important; // 上级路径显示半透明白
      &:hover {
        color: #ffffff !important; // 悬浮变亮
      }
    }

    ::v-deep .el-breadcrumb__separator {
      color: rgba(255, 255, 255, 0.5) !important; // 分隔符 "/" 变淡
    }
  }
}

/* 兼容处理：如果面包屑在内容区（亮色背景），可以增加一个特定父级类名判断 */
</style>
