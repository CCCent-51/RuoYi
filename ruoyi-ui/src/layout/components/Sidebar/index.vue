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
      @new-message="handleNewMessage"
      @send-message="sendMessage"
      @load-more-messages="loadMoreMessages"
      @scroll="handleScroll"
    />
  </div>
</template>

<script>
import { mapActions, mapGetters, mapState } from "vuex"
import Logo from "./Logo"
import SidebarItem from "./SidebarItem"
import OnlineUserDrawer from "./OnlineUserDrawer"
import variables from "@/assets/styles/variables.scss"
import SockJS from "sockjs-client";
import Stomp from "stompjs";
import { getToken } from "@/utils/auth"
import {updateSourceAll} from "@/api/system/source";
import { list } from "@/api/monitor/online";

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
      chatStompClient: null,
      activationCode: '',
      activating: false,
      internalPercent: '0%',
      onlineUserDrawerVisible: false,
      unreadMessageCount: 0,
      // 群聊相关
      chatMessages: [],
      onlineUsers: [],
      // 分页相关
      pageSize: 20,
      currentPage: 1,
      hasMoreMessages: true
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
    this.getOnlineUsers();
  },
  beforeDestroy() { this.cleanupOnlineStats(); },
  methods: {
    ...mapActions("license", ["getActivationDetail", "activateLicense"]),

    handleUpdateSource() {
      updateSourceAll();
      this.$message.success('同步成功');
    },
    handleOnlineManage() { 
      this.onlineUserDrawerVisible = true;
      // 打开聊天窗口后，清空未读消息数量
      this.unreadMessageCount = 0;
      // 重置页码，重新加载历史消息
      this.currentPage = 1;
      this.hasMoreMessages = true;
      // 加载历史消息
      this.loadMessages();
    },
    handleNewMessage() {
      // 收到新消息时，增加未读消息数量
      this.unreadMessageCount++;
    },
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
      // 连接到在线统计端点
      const url = this.wsUrl.startsWith('http') ? this.wsUrl : window.location.origin + this.wsUrl;
      let socket = new SockJS(url);
      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = null;
      this.stompClient.connect({}, () => {
        this.stompClient.send("/app/request_online_stats", {}, JSON.stringify({timestamp: Date.now()}));
        this.subscribeToOnlineStats();
        // 连接到群聊端点
        this.connectChatWebSocket();
      }, () => { setTimeout(this.connectWebSocket, 5000); });
    },
    connectChatWebSocket() {
      // 连接到群聊端点
      const chatUrl = process.env.VUE_APP_BASE_API + '/ws/chat';
      const chatSocketUrl = chatUrl.startsWith('http') ? chatUrl : window.location.origin + chatUrl;
      let chatSocket = new SockJS(chatSocketUrl, null, {
        transports: ['websocket', 'xhr-streaming', 'xhr-polling'],
        timeout: 15000
      });
      this.chatStompClient = Stomp.over(chatSocket);
      this.chatStompClient.debug = null;
      this.chatStompClient.connect({ Authorization: `Bearer ${getToken()}` }, () => {
        console.log('群聊 WebSocket 连接成功');
        // 订阅群聊消息
        this.subscribeToChatMessages();
        // 订阅用户状态更新
        this.subscribeToUserStatus();
        // 订阅历史消息加载响应
        this.subscribeToMessagesLoaded();
        // 连接成功后加载消息
        this.loadMessages();
      }, (error) => {
        console.error('群聊 WebSocket 连接失败:', error);
        // 5秒后尝试重连
        setTimeout(this.connectChatWebSocket, 5000);
      });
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
    cleanupOnlineStats() { 
      if (this.stompClient) this.stompClient.disconnect(); 
      if (this.chatStompClient) this.chatStompClient.disconnect(); 
    },
    subscribeToChatMessages() {
      if (!this.chatStompClient) return;
      // 订阅群聊消息主题
      this.chatStompClient.subscribe('/topic/group_chat', (message) => {
        try {
          const chatMessage = JSON.parse(message.body);
          // 检查消息类型
          if (chatMessage.type === 'user_joined') {
            // 用户加入消息，显示为系统通知
            const systemMessage = {
              id: 'system_' + Date.now(),
              type: 'system',
              content: `${chatMessage.userName || '未知用户'} 加入了群聊`,
              timestamp: chatMessage.timestamp,
              senderId: 'system'
            };
            this.chatMessages.push(systemMessage);
          } else if (chatMessage.type === 'user_left') {
            // 用户离开消息，显示为系统通知
            const systemMessage = {
              id: 'system_' + Date.now(),
              type: 'system',
              content: `用户 ${chatMessage.userId} 离开了群聊`,
              timestamp: chatMessage.timestamp,
              senderId: 'system'
            };
            this.chatMessages.push(systemMessage);
          } else if (chatMessage.type === 'messages_cleared') {
            // 消息清理通知，清空消息列表
            this.chatMessages = [];
          } else if (chatMessage.content) {
            // 普通聊天消息，只有当content不为空时才添加
            this.chatMessages.push(chatMessage);
            // 检查消息是否来自当前用户
            const currentUserId = this.getUserId();
            if (chatMessage.senderId !== currentUserId) {
              // 触发新消息事件，增加未读消息数量
              this.handleNewMessage();
            }
          }
        } catch (error) {
          console.error('处理聊天消息时出错:', error);
        }
      });
    },
    subscribeToUserStatus() {
      if (!this.chatStompClient) return;
      // 订阅用户状态更新主题
      this.chatStompClient.subscribe('/topic/user_status', (message) => {
        try {
          // 当用户状态更新时，获取最新的在线用户列表
          this.getOnlineUsers();
        } catch (error) {
          console.error('处理用户状态更新时出错:', error);
        }
      });
    },
    subscribeToMessagesLoaded() {
      if (!this.chatStompClient) return;
      // 订阅历史消息加载响应主题
      this.chatStompClient.subscribe('/topic/messages_loaded', (message) => {
        try {
          const chatMessage = JSON.parse(message.body);
          if (chatMessage.messages && Array.isArray(chatMessage.messages)) {
            // 历史消息加载响应
            const loadedMessages = chatMessage.messages;
            // 检查是否有消息
            if (loadedMessages.length > 0) {
              // 检查是否是第一页
              if (this.currentPage === 1) {
                // 第一页，直接替换消息列表
                this.chatMessages = loadedMessages;
              } else {
                // 不是第一页，将历史消息添加到列表开头，避免重复
                const existingIds = new Set(this.chatMessages.map(msg => msg.id));
                const uniqueLoadedMessages = loadedMessages.filter(msg => !existingIds.has(msg.id));
                this.chatMessages = [...uniqueLoadedMessages, ...this.chatMessages];
              }
              // 检查是否还有更多消息
              this.hasMoreMessages = loadedMessages.length === this.pageSize;
            } else {
              // 没有更多消息
              this.hasMoreMessages = false;
            }
          }
        } catch (error) {
          console.error('处理历史消息加载响应时出错:', error);
        }
      });
    },
    loadMessages() {
      if (!this.chatStompClient || !this.chatStompClient.connected || !this.hasMoreMessages) return;
      // 发送加载历史消息请求
      const request = {
        offset: (this.currentPage - 1) * this.pageSize,
        limit: this.pageSize,
        userId: this.getUserId()
      };
      this.chatStompClient.send('/app/load_message', {}, JSON.stringify(request));
      // 增加页码，以便下次加载更多消息
      this.currentPage++;
    },
    // 加载更多历史消息
    loadMoreMessages() {
      this.loadMessages();
    },
    // 处理滚动事件，当滚动到顶部时加载更多历史消息
    handleScroll(event) {
      const messageList = event.target;
      if (messageList.scrollTop === 0 && this.hasMoreMessages) {
        this.loadMoreMessages();
      }
    },
    sendMessage(message) {
      if (!this.chatStompClient || !this.chatStompClient.connected) return;
      // 发送消息到后端
      this.chatStompClient.send('/app/send_message', {}, JSON.stringify(message));
    },
    // 获取在线用户列表
    getOnlineUsers() {
      list({}).then(response => {
        this.onlineUsers = response.rows;
      }).catch(() => {
        this.onlineUsers = [];
      });
    },
    // 获取用户ID
    getUserId() {
      // 优先使用Vuex store中的用户ID
      if (this.$store.state.user.id) {
        return String(this.$store.state.user.id);
      }
      
      // 如果没有登录，使用localStorage存储的用户ID，确保每次都使用相同的用户ID
      let anonymousId = localStorage.getItem('anonymousUserId');
      if (!anonymousId) {
        // 使用固定的匿名用户ID，确保页面刷新后保持一致
        anonymousId = 'anonymous_default';
        localStorage.setItem('anonymousUserId', anonymousId);
        console.log('创建新的匿名用户ID:', anonymousId);
      }
      console.log('获取到的用户ID:', anonymousId);
      return anonymousId;
    },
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

  /* --- 主题背景色适配 --- */
  &.theme-light      { background-color: var(--nav-bg) !important; }
  &.theme-cyber      { background-color: var(--nav-bg) !important; }
  &.theme-dark       { background-color: var(--nav-bg) !important; }

  /* --- 卡片与基础文字适配逻辑 --- */

  // 1. 深色背景主题通用（莫兰迪、暮色、赛博、深邃黑）
  &:not(.theme-light) {
    color: var(--nav-text) !important;
    .label, .info-item, .status-text { color: rgba(255, 255, 255, 0.7) !important; }
    .value { color: #ffffff !important; }
    .art-card { background: rgba(255, 255, 255, 0.05); border-color: rgba(255, 255, 255, 0.1); }
  }

  // 2. 浅色背景主题（极简纯白）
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

  /* --- 菜单 UI 深度重构 --- */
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

    /* 选中态：使用动态 RGB 主色融合背景 */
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

    /* 折叠状态 */
    .el-menu--collapse {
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

  /* --- theme-light 主题特殊样式 --- */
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

/* 布局元素 */
.menu-scrollbar {
  flex: 1; min-height: 0;
}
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
