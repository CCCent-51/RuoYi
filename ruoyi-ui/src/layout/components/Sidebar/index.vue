<template>
  <div class="sidebar-wrapper"
       :style="{ '--theme-rgb': themeRgb, '--settings-theme': settings.theme }"
       :class="[settings.sideTheme]">

    <div v-if="showLogo" class="logo-section">
      <logo :collapse="isCollapse" />
    </div>

    <el-scrollbar wrap-class="scrollbar-wrapper" class="menu-scrollbar">
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :unique-opened="true"
        :active-text-color="settings.theme"
        :collapse-transition="false"
        mode="vertical"
      >
        <sidebar-item
          v-for="(route, index) in sidebarRouters"
          :key="route.path + index"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>

    <div class="system-card-container" v-if="!isCollapse">
      <div class="art-card">
        <div class="fluid-bg"></div>

        <div class="card-content">
          <div class="art-header">
            <div class="btn-group">
              <div class="art-btn shadow-sm" @click="handleUpdateSource">
                <i class="el-icon-refresh-right"></i>
                <span>同步</span>
              </div>
              <div class="art-btn special shadow-sm" :style="{ backgroundColor: settings.theme }" @click="handleOnlineManage">
                <i class="el-icon-monitor"></i>
                <span>管理</span>
              </div>
            </div>
          </div>

          <div class="art-data-panel">
            <div class="data-row">
              <span class="label">前台在线</span>
              <span class="value">{{ licenseStats.frontOnline || 0 }}</span>
            </div>
            <div class="data-row">
              <span class="label">后台在线</span>
              <span class="value">{{ licenseStats.backendOnline || 0 }}</span>
            </div>
            <div class="art-progress">
              <div class="progress-bar"
                   :style="{
                   width: internalPercent,
                   backgroundColor: settings.theme
                 }">
              </div>
            </div>
          </div>

          <div class="art-footer-info">
            <div class="info-item">
              <i class="el-icon-date"></i>
              <span>到期: {{ licenseStats.tokenExpiryDate || '未激活' }}</span>
            </div>
            <div class="info-item">
              <i class="el-icon-download"></i>
              <span>剩余: {{ licenseStats.remainingDownloads || 0 }} 次</span>
            </div>
          </div>

          <el-popover placement="right-end" width="320" trigger="hover" popper-class="art-premium-popper" @show="initFingerprint">
            <div class="art-panel">
              <div class="panel-header">
                <span class="title">系统授权验证</span>
                <el-tag :type="isActivated ? 'success' : 'danger'" size="mini">
                  {{ isActivated ? '正式授权' : '尚未激活' }}
                </el-tag>
              </div>
              <div class="input-wrap">
                <el-input v-model="activationCode" placeholder="激活码" size="small">
                  <el-button slot="append" @click="handleActivate" :loading="activating">验证</el-button>
                </el-input>
              </div>
            </div>
            <div slot="reference">
              <div class="art-trigger">
                <div class="status-wrap">
                  <span class="dot" :class="{'active': isActivated}"></span>
                  <span class="status-text">{{ isActivated ? '授权生效中' : '待激活' }}</span>
                </div>
                <span class="ver-tag">v0.0.4</span>
              </div>
            </div>
          </el-popover>
        </div>
      </div>
    </div>

    <div class="mini-card-trigger" v-if="isCollapse">
      <div class="art-mini-trigger" :class="{'active': isActivated}">
        <i class="el-icon-collection-tag"></i>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions, mapGetters, mapState } from "vuex"
import Logo from "./Logo"
import SidebarItem from "./SidebarItem"
import variables from "@/assets/styles/variables.scss"
import { fingerprintGenerator } from '@/utils/fingerprint'
import SockJS from "sockjs-client";
import Stomp from "stompjs";

export default {
  name: 'Sidebar',
  components: { SidebarItem, Logo },
  computed: {
    ...mapState(["settings"]),
    ...mapState({
      licenseStats: state => state.license.stats || {},
      isActivated: state => state.license.isActivated
    }),
    ...mapGetters(["sidebarRouters", "sidebar"]),
    activeMenu() {
      const route = this.$route;
      return route.meta.activeMenu || route.path;
    },
    showLogo() { return this.$store.state.settings.sidebarLogo },
    variables() { return variables },
    isCollapse() { return !this.sidebar.opened },
    targetPercent() {
      const total = this.licenseStats.maxDownloads || 100;
      const remaining = this.licenseStats.remainingDownloads || 0;
      const percent = Math.min(Math.max((remaining / total) * 100, 0), 100);
      return percent + '%';
    },
    themeRgb() {
      const hex = (this.settings.theme || '#1890ff').replace('#', '');
      const r = parseInt(hex.substring(0, 2), 16);
      const g = parseInt(hex.substring(2, 4), 16);
      const b = parseInt(hex.substring(4, 6), 16);
      return `${r}, ${g}, ${b}`;
    },
  },
  data() {
    return {
      wsUrl: process.env.VUE_APP_BASE_API + '/ws/tracker',
      stompClient: null,
      hardwareFingerprint: '',
      activationCode: '',
      activating: false,
      internalPercent: '0%',
    }
  },
  watch: {
    targetPercent(newVal) {
      this.internalPercent = newVal;
    }
  },
  mounted() {
    this.internalPercent = '0%';
    this.$nextTick(() => {
      setTimeout(() => {
        this.internalPercent = this.targetPercent;
      }, 500);
    });
    this.initOnlineStats();
    this.initFingerprint();
  },
  beforeDestroy() { this.cleanupOnlineStats(); },
  methods: {
    ...mapActions("license", ["getActivationDetail", "activateLicense"]),
    async initFingerprint() {
      if (!this.hardwareFingerprint) {
        this.hardwareFingerprint = await fingerprintGenerator.generateStableFingerprint();
      }
    },
    handleUpdateSource() { this.$message.success('同步成功'); },
    handleOnlineManage() { this.$router.push('/monitor/online'); },
    async handleActivate() {
      if (!this.activationCode) return;
      this.activating = true;
      try {
        const success = await this.activateLicense(this.activationCode);
        if (success) { window.location.reload(); }
      } finally { this.activating = false; }
    },
    initOnlineStats() { this.connectWebSocket(); },
    connectWebSocket() {
      const url = this.wsUrl.startsWith('http') ? this.wsUrl : window.location.origin + this.wsUrl;
      let socket = new SockJS(url);
      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = null;
      this.stompClient.connect({}, () => {
        this.stompClient.send("/app/request_online_stats", {}, JSON.stringify({timestamp: Date.now()}));
        this.subscribeToOnlineStats();
      }, () => { setTimeout(this.connectWebSocket, 5000); });
    },
    subscribeToOnlineStats() {
      if (!this.stompClient) return;
      this.stompClient.subscribe('/topic/online_stats', (message) => {
        const socketData = JSON.parse(message.body);
        this.$store.commit('license/SET_STATS', {
          backendOnline: socketData.backendOnline, frontOnline: socketData.frontOnline
        });
      });
    },
    cleanupOnlineStats() { if (this.stompClient) this.stompClient.disconnect(); }
  }
}
</script>

<style lang="scss" scoped>
.sidebar-wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;

  /* --- 九种主题背景色配置 --- */
  &.theme-tech       { background-color: #0F172A !important; }
  &.theme-business   { background-color: #1D4ED8 !important; }
  &.theme-organic    { background-color: #065F46 !important; }
  &.theme-cyber      { background-color: #09090B !important; }
  &.theme-morandi    { background-color: #94A3B8 !important; }
  &.theme-warm       { background-color: #FACC15 !important; }
  &.theme-monochrome { background-color: #374151 !important; }
  &.theme-light      { background-color: #FFFFFF !important; .label { color: #666 !important; } .value { color: #333 !important; } .info-item, .status-text { color: #666 !important; } }
  &.theme-dark       { background-color: #000000 !important; }

  /* 非浅色主题的通用文字颜色优化 */
  &:not(.theme-light):not(.theme-warm) {
    color: #ffffff !important; // 基础文字颜色

    ::v-deep {
      .el-menu-item, .el-submenu__title {
        color: rgba(255, 255, 255, 0.85) !important;
        i { color: rgba(255, 255, 255, 0.85) !important; }
      }

      /* 鼠标悬停时更亮 */
      .el-menu-item:hover, .el-submenu__title:hover {
        color: #ffffff !important;
        i { color: #ffffff !important; }
      }
    }
  }

  /* 针对暖阳色(黄色)的文字深色处理 */
  &.theme-warm {
    color: #1e293b !important;
    ::v-deep .el-menu-item, ::v-deep .el-submenu__title {
      color: #1e293b !important;
      i { color: #1e293b !important; }
    }
  }

  /* --- 深度覆盖 Element Menu 样式，实现全主题融合 --- */
  /* --- 深度重构菜单样式，提升高级感 --- */
  ::v-deep {
    /* 1. 基础背景透明化 */
    .el-menu {
      background-color: transparent !important;
      border: none;
    }

    /* 2. 菜单项通用样式：增加圆角和间距，形成“卡片感” */
    .el-menu-item, .el-submenu__title {
      height: 48px !important;
      line-height: 48px !important;
      margin: 4px 12px !important; // 上下间距 4px, 左右间距 12px
      border-radius: 10px !important; // 圆角化
      transition: all 0.3s cubic-bezier(0.25, 1, 0.5, 1) !important;
      color: inherit !important;
      opacity: 0.8;

      i, .svg-icon {
        color: inherit !important;
        margin-right: 12px;
        font-size: 16px;
        transition: transform 0.3s;
      }

      /* 悬浮效果：轻微提亮 */
      &:hover {
        background-color: rgba(255, 255, 255, 0.12) !important;
        opacity: 1;
        i, .svg-icon {
          transform: scale(1.1); // 图标微动
        }
      }
    }

    /* 3. 选中态重构：解决“亮块”问题 (核心) */
    .el-menu-item.is-active {
      /* 使用主色的低饱和度透明版作为背景，不再是死板的亮橙色 */
      background: linear-gradient(90deg,
        rgba(var(--theme-rgb), 0.2) 0%,
        rgba(var(--theme-rgb), 0.05) 100%) !important;

      color: var(--settings-theme) !important; // 文字颜色对齐主题色
      font-weight: 600;
      opacity: 1;

      /* 右侧精致指示点（可选，增加灵动感） */
      &::after {
        content: "";
        position: absolute;
        right: 12px;
        width: 4px;
        height: 4px;
        border-radius: 50%;
        background-color: var(--settings-theme);
        box-shadow: 0 0 8px var(--settings-theme);
      }
    }

    /* 4. 子菜单展开后的父级样式 */
    .el-submenu.is-active > .el-submenu__title {
      color: var(--settings-theme) !important;
      opacity: 1;
      font-weight: 600;
    }

    /* 5. 极简折叠状态适配 */
    .el-menu--collapse {
      .el-menu-item, .el-submenu__title {
        margin: 4px 4px !important;
        padding: 0 !important;
        text-align: center;
        justify-content: center;
        display: flex;
      }
      .svg-icon { margin-right: 0; }
    }

    /* --- 特殊主题适配 --- */

    // 白色主题：使用深色文字和灰色背景
    .theme-light & {
      .el-menu-item, .el-submenu__title {
        &:hover { background-color: #f5f7fa !important; }
      }
      .el-menu-item.is-active {
        background: rgba(var(--theme-rgb), 0.1) !important;
      }
    }

    // 暖阳色主题：对比度增强
    .theme-warm & {
      .el-menu-item.is-active {
        background: rgba(0, 0, 0, 0.06) !important;
        color: #000 !important;
        &::after { background-color: #000; box-shadow: none; }
      }
    }
  }
}

.menu-scrollbar { flex: 1; min-height: 0; }

.system-card-container {
  width: 100%;
  padding: 16px;
  box-sizing: border-box;
  flex-shrink: 0;
}

/* 艺术卡片 */
.art-card {
  position: relative;
  width: 100%;
  border-radius: 16px;
  overflow: hidden;
  box-sizing: border-box;
  background: linear-gradient(135deg,
    rgba(var(--theme-rgb), 0.2) 0%,
    rgba(var(--theme-rgb), 0.08) 100%);
  border: 1px solid rgba(var(--theme-rgb), 0.3);
  backdrop-filter: blur(12px);
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.2);
  transition: all 0.4s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 15px 35px -5px rgba(var(--theme-rgb), 0.4);
  }
}

.fluid-bg {
  position: absolute;
  top: -60%; left: -60%; width: 220%; height: 220%;
  background: radial-gradient(circle at center,
    rgba(var(--theme-rgb), 0.25) 0%,
    transparent 65%
  );
  animation: rotate 20s linear infinite;
  z-index: 0;
}

@keyframes rotate { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

.card-content { position: relative; z-index: 1; padding: 16px; }

.art-header .btn-group {
  display: flex; gap: 8px; margin-bottom: 16px;
  .art-btn {
    flex: 1; height: 32px; font-size: 11px; display: flex; align-items: center; justify-content: center; gap: 4px;
    border-radius: 8px; cursor: pointer; transition: 0.3s;
    background: rgba(255, 255, 255, 0.15);
    color: #fff;
    border: 1px solid rgba(255, 255, 255, 0.1);

    &.special {
      border: none;
      box-shadow: 0 4px 10px rgba(var(--theme-rgb), 0.4);
    }
    &:hover {
      transform: translateY(-2px);
      filter: brightness(1.2);
    }
  }
}

.art-data-panel {
  margin-bottom: 16px;
  .data-row {
    display: flex; justify-content: space-between; align-items: center;
    margin-bottom: 4px;
    .label { font-size: 11px; font-weight: 500; }
    .value { font-size: 20px; font-weight: 800; letter-spacing: -0.5px; }
  }

  .art-progress {
    height: 6px;
    background: rgba(0, 0, 0, 0.15);
    border-radius: 10px;
    margin-top: 8px;
    overflow: hidden;
    position: relative;

    .progress-bar {
      height: 100%;
      border-radius: 10px;
      transition: width 1.2s cubic-bezier(0.34, 1.56, 0.64, 1);
      position: relative;
      box-shadow: 0 0 10px rgba(var(--theme-rgb), 0.6);

      &::after {
        content: "";
        position: absolute;
        top: 0; left: 0; right: 0; bottom: 0;
        background: linear-gradient(90deg, transparent, rgba(255,255,255,0.4), transparent);
        animation: progress-shimmer 2s infinite;
      }
    }
  }
}

@keyframes progress-shimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

.art-footer-info {
  margin-top: 12px;
  margin-bottom: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 11px;

  .info-item {
    display: flex;
    align-items: center;
    gap: 6px;
    i { font-size: 13px; }
  }
}

.art-trigger {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 12px; border-radius: 10px; cursor: pointer;
  transition: 0.3s;

  .status-wrap {
    display: flex; align-items: center; gap: 8px;
    .dot { width: 7px; height: 7px; border-radius: 50%; background: #909399; }
    .dot.active { background: #67c23a; box-shadow: 0 0 8px #67c23a; }
    .status-text { font-size: 12px; font-weight: 600; }
  }
  .ver-tag { font-size: 10px; opacity: 0.5; }
}

.mini-card-trigger {
  padding: 10px 0;
  display: flex;
  justify-content: center;
}
.art-mini-trigger {
  width: 36px; height: 36px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  background: rgba(var(--theme-rgb), 0.15);
  color: var(--settings-theme);
  font-size: 18px; cursor: pointer;
  &.active { color: #67c23a; border: 1px solid rgba(103, 194, 58, 0.3); }
}

/* 针对 Collapse 状态下 Logo 的背景处理 */
.logo-section {
  background-color: transparent !important;
}
</style>
