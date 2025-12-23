<template>
  <div class="nx-access-control-page modern-flat-ui">

    <header class="page-header-v2">
      <div class="header-content-wrapper">
        <div class="header-left-group">
          <div class="ws-status-pill" :class="{'is-connected': isWsConnected, 'is-disconnected': !isWsConnected}">
            <i :class="isWsConnected ? 'el-icon-check' : 'el-icon-close'"></i>
            实时状态: {{ isWsConnected ? '已连接' : '连接断开' }}
          </div>
          <div class="online-status-pill">
            <i class="el-icon-s-custom online-icon"></i>
            <span class="online-label">活跃终端:</span>
            <span class="online-count-value">{{ onlineCount }}</span>
          </div>
          <div class="notice-alert-bar">
            <i class="el-icon-info notice-icon"></i>
            <span class="notice-text">数据已实现快照化，支持查看用户在同一页面的多次提交历史。</span>
          </div>
          <el-button
            size="small"
            type="danger"
            plain
            icon="el-icon-delete-solid"
            @click="handleDeleteOfflineData"
            class="delete-offline-btn"
          >清理冗余缓存</el-button>
        </div>
        <div class="header-actions-v2">
          <i class="el-icon-refresh action-icon" @click="handleRefresh" title="刷新页面"></i>
          <i class="el-icon-full-screen action-icon" @click="toggleFullScreen" title="全屏监控"></i>
        </div>
      </div>
    </header>

    <main class="main-content-area-v2">
      <transition-group name="list-complete" tag="div" class="user-cards-container">
        <div v-for="user in userList" :key="user.sessionId" class="card-row-wrapper list-complete-item">
          <div class="user-main-info">
            <div class="info-header">
              <div class="user-id-box">
                <span class="id-label">会话ID:</span>
                <span class="id-value">{{ user.sessionId }}</span>
                <el-tag size="mini" effect="dark" type="info" class="ip-tag">{{ user.userIp }}</el-tag>
              </div>
              <div class="status-meta-container">
                <div class="current-status-tag" :class="getStatusClass(user.currentStatus)">
                  <i class="el-icon-loading" v-if="user.currentStatus && user.currentStatus.includes('输入')"></i>
                  {{ user.currentStatus || '待机中' }}
                </div>
                <div class="last-active-time">最后同步: {{ formatTime(user.updateTime) }}</div>
              </div>
            </div>

            <div class="trace-timeline-v2">
              <el-timeline>
                <el-timeline-item
                  v-for="(node, nIdx) in user.pageLink"
                  :key="nIdx"
                  :timestamp="formatTime(node.entryTime)"
                  placement="top"
                  :type="node.page === user.lastActivePage ? 'primary' : ''"
                >
                  <el-card shadow="never" class="page-node-card">
                    <div slot="header" class="node-header">
                      <span class="page-name"><i class="el-icon-document"></i> {{ node.page }}</span>
                      <el-tag size="mini" v-if="node.page === user.lastActivePage" type="success">当前位置</el-tag>
                    </div>

                    <div class="snapshot-container">
                      <div class="snapshot-item" v-for="(snapshot, sIdx) in node.dataList" :key="sIdx" v-if="hasRealData(snapshot)">
                        <div class="snapshot-label">
                          <span class="record-num">记录 #{{ sIdx + 1 }}</span>
                          <span class="record-status" :class="{'is-final': snapshot._snapshotStatus === '最终提交完成'}">
                              {{ snapshot._snapshotStatus || '同步中' }}
                          </span>
                          <span class="record-time">{{ formatTime(snapshot._finishTime || snapshot._updateTime) }}</span>
                        </div>
                        <div class="data-content">
                          <div v-for="(val, key) in filterBusinessData(snapshot)" :key="key" class="data-row">
                            <span class="data-key">{{ key }}:</span>
                            <span class="data-val">{{ val }}</span>
                          </div>
                        </div>
                      </div>
                    </div>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </div>

            <div class="action-buttons-group-v2">
              <el-button size="mini" type="primary" icon="el-icon-position" @click="handleRedirect(user)">远程跳转</el-button>
              <el-button size="mini" type="warning" icon="el-icon-refresh-left" @click="handleReset(user)">重置会话</el-button>
              <el-button size="mini" type="danger" icon="el-icon-circle-close" @click="confirmDisconnect(user)">强制断开</el-button>
            </div>
          </div>
        </div>
      </transition-group>

      <el-empty v-if="userList.length === 0" description="暂无活跃追踪对象" :image-size="200"></el-empty>
    </main>

    <el-dialog title="发送跳转指令" :visible.sync="redirectDialogVisible" width="400px">
      <el-form label-position="top">
        <el-form-item label="目标页面 URL">
          <el-input v-model="redirectUrl" placeholder="例如: /login_step2.html"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="redirectDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="executeRedirect">确认下发</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import SockJS from 'sockjs-client';
import Stomp from 'stompjs';

export default {
  name: 'TrackerMonitor',
  data() {
    return {
      userList: [],
      isWsConnected: false,
      stompClient: null,
      onlineCount: 0,
      redirectDialogVisible: false,
      redirectUrl: '',
      activeUser: null
    };
  },
  created() {
    this.initWebSocket();
  },
  methods: {
    initWebSocket() {
      // 1. 管理员也给一个 ID 标识，防止拦截器报警
      const adminId = 'ADMIN-' + Math.random().toString(36).substr(2, 5);

      // 2. 🚨 同样在 URL 后面拼接参数
      const socketUrl = 'http://localhost:8080/ws/tracker?session-id=' + adminId;
      const socket = new SockJS(socketUrl);

      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = null;

      // 3. 🚨 在 connectHeaders 中也带上
      const connectHeaders = {
        'session-id': adminId
      };
      this.stompClient.connect(connectHeaders, () => {
        this.isWsConnected = true;
        // 订阅实时更新
        this.stompClient.subscribe('/topic/updates', (msg) => {
          const data = JSON.parse(msg.body);
          this.updateUserList(data);
        });
        // 订阅统计信息
        this.stompClient.subscribe('/topic/online_stats', (msg) => {
          this.onlineCount = JSON.parse(msg.body).count || 0;
        });
        // 请求初始数据
        this.stompClient.send("/app/request_history", {}, "{}");
      }, () => {
        this.isWsConnected = false;
        setTimeout(this.initWebSocket, 5000);
      });
    },
    updateUserList(data) {
      // 统一获取 ID
      const sid = data.sessionId || data.session_id;

      if (data.event === 'Offline') {
        this.userList = this.userList.filter(u => (u.sessionId || u.session_id) !== sid);
        return;
      }

      const index = this.userList.findIndex(u => (u.sessionId || u.session_id) === sid);

      if (index > -1) {
        this.$set(this.userList, index, data);
      } else {
        // 存入时也确保有 ID，防止 key 报错
        if (!data.sessionId) data.sessionId = data.session_id;
        this.userList.unshift(data);
      }
    },
    // 过滤掉内部私有字段（以_开头的字段）
    filterBusinessData(snapshot) {
      const filtered = {};
      Object.keys(snapshot).forEach(key => {
        if (!key.startsWith('_')) filtered[key] = snapshot[key];
      });
      return filtered;
    },
    // 🌟 补全 handleRefresh 方法
    handleRefresh() {
      console.log('正在刷新数据...');
      // 这里编写你的刷新逻辑，例如重新调用初始化数据的函数
      this.initData();
    },

    initData() {

    },
    handleReset() {

    },

    // 🌟 补全 toggleFullScreen 方法
    toggleFullScreen() {
      if (!document.fullscreenElement) {
        document.documentElement.requestFullscreen();
      } else {
        if (document.exitFullscreen) {
          document.exitFullscreen();
        }
      }
    },
    hasRealData(snapshot) {
      return Object.keys(snapshot).some(key => !key.startsWith('_'));
    },
    getStatusClass(status) {
      if (!status) return 'status-idle';
      if (status.includes('提交')) return 'status-success';
      if (status.includes('输入')) return 'status-warning';
      return 'status-primary';
    },
    formatTime(timeStr) {
      if (!timeStr) return '--:--:--';
      const date = new Date(timeStr);
      return date.toTimeString().split(' ')[0];
    },
    // 原有操作方法
    handleDeleteOfflineData() {
      this.stompClient.send("/app/delete_offline", {}, "{}");
      this.$message.success('清理指令已发送');
    },
    handleRedirect(user) {
      this.activeUser = user;
      this.redirectDialogVisible = true;
    },
    executeRedirect() {
      this.stompClient.send("/app/send_command", {}, JSON.stringify({
        command: 'Redirect',
        session_id: this.activeUser.sessionId,
        target_url: this.redirectUrl
      }));
      this.redirectDialogVisible = false;
      this.$message.success('指令已送达');
    },
    confirmDisconnect(user) {
      this.$confirm('确定要中断该用户的 WebSocket 连接吗？', '警告', { type: 'warning' }).then(() => {
        this.stompClient.send("/app/disconnect", {}, user.sessionId);
      });
    }
  }
};
</script>

<style lang="scss" scoped>
.nx-access-control-page {
  background: #f0f2f5;
  min-height: 100vh;
  padding: 20px;

  .page-header-v2 {
    background: #fff;
    padding: 15px 25px;
    border-radius: 8px;
    margin-bottom: 20px;
    box-shadow: 0 2px 12px 0 rgba(0,0,0,.05);

    .header-content-wrapper {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .header-left-group {
      display: flex;
      align-items: center;
      gap: 20px;
    }
  }

  .card-row-wrapper {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    margin-bottom: 20px;
    border-left: 5px solid #409EFF;
    transition: all 0.3s cubic-bezier(.25,.8,.25,1);

    &:hover {
      box-shadow: 0 14px 28px rgba(0,0,0,0.1);
    }
  }

  .user-main-info {
    .info-header {
      display: flex;
      justify-content: space-between;
      border-bottom: 1px solid #ebeef5;
      padding-bottom: 15px;
      margin-bottom: 15px;
    }
  }

  .trace-timeline-v2 {
    margin-top: 20px;
    max-height: 500px;
    overflow-y: auto;
    padding: 10px;
  }

  .snapshot-container {
    .snapshot-item {
      background: #f8f9fb;
      border: 1px solid #eef1f6;
      border-radius: 6px;
      padding: 12px;
      margin-bottom: 10px;

      .snapshot-label {
        display: flex;
        justify-content: space-between;
        font-size: 12px;
        margin-bottom: 8px;
        color: #909399;

        .record-num { font-weight: bold; color: #409EFF; }
        .record-status { background: #e1f3d8; color: #67c23a; padding: 0 5px; border-radius: 3px; }
      }

      .data-row {
        font-family: 'Consolas', monospace;
        font-size: 13px;
        margin-bottom: 4px;
        .data-key { color: #606266; margin-right: 8px; }
        .data-val { color: #cf9236; font-weight: 500; }
      }
    }
  }

  // 状态样式
  .status-warning { color: #e6a23c; font-weight: bold; }
  .status-success { color: #67c23a; font-weight: bold; }
}

/* 动画效果 */
.list-complete-item { transition: all 1s; display: inline-block; width: 100%; }
.list-complete-enter, .list-complete-leave-to { opacity: 0; transform: translateY(30px); }
</style>
