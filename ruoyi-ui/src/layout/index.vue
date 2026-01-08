<template>
  <div :class="[classObj, sideTheme]" class="app-wrapper" :style="themeVariables">
    <sidebar class="sidebar-container" />
    <div :class="{hasTagsView:needTagsView}" class="main-container">
      <div :class="{'fixed-header':fixedHeader}">
        <navbar @setLayout="setLayout"/>
        <tags-view v-if="needTagsView"/>
      </div>
      <app-main/>
      <settings ref="settingRef"/>
    </div>
  </div>
</template>

<script>
import { AppMain, Navbar, Settings, Sidebar, TagsView } from './components'
import ResizeMixin from './mixin/ResizeHandler'
import { mapState } from 'vuex'

export default {
  name: 'Layout',
  components: { AppMain, Navbar, Settings, Sidebar, TagsView },
  mixins: [ResizeMixin],
  computed: {
    ...mapState({
      theme: state => state.settings.theme,
      sideTheme: state => state.settings.sideTheme,
      sidebar: state => state.app.sidebar,
      device: state => state.app.device,
      needTagsView: state => state.settings.tagsView,
      fixedHeader: state => state.settings.fixedHeader
    }),
    classObj() {
      return {
        hideSidebar: !this.sidebar.opened,
        openSidebar: this.sidebar.opened,
        withoutAnimation: this.sidebar.withoutAnimation,
        mobile: this.device === 'mobile'
      }
    },
    themeVariables() {
      const hex = (this.theme || '#1890ff').replace('#', '');
      const r = parseInt(hex.substring(0, 2), 16);
      const g = parseInt(hex.substring(2, 4), 16);
      const b = parseInt(hex.substring(4, 6), 16);
      return {
        '--current-theme': this.theme,
        '--current-theme-rgb': `${r}, ${g}, ${b}`
      };
    }
  },
  methods: {
    setLayout() {
      this.$refs.settingRef.openSetting()
    }
  }
}
</script>

<style lang="scss" scoped>
@import "~@/assets/styles/mixin.scss";
@import "~@/assets/styles/variables.scss";

.app-wrapper { @include clearfix; position: relative; height: 100%; width: 100%; }
.main-container {
  height: 100vh; overflow: hidden; transition: margin-left .28s, background-color .3s;
  margin-left: #{$base-sidebar-width}; position: relative; display: flex; flex-direction: column;
}
.fixed-header {
  position: fixed; top: 0; right: 0; z-index: 9;
  width: calc(100% - #{$base-sidebar-width}); transition: width 0.28s;
}
.hideSidebar .main-container { margin-left: 54px; }
.hideSidebar .fixed-header { width: calc(100% - 54px); }
</style>

<style lang="scss">
/* --- 1. 标准化九大主题变量（精致微调版） --- */

// 简约极客 - 深蓝极客风
.theme-tech {
  --nav-bg: #0F172A; --nav-text: #ffffff; --app-main-bg: #020617;
  --card-bg: #1e293b; --card-border: #334155; --text-main: #94a3b8; --text-title: #38bdf8;
}
// 商务精英 - 科技蓝白
.theme-business {
  --nav-bg: #1D4ED8; --nav-text: #ffffff; --app-main-bg: #f8fafc;
  --card-bg: #ffffff; --card-border: #e2e8f0; --text-main: #475569; --text-title: #1e293b;
}
// 森林秘境 - 清新绿
.theme-organic {
  --nav-bg: #065F46; --nav-text: #ffffff; --app-main-bg: #f0fdf4;
  --card-bg: #ffffff; --card-border: #dcfce7; --text-main: #065f46; --text-title: #064e3b;
}
// 赛博深色 - 霓虹黑
.theme-cyber {
  --nav-bg: #09090B; --nav-text: #bc13fe; --app-main-bg: #000000;
  --card-bg: #121212; --card-border: #bc13fe33; --text-main: #ddd6fe; --text-title: #bc13fe;
}
// 莫兰迪文艺 - 灰蓝调
.theme-morandi {
  --nav-bg: #94A3B8; --nav-text: #ffffff; --app-main-bg: #f1f5f9;
  --card-bg: #ffffff; --card-border: #e2e8f0; --text-main: #64748b; --text-title: #334155;
}
// 暖阳活力 - 亮黄白
.theme-warm {
  --nav-bg: #FACC15; --nav-text: #422006; --app-main-bg: #fffdf0;
  --card-bg: #ffffff; --card-border: #fef3c7; --text-main: #78350f; --text-title: #422006;
}
// 极致极简 - 灰阶
.theme-monochrome {
  --nav-bg: #374151; --nav-text: #ffffff; --app-main-bg: #f9fafb;
  --card-bg: #ffffff; --card-border: #e5e7eb; --text-main: #4b5563; --text-title: #111827;
}
// 纯净之白 - 极简白
.theme-light {
  --nav-bg: #ffffff; --nav-text: #333333; --app-main-bg: #f0f2f5;
  --card-bg: #ffffff; --card-border: #f0f0f0; --text-main: #666666; --text-title: #333333;
}
// 深邃之黑 - 极夜黑
.theme-dark {
  --nav-bg: #000000; --nav-text: #ffffff; --app-main-bg: #0a0a0a;
  --card-bg: #1a1a1a; --card-border: #262626; --text-main: #a3a3a3; --text-title: #ffffff;
}

/* --- 2. 布局样式核心适配 --- */

// 导航栏与侧边栏背景
.navbar, .sidebar-container {
  background-color: var(--nav-bg) !important;
  transition: all 0.3s;
}

// 侧边栏菜单适配
.sidebar-container {
  .el-menu { background: transparent !important; border: none; }
  .el-menu-item, .el-submenu__title {
    color: var(--nav-text) !important;
    opacity: 0.8;
    &:hover { opacity: 1; background-color: rgba(255,255,255,0.08) !important; }
  }
  .el-menu-item.is-active {
    opacity: 1;
    background-color: rgba(var(--current-theme-rgb), 0.1) !important;
    color: var(--current-theme) !important;
    &::after {
      content: ""; position: absolute; left: 0; top: 0; width: 3px; height: 100%;
      background: var(--current-theme); box-shadow: 2px 0 10px var(--current-theme);
    }
  }
}

// 标签页样式微调（让背景更干净）
.tags-view-container {
  background-color: var(--nav-bg) !important;
  border-bottom: 1px solid rgba(0,0,0,0.05);
  .tags-view-item {
    background: rgba(255,255,255,0.05) !important;
    color: var(--nav-text) !important;
    border: 1px solid rgba(255,255,255,0.1) !important;
    &.active {
      background-color: var(--current-theme) !important;
      color: #fff !important; border-color: var(--current-theme) !important;
    }
  }
}

// 主内容区逻辑适配
.main-container {
  background-color: var(--app-main-bg) !important;
}

.app-main {
  padding: 16px;
  background-color: transparent !important;

  /* 业务卡片统一优化 */
  .el-card {
    background-color: var(--card-bg) !important;
    border: 1px solid var(--card-border) !important;
    box-shadow: 0 2px 12px 0 rgba(0,0,0,0.03) !important;
    border-radius: 8px;
    color: var(--text-main) !important;

    .el-card__header {
      color: var(--text-title) !important;
      border-bottom: 1px solid var(--card-border) !important;
      font-weight: 600;
    }
  }

  /* 表格样式适配 */
  .el-table {
    background-color: transparent !important;
    color: var(--text-main) !important;
    tr, th { background-color: transparent !important; }
    .el-table__header th {
      background-color: rgba(0,0,0,0.02) !important;
      color: var(--text-title);
    }
    td { border-bottom: 1px solid var(--card-border) !important; }
  }
}

/* --- 3. 针对不同色彩倾向的细节修正 --- */

// 深色背景下的卡片投影修正
.theme-tech, .theme-cyber, .theme-dark {
  .app-main .el-card {
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.4) !important;
  }
}

// 亮黄/白色背景下的文字可读性修正
.theme-warm, .theme-light {
  .navbar { border-bottom: 1px solid rgba(0,0,0,0.05) !important; }
}

// 面包屑颜色自动切换
.theme-tech, .theme-business, .theme-organic, .theme-cyber, .theme-morandi, .theme-monochrome, .theme-dark {
  .navbar {
    .el-breadcrumb__inner, .el-breadcrumb__separator, .no-redirect {
      color: var(--nav-text) !important;
      opacity: 0.9;
    }
  }
}
</style>
