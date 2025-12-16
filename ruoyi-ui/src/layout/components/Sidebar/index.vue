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
        <!-- 您的卡片内容保持不变 -->
        <div class="card-header">
          <div class="card-actions">
            <button class="card-button" @click="handleUpdateSource">
              <i class="fas fa-code-branch"></i>
              <span v-if="!isCollapse">更新源码</span>
            </button>
            <button class="card-button" @click="handleOnlineManage">
              <i class="fas fa-users"></i>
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
                {{this.stats.backendOnline}}
              </span>
            </div>
            <div class="info-item">
              <span class="info-label">全部在线：</span>
              <span class="info-value">
                <span class="online-badge"></span>
                {{ stats.frontOnline + stats.backendOnline }}
              </span>
            </div>
          </div>

          <div class="expiry-section">
            <div class="expiry-label">到期时间</div>
            <div class="expiry-time"> {{ stats.expiryTime }} </div>
          </div>
        </div>

        <div class="card-footer" v-if="!isCollapse">
          <div class="footer-item">
            <span class="footer-label">剩余下载：</span>
            <span class="footer-value">6</span>
          </div>
          <div class="footer-item">
            <span class="footer-label">版本：</span>
            <span class="footer-value">
              <span class="version-badge">v{{ stats.currentVersion }}</span>
            </span>
          </div>
        </div>

        <!-- 收缩状态下的简化显示 -->
        <div class="card-collapsed" v-if="isCollapse">
          <div class="collapsed-icon">
            <i class="fas fa-chart-line"></i>
          </div>
          <div class="collapsed-badge">3</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {mapGetters, mapState} from "vuex"
import Logo from "./Logo"
import SidebarItem from "./SidebarItem"
import variables from "@/assets/styles/variables.scss"
import { fingerprintGenerator } from "@/utils/fingerprint";
import { licenseApi} from "@/api/licenseApi";
import SockJS from "sockjs-client";
import Stomp from "stompjs";

export default {
  components: {SidebarItem, Logo},
  computed: {
    ...mapState(["settings"]),
    ...mapGetters(["sidebarRouters", "sidebar"]),
    activeMenu() {
      const route = this.$route
      const {meta, path} = route
      // if set path, the sidebar will highlight the path you set
      if (meta.activeMenu) {
        return meta.activeMenu
      }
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
  },
  data() {
    return {
      updateLoading: false,
      stats: {
        backendOnline: 0,
        frontOnline: 0,
        expiryTime: '',
        remainingDownloads: 6,
        currentVersion: '0.0.1'
      },
      refreshInterval: null,
      // 查询参数
      queryParams: {
        ipaddr: undefined,
        userName: undefined
      },
      wsUrl: 'http://localhost:8080/ws/tracker',
      isWsConnected: false,
      stompClient: {},
    }
  },
  mounted() {
    this.loadActivation()
    this.initOnlineStats()
  },
  beforeDestroy() {
    this.cleanupOnlineStats()
  },
  methods: {

    loadActivation() {
      const hardwareHash = fingerprintGenerator.generateStableFingerprint();
      licenseApi.getActivationDetail({
        hardwareHash: hardwareHash,
      }).then(response => {
        this.stats.expiryTime = response.tokenExpiryDate
      })
    },

    // 处理更新源码
    handleUpdateSource() {
      this.updateLoading = true
      this.$confirm('确定要更新源码吗？', '系统提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          // 这里添加实际的更新逻辑
          // await this.$http.post('/api/system/update-source')
          this.$message.success('源码更新成功')
        } catch (error) {
          this.$message.error('更新失败: ' + (error.message || '未知错误'))
        } finally {
          this.updateLoading = false
        }
      }).catch(() => {
        this.updateLoading = false
      })
    },

    // 处理在线管理
    handleOnlineManage() {
      // 跳转到在线管理页面
      this.$router.push('/monitor/online')
    },

    // 🌟🌟 新增：初始化在线统计
    initOnlineStats() {
      this.connectWebSocket()
    },

    connectWebSocket() {
      let socket = new SockJS(this.wsUrl);
      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = null;

      this.stompClient.connect({}, (frame) => {
        this.isWsConnected = true;
        this.stompClient.send("/app/request_online_stats", {}, JSON.stringify({
          timestamp: Date.now()
        }))
        this.subscribeToOnlineStats()
      }, (error) => {
        this.isWsConnected = false;
        // console.error('STOMP 连接失败:', error);
        if (error.command !== 'DISCONNECT') {
          setTimeout(this.connectWebSocket, 5000);
        }
      });
    },

    // 🌟🌟 新增：订阅在线统计主题
    subscribeToOnlineStats() {
      try {
        // 订阅个人频道（仅接收针对当前会话的更新）
        this.onlineStatsSubscription = this.stompClient.subscribe(
          '/topic/online_stats',
          this.handleOnlineStatsUpdate
        )
        // console.log('已订阅在线统计更新')
      } catch (error) {
        // console.error('订阅在线统计失败:', error)
      }
    },

    // 🌟🌟 新增：处理在线统计更新
    handleOnlineStatsUpdate(message) {
      try {
        const stats = JSON.parse(message.body)
        this.stats.backendOnline = stats.backendOnline
        this.stats.frontOnline = stats.frontOnline
        // console.log('收到在线统计更新:', stats)
      } catch (error) {
        // console.error('处理在线统计更新失败:', error)
      }
    },

    // 🌟🌟 新增：清理资源
    cleanupOnlineStats() {
      if (this.onlineStatsSubscription) {
        this.onlineStatsSubscription.unsubscribe()
      }
    },
  }
}
</script>
<style scoped lang="scss">
@import "@/styles/components/sidebar";
</style>
