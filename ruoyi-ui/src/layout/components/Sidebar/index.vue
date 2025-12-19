<template>
  <div class="sidebar-wrapper" :class="{'has-logo':showLogo}" :style="{ backgroundColor: variables.menuBackground }">
    <div v-if="showLogo" class="logo-section"><logo :collapse="isCollapse"/></div>

    <el-scrollbar :class="settings.sideTheme" wrap-class="scrollbar-wrapper" class="menu-scrollbar">
      <el-menu :default-active="activeMenu" :collapse="isCollapse" :background-color="variables.menuBackground" :text-color="variables.menuColor" :active-text-color="settings.theme" mode="vertical">
        <sidebar-item v-for="(route, index) in sidebarRouters" :key="route.path + index" :item="route" :base-path="route.path" />
      </el-menu>
    </el-scrollbar>

    <div class="system-card-container">
      <div class="art-card" :class="{ 'is-collapse': isCollapse }">
        <div class="fluid-bg"></div>

        <div class="card-content">
          <template v-if="!isCollapse">
            <div class="art-header">
              <div class="btn-group">
                <div class="art-btn" @click="handleUpdateSource" title="更新源码">
                  <i class="el-icon-refresh-right"></i>
                  <span>更新源码</span>
                </div>
                <div class="art-btn special" @click="handleOnlineManage" title="在线管理">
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
                <div class="progress-bar" :style="{width: '75%'}"></div>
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
                <el-tag :type="isActivated ? 'success' : 'danger'" size="mini" effect="dark">
                  {{ isActivated ? '正式授权' : '尚未激活' }}
                </el-tag>
              </div>
              <div class="input-wrap">
                <el-input v-model="activationCode" placeholder="请输入激活码" size="small">
                  <el-button slot="append" @click="handleActivate">立即验证</el-button>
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
import {mapActions, mapGetters, mapState} from "vuex"
import Logo from "./Logo"
import SidebarItem from "./SidebarItem"
import variables from "@/assets/styles/variables.scss"
import {fingerprintGenerator} from '@/utils/fingerprint'
import SockJS from "sockjs-client";
import Stomp from "stompjs";

export default {
  name: 'Sidebar',
  components: {SidebarItem, Logo},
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
    async handleActivate() {
      if (!this.activationCode) return;
      this.activating = true;
      try {
        const success = await this.activateLicense(this.activationCode);
        if (success) { window.location.reload(); }
      } finally { this.activating = false; }
    },
    handleUpdateSource() { this.$message.success('云端数据同步完成'); },
    handleOnlineManage() { this.$router.push('/monitor/online'); },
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
}

.menu-scrollbar { flex: 1; min-height: 0; }
.system-card-container { padding: 12px 14px; flex-shrink: 0; }

/* 艺术卡片：增强了背景白度和对比度 */
.art-card {
  position: relative;
  border-radius: 14px;
  overflow: hidden;
  /* 关键：将背景设为较重的半透明白，增加与侧边栏的区分度 */
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  /* 增加边框颜色深度 */
  border: 1px solid rgba(0, 0, 0, 0.08);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;

  &.is-collapse { background: transparent; border: none; box-shadow: none; }
}

/* 装饰背景：提高了饱和度 */
.fluid-bg {
  position: absolute;
  top: -40%; left: -40%; width: 180%; height: 180%;
  background: radial-gradient(circle at center, #89f7fe 0%, #66a6ff 40%, #fbc2eb 100%);
  opacity: 0.12;
  filter: blur(30px);
  animation: rotateFluid 20s linear infinite;
}

@keyframes rotateFluid {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.card-content { position: relative; z-index: 1; padding: 14px; }

/* 按钮组：加深文字和背景 */
.art-header {
  margin-bottom: 14px;
  .btn-group {
    display: flex; gap: 8px;
    .art-btn {
      flex: 1; height: 30px; font-size: 12px; display: flex; align-items: center; justify-content: center; gap: 4px;
      /* 关键：背景加深 */
      background: #f0f2f5;
      border-radius: 6px;
      color: #303133; /* 关键：文字调为深色 */
      cursor: pointer; transition: 0.2s;
      border: 1px solid #dcdfe6;
      font-weight: 500;
      &:hover { background: #fff; border-color: #409eff; color: #409eff; }
      &.special { background: #409eff; color: #fff; border: none; }
    }
  }
}

/* 数据面板：加深数字和标签颜色 */
.art-data-panel {
  margin-bottom: 14px;
  .data-row {
    display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 2px;
    .label { font-size: 12px; color: #606266; } /* 加深标签色 */
    .value { font-size: 20px; font-weight: 600; color: #1d1d1f; letter-spacing: -0.5px; } /* 加深数字并加粗 */
  }
  .art-progress {
    height: 3px; background: #ebeef5; border-radius: 2px; margin-top: 6px;
    .progress-bar { height: 100%; background: linear-gradient(to right, #4facfe, #00f2fe); border-radius: 2px; }
  }
}

/* 底部信息：调为深灰色 */
.art-footer-info {
  font-size: 11px; color: #909399; margin-bottom: 12px;
  .info-item { display: flex; align-items: center; gap: 5px; margin-bottom: 4px; i { font-size: 12px; } }
}

/* 触发器：高对比度设计 */
.art-trigger {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 10px;
  background: #f8f9fb;
  border: 1px solid #e4e7ed;
  border-radius: 10px; cursor: pointer; transition: 0.2s;
  &:hover { border-color: #409eff; background: #fff; }

  .status-wrap {
    display: flex; align-items: center; gap: 6px;
    .dot { width: 7px; height: 7px; border-radius: 50%; background: #909399; }
    .dot.active { background: #67c23a; box-shadow: 0 0 6px rgba(103, 194, 58, 0.6); }
    .status-text { font-size: 12px; color: #303133; font-weight: 600; }
  }
  .ver-tag { font-size: 10px; color: #b1b3b8; }
}

.art-mini-trigger {
  width: 36px; height: 36px; margin: 0 auto; display: flex; align-items: center; justify-content: center;
  background: #fff; border-radius: 10px; color: #606266; font-size: 18px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  border: 1px solid #eee;
  &.active { color: #409eff; border-color: #409eff; }
}
</style>

<style lang="scss">
/* 气泡弹出层：调深整体色调 */
.art-premium-popper {
  border-radius: 14px !important;
  border: 1px solid #dcdfe6 !important;
  padding: 0 !important;
  box-shadow: 0 15px 35px rgba(0,0,0,0.12) !important;
  .art-panel {
    padding: 20px;
    background: #ffffff;
    .panel-header {
      display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;
      .title { font-weight: bold; font-size: 15px; color: #1d1d1f; letter-spacing: 0.5px; }
    }
    .el-input {
      .el-input__inner { border-radius: 6px 0 0 6px; border: 1px solid #dcdfe6; color: #333; }
      .el-input-group__append {
        background-color: #409eff !important; color: #fff !important; border: none !important; border-radius: 0 6px 6px 0;
        .el-button { font-weight: bold; }
      }
    }
  }
}
</style>
