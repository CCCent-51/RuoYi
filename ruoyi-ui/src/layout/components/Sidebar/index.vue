<template>
  <div class="sidebar-wrapper" :class="[settings.sideTheme, {'has-logo': showLogo}]">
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

    <div class="system-card-container">
      <div class="art-card" :class="{ 'is-collapse': isCollapse }">
        <div class="fluid-bg"></div>
        <div class="card-content">
          <template v-if="!isCollapse">
            <div class="art-header">
              <div class="btn-group">
                <div class="art-btn" @click="handleUpdateSource">
                  <i class="el-icon-refresh-right"></i>
                  <span>更新源码</span>
                </div>
                <div class="art-btn special" :style="{ backgroundColor: settings.theme }" @click="handleOnlineManage">
                  <i class="el-icon-monitor"></i>
                  <span>在线管理</span>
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
                <div class="progress-bar" :style="{ width: downloadPercent, backgroundColor: settings.theme }"></div>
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
          </template>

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
                  <el-button slot="append" @click="handleActivate">验证</el-button>
                </el-input>
              </div>
            </div>
            <div slot="reference">
              <div class="art-trigger" v-if="!isCollapse">
                <div class="status-wrap">
                  <span class="dot" :class="{'active': isActivated}"></span>
                  <span class="status-text">{{ isActivated ? '授权生效中' : '系统待激活' }}</span>
                </div>
                <span class="ver-tag">v0.0.4</span>
              </div>
              <div class="art-mini-trigger" v-else :class="{'active': isActivated}">
                <i class="el-icon-collection-tag"></i>
              </div>
            </div>
          </el-popover>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions, mapGetters, mapState } from "vuex"
import Logo from "./Logo"
import SidebarItem from "./SidebarItem"
import variables from "@/assets/styles/variables.scss"
import {fingerprintGenerator} from '@/utils/fingerprint'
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
      const total = this.licenseStats.maxDownloads; // 假设总次数是100，或者从后端获取总额
      const remaining = this.licenseStats.remainingDownloads || 0;
      // 计算剩余百分比并限制在 0-100 之间
      const percent = Math.min(Math.max((remaining / total) * 100, 0), 100);
      return percent + '%';
    }
  },
  data() {
    return {
      wsUrl: process.env.VUE_APP_BASE_API + '/ws/tracker',
      stompClient: null,
      hardwareFingerprint: '',
      activationCode: '',
      activating: false
    }
  },
  watch: {
    isActivated: {
      handler(val) {
        if (val === false) {
          this.$notify({
            title: '系统激活提醒', message: '当前系统处于未授权状态，部分功能受限。', type: 'warning', duration: 4000, position: 'bottom-right'
          });
        }
      },
      immediate: true
    }
  },
  mounted() { this.initOnlineStats(); this.initFingerprint(); },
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
/* 核心布局，移除所有对 Scss 变量的依赖，防止编译错误 */
.sidebar-wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
  transition: all 0.3s;

  // 深色主题：定义背景和文字颜色
  &.theme-dark {
    background-color: #304156 !important;
    color: #bfcbd9 !important; // 浅灰色文字
    ::v-deep .el-menu { background-color: #304156 !important; border: none; }
  }

  // 浅色主题：定义背景和文字颜色
  &.theme-light {
    background-color: #ffffff !important;
    color: #333333 !important; // 深色文字
    ::v-deep .el-menu { background-color: #ffffff !important; border: none; }
  }
}

.menu-scrollbar { flex: 1; min-height: 0; }
.system-card-container { padding: 12px 14px; flex-shrink: 0; }

/* 艺术卡片样式适配 */
.art-card {
  position: relative;
  border-radius: 14px;
  overflow: hidden;
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  border: 1px solid transparent;

  .theme-light & {
    background: rgba(0, 0, 0, 0.04);
    border-color: rgba(0, 0, 0, 0.05);
    .label { color: #909399; }
    .value { color: #333; }
    .art-btn:not(.special) { background: #fff; color: #666; border: 1px solid #eee; }
    .art-trigger { background: #fff; border: 1px solid #eee; .status-text { color: #333; } }
  }

  .theme-dark & {
    background: rgba(255, 255, 255, 0.08);
    border-color: rgba(255, 255, 255, 0.1);
    .label { color: #abb1ba; }
    .value { color: #ffffff; }
    .art-btn:not(.special) { background: rgba(255,255,255,0.1); color: #eee; border: none; }
    .art-trigger { background: rgba(0,0,0,0.2); border: 1px solid rgba(255,255,255,0.1); .status-text { color: #eee; } }
  }

  &.is-collapse { background: transparent !important; border: none; }
}

/* 装饰背景动画 */
.fluid-bg {
  position: absolute;
  top: -40%; left: -40%; width: 180%; height: 180%;
  background: radial-gradient(circle at center, #89f7fe 0%, #66a6ff 40%, #fbc2eb 100%);
  opacity: 0.12;
  filter: blur(30px);
  animation: rotateFluid 20s linear infinite;
}

@keyframes rotateFluid { to { transform: rotate(360deg); } }

.card-content { position: relative; z-index: 1; padding: 14px; }

/* 按钮、面板等通用样式 */
.art-header .btn-group {
  display: flex; gap: 8px; margin-bottom: 12px;
  .art-btn {
    flex: 1; height: 32px; font-size: 11px; display: flex; align-items: center; justify-content: center; gap: 4px;
    border-radius: 8px; cursor: pointer; transition: 0.2s;
  }
}

.art-data-panel {
  margin-bottom: 12px;
  .data-row {
    display: flex; justify-content: space-between; align-items: baseline;
    .label { font-size: 11px; }
    .value { font-size: 22px; font-weight: 700; }
  }
  .art-progress {
    height: 4px; background: rgba(144, 147, 153, 0.1); border-radius: 2px; margin-top: 6px;
    .progress-bar { height: 100%; border-radius: 2px; }
  }
}

.art-footer-info {
  font-size: 10px; color: #909399; margin-bottom: 10px;
  .info-item { display: flex; align-items: center; gap: 5px; margin-bottom: 4px; }
}

.art-trigger {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 10px; border-radius: 10px; cursor: pointer;
  .status-wrap {
    display: flex; align-items: center; gap: 8px;
    .dot { width: 8px; height: 8px; border-radius: 50%; background: #909399; }
    .dot.active { background: #67c23a; box-shadow: 0 0 6px #67c23a; }
    .status-text { font-size: 12px; font-weight: 600; }
  }
  .ver-tag { font-size: 10px; opacity: 0.5; }
}
</style>
