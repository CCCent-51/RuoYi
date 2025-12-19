<template>
  <div :class="{'has-logo':showLogo}" :style="{ backgroundColor: variables.menuBackground }">
    <div v-if="showLogo" class="logo-section"><logo :collapse="isCollapse"/></div>

    <el-scrollbar :class="settings.sideTheme" wrap-class="scrollbar-wrapper">
      <el-menu :default-active="activeMenu" :collapse="isCollapse" :background-color="variables.menuBackground" :text-color="variables.menuColor" :active-text-color="settings.theme" mode="vertical">
        <sidebar-item v-for="(route, index) in sidebarRouters" :key="route.path + index" :item="route" :base-path="route.path" />
      </el-menu>
    </el-scrollbar>

    <div class="system-card-container">
      <div class="system-info-card" :class="{ 'is-collapse': isCollapse }">

        <div class="card-header" v-if="!isCollapse">
          <div class="card-actions">
            <button class="card-button" title="更新源码" @click="handleUpdateSource"><i class="el-icon-refresh"></i></button>
            <button class="card-button" title="在线管理" @click="handleOnlineManage"><i class="el-icon-user"></i></button>
          </div>
        </div>

        <div class="card-body">
          <div class="online-status-bar" v-if="!isCollapse">
            <span class="dot"></span>
            <span class="label">前台在线：</span>
            <span class="count">
              {{ (licenseStats && licenseStats.backendOnline || 0) }}
            </span>
          </div>
          <div class="online-status-bar" v-if="!isCollapse">
            <span class="dot"></span>
            <span class="label">总在线：</span>
            <span class="count">
              {{ (licenseStats && licenseStats.frontOnline || 0) + (licenseStats && licenseStats.backendOnline || 0) }}
            </span>
          </div>

          <el-popover placement="right-end" width="310" trigger="hover" popper-class="license-premium-popper" @show="initFingerprint">
            <div class="license-panel">
              <div class="panel-header">
                <i class="el-icon-medal-title"></i>
                <span class="title">授权管理</span>
                <el-tag :type="isActivated ? 'success' : 'danger'" size="mini" effect="plain" round>
                  {{ isActivated ? '正式授权' : '待激活' }}
                </el-tag>
              </div>

              <div class="detail-section" v-if="isActivated">
                <div class="detail-row">
                  <span>有效期至：</span>
                  <span class="val">{{ licenseStats.tokenExpiryDate || '永久' }}</span>
                </div>
                <div class="detail-row">
                  <span>剩余下载：</span>
                  <span class="val highlight">{{ licenseStats.remainingDownloads || 0 }} 次</span>
                </div>
              </div>

              <div class="action-input-area">
                <div class="label-row">{{ isActivated ? '续期授权' : '系统激活' }}</div>
                <el-input v-model="activationCode" placeholder="请输入激活码" size="small" :disabled="activating">
                  <el-button slot="append" type="primary" :loading="activating" @click="handleActivate">提交</el-button>
                </el-input>
              </div>
            </div>

            <div slot="reference">
              <div class="expiry-trigger" v-if="!isCollapse">
                <div class="trigger-top">
                  <span>授权状态</span>
                  <i class="el-icon-right"></i>
                </div>
                <div class="trigger-bottom" :class="{'inactive': !isActivated}">
                  {{ isActivated ? '已授权' : '立即激活' }}
                </div>
              </div>
              <div class="expiry-trigger-collapsed" v-else :class="{'inactive': !isActivated}">
                <i class="el-icon-medal"></i>
                <div class="status-dot" v-if="!isActivated"></div>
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
      licenseStats: state => state.license.stats,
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
    // 🚨 关键逻辑：如果系统变为“未激活”，给用户一个弹窗提示
    isActivated: {
      handler(val) {
        if (val === false) {
          this.$notify({
            title: '授权提醒',
            message: '系统当前处于未激活状态，请点击左下角勋章图标进行激活。',
            type: 'warning',
            duration: 0,
            position: 'bottom-right'
          });
        }
      },
      immediate: true
    }
  },
  mounted() {
    this.initOnlineStats();
    this.initFingerprint();
  },
  beforeDestroy() {
    this.cleanupOnlineStats()
  },
  methods: {
    ...mapActions("license", ["getActivationDetail", "activateLicense"]),

    async initFingerprint() {
      if (!this.hardwareFingerprint) {
        this.hardwareFingerprint = await fingerprintGenerator.generateStableFingerprint();
      }
    },
    async handleActivate() {
      if (!this.activationCode) return this.$message.warning('请输入激活码');
      this.activating = true;
      try {
        const success = await this.activateLicense(this.activationCode);
        if (success) {
          this.$message.success(this.isActivated ? '续期成功！' : '系统激活成功！');
          this.activationCode = '';
          window.location.reload();
        } else {
          this.$message.error('验证失败，请检查激活码');
        }
      } catch (e) {
        this.$message.error('请求接口失败');
      } finally {
        this.activating = false;
      }
    },
    handleUpdateSource() {
      this.$confirm('确定要更新源码吗？', '提示').then(() => {
        this.$message.success('指令已下发');
      })
    },
    handleOnlineManage() { this.$router.push('/monitor/online') },
    initOnlineStats() { this.connectWebSocket() },
    connectWebSocket() {
      const url = this.wsUrl.startsWith('http') ? this.wsUrl : window.location.origin + this.wsUrl;
      let socket = new SockJS(url);
      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = null;
      this.stompClient.connect({}, () => {
        this.stompClient.send("/app/request_online_stats", {}, JSON.stringify({timestamp: Date.now()}))
        this.subscribeToOnlineStats()
      }, (error) => {
        setTimeout(this.connectWebSocket, 5000);
      });
    },
    subscribeToOnlineStats() {
      if (!this.stompClient) return;
      this.stompClient.subscribe('/topic/online_stats', (message) => {
        const socketData = JSON.parse(message.body);
        this.$store.commit('license/SET_STATS', {
          backendOnline: socketData.backendOnline,
          frontOnline: socketData.frontOnline
        });
      })
    },
    cleanupOnlineStats() {
      if (this.stompClient) this.stompClient.disconnect();
    }
  }
}
</script>

<style lang="scss" scoped>
/* 针对 Sidebar 内部的布局修正 */
.system-card-container {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  padding: 10px;
  background: inherit;
  border-top: 1px solid rgba(255,255,255,0.05);
  z-index: 10;
}

.system-info-card {
  transition: all 0.3s;
  &.is-collapse {
    padding: 0;
    text-align: center;
  }
}

.expiry-trigger-collapsed {
  width: 36px;
  height: 36px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #fff;
  cursor: pointer;
  position: relative;
  background: rgba(255,255,255,0.1);
  border-radius: 8px;

  &.inactive {
    color: #f87171;
    background: rgba(248, 113, 113, 0.1);
  }

  .status-dot {
    position: absolute;
    top: -2px;
    right: -2px;
    width: 8px;
    height: 8px;
    background: #f87171;
    border-radius: 50%;
    border: 2px solid #304156;
  }
}

.expiry-trigger {
  padding: 12px;
  border-radius: 8px;
  background: rgba(255,255,255,0.05);
  border: 1px solid rgba(255,255,255,0.1);
  cursor: pointer;
  .trigger-top { display: flex; justify-content: space-between; font-size: 12px; color: rgba(255,255,255,0.5); }
  .trigger-bottom { margin-top: 4px; color: #fff; font-size: 13px; font-weight: bold; }
  .inactive { color: #f87171; }
}

.online-status-bar {
  display: flex; align-items: center; font-size: 12px; color: #67c23a; margin-bottom: 8px;
  .dot { width: 6px; height: 6px; background: #67c23a; border-radius: 50%; margin-right: 6px; box-shadow: 0 0 5px #67c23a; }
}

.card-actions {
  display: flex; gap: 8px; margin-bottom: 10px;
  .card-button {
    background: rgba(255,255,255,0.1); border: none; color: #fff; width: 28px; height: 28px;
    border-radius: 4px; cursor: pointer; &:hover { background: rgba(255,255,255,0.2); }
  }
}
</style>

<style lang="scss">
/* 🚨 弹窗 Premium 样式 (非 scoped) */
.license-premium-popper {
  padding: 0 !important;
  border-radius: 12px !important;
  border: none !important;
  box-shadow: 0 10px 40px rgba(0,0,0,0.2) !important;

  .license-panel {
    padding: 20px;
    background: #fff;
    .panel-header {
      display: flex; align-items: center; gap: 10px; margin-bottom: 15px;
      i { color: #e6a23c; font-size: 20px; }
      .title { flex: 1; font-weight: bold; color: #333; }
    }
    .detail-section {
      margin: 15px 0; border-top: 1px solid #eee; padding-top: 15px;
      .detail-row { display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 8px; }
      .highlight { color: #f56c6c; font-weight: bold; }
    }
    .action-input-area {
      .label-row { font-size: 12px; color: #666; margin-bottom: 8px; }
      .el-input-group__append {
        background-color: #409EFF !important; border-color: #409EFF !important; color: #fff !important;
        .el-button { color: #fff !important; }
      }
    }
  }
}
</style>
