<template>
  <div :class="{'has-logo':showLogo}"
       :style="{ backgroundColor: settings.sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground }">
    <div v-if="showLogo" class="logo-section">
      <logo :collapse="isCollapse"/>
    </div>
    <el-scrollbar :class="settings.sideTheme" wrap-class="scrollbar-wrapper">
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :background-color="settings.sideTheme === 'theme-dark' ? variables.menuBackground : variables.menuLightBackground"
        :text-color="settings.sideTheme === 'theme-dark' ? variables.menuColor : variables.menuLightColor"
        :unique-opened="true"
        :active-text-color="settings.theme"
        :collapse-transition="false"
        mode="vertical"
      >
        <sidebar-item
          v-for="(route, index) in sidebarRouters"
          :key="route.path  + index"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>

    <div class="system-card-container" :class="{ 'is-collapse': isCollapse }">
      <div class="system-info-card">
        <div class="card-header">
          <div class="card-actions">
            <button class="card-button" @click="handleUpdateSource">
              <i class="el-icon-refresh"></i>
              <span v-if="!isCollapse">更新源码</span>
            </button>
            <button class="card-button" @click="handleOnlineManage">
              <i class="el-icon-user"></i>
              <span v-if="!isCollapse">在线管理</span>
            </button>
          </div>
        </div>

        <div class="card-body" v-if="!isCollapse">
          <div class="info-group">
            <div class="info-title">当前在线</div>
            <div class="info-item">
              <span class="info-label">后台在线：</span>
              <span class="info-value">
                <span class="online-badge"></span>
                {{ licenseStats.backendOnline || 0 }}
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">全部在线：</span>
              <span class="info-value">
                <span class="online-badge"></span>
                {{ (licenseStats.frontOnline || 0) + (licenseStats.backendOnline || 0) }}
              </span>
            </div>
          </div>

          <div class="expiry-section">
            <div class="expiry-label">授权状态</div>
            <div class="expiry-time" :class="{'text-danger': !licenseStats.tokenExpiryDate}">
              {{ licenseStats.tokenExpiryDate ? licenseStats.tokenExpiryDate : '未检测到授权信息' }}
            </div>
          </div>
        </div>

        <div class="card-footer" v-if="!isCollapse">
          <div class="footer-item">
            <span class="footer-label">剩余下载：</span>
            <span class="footer-value" :class="{'text-danger': (licenseStats.remainingDownloads || 0) <= 0}">
              {{ licenseStats.remainingDownloads || 0 }} / {{ licenseStats.maxDownloads || 0 }}
          </span>
          </div>
          <div class="footer-item">
            <span class="footer-label">版本：</span>
            <span class="footer-value">
              <span class="version-badge">v{{ stats.currentVersion }}</span>
            </span>
          </div>
        </div>

        <div class="card-collapsed" v-if="isCollapse">
          <div class="collapsed-icon">
            <i class="el-icon-pie-chart"></i>
          </div>
          <div class="collapsed-badge">{{ licenseStats.remainingDownloads }}</div>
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
import SockJS from "sockjs-client";
import Stomp from "stompjs";

export default {
  components: { SidebarItem, Logo },
  computed: {
    ...mapState(["settings"]),
    // 🚨 关键：直接监听 Vuex 里的 license 状态，这样任何组件修改下载量，这里都会实时变动
    ...mapState({
      licenseStats: state => state.license.stats
    }),
    ...mapGetters(["sidebarRouters", "sidebar"]),
    activeMenu() {
      const route = this.$route
      const { meta, path } = route
      if (meta.activeMenu) return meta.activeMenu
      return path
    },
    showLogo() {
      return this.$store.state.settings.sidebarLogo
    },
    variables() {
      return variables
    },
    isCollapse() {
      return !this.sidebar.opened
    },
    // 计算剩余百分比用于进度条（如果有的话）
    remainingPercentage() {
      if (!this.licenseStats.maxDownloads) return 0;
      return Math.round((this.licenseStats.remainingDownloads / this.licenseStats.maxDownloads) * 100);
    }
  },
  data() {
    return {
      updateLoading: false,
      // 本地只保留非授权相关的 UI 状态
      stats: {
        currentVersion: '0.0.1'
      },
      wsUrl: process.env.VUE_APP_BASE_API + '/ws/tracker',
      isWsConnected: false,
      stompClient: null,
      onlineStatsSubscription: null
    }
  },
  created() {
    // 🚨 建议在 created 中触发，尽早获取数据
    this.refreshLicenseData();
  },
  mounted() {
    this.initOnlineStats()
  },
  beforeDestroy() {
    this.cleanupOnlineStats()
  },
  methods: {
    ...mapActions("license", ["getActivationDetail"]),

    // 封装刷新方法，确保调用 Vuex action
    async refreshLicenseData() {
      try {
        await this.getActivationDetail();
      } catch (error) {
        console.error("加载授权信息失败", error);
      }
    },

    handleUpdateSource() {
      this.$confirm('确定要更新源码吗？', '系统提示', {
        type: 'warning'
      }).then(() => {
        this.$message.success('源码更新指令已发送');
        this.refreshLicenseData(); // 更新后通常刷新一下状态
      })
    },

    handleOnlineManage() {
      this.$router.push('/monitor/online')
    },

    initOnlineStats() {
      this.connectWebSocket()
    },

    connectWebSocket() {
      // 🚨 使用环境变量中的 API 地址
      const url = this.wsUrl.startsWith('http') ? this.wsUrl : window.location.origin + this.wsUrl;
      let socket = new SockJS(url);
      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = null; // 关闭调试日志

      this.stompClient.connect({}, () => {
        this.isWsConnected = true;
        // 请求初始数据
        this.stompClient.send("/app/request_online_stats", {}, JSON.stringify({
          timestamp: Date.now()
        }))
        this.subscribeToOnlineStats()
      }, (error) => {
        this.isWsConnected = false;
        if (error.command !== 'DISCONNECT') {
          setTimeout(this.connectWebSocket, 5000);
        }
      });
    },

    subscribeToOnlineStats() {
      if (!this.stompClient) return;
      this.onlineStatsSubscription = this.stompClient.subscribe(
        '/topic/online_stats',
        this.handleOnlineStatsUpdate
      )
    },

    handleOnlineStatsUpdate(message) {
      try {
        const socketData = JSON.parse(message.body);
        // 🚨 重点：收到 WS 更新后，直接通过 commit 存入 Vuex，而不是存在本地 data
        this.$store.commit('license/SET_STATS', {
          backendOnline: socketData.backendOnline,
          frontOnline: socketData.frontOnline
        });
      } catch (error) {
        console.error('处理在线统计更新失败:', error)
      }
    },

    cleanupOnlineStats() {
      if (this.onlineStatsSubscription) {
        this.onlineStatsSubscription.unsubscribe()
      }
      if (this.stompClient && this.stompClient.connected) {
        this.stompClient.disconnect();
      }
    }
  }
}
</script>

<style scoped lang="scss">
@import "@/styles/components/sidebar";

/* 确保收缩状态下样式依然整洁 */
.is-collapse {
  .system-info-card {
    padding: 10px 0;
    text-align: center;
  }
}

.text-danger {
  color: #F56C6C !important;
  font-weight: bold;
}
</style>
