<template>
  <div class="online-user-drawer" :class="{ 'open': visible }">
    <div class="drawer-overlay" @click="close"></div>
    <div class="drawer-content">
      <div class="drawer-header">
        <div class="header-left">
          <i class="el-icon-chat-dot-round"></i>
          <h3>群聊与在线监控</h3>
        </div>
        <div class="header-actions">
          <el-button type="text" @click="toggleUserList" class="action-btn">
            <i :class="showUserList ? 'el-icon-arrow-up' : 'el-icon-user-solid'"></i>
            <span>{{ showUserList ? '收起列表' : '查看在线' }}</span>
          </el-button>
          <el-button type="text" @click="close" class="close-btn">
            <i class="el-icon-close"></i>
          </el-button>
        </div>
      </div>

      <div class="drawer-body">
        <el-collapse-transition>
          <div v-show="showUserList" class="user-list-section">
            <div v-if="users.length === 0" class="empty-state">
              <i class="el-icon-loading"></i><span>同步用户中...</span>
            </div>
            <div v-else class="user-cards">
              <div v-for="user in users" :key="user.tokenId" class="user-card">
                <div class="card-main">
                  <div class="avatar-box">
                    <el-avatar :size="40" :src="getFullUrl(user.avatar)">
                      {{ (user.nickName || user.userName).charAt(0) }}
                    </el-avatar>
                    <div class="online-dot"></div>
                  </div>
                  <div class="user-base">
                    <h4 class="name">{{ user.nickName || user.userName }}</h4>
                    <span class="dept-tag">{{ user.deptName || '未分配部门' }}</span>
                  </div>
                </div>

                <div class="info-grid">
                  <div class="grid-item">
                    <i class="el-icon-monitor"></i>
                    <span>{{ user.browser }} / {{ user.os }}</span>
                  </div>
                  <div class="grid-item">
                    <i class="el-icon-location-information"></i>
                    <span>{{ user.loginLocation }}</span>
                  </div>
                  <div class="grid-item">
                    <i class="el-icon-position"></i>
                    <span>IP: {{ user.ipaddr }}</span>
                  </div>
                  <div class="grid-item">
                    <i class="el-icon-time"></i>
                    <span>{{ formatDate(user.loginTime) }}</span>
                  </div>
                </div>

                <div class="card-action">
                  <el-button type="danger" size="mini" plain round @click="handleForceLogout(user)" v-hasPermi="['monitor:online:forceLogout']">
                    强退用户
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </el-collapse-transition>

        <div class="chat-section">
          <div class="message-list" ref="messageList">
            <div v-for="msg in messages" :key="msg.id"
                 class="message-item"
                 :class="{ 'is-own': isOwn(msg.senderId), 'is-system': msg.type === 'system' }">

              <template v-if="msg.type === 'system'">
                <div class="system-tip"><span>{{ msg.content }}</span></div>
              </template>

              <template v-else>
                <div class="msg-avatar">
                  <el-avatar :size="36" :src="getFullUrl(getSenderInfo(msg.senderId).avatar)">
                    {{ getSenderInfo(msg.senderId).name.charAt(0) }}
                  </el-avatar>
                </div>

                <div class="msg-main">
                  <div class="msg-header">
                    <span class="nick">{{ getSenderInfo(msg.senderId).name }}</span>
                    <span class="time">{{ formatDate(msg.timestamp) }}</span>
                  </div>

                  <div class="msg-bubble">{{ msg.content }}</div>

                  <div class="msg-footer-info" v-if="!isOwn(msg.senderId)">
                    <span class="info-tag"><i class="el-icon-office-building"></i> {{ getSenderInfo(msg.senderId).dept }}</span>
                    <span class="info-tag"><i class="el-icon-map-marker"></i> {{ getSenderInfo(msg.senderId).location }}</span>
                  </div>
                </div>
              </template>
            </div>
          </div>

          <div class="input-panel">
            <div class="tool-bar">
              <i class="el-icon-microphone"></i>
              <i class="el-icon-picture-outline"></i>
              <i class="el-icon-folder-opened"></i>
            </div>
            <el-input
              v-model="inputMsg"
              type="textarea"
              :rows="3"
              placeholder="请输入内容..."
              @keydown.enter.native.prevent="handleSend"
              resize="none"
            ></el-input>
            <div class="footer-bar">
              <el-button type="primary" size="small" @click="handleSend" :disabled="!inputMsg.trim()">
                发送 (Enter)
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { forceLogout } from "@/api/monitor/online"
import { formatDate } from "@/utils/dateUtil"

export default {
  name: 'OnlineUserDrawer',
  props: {
    visible: Boolean,
    messages: { type: Array, default: () => [] },
    users: { type: Array, default: () => [] }
  },
  data() {
    return {
      showUserList: false,
      inputMsg: '',
      currentUserId: ''
    }
  },
  watch: {
    visible(val) {
      if (val) {
        this.currentUserId = String(this.$store.state.user.id || '');
        this.scrollToBottom();
      }
    },
    'messages.length'() { this.scrollToBottom(); }
  },
  methods: {
    formatDate,
    close() { this.$emit('update:visible', false); },
    toggleUserList() { this.showUserList = !this.showUserList; },
    isOwn(id) { return String(id) === this.currentUserId; },

    // 🚨 核心逻辑：从在线列表中提取发送者的所有核心信息
    getSenderInfo(senderId) {
      if (senderId === 'system') return { name: '系统', avatar: '', dept: '系统通知', location: '云端' };
      const user = this.users.find(u => String(u.userId) === String(senderId));
      if (user) {
        return {
          name: user.nickName || user.userName,
          avatar: user.avatar,
          dept: user.deptName || '无部门',
          location: user.loginLocation || '未知地点'
        };
      }
      return { name: `用户(${senderId})`, avatar: '', dept: '未知', location: '未知' };
    },

    // 🚨 路径修复：补全后端 API 前缀
    getFullUrl(path) {
      if (!path) return '';
      if (path.startsWith('http')) return path;
      return process.env.VUE_APP_BASE_API + path;
    },

    handleSend() {
      if (!this.inputMsg.trim()) return;
      this.$emit('send-message', {
        content: this.inputMsg,
        senderId: this.currentUserId,
        timestamp: Date.now()
      });
      this.inputMsg = '';
    },

    handleForceLogout(user) {
      this.$confirm(`确定强退 "${user.userName}" 吗？`, '提示', { type: 'warning' }).then(() => {
        forceLogout(user.tokenId).then(() => {
          this.$message.success('强制下线成功');
          this.$emit('refresh-users');
        });
      }).catch(() => {});
    },

    scrollToBottom() {
      this.$nextTick(() => {
        const el = this.$refs.messageList;
        if (el) el.scrollTop = el.scrollHeight;
      });
    }
  }
}
</script>

<style lang="scss" scoped>
.online-user-drawer {
  position: fixed; top: 0; left: 0; width: 100%; height: 100%; z-index: 9999; pointer-events: none;
  .drawer-overlay { position: absolute; width: 100%; height: 100%; background: rgba(0,0,0,0.3); backdrop-filter: blur(2px); opacity: 0; transition: 0.3s; pointer-events: none; }
  .drawer-content { position: absolute; left: -400px; width: 380px; height: 100%; background: #fdfdfe; box-shadow: 15px 0 30px rgba(0,0,0,0.1); transition: 0.4s cubic-bezier(0.23, 1, 0.32, 1); display: flex; flex-direction: column; pointer-events: auto; }
  &.open { pointer-events: auto; .drawer-overlay { opacity: 1; pointer-events: auto; } .drawer-content { left: 0; } }

  .drawer-header {
    padding: 15px 20px; background: #fff; border-bottom: 1px solid #f0f0f0; display: flex; justify-content: space-between; align-items: center;
    .header-left { display: flex; align-items: center; gap: 10px; h3 { margin: 0; font-size: 15px; color: #333; } i { color: #409EFF; font-size: 18px; } }
  }

  .drawer-body { flex: 1; display: flex; flex-direction: column; overflow: hidden; }

  // 在线列表美化
  .user-list-section {
    background: #f5f7fa; max-height: 380px; overflow-y: auto; padding: 12px;
    .user-card {
      background: #fff; border-radius: 10px; padding: 12px; margin-bottom: 12px; border: 1px solid #ebeef5;
      .card-main {
        display: flex; align-items: center; gap: 12px; margin-bottom: 10px;
        .avatar-box { position: relative; .online-dot { position: absolute; bottom: 0; right: 0; width: 10px; height: 10px; background: #67c23a; border: 2px solid #fff; border-radius: 50%; } }
        .user-base { h4 { margin: 0 0 4px; font-size: 14px; color: #2c3e50; } .dept-tag { font-size: 11px; background: #ecf5ff; color: #409eff; padding: 2px 6px; border-radius: 4px; } }
      }
      .info-grid {
        display: grid; grid-template-columns: 1fr 1fr; gap: 6px; border-top: 1px dashed #eee; padding-top: 10px;
        .grid-item { display: flex; align-items: center; gap: 5px; font-size: 11px; color: #7f8c8d; i { color: #409EFF; } }
      }
      .card-action { display: flex; justify-content: flex-end; margin-top: 8px; }
    }
  }

  // 聊天气泡美化
  .chat-section { flex: 1; display: flex; flex-direction: column; background: #f9fbff; }
  .message-list { flex: 1; padding: 15px; overflow-y: auto; }
  .message-item {
    display: flex; gap: 10px; margin-bottom: 18px;
    &.is-own { flex-direction: row-reverse; .msg-main { align-items: flex-end; .msg-header { flex-direction: row-reverse; } .msg-bubble { background: #409EFF; color: #fff; border-radius: 15px 2px 15px 15px; } } }
    &.is-system { justify-content: center; .system-tip { font-size: 11px; color: #999; background: #f0f0f0; padding: 2px 10px; border-radius: 10px; } }

    .msg-main {
      max-width: 70%; display: flex; flex-direction: column;
      .msg-header { display: flex; gap: 8px; margin-bottom: 4px; .nick { font-size: 12px; color: #666; font-weight: bold; } .time { font-size: 10px; color: #bbb; } }
      .msg-bubble { padding: 8px 14px; background: #fff; border-radius: 2px 15px 15px 15px; font-size: 13px; line-height: 1.5; box-shadow: 0 2px 10px rgba(0,0,0,0.03); word-break: break-all; }

      .msg-footer-info {
        display: flex; gap: 6px; margin-top: 5px;
        .info-tag { font-size: 10px; color: #409eff; background: rgba(64,158,255,0.08); padding: 1px 5px; border-radius: 3px; display: flex; align-items: center; gap: 3px; }
      }
    }
  }

  .input-panel {
    background: #fff; padding: 10px 15px; border-top: 1px solid #eee;
    .tool-bar { display: flex; gap: 15px; margin-bottom: 5px; i { font-size: 18px; color: #909399; cursor: pointer; &:hover { color: #409EFF; } } }
    .footer-bar { display: flex; justify-content: flex-end; margin-top: 8px; }
  }
}
</style>
