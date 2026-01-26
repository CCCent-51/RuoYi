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
        :active-text-color="settings.sideTheme === 'theme-light' ? '#000000' : settings.theme"
        :collapse-transition="false"
        mode="vertical"
        :popper-class="'sidebar-popper-' + settings.sideTheme"
        :style="isCollapse ? { width: '64px' } : {}"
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
                <span>更新源码</span>
              </div>
              <div class="art-btn special shadow-sm" :style="{ backgroundColor: settings.theme }" @click="handleOnlineManage">
                <i class="el-icon-monitor"></i>
                <span>在线管理</span>
                <span v-if="unreadMessageCount > 0" class="badge" :style="{ backgroundColor: '#f56c6c' }">
                  {{ unreadMessageCount > 99 ? '99+' : unreadMessageCount }}
                </span>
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

          <el-popover ref="activationPopover" placement="right-end" width="320" trigger="hover" popper-class="art-premium-popper">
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
      <el-popover placement="right" width="320" trigger="click" popper-class="art-premium-popper">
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
          <div class="art-mini-trigger" :class="{'active': isActivated}">
            <i class="el-icon-collection-tag"></i>
          </div>
        </div>
      </el-popover>
    </div>

    <online-user-drawer
      :visible="onlineUserDrawerVisible"
      :messages="chatMessages"
      :users="onlineUsers"
      @update:visible="onlineUserDrawerVisible = $event"
      @send-message="sendMessage"
      @load-more-messages="loadMoreMessages"
      @refresh-users="getOnlineUsers"
    />
  </div>
</template>

<script>
import { mapActions, mapGetters, mapState } from "vuex"
import Logo from "./Logo"
import SidebarItem from "./SidebarItem"
import OnlineUserDrawer from "./OnlineUserDrawer"
import { getToken } from "@/utils/auth"
import { updateSourceAll } from "@/api/system/source"
import { list } from "@/api/monitor/online"
import wsManager from '@/utils/WebSocketManager'

export default {
  name: 'Sidebar',
  components: { SidebarItem, Logo, OnlineUserDrawer },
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
    isCollapse() { return !this.sidebar.opened },
    targetPercent() {
      const total = this.licenseStats.maxDownloads || 100;
      const remaining = this.licenseStats.remainingDownloads || 0;
      return Math.min(Math.max((remaining / total) * 100, 0), 100) + '%';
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
      activationCode: '',
      activating: false,
      internalPercent: '0%',
      onlineUserDrawerVisible: false,
      unreadMessageCount: 0,
      chatMessages: [],
      onlineUsers: [],
      pageSize: 20,
      currentPage: 1,
      hasMoreMessages: true
    }
  },
  watch: {
    targetPercent(newVal) { this.internalPercent = newVal; }
  },
  created() {
    this.initOnlineStats();
    this.getOnlineUsers();
  },
  mounted() {
    this.internalPercent = '0%';
    this.$nextTick(() => {
      setTimeout(() => { this.internalPercent = this.targetPercent; }, 500);
    });
  },
  methods: {
    ...mapActions("license", ["getActivationDetail", "activateLicense"]),

    handleUpdateSource() {
      updateSourceAll();
      this.$message.success('同步成功');
    },
    handleOnlineManage() {
      this.onlineUserDrawerVisible = true;
      this.unreadMessageCount = 0;
      if (this.chatMessages.length === 0) {
        this.currentPage = 1;
        this.loadMessages();
      }
    },
    handleNewMessage() {
      if (!this.onlineUserDrawerVisible) {
        this.unreadMessageCount++;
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

    initOnlineStats() {
      const chatUrl = process.env.VUE_APP_BASE_API + '/ws/chat';

      // 传入回调函数，确保在“真正连接成功”后才执行订阅和初始请求
      wsManager.connect('tracker', this.wsUrl, {}, () => {
        wsManager.subscribe('tracker', '/topic/online_stats', (data) => {
          this.$store.commit('license/SET_STATS', data);
        });
        // 连接成功后，立刻主动要一次数据
        wsManager.send('tracker', "/app/request_online_stats", { timestamp: Date.now() });
      });

      wsManager.connect('chat', chatUrl, { Authorization: `Bearer ${getToken()}` }, () => {
        wsManager.subscribe('chat', '/topic/group_chat', (data) => this.handleChatMessage(data));
        wsManager.subscribe('chat', '/topic/user_status', () => this.getOnlineUsers());
        wsManager.subscribe('chat', '/topic/messages_loaded', (data) => this.handleHistoryLoaded(data));
      });
    },

    handleChatMessage(chatMessage) {
      if (!chatMessage) return;

      // 处理系统级通知消息 (加入、退出)
      if (chatMessage.type === 'user_joined' || chatMessage.type === 'user_left') {
        const isJoin = chatMessage.type === 'user_joined';
        this.chatMessages.push({
          id: 'sys_' + Date.now() + Math.random(),
          type: 'system',
          content: isJoin ? `${chatMessage.userName || '新用户'} 进入了群聊` : `一名用户退出了群聊`,
          timestamp: chatMessage.timestamp || Date.now(),
          senderId: 'system'
        });
        // 既然有人加入/离开，顺便刷一下列表
        this.getOnlineUsers();
      }
      // 处理清空消息指令
      else if (chatMessage.type === 'messages_cleared') {
        this.chatMessages = [];
      }
      // 处理普通聊天消息
      else if (chatMessage.content) {
        this.chatMessages.push(chatMessage);
        if (String(chatMessage.senderId) !== String(this.getUserId())) {
          this.handleNewMessage();
        }
      }
    },

    handleHistoryLoaded(data) {
      if (data && data.messages) {
        const loaded = data.messages;
        if (loaded.length > 0) {
          if (this.currentPage === 1) {
            this.chatMessages = loaded;
          } else {
            const existingIds = new Set(this.chatMessages.map(m => m.id));
            const filtered = loaded.filter(m => !existingIds.has(m.id));
            this.chatMessages = [...filtered, ...this.chatMessages];
          }
          this.hasMoreMessages = loaded.length === this.pageSize;
        } else {
          this.hasMoreMessages = false;
        }
      }
    },

    loadMessages() {
      if (!this.hasMoreMessages) return;
      wsManager.send('chat', '/app/load_message', {
        offset: (this.currentPage - 1) * this.pageSize,
        limit: this.pageSize,
        userId: this.getUserId()
      });
      this.currentPage++;
    },

    loadMoreMessages() {
      this.loadMessages();
    },

    sendMessage(message) {
      wsManager.send('chat', '/app/send_message', message);
    },

    getOnlineUsers() {
      list({}).then(res => {
        this.onlineUsers = res.rows;
      }).catch(() => {
        this.onlineUsers = [];
      });
    },

    getUserId() {
      return this.$store.state.user.id ? String(this.$store.state.user.id) : (localStorage.getItem('anonymousUserId') || 'anonymous_default');
    }
  }
}
</script>

<style lang="scss" scoped>
.sidebar-wrapper {
  height: 100%;
  display: flex;
  flex-direction: column;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow-x: hidden;
  overflow-y: clip;

  &.theme-light      { background-color: var(--nav-bg) !important; }
  &.theme-cyber      { background-color: var(--nav-bg) !important; }
  &.theme-dark       { background-color: var(--nav-bg) !important; }

  &:not(.theme-light) {
    color: var(--nav-text) !important;
    .label, .info-item, .status-text { color: rgba(255, 255, 255, 0.7) !important; }
    .value { color: #ffffff !important; }
    .art-card { background: rgba(255, 255, 255, 0.05); border-color: rgba(255, 255, 255, 0.1); }
  }

  &.theme-light {
    color: var(--nav-text) !important;
    .label { color: #666 !important; }
    .value { color: var(--nav-text) !important; }
    .info-item, .status-text { color: #666 !important; }
    .system-card-container {
      background: #ffffff !important;
    }
    .art-card {
      background: #ffffff !important;
      border-color: rgba(var(--theme-rgb), 0.15);
      box-shadow: 0 4px 12px rgba(0,0,0,0.05);
    }
    .fluid-bg {
      background: radial-gradient(circle at center, rgba(var(--theme-rgb), 0.05) 0%, transparent 65%) !important;
    }
    .art-btn:not(.special) { background: #f0f0f0 !important; color: #666 !important; border-color: #eee !important; }
    .art-progress {
      background: rgba(0, 0, 0, 0.05) !important;
    }
    .art-trigger {
      background: rgba(0,0,0,0.03) !important;
    }
  }

  ::v-deep {
    .el-menu {
      background-color: transparent !important;
      border: none;
    }

    .el-menu-item, .el-submenu__title {
      display: flex !important;
      align-items: center !important;
      height: 48px !important;
      line-height: 48px !important;
      margin: 4px 12px !important;
      border-radius: 10px !important;
      transition: all 0.3s cubic-bezier(0.25, 1, 0.5, 1) !important;
      color: inherit !important;
      opacity: 0.8;

      i, .svg-icon {
        margin-right: 16px;
        font-size: 16px;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;
      }

      &:hover {
        background-color: rgba(255, 255, 255, 0.1) !important;
        opacity: 1;
      }
    }

    .el-menu-item.is-active {
      background: linear-gradient(90deg,
        rgba(var(--theme-rgb), 0.15) 0%,
        rgba(var(--theme-rgb), 0.05) 100%) !important;
      color: var(--current-theme) !important;
      font-weight: 600;
      opacity: 1;

      &::after {
        content: ""; position: absolute; right: 12px; width: 4px; height: 4px; border-radius: 50%;
        background-color: var(--current-theme); box-shadow: 0 0 8px var(--current-theme);
      }
    }

    .el-submenu.is-active > .el-submenu__title {
      color: var(--current-theme) !important;
      opacity: 1;
    }

    .el-menu--collapse {
      width: 64px !important;
      .el-menu-item, .el-submenu__title {
        margin: 4px 8px !important;
        display: flex !important;
        justify-content: center !important;
        align-items: center !important;
        padding: 0 !important;
        height: 48px !important;
        line-height: 48px !important;
        position: relative;
        box-sizing: border-box !important;
        width: calc(100% - 16px) !important;
      }

      /* 覆盖 Element UI 默认样式 */
      .el-menu-item {
        display: flex !important;
        justify-content: center !important;
        align-items: center !important;
        padding: 0 !important;
      }

      .el-menu-item i,
      .el-menu-item .svg-icon,
      .el-submenu__title i,
      .el-submenu__title .svg-icon {
        margin-right: 0 !important;
        margin-left: 0 !important;
        font-size: 18px;
        display: flex !important;
        align-items: center !important;
        justify-content: center !important;
      }

      .el-menu-item span,
      .el-submenu__title span {
        display: none !important;
      }

      .el-menu-item.is-active::after {
        display: none;
      }
    }
  }

  &.theme-light {
    ::v-deep {
      .el-menu {
        .el-menu-item, .el-submenu__title {
          color: var(--current-theme) !important;
          &:hover {
            background-color: #e0e0e0 !important;
            color: var(--current-theme) !important;
            font-weight: 600;
          }
        }
        .el-menu-item.is-active {
          color: var(--current-theme) !important;
          background-color: #e0e0e0 !important;
          font-weight: 600;
          &::after {
            background-color: var(--current-theme);
            box-shadow: 0 0 8px var(--current-theme);
          }
        }
        .el-submenu.is-active > .el-submenu__title {
          color: var(--current-theme) !important;
          font-weight: 600;
        }

        /* 折叠状态 - theme-light */
        &.el-menu--collapse {
          width: 64px !important;

          .el-menu-item,
          .el-submenu__title {
            margin: 4px 8px !important;
            display: flex !important;
            justify-content: center !important;
            align-items: center !important;
            padding: 0 !important;
            height: 48px !important;
            line-height: 48px !important;
            width: calc(100% - 16px) !important;
          }

          .el-menu-item i,
          .el-menu-item .svg-icon,
          .el-submenu__title i,
          .el-submenu__title .svg-icon {
            margin-right: 0 !important;
            margin-left: 0 !important;
            font-size: 18px;
          }

          .el-menu-item span,
          .el-submenu__title span {
            display: none !important;
          }
        }
      }
    }
  }
}

.menu-scrollbar { flex: 1; min-height: 0; }
.system-card-container { width: 100%; padding: 16px; box-sizing: border-box; flex-shrink: 0; }
.art-card {
  position: relative; width: 100%; border-radius: 16px; overflow: hidden;
  backdrop-filter: blur(12px); transition: all 0.4s ease; z-index: 1;
}
.fluid-bg {
  position: absolute; top: -60%; left: -60%; width: 220%; height: 220%;
  background: radial-gradient(circle at center, rgba(var(--theme-rgb), 0.15) 0%, transparent 65%);
  animation: rotate 20s linear infinite; z-index: 0;
}
@keyframes rotate { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }
.card-content { position: relative; z-index: 1; padding: 16px; }
.art-header .btn-group {
  display: flex; gap: 8px; margin-bottom: 16px;
  .art-btn {
    flex: 1; height: 32px; font-size: 11px; display: flex; align-items: center; justify-content: center; gap: 4px;
    border-radius: 8px; cursor: pointer; transition: 0.3s;
    background: rgba(255, 255, 255, 0.1); color: #fff; border: 1px solid rgba(255, 255, 255, 0.05);
    position: relative;
    &.special { border: none; box-shadow: 0 4px 10px rgba(var(--theme-rgb), 0.3); }
    &:hover { transform: translateY(-1px); filter: brightness(1.1); }
    .badge {
      position: absolute; top: -6px; right: -6px; min-width: 16px; height: 16px; font-size: 10px; line-height: 16px; text-align: center; border-radius: 8px; color: #fff; padding: 0 4px;
    }
  }
}
.art-data-panel {
  margin-bottom: 12px;
  .data-row {
    display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px;
    .label { font-size: 11px; }
    .value { font-size: 20px; font-weight: 800; }
  }
  .art-progress {
    height: 6px; background: rgba(0, 0, 0, 0.1); border-radius: 10px; margin-top: 8px; overflow: hidden;
    .progress-bar {
      height: 100%; border-radius: 10px; transition: width 1.2s cubic-bezier(0.34, 1.56, 0.64, 1);
      position: relative; box-shadow: 0 0 10px rgba(var(--theme-rgb), 0.4);
    }
  }
}

.art-footer-info {
  margin: 12px 0; display: flex; flex-direction: column; gap: 4px; font-size: 11px;
}

.art-trigger {
  display: block;
  width: 100%;
  justify-content: space-between; align-items: center;
  padding: 6px 10px; border-radius: 8px; cursor: pointer; background: rgba(0,0,0,0.05);
  .status-wrap {
    display: flex; align-items: center; gap: 6px;
    .dot { width: 6px; height: 6px; border-radius: 50%; background: #909399; }
    .dot.active { background: #67c23a; box-shadow: 0 0 6px #67c23a; }
    .status-text { font-size: 11px; }
  }
  .ver-tag { font-size: 10px; opacity: 0.4; }
}
.mini-card-trigger { padding: 10px 0; display: flex; justify-content: center; }
.art-mini-trigger {
  width: 34px; height: 34px; border-radius: 8px; display: flex; align-items: center; justify-content: center;
  background: rgba(var(--theme-rgb), 0.1); color: var(--settings-theme); font-size: 16px;
}
.logo-section { background-color: transparent !important; }
</style>
