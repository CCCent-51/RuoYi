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
              <span>到期: {{ licenseStats.tokenExpiryDate || '2026-12-20' }}</span>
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
    downloadPercent() {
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
      // 延迟 500ms 触发，给用户一个缓冲时间观察动画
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

  // 主题配色逻辑
  &.theme-light {
    background-color: #ffffff !important;
    --menu-text: #666;
    ::v-deep .el-menu { background-color: #ffffff !important; border: none; }
    ::v-deep .el-menu-item, ::v-deep .el-submenu__title { color: #333 !important; }
    .label { color: #666; }
    .value { color: #111; }
    .art-trigger { background: rgba(0,0,0,0.04); }
  }

  &.theme-dark {
    --menu-text: #abb1ba;
    background-color: #304156 !important;
    ::v-deep .el-menu { background-color: #304156 !important; border: none; }
    ::v-deep .el-menu-item, ::v-deep .el-submenu__title { color: #bfcbd9 !important; }
    .label { color: #abb1ba; }
    .value { color: #ffffff; }
    .art-trigger { background: rgba(255,255,255,0.08); }
  }

  &.theme-black {
    --menu-text: #abb1ba;
    background-color: #001529 !important;
    ::v-deep .el-menu { background-color: #001529 !important; border: none; }
    ::v-deep .el-menu-item, ::v-deep .el-submenu__title { color: #bfcbd9 !important; }
    .label { color: #abb1ba; }
    .value { color: #ffffff; }
    .art-trigger { background: rgba(255,255,255,0.08); }
  }

  &.theme-purple {
    --menu-text: #c0b3d8;
    background-color: #1a0b2e !important;
    ::v-deep .el-menu { background-color: #1a0b2e !important; border: none; }
    ::v-deep .el-menu-item, ::v-deep .el-submenu__title { color: #d1c4e9 !important; }
    .label { color: #c0b3d8; }
    .value { color: #ffffff; }
    .art-trigger { background: rgba(255,255,255,0.08); }
  }

  &.theme-sea {
    --menu-text: #40a9ff;
    background-color: #f0f5ff !important;
    ::v-deep .el-menu { background-color: #f0f5ff !important; border: none; }
    ::v-deep .el-menu-item, ::v-deep .el-submenu__title { color: #003a8c !important; }
    .label { color: #40a9ff; }
    .value { color: #003a8c; }
  }

  // --- 新增：森野绿 (深色系) ---
  &.theme-green {
    --menu-text: #95de64;
    background-color: #1b3d32 !important;
    ::v-deep .el-menu { background-color: #1b3d32 !important; border: none; }
    ::v-deep .el-menu-item, ::v-deep .el-submenu__title { color: #d9f7be !important; }
    .label { color: #95de64; }
    .value { color: #ffffff; }
  }

  // --- 新增：霞光橙 (深色系/暖色) ---
  &.theme-orange {
    --menu-text: #ffbb96;
    background-color: #4d2600 !important;
    ::v-deep .el-menu { background-color: #4d2600 !important; border: none; }
    ::v-deep .el-menu-item, ::v-deep .el-submenu__title { color: #ffd8bf !important; }
    .label { color: #ffbb96; }
    .value { color: #ffffff; }
  }
}

.menu-scrollbar { flex: 1; min-height: 0; }

/* 容器：解决“变窄”的关键 */
.system-card-container {
  width: 100%;
  padding: 16px; // 左右留白一致
  box-sizing: border-box;
  flex-shrink: 0;
}

/* 艺术卡片：强化玻璃质感 */
.art-card {
  position: relative;
  width: 100%;
  border-radius: 16px;
  overflow: hidden;
  box-sizing: border-box;
  background: linear-gradient(135deg,
    rgba(var(--theme-rgb), 0.18) 0%,
    rgba(var(--theme-rgb), 0.05) 100%);
  border: 1px solid rgba(var(--theme-rgb), 0.2);
  backdrop-filter: blur(12px);
  box-shadow: 0 10px 25px -5px rgba(var(--theme-rgb), 0.2);
  transition: all 0.4s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 15px 35px -5px rgba(var(--theme-rgb), 0.3);
  }
}

/* 流体动画背景 */
.fluid-bg {
  position: absolute;
  top: -60%; left: -60%; width: 220%; height: 220%;
  background: radial-gradient(circle at center,
    rgba(var(--theme-rgb), 0.2) 0%,
    transparent 65%
  );
  animation: rotate 20s linear infinite;
  z-index: 0;
}

@keyframes rotate { to { transform: rotate(360deg); } }

.card-content { position: relative; z-index: 1; padding: 16px; }

/* 按钮组 */
.art-header .btn-group {
  display: flex; gap: 8px; margin-bottom: 16px;
  .art-btn {
    flex: 1; height: 32px; font-size: 11px; display: flex; align-items: center; justify-content: center; gap: 4px;
    border-radius: 8px; cursor: pointer; transition: 0.3s;
    background: rgba(var(--theme-rgb), 0.1);
    color: var(--settings-theme);
    border: 1px solid rgba(var(--theme-rgb), 0.1);

    &.special {
      color: #fff; border: none;
      box-shadow: 0 4px 10px rgba(var(--theme-rgb), 0.3);
    }
    &:hover {
      transform: translateY(-2px); // 按钮整体上浮
      filter: brightness(1.1);

      i {
        animation: icon-bounce 0.5s ease;
        filter: drop-shadow(0 0 4px rgba(255, 255, 255, 0.5));
      }
    }
  }
}

/* 数据展示区 */
.art-data-panel {
  margin-bottom: 16px;
  .data-row {
    display: flex; justify-content: space-between; align-items: center;
    margin-bottom: 4px;
    .label { font-size: 11px; font-weight: 500; }
    .value { font-size: 20px; font-weight: 800; letter-spacing: -0.5px; }
  }
  .label {
    color: var(--menu-text) !important; // 使用变量，确保深浅主题都清晰
    opacity: 0.9;
  }
  .value {
    color: #ffffff !important; // 数字保持纯白高亮
    text-shadow: 0 2px 4px rgba(0,0,0,0.2);
  }
  .art-progress {
    height: 6px; // 稍微加粗一点点，更有质感
    background: rgba(var(--theme-rgb), 0.1);
    border-radius: 10px;
    margin-top: 8px;
    overflow: hidden;
    position: relative;

    .progress-bar {
      height: 100%;
      border-radius: 10px;
      /* 核心：1.5秒的超丝滑过渡动画 */
      transition: width 1.2s ease-out;
      position: relative;
      box-shadow: 0 0 10px rgba(var(--theme-rgb), 0.5);

      /* 增加一个流光掠过的效果 */
      &::after {
        content: "";
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: linear-gradient(
            90deg,
            rgba(255, 255, 255, 0) 0%,
            rgba(255, 255, 255, 0.4) 50%,
            rgba(255, 255, 255, 0) 100%
        );
        animation: progress-shimmer 2s infinite;
      }
    }
  }

  /* 定义流光动画 */
  @keyframes progress-shimmer {
    0% { transform: translateX(-100%); }
    100% { transform: translateX(100%); }
  }
}

/* 底部信息 */
.art-footer-info {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px; // 每一项之间的间距

  // 关键：确保这里能读取到变量，并设置基础字体大小
  color: var(--menu-text, #fff) !important;
  opacity: 0.8;
  font-size: 11px;

  .info-item {
    display: flex;
    align-items: center;
    gap: 6px;

    i {
      font-size: 13px;
      opacity: 0.9;
    }

    span {
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }
  }
}

/* 触发按钮 */
.art-trigger {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 12px; border-radius: 10px; cursor: pointer;
  border: 1px solid rgba(var(--theme-rgb), 0.1);
  transition: 0.3s;

  &:hover { background: rgba(var(--theme-rgb), 0.1); }

  .status-wrap {
    display: flex; align-items: center; gap: 8px;
    .dot { width: 7px; height: 7px; border-radius: 50%; background: #909399; }
    .dot.active { background: #67c23a; box-shadow: 0 0 8px #67c23a; }
    .status-text { font-size: 12px; font-weight: 600; }
  }
  .ver-tag { font-size: 10px; opacity: 0.4; }
}

/* 折叠状态样式 */
.mini-card-trigger {
  padding: 10px 0;
  display: flex;
  justify-content: center;
}
.art-mini-trigger {
  width: 36px; height: 36px; border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  background: rgba(var(--theme-rgb), 0.1);
  color: var(--settings-theme);
  font-size: 18px; cursor: pointer;
  &.active { color: #67c23a; border: 1px solid rgba(103, 194, 58, 0.3); }
}
</style>
