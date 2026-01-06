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
    // 计算属性：将当前主题色转化为 RGB，供全系统发光、渐变效果使用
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
/* 局部样式：处理 Layout 基础布局（无需改动） */
@import "~@/assets/styles/mixin.scss";
@import "~@/assets/styles/variables.scss";

.app-wrapper {
  @include clearfix;
  position: relative; height: 100%; width: 100%;
}
.main-container {
  height: 100vh; // 强制等于视口高度
  overflow: hidden; // 禁止外层容器滚动
  transition: margin-left .28s, background-color .3s;
  margin-left: #{$base-sidebar-width};
  position: relative;
  display: flex;
  flex-direction: column; // 纵向排列 header 和 main
}
.fixed-header {
  position: fixed; top: 0; right: 0; z-index: 9;
  width: calc(100% - #{$base-sidebar-width}); transition: width 0.28s;
}
.hideSidebar .main-container { margin-left: 54px; }
.hideSidebar .fixed-header { width: calc(100% - 54px); }
</style>

<style lang="scss">
/* --- 全局主题个性化定制方案 --- */

/* 1. 核心配色变量定义 (增加层级感) */
/* 逻辑：Nav 颜色比 Sidebar 稍浅 5%，文字对比度增强 */
.theme-light  { --nav-bg: #ffffff; --nav-text: #333; --menu-text: #666; --menu-active: #f0f7ff; }
.theme-dark   { --nav-bg: #3a4b5f; --nav-text: #ffffff; --menu-text: #afbac7; --menu-active: rgba(24, 144, 255, 0.15); }
.theme-black  { --nav-bg: #142334; --nav-text: #ffffff; --menu-text: #a6adb4; --menu-active: rgba(255, 255, 255, 0.1); }
.theme-purple { --nav-bg: #261245; --nav-text: #ffffff; --menu-text: #b1a0cf; --menu-active: rgba(138, 43, 226, 0.2); }
.theme-sea    { --nav-bg: #f5f8ff; --nav-text: #003a8c; --menu-text: #597ef7; --menu-active: #e6f7ff; }
.theme-green  { --nav-bg: #244d3f; --nav-text: #ffffff; --menu-text: #a7c4ba; --menu-active: rgba(66, 185, 131, 0.15); }
.theme-orange { --nav-bg: #5d320a; --nav-text: #ffffff; --menu-text: #d4b59a; --menu-active: rgba(255, 165, 0, 0.15); }

.theme-light, .theme-sea {
  --breadcrumb-text: #97a8be;   /* 浅灰 */
  --breadcrumb-active: #333333; /* 深黑 */
}
/* --- 2. 深色主题：文字用浅色/白色 --- */
.theme-dark, .theme-black, .theme-purple, .theme-green, .theme-orange {
  --breadcrumb-text: rgba(255, 255, 255, 0.65); /* 半透明白 */
  --breadcrumb-active: #ffffff;                 /* 纯白 */
}
.theme-light  { --app-main-bg: #f0f2f5; }
.theme-sea    { --app-main-bg: #f5f8ff; }
.theme-dark   { --app-main-bg: #f0f2f5; }
.theme-purple { --app-main-bg: #f5f3f7; }
.theme-green  { --app-main-bg: #f2f7f2; }
.theme-orange { --app-main-bg: #f7f4f0; }
.theme-black  { --app-main-bg: #f0f2f5; }

/* 顺便优化一下这些主题下 Navbar 的文字颜色 */
.theme-light, .theme-sea { --nav-text: #333; }
.theme-dark, .theme-black, .theme-purple, .theme-green, .theme-orange { --nav-text: #fff; }
/* 2. 菜单项样式重刻 (解决选中反白和文字太浅) */
.sidebar-container {
  .el-menu {
    border: none !important;
    background: transparent !important;
  }

  // 未选中文字颜色增强
  .el-menu-item, .el-submenu__title {
    color: var(--menu-text) !important;
    i { color: inherit !important; opacity: 0.8; }
    &:hover {
      background-color: var(--menu-active) !important;
      color: #fff !important;
    }
  }

  // 选中项效果：左侧边框 + 浅色背景
  .el-menu-item.is-active {
    background-color: var(--menu-active) !important;
    color: var(--current-theme) !important; // 选中时显示主题色
    font-weight: bold;
    border-left: 3px solid var(--current-theme);

    &::before {
      content: ""; position: absolute; left: 0; width: 3px; height: 100%;
      background: var(--current-theme); box-shadow: 0 0 8px var(--current-theme);
    }
  }
}

/* 3. Navbar 样式优化 (增加区分度) */
.navbar {
  background-color: var(--nav-bg) !important;
  backdrop-filter: blur(8px); // 增加磨砂感
  border-bottom: 1px solid rgba(0,0,0,0.05) !important;
  transition: all 0.3s;

  .hamburger-container .hamburger { fill: var(--nav-text) !important; }

  .breadcrumb-container .el-breadcrumb__inner,
  .breadcrumb-container .no-redirect {
    color: var(--nav-text) !important;
    font-weight: 500;
    opacity: 0.9;
  }

  .right-menu .right-menu-item {
    color: var(--nav-text) !important;
    &.hover-effect:hover { background: rgba(255,255,255,0.1) !important; }
  }
  .user-nickname { color: var(--nav-text) !important; opacity: 0.9; }
}

/* 4. TagsView 标签页样式 */
.tags-view-container {
  background-color: var(--nav-bg) !important;
  opacity: 0.95;
  border-bottom: 1px solid rgba(0,0,0,0.05) !important;

  .tags-view-item {
    background: rgba(255,255,255,0.05) !important;
    border: 1px solid rgba(255,255,255,0.1) !important;
    color: var(--nav-text) !important;

    &.active {
      background-color: var(--current-theme) !important;
      border-color: var(--current-theme) !important;
      color: #fff !important;
      box-shadow: 0 2px 10px rgba(var(--current-theme-rgb), 0.4);
    }
  }
}

.app-wrapper {
  .main-container {
    background-color: var(--app-main-bg) !important;
    transition: background-color 0.3s;
  }

  /* 穿透 AppMain 内部可能的白色背景块 */
  .app-main {
    background-color: transparent !important;

    /* 针对页面内常见的 el-card（卡片）进行沉浸式处理 */
    &:not(.theme-light) {
      .el-card {
        background-color: rgba(255, 255, 255, 0.9) !important; // 让卡片透出一点底色感
        border: 1px solid rgba(var(--current-theme-rgb), 0.1) !important;
      }
    }
  }
}
</style>
