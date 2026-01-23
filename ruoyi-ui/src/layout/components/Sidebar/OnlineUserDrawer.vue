<template>
  <div class="online-user-drawer" :class="{ 'open': visible }">
    <div class="drawer-overlay" @click="close"></div>
    <div class="drawer-content">
      <div class="drawer-header">
        <h3>在线用户群聊</h3>
        <div class="header-actions">
          <el-button type="text" @click="toggleUserList" class="action-btn">
            <i class="el-icon-user"></i>
            <span>{{ showUserList ? '隐藏用户' : '显示用户' }}</span>
          </el-button>
          <el-button type="text" @click="close" class="close-btn">
            <i class="el-icon-close"></i>
          </el-button>
        </div>
      </div>
      <div class="drawer-body">
        <!-- 用户列表 -->
        <div v-if="showUserList" class="user-list-section">
          <div v-if="loading" class="loading-state">
            <i class="el-icon-loading"></i>
            <span>加载中...</span>
          </div>
          <div v-else-if="users.length === 0" class="empty-state">
            <div class="empty-content">
              <i class="el-icon-info"></i>
              <span>暂无在线用户</span>
            </div>
          </div>
          <div v-else class="user-cards">
            <div v-for="user in users" :key="user.tokenId" class="user-card">
              <div class="card-header">
                <div class="user-avatar">
                  <el-avatar :size="40" :src="user.avatar || defaultAvatar">
                    {{ (user.nickName || user.userName) ? (user.nickName || user.userName).charAt(0).toUpperCase() : 'U' }}
                  </el-avatar>
                </div>
                <div class="user-info">
                  <h4>{{ user.nickName || user.userName }}</h4>
                  <p class="dept-name">{{ user.deptName || '未知部门' }}</p>
                </div>
              </div>
              <div class="card-body">
                <div class="info-item">
                  <i class="el-icon-s-home"></i>
                  <span>{{ user.ipaddr }}</span>
                </div>
                <div class="info-item">
                  <i class="el-icon-map-marker"></i>
                  <span>{{ user.loginLocation }}</span>
                </div>
                <div class="info-item">
                  <i class="el-icon-time"></i>
                  <span>{{ formatDate(user.loginTime) }}</span>
                </div>
                <div class="info-item">
                  <i class="el-icon-monitor"></i>
                  <span>{{ user.browser }} / {{ user.os }}</span>
                </div>
              </div>
              <div class="card-footer">
                <el-button type="danger" size="small" @click="handleForceLogout(user)" v-hasPermi="['monitor:online:forceLogout']">
                  强退
                </el-button>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 群聊消息区域 -->
        <div class="chat-section">
          <!-- 消息列表 -->
          <div class="message-list" ref="messageList" @scroll="handleScroll">
            <div v-if="loadingMessages" class="loading-state">
              <i class="el-icon-loading"></i>
              <span>加载消息中...</span>
            </div>
            <div v-else-if="messages.length === 0" class="empty-state">
              <div class="empty-content">
                <i class="el-icon-chat-line-round"></i>
                <span>暂无消息，开始聊天吧！</span>
              </div>
            </div>
            <div v-else>
              <div v-for="message in messages" :key="message.id" class="message-item" :class="{ 'own': message.senderId === currentUserId }">
                <div class="message-avatar">
                  <el-avatar :size="32" :src="message.senderAvatar || getUserAvatar(message.senderId)">
                    {{ (message.senderName || getUserName(message.senderId)).charAt(0).toUpperCase() }}
                  </el-avatar>
                </div>
                <div class="message-content">
                  <div class="message-header">
                    <span class="sender-name">{{ message.senderName || getUserName(message.senderId) }}</span>
                    <span class="message-time">{{ formatDate(message.timestamp) }}</span>
                  </div>
                  <div class="message-body">{{ message.content }}</div>
                  <div v-if="message.senderId === currentUserId" class="message-status">
                    <i class="el-icon-check" v-if="message.status === 'sent'"></i>
                    <i class="el-icon-check" v-else-if="message.status === 'delivered'"></i>
                    <i class="el-icon-check" v-else-if="message.status === 'read'"></i>
                  </div>
                </div>
              </div>
              <div v-if="loadingMore" class="loading-more">
                <i class="el-icon-loading"></i>
                <span>加载更多消息...</span>
              </div>
            </div>
          </div>
          
          <!-- 消息输入区域 -->
          <div class="message-input-section">
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="3"
              placeholder="输入消息..."
              @keydown.enter.exact="sendMessage"
              resize="none"
            ></el-input>
            <div class="input-actions">
              <el-button type="primary" @click="sendMessage" :disabled="!inputMessage.trim()">
                发送
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { list, forceLogout } from "@/api/monitor/online"
import { formatDate } from "@/utils/dateUtil"
import { mapState } from 'vuex'

export default {
  name: 'OnlineUserDrawer',
  components: {},

  props: {
    visible: {
      type: Boolean,
      default: false
    },
    messages: {
      type: Array,
      default: () => []
    },
    users: {
      type: Array,
      default: () => []
    }
  },
  emits: ['update:visible', 'new-message', 'send-message'],

  data() {
    return {
      // 用户列表相关
      loading: false,
      defaultAvatar: '',
      showUserList: true,
      
      // 群聊相关
      inputMessage: '',
      loadingMessages: false,
      loadingMore: false,
      currentUserId: '',
      
      // 分页相关
      pageSize: 20,
      currentPage: 1,
      hasMoreMessages: true
    }
  },
  watch: {
    visible: {
      handler(newVal) {
        if (newVal) {
          // 当抽屉打开时，确保获取到正确的用户ID
          if (!this.currentUserId) {
            this.currentUserId = this.getUserId()
          }
          // 当抽屉打开时，滚动到最底部
          this.$nextTick(() => {
            this.scrollToBottom()
          })
        }
      },
      immediate: false
    },
    messages: {
      handler(newVal) {
        // 当消息列表变化时，滚动到最底部
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      },
      deep: true
    }
  },
  mounted() {
    // 确保获取到正确的用户ID
    this.$nextTick(() => {
      this.currentUserId = this.getUserId()
      console.log('初始化用户ID:', this.currentUserId)
    })
  },
  computed: {
    ...mapState({
      userId: state => state.user.id,
      userName: state => state.user.name,
      userNickName: state => state.user.nickName,
      userAvatar: state => state.user.avatar
    })
  },
  beforeDestroy() {
    // 组件销毁时不需要断开WebSocket连接，因为连接由父组件管理
  },
  methods: {
    formatDate,
    close() {
      this.$emit('update:visible', false)
    },
    toggleUserList() {
      this.showUserList = !this.showUserList
    },
    
    // 初始化群聊
    initChat() {
      // 确保用户ID已正确设置
      if (!this.currentUserId) {
        this.currentUserId = this.getUserId()
        console.log('重新获取用户ID:', this.currentUserId)
      }
    },
    
    // 连接 WebSocket
    connectWebSocket() {
      try {
        // 检查重连尝试次数
        if (this.reconnectAttempts >= this.maxReconnectAttempts) {
          console.error('WebSocket 重连失败次数过多，停止重连')
          return
        }
        
        // 获取最新的token
        const token = getToken()
        if (!token) {
          console.error('Token 不存在，无法连接WebSocket')
          return
        }
        
        // 创建新的WebSocket连接到群聊端点，使用相对路径
        const socket = new SockJS(`${process.env.VUE_APP_BASE_API}/ws/chat`, null, {
          transports: ['websocket', 'xhr-streaming', 'xhr-polling'],
          timeout: 15000
        })
        this.stompClient = Stomp.over(socket)
        
        // 配置STOMP客户端
        this.stompClient.debug = null // 禁用调试日志
        
        this.stompClient.connect({ Authorization: `Bearer ${token}` }, (frame) => {
          console.log('WebSocket 连接成功:', frame)
          
          // 重置重连尝试次数
          this.reconnectAttempts = 0
          
          // 订阅群聊消息
          this.stompClient.subscribe('/topic/group_chat', (message) => {
            this.handleChatMessage(message)
          })
          
          // 订阅用户状态更新
          this.stompClient.subscribe('/topic/user_status', (message) => {
            this.handleUserStatusUpdate(message)
          })
          
          // 使用固定的会话ID，基于用户ID
          this.sessionId = 'session_' + this.currentUserId
          console.log('使用的会话ID:', this.sessionId)
          
          // 订阅历史消息加载响应（使用广播频道，因为历史消息是群聊共享的）
          this.stompClient.subscribe('/topic/messages_loaded', (message) => {
            console.log('接收到历史消息加载响应:', message)
            this.handleUserMessage(message)
          })
          
          // 连接成功后加载消息
          this.loadMessages()
          // 延迟滚动到最下面，确保消息已加载完成
          setTimeout(() => {
            this.scrollToBottom()
          }, 500)
        }, (error) => {
          console.error('WebSocket 连接失败:', error)
          this.reconnectAttempts++
          
          // 计算重连延迟（指数退避）
          const delay = Math.min(1000 * Math.pow(2, this.reconnectAttempts), 30000)
          console.log(`WebSocket 将在 ${delay}ms 后尝试重连，尝试次数: ${this.reconnectAttempts}/${this.maxReconnectAttempts}`)
          
          setTimeout(() => {
            this.connectWebSocket()
          }, delay)
        })
      } catch (error) {
        console.error('创建WebSocket连接失败:', error)
        this.reconnectAttempts++
        
        // 计算重连延迟（指数退避）
        const delay = Math.min(1000 * Math.pow(2, this.reconnectAttempts), 30000)
        console.log(`WebSocket 将在 ${delay}ms 后尝试重连，尝试次数: ${this.reconnectAttempts}/${this.maxReconnectAttempts}`)
        
        setTimeout(() => {
          this.connectWebSocket()
        }, delay)
      }
    },
    
    // 断开 WebSocket 连接
    disconnectWebSocket() {
      if (this.stompClient && this.stompClient.connected) {
        this.stompClient.disconnect(() => {
          console.log('WebSocket 连接已断开')
          this.stompClient = null
        })
      } else {
        this.stompClient = null
      }
    },
    
    // 处理群聊消息
    handleChatMessage(message) {
      try {
        console.log('接收到消息:', message)
        const chatMessage = JSON.parse(message.body)
        console.log('解析后的消息:', chatMessage)
        
        // 检查消息类型
        if (chatMessage.type === 'user_joined') {
          // 用户加入消息，显示为系统通知
          const systemMessage = {
            id: 'system_' + Date.now(),
            type: 'system',
            content: `${chatMessage.userName || '未知用户'} 加入了群聊`,
            timestamp: chatMessage.timestamp,
            senderId: 'system'
          }
          this.messages.push(systemMessage)
        } else if (chatMessage.type === 'user_left') {
          // 用户离开消息，显示为系统通知
          const systemMessage = {
            id: 'system_' + Date.now(),
            type: 'system',
            content: `用户 ${chatMessage.userId} 离开了群聊`,
            timestamp: chatMessage.timestamp,
            senderId: 'system'
          }
          this.messages.push(systemMessage)
        } else if (chatMessage.type === 'messages_cleared') {
          // 消息清理通知，清空消息列表
          this.messages = []
          console.log('聊天记录已清理:', chatMessage.reason)
        } else if (chatMessage.content) {
          // 普通聊天消息，只有当content不为空时才添加
          this.messages.push(chatMessage)
          
          // 如果消息不是当前用户发送的，触发新消息事件
          if (chatMessage.senderId !== this.currentUserId) {
            this.$emit('new-message')
          }
        }
        
        console.log('消息添加到数组后:', this.messages)
        this.scrollToBottom()
      } catch (error) {
        console.error('处理消息失败:', error)
      }
    },
    
    // 处理用户状态更新
    handleUserStatusUpdate(message) {
      try {
        const statusUpdate = JSON.parse(message.body)
        // 始终使用 getOnlineUsers 获取最新的在线用户列表
        // 这样可以确保在线用户列表与系统中的在线用户保持一致
        this.getOnlineUsers()
      } catch (error) {
        console.error('处理用户状态更新失败:', error)
      }
    },
    
    // 处理用户专属消息（如消息加载响应）
    handleUserMessage(message) {
      try {
        const userMessage = JSON.parse(message.body)
        
        if (userMessage.type === 'messages_loaded') {
          const loadedMessages = userMessage.messages || []
          this.hasMoreMessages = userMessage.hasMore || false
          
          // 处理后端返回的用户信息
          if (userMessage.userInfo) {
            console.log('后端返回的用户信息:', userMessage.userInfo)
          }
          
          // 如果是第一页，替换消息列表；否则，添加到列表开头
          if (this.currentPage === 1) {
            this.messages = loadedMessages
          } else {
            this.messages = [...loadedMessages, ...this.messages]
          }
          
          // 如果是加载更多，滚动到原来的位置
          if (this.currentPage > 1) {
            const messageList = this.$refs.messageList
            if (messageList) {
              messageList.scrollTop = loadedMessages.length * 80 // 粗略估计每条消息的高度
            }
          } else {
            this.scrollToBottom()
          }
        }
      } catch (error) {
        console.error('处理用户消息失败:', error)
      }
    },
    
    // 发送消息
    sendMessage() {
      if (!this.inputMessage.trim()) return
      
      const content = this.inputMessage.trim()
      this.inputMessage = '' // 清空输入框
      
      try {
        // 触发发送消息事件，由父组件处理
        this.$emit('send-message', {
          content: content,
          senderId: this.currentUserId,
          senderName: this.getUserName(this.currentUserId),
          senderAvatar: this.getUserAvatar(this.currentUserId)
        })
      } catch (error) {
        console.error('发送消息失败:', error)
        this.$message.error('发送消息失败，请重试')
      }
    },
    
    // 加载消息
    loadMessages() {
      // 消息加载由父组件处理，这里不需要实现
    },
    
    // 加载更多消息
    loadMoreMessages() {
      // 触发加载更多消息事件，由父组件处理
      this.$emit('load-more-messages');
    },
    
    // 处理滚动事件
    handleScroll(event) {
      // 触发滚动事件，由父组件处理
      this.$emit('scroll', event);
    },
    
    // 连接 WebSocket
    connectWebSocket() {
      // WebSocket连接由父组件处理，这里不需要实现
    },
    
    // 断开 WebSocket 连接
    disconnectWebSocket() {
      // WebSocket连接由父组件处理，这里不需要实现
    },
    
    // 处理群聊消息
    handleChatMessage(message) {
      // 消息处理由父组件处理，这里不需要实现
    },
    
    // 处理用户状态更新
    handleUserStatusUpdate(message) {
      // 用户状态更新由父组件处理，这里不需要实现
    },
    
    // 处理用户专属消息（如消息加载响应）
    handleUserMessage(message) {
      // 消息处理由父组件处理，这里不需要实现
    },
    
    // 滚动到底部
    scrollToBottom() {
      setTimeout(() => {
        const messageList = this.$refs.messageList
        if (messageList) {
          messageList.scrollTop = messageList.scrollHeight
        }
      }, 100)
    },
    
    // 获取在线用户
    getOnlineUsers() {
      // 在线用户列表由父组件处理，这里不需要实现
    },
    
    // 处理用户强退
    handleForceLogout(user) {
      this.$confirm('是否确认强退名称为"' + user.userName + '"的用户？').then(() => {
        return forceLogout(user.tokenId)
      }).then(() => {
        this.$message.success('强退成功')
        this.getOnlineUsers()
      }).catch(() => {})
    },
    
    // 获取用户ID
    getUserId() {
      // 优先使用Vuex store中的用户ID
      if (this.userId) {
        return String(this.userId)
      }
      
      // 如果没有登录，使用localStorage存储的用户ID，确保每次都使用相同的用户ID
      let anonymousId = localStorage.getItem('anonymousUserId')
      if (!anonymousId) {
        // 使用固定的匿名用户ID，确保页面刷新后保持一致
        anonymousId = 'anonymous_default'
        localStorage.setItem('anonymousUserId', anonymousId)
        console.log('创建新的匿名用户ID:', anonymousId)
      }
      console.log('获取到的用户ID:', anonymousId)
      return anonymousId
    },
    
    // 获取用户名
    getUserName(userId) {
      if (userId === 'system') {
        return '系统'
      }
      
      // 优先使用Vuex store中的用户昵称
      if (String(userId) === String(this.userId)) {
        return this.userNickName || this.userName || '用户'
      }
      
      // 如果是匿名用户，返回固定的用户名
      if (userId === 'anonymous_default') {
        return '匿名用户'
      }
      
      // 查找用户，确保类型一致
      const user = this.users.find(u => String(u.userId) === String(userId))
      return user ? (user.nickName || user.userName) : '未知用户'
    },
    
    // 获取用户头像
    getUserAvatar(userId) {
      // 优先使用Vuex store中的用户头像
      if (String(userId) === String(this.userId)) {
        return this.userAvatar || ''
      }
      
      const user = this.users.find(u => String(u.userId) === String(userId))
      return user ? user.avatar || '' : ''
    },
    
    // 生成会话ID
    generateSessionId() {
      return 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
    }
  }
}
</script>

<style lang="scss" scoped>
.online-user-drawer {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 9999;
  pointer-events: none;
  
  .drawer-overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    opacity: 0;
    transition: opacity 0.3s ease;
    pointer-events: none;
  }
  
  .drawer-content {
    position: absolute;
    top: 0;
    left: -400px;
    width: 380px;
    height: 100%;
    background: #fff;
    box-shadow: 2px 0 12px rgba(0, 0, 0, 0.1);
    transition: left 0.3s ease;
    display: flex;
    flex-direction: column;
    pointer-events: auto;
  }
  
  &.open {
    pointer-events: auto;
    
    .drawer-overlay {
      opacity: 1;
      pointer-events: auto;
    }
    
    .drawer-content {
      left: 0;
    }
  }
  
  .drawer-header {
    padding: 16px 20px;
    border-bottom: 1px solid #eaeaea;
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    h3 {
      margin: 0;
      font-size: 16px;
      font-weight: 600;
    }
    
    .header-actions {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    
    .action-btn {
      padding: 0;
      font-size: 14px;
      color: #909399;
      
      &:hover {
        color: #606266;
      }
    }
    
    .close-btn {
      padding: 0;
      font-size: 18px;
      color: #909399;
      
      &:hover {
        color: #606266;
      }
    }
  }
  
  .drawer-body {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }
  
  // 用户列表区域
  .user-list-section {
    max-height: 300px;
    overflow-y: auto;
    padding: 16px;
    border-bottom: 1px solid #eaeaea;
  }
  
  // 群聊区域
  .chat-section {
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
  }
  
  // 消息列表
  .message-list {
    flex: 1;
    padding: 16px;
    overflow-y: auto;
    background: #f9f9f9;
  }
  
  // 消息输入区域
  .message-input-section {
    padding: 16px;
    border-top: 1px solid #eaeaea;
    background: #fff;
  }
  
  // 消息项
  .message-item {
    display: flex;
    margin-bottom: 16px;
    align-items: flex-start;
    
    &.own {
      flex-direction: row-reverse;
      
      .message-content {
        align-items: flex-end;
        
        .message-body {
          background: #409EFF;
          color: #fff;
          border-radius: 8px 0 8px 8px;
        }
      }
    }
  }
  
  // 消息头像
  .message-avatar {
    margin: 0 8px;
  }
  
  // 消息内容
  .message-content {
    flex: 1;
    display: flex;
    flex-direction: column;
    max-width: 70%;
    
    .message-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 4px;
      
      .sender-name {
        font-size: 12px;
        font-weight: 500;
        color: #606266;
      }
      
      .message-time {
        font-size: 10px;
        color: #909399;
      }
    }
    
    .message-body {
      padding: 10px 12px;
      background: #f0f0f0;
      border-radius: 0 8px 8px 8px;
      word-wrap: break-word;
      font-size: 14px;
      line-height: 1.4;
    }
    
    .message-status {
      display: flex;
      justify-content: flex-end;
      margin-top: 4px;
      
      .el-icon {
        font-size: 12px;
        color: #909399;
      }
    }
  }
  
  // 输入操作区
  .input-actions {
    display: flex;
    justify-content: flex-end;
    margin-top: 8px;
  }
  
  // 加载更多
  .loading-more {
    display: flex;
    justify-content: center;
    align-items: center;
    padding: 12px 0;
    
    .el-icon {
      font-size: 14px;
      margin-right: 8px;
      color: #909399;
    }
    
    span {
      font-size: 12px;
      color: #909399;
    }
  }
  
  .loading-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 200px;
    
    .el-icon {
      font-size: 32px;
      margin-bottom: 12px;
      color: #409EFF;
    }
    
    span {
      color: #909399;
    }
  }
  
  .empty-state {
    padding: 40px 0;
    display: flex;
    justify-content: center;
    align-items: center;
    
    .empty-content {
      display: flex;
      flex-direction: column;
      align-items: center;
      
      i {
        font-size: 32px;
        margin-bottom: 12px;
        color: #909399;
      }
      
      span {
        color: #909399;
      }
    }
  }
  
  .user-cards {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  
  .user-card {
    background: #f5f7fa;
    border-radius: 8px;
    padding: 12px;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
    }
    
    .card-header {
      display: flex;
      align-items: center;
      margin-bottom: 8px;
      
      .user-avatar {
        margin-right: 10px;
      }
      
      .user-info {
        flex: 1;
        
        h4 {
          margin: 0 0 2px 0;
          font-size: 14px;
          font-weight: 600;
        }
        
        .dept-name {
          margin: 0;
          font-size: 12px;
          color: #909399;
        }
      }
    }
    
    .card-body {
      margin-bottom: 8px;
      
      .info-item {
        display: flex;
        align-items: center;
        margin-bottom: 4px;
        font-size: 11px;
        
        i {
          margin-right: 6px;
          color: #409EFF;
          font-size: 12px;
        }
        
        span {
          color: #606266;
        }
      }
    }
    
    .card-footer {
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>