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
/* --- 1. 标准化五大主题变量（精致微调版） --- */

// 极简纯白 (theme-light)
.theme-light {
  --nav-bg: #ffffff; --nav-text: #333333; --app-main-bg: #f0f2f5;
  --card-bg: #ffffff; --card-border: #f0f0f0; --text-main: #666666; --text-title: #333333;
}

// 莫兰迪文艺 (theme-morandi)
.theme-morandi {
  --nav-bg: #94A3B8; --nav-text: #ffffff; --app-main-bg: #f1f5f9;
  --card-bg: #ffffff; --card-border: #e2e8f0; --text-main: #64748b; --text-title: #334155;
}

// 暮色紫调 (theme-twilight)
.theme-twilight {
  --nav-bg: #312E81; --nav-text: #eef2ff; --app-main-bg: #f5f3ff;
  --card-bg: #ffffff; --card-border: #e0e7ff; --text-main: #4338ca; --text-title: #1e1b4b;
}

// 赛博深色 (theme-cyber)
.theme-cyber {
  --nav-bg: #09090B; --nav-text: #bc13fe; --app-main-bg: #000000;
  --card-bg: #121212; --card-border: #bc13fe33; --text-main: #765ef4; --text-title: #bc13fe;
}

// 深邃之黑 (theme-dark)
.theme-dark {
  --nav-bg: #000000; --nav-text: #ffffff; --app-main-bg: #0a0a0a;
  --card-bg: #1a1a1a; --card-border: #262626; --text-main: #a3a3a3; --text-title: #ffffff;
}

/* --- 2. 布局样式核心适配 --- */

// 导航栏背景适配
.navbar {
  background-color: var(--nav-bg) !important;
  color: var(--nav-text) !important;
  transition: all 0.3s;
}

// 侧边栏整体适配
.sidebar-container {
  background-color: var(--nav-bg) !important;
  transition: all 0.3s;

  .el-menu { background: transparent !important; border: none; }

  // 非选中态菜单颜色
  .el-menu-item, .el-submenu__title {
    color: var(--nav-text) !important;
    opacity: 0.8;
    &:hover { opacity: 1; background-color: rgba(255,255,255,0.08) !important; }
  }

  // 侧边栏折叠后的 Logo 容器颜色同步
  .sidebar-logo-container {
    background-color: var(--nav-bg) !important;
  }
}

// 标签页（TagsView）样式微调
.tags-view-container {
  background-color: var(--nav-bg) !important;
  border-bottom: 1px solid rgba(0,0,0,0.05);
  .tags-view-item {
    background: rgba(255,255,255,0.08) !important;
    color: var(--nav-text) !important;
    border: 1px solid rgba(0,0,0,0.05) !important;
    &.active {
      background-color: var(--current-theme) !important;
      color: #fff !important;
      border-color: var(--current-theme) !important;
    }
  }
}

// 主内容区逻辑适配
.main-container {
  background-color: var(--app-main-bg) !important;
}

.app-main {
  background-color: transparent !important;

  /* 业务卡片统一优化 */
  .el-card {
    background-color: var(--card-bg) !important;
    border: 1px solid var(--card-border) !important;
    box-shadow: 0 2px 12px 0 rgba(0,0,0,0.03) !important;
    color: var(--text-main) !important;

    .el-card__header {
      color: var(--text-title) !important;
      border-bottom: 1px solid var(--card-border) !important;
    }
  }

  /* 表格样式适配 */
  .el-table {
    background-color: transparent !important;
    color: var(--text-main) !important;
    tr, th { background-color: transparent !important; }
    .el-table__header th {
      background-color: rgba(0,0,0,0.03) !important;
      color: var(--text-title);
    }
    td { border-bottom: 1px solid var(--card-border) !important; }
    &::before { background-color: var(--card-border) !important; }
  }
}

/* --- 3. 针对不同色彩倾向的细节修正 --- */

// 深色背景主题下的组件微调 (Cyber, Dark, Twilight)
[class*="theme-cyber"], [class*="theme-dark"], [class*="theme-twilight"] {
  .navbar, .sidebar-container {
    box-shadow: none !important;
  }

  // 输入框适配
  .el-input__inner, .el-textarea__inner {
    background-color: rgba(255, 255, 255, 0.05) !important;
    border-color: var(--card-border) !important;
    color: #0095ff !important;
  }

  // 面包屑颜色自动切换
  .el-breadcrumb__inner, .el-breadcrumb__separator, .no-redirect {
    color: var(--nav-text) !important;
    opacity: 0.9;
  }
}

// 极简白主题细节修复
.theme-light {
  .navbar { border-bottom: 1px solid #f0f0f0 !important; }
  .sidebar-container { border-right: 1px solid #f0f0f0 !important; }
}

/* 统一滚动条样式（可选，让深色模式不穿帮） */
::-webkit-scrollbar { width: 6px; height: 6px; }
::-webkit-scrollbar-thumb {
  border-radius: 10px;
  background: rgba(144, 147, 153, 0.3);
}
::-webkit-scrollbar-track { background: transparent; }
</style>
