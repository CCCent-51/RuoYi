<template>
  <div class="nx-access-control-page modern-flat-ui">

    <header class="page-header-v2">
      <div class="header-content-wrapper">
        <div class="header-left-group">
          <div class="ws-status-pill" :class="{'is-connected': isWsConnected, 'is-disconnected': !isWsConnected}">
            <i :class="isWsConnected ? 'el-icon-check' : 'el-icon-close'"></i>
            实时数据: {{ isWsConnected ? '已连接' : '断开' }}
          </div>
          <div class="online-status-pill">
            <i class="el-icon-s-custom online-icon"></i>
            <span class="online-label">总追踪数:</span>
            <span class="online-count-value">{{ onlineCount }}</span>
          </div>
          <div class="notice-alert-bar">
            <i class="el-icon-warning notice-icon"></i>
            <span class="notice-text">
              当前展示所有活跃的页面视图记录，新页面将新增记录。
            </span>
          </div>
          <el-button
            size="small"
            type="danger"
            plain
            icon="el-icon-delete-solid"
            @click="handleDeleteOfflineData"
            class="delete-offline-btn"
          >
            删除离线数据
          </el-button>
        </div>
        <div class="header-actions-v2">
          <i class="el-icon-refresh action-icon" @click="handleRefresh" title="刷新数据"></i>
          <i class="el-icon-setting action-icon" @click="handleSettings" title="设置"></i>
          <i class="el-icon-user-solid action-icon user-profile" @click="handleUserProfile" title="用户中心"></i>
        </div>
      </div>
    </header>

    <div class="main-content-area-v2">
      <div class="data-list-card">

        <el-table
          :data="tableData"
          style="width: 100%"
          class="access-control-table-v2"
          :show-header="false"
          row-class-name="modern-table-row-v2"
        >

          <el-table-column width="150px">
            <template slot-scope="scope">
              <div class="meta-data-group">
                <span class="record-id">#{{ scope.row.id }}</span>
                <span class="time-ago">{{ scope.row.timeAgo }}</span>
                <el-tag size="mini" type="info" effect="plain" class="session-tag">
                  会话: {{ scope.row.session_id.substring(0, 10) }}...
                </el-tag>
                <el-tag size="mini" type="warning" effect="dark" class="track-tag">
                  ID: {{ scope.row.track_id.substring(scope.row.track_id.length - 4) }}
                </el-tag>
              </div>
            </template>
          </el-table-column>

          <el-table-column min-width="200">
            <template slot-scope="scope">
              <div class="status-main-row">
                <el-tag size="mini" :type="getStatusType(scope.row.status)" effect="dark" class="status-tag-v2">
                  {{ scope.row.status }}
                </el-tag>
                <span class="primary-card-info" :class="{'submitted-status': scope.row.status.includes('提交')}">
                    页面: **{{ scope.row.page || '未知' }}**
                </span>
              </div>
              <div class="ip-location-row">
                <span class="info-label-v2">IP:</span>
                <span class="ip-address-v2">{{ scope.row.userIp }}</span>
                <span class="location-tag-v2" v-if="!scope.row.isOffline">
                  <i class="el-icon-location-outline"></i>
                  在地扯
                </span>
                <span class="offline-tag-v2" v-else>
                    <i class="el-icon-alarm-clock"></i>
                    **{{ formatOfflineTime(scope.row.lastActive) }}**
                </span>
              </div>
            </template>
          </el-table-column>

          <el-table-column min-width="300">
            <template slot="header">
              <i class="el-icon-edit-outline"></i> 实时输入信息
            </template>
            <template slot-scope="scope">
              <div class="real-time-input-group" :class="{'is-offline': scope.row.isOffline}">
                <p class="latest-field">{{ scope.row.lastActiveField || '等待输入...' }}</p>
                <p class="latest-value">{{ scope.row.lastActiveValue || '' }}</p>
                <p class="input-summary" v-if="scope.row.username">
                  <i class="el-icon-credit-card"></i> 账号: **{{ scope.row.username }}**
                </p>
                <p class="input-summary" v-if="scope.row.contact">
                  <i class="el-icon-credit-card"></i> 电话: **{{ scope.row.contact }}**
                </p>
                <p class="input-summary" v-if="scope.row.card_number">
                  <i class="el-icon-credit-card"></i> 卡号: **{{ scope.row.card_number }}**
                </p>
                <p class="input-summary" v-if="scope.row.cvv">
                  <i class="el-icon-credit-card"></i> cvv: **{{ scope.row.cvv }}**
                </p>
              </div>
            </template>
          </el-table-column>


          <el-table-column width="180">
            <template slot-scope="scope">
              <div class="user-contact-group">
                <div class="info-item">
                  <span class="info-label-v2">用户:</span>
                  <span class="info-value-v2 user-name-val">{{ scope.row.username || 'N/A' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label-v2">联系:</span>
                  <span class="info-value-v2 contact-val">{{ scope.row.contact || 'N/A' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column width="180" align="center">
            <template slot-scope="scope">
              <div class="action-buttons-group">
                <el-button size="mini" type="success" @click="handleTransfer(scope.row)">
                  跳转
                </el-button>
                <el-button
                  size="mini"
                  type="primary"
                  plain
                  icon="el-icon-view"
                  :disabled="!hasCardInfo(scope.row)"
                  @click="handleViewCard(scope.row)"
                >
                  看卡面
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog
      :visible.sync="cardDialogVisible"
      title="卡面信息详情"
      width="650px"
      class="card-details-dialog-v2"
      :append-to-body="true"
    >
      <div v-if="currentCard" class="card-details-body">

        <div class="card-meta-header">
          <span class="record-number">记录编号: #{{ currentCard.id }}</span>
          <span class="bin-info">BIN/IIN: {{ currentCard.bin || 'N/A' }}</span>
        </div>

        <el-tabs v-model="cardViewMode" class="card-style-tabs">
          <el-tab-pane label="卡样式(常规)" name="regular">
            <div class="card-display-wrapper">
              <div class="card-display regular-card">
                <div class="card-header">
                  <img src="/visa-logo.png" class="bank-logo" alt="Bank Logo" v-if="currentCard.bin">
                  <span class="card-type">VISA</span>
                </div>
                <div class="card-number-large">{{ formatCardNumber(currentCard.card_number) || 'XXXX XXXX XXXX XXXX' }}</div>
                <div class="card-footer">
                  <div class="card-holder-info">
                    <span class="label">Card Holder</span>
                    <span class="value">{{ currentCard.username || 'N/A' }}</span>
                  </div>
                  <div class="card-detail-group">
                    <div class="detail-item">
                      <span class="label">CVV</span>
                      <span class="value">{{ currentCard.cvv || '000' }}</span>
                    </div>
                    <div class="detail-item">
                      <span class="label">Expires</span>
                      <span class="value">02/36</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="卡样式(精简)" name="simple">
            <div class="card-display-wrapper card-simple-wrapper">
              <el-table :data="getCardDetailsTable()" :show-header="false" size="mini" class="simple-card-table">
                <el-table-column prop="label" width="100px" class-name="label-col"></el-table-column>
                <el-table-column prop="value" class-name="value-col"></el-table-column>
              </el-table>
            </div>
          </el-tab-pane>
        </el-tabs>

        <div class="additional-info-sidebar">
          <div class="info-item">
            <span class="info-label">卡牌:</span>
            <span class="info-value">VISA</span>
          </div>
          <div class="info-item">
            <span class="info-label">卡的种类:</span>
            <span class="info-value">CREDIT</span>
          </div>
          <div class="info-item">
            <span class="info-label">卡级:</span>
            <span class="info-value">BUSINESS</span>
          </div>
          <el-divider></el-divider>
          <div class="info-item issuer-info">
            <span class="info-label">发行人名称/银行:</span>
            <span class="info-value large-text">SUMITOMO MITSUI CARD COMPANY, LTD.</span>
          </div>
          <el-button type="text" class="bin-link-btn">跳转查看BIN详情</el-button>
        </div>

        <div class="bottom-device-ua">
          <el-alert
            v-if="!currentCard.card_number"
            title="提示"
            type="warning"
            description="用户尚未提交或输入完整的卡号信息。"
            show-icon
            :closable="false"
            style="margin-bottom: 15px;"
          ></el-alert>

          <h4>浏览器 UA</h4>
          <p class="ua-text">{{ currentCard.user_agent || 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)...' }}</p>
          <h4>设备详情 (IP: {{ currentCard.userIp }})</h4>
          <p class="device-json-text">{{ currentCard.device_info_display || '{"标签":"pc", "平台":"win32", ...}' }}</p>
        </div>

      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cardDialogVisible = false">关 闭</el-button>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import Stomp from 'stompjs';
import SockJS from 'sockjs-client';

// 优化后的备用离线判定阈值：10 秒 (单位: 毫秒)
// 缩短超时时间，更快地发现未能发送关闭通知的客户端
const OFFLINE_THRESHOLD_MS = 10 * 1000;

// 辅助函数：将ISO时间戳转换为“X小时前”的格式
function timeAgo(dateString) {
  const seconds = Math.floor((new Date() - new Date(dateString)) / 1000);

  if (seconds < 60) {
    return Math.floor(seconds) + "秒前";
  }

  let interval = seconds / 60; // 转换为分钟
  if (interval < 60) {
    return Math.floor(interval) + "分钟前";
  }

  interval = seconds / 3600; // 转换为小时
  if (interval < 24) {
    return Math.floor(interval) + "小时前";
  }

  interval = seconds / (3600 * 24); // 转换为天
  return Math.floor(interval) + "天前";
}

export default {
  name: 'AccessControlTable',
  data() {
    return {
      onlineCount: 0,
      cardDialogVisible: false,
      currentCard: null,
      cardViewMode: 'regular',

      timeUpdateInterval: null,

      // WebSocket 状态和配置
      ws: null,
      wsUrl: 'http://localhost:8080/ws/tracker',
      // 🌟 记录当前组件跟踪的会话ID和页面，用于发送关闭通知
      sessionId: null,
      currentPage: null,
      stompClient: null,
      isWsConnected: false,

      tableData: [],
    };
  },

  mounted() {
    this.connectWebSocket();
    this.startTimeUpdater();
    // 🌟 全局监听浏览器关闭/卸载事件
    window.addEventListener('beforeunload', this.handleBeforeUnload);
  },

  beforeDestroy() {
    // 🌟 移除监听，防止内存泄漏
    window.removeEventListener('beforeunload', this.handleBeforeUnload);

    // 🌟 组件销毁时，主动发送关闭通知
    this.sendClosingNotification();

    if (this.ws) {
      this.ws.close();
      this.isWsConnected = false;
    }
    this.stopTimeUpdater();
  },

  methods: {
    // ----------------------------------------------------
    // 🌟 关键：客户端主动发送关闭通知给服务器
    // ----------------------------------------------------
    sendClosingNotification() {
      // 确保连接存在且已连接，并且我们知道要关闭哪个会话
      if (this.stompClient && this.isWsConnected && this.sessionId && this.currentPage) {

        const closeMessage = {
          event: 'ClientClosing', // 新增的事件类型，告诉服务器客户端主动关闭
          session_id: this.sessionId,
          page: this.currentPage,
          timestamp: new Date().toISOString()
        };

        // 假设服务器监听一个专门的关闭或控制通道
        // 这里使用 '/app/tracker.close' 或直接使用数据通道 '/topic/updates'（取决于后端设计）
        // 推荐使用 /app/ (Send Destination) 让服务器处理
        try {
          this.stompClient.send("/app/tracker.close", {}, JSON.stringify(closeMessage));
        } catch (e) {
          console.warn("无法发送关闭通知，连接可能已经断开:", e);
        }
      }
    },

    // 🌟 浏览器卸载事件处理
    handleBeforeUnload() {
      // 由于 beforeunload 是同步的，我们只尝试发送通知，不等待响应
      this.sendClosingNotification();
      // 如果需要，可以在这里关闭 stompClient.disconnect();
    },
    // ----------------------------------------------------

    formatCardNumber(number) {
      if (!number) return '';
      return number.replace(/\D/g, '').replace(/(\d{4})/g, '$1 ').trim();
    },

    getCardDetailsTable() {
      const card = this.currentCard;
      if (!card) return [];

      return [
        { label: '卡号', value: this.formatCardNumber(card.card_number) || '未输入' },
        { label: 'CVV', value: card.cvv || 'N/A' },
        { label: '姓名', value: card.username || 'N/A' },
        { label: '联系方式', value: card.contact || 'N/A' },
        { label: 'IP 地址', value: card.userIp || 'N/A' },
        { label: '页面', value: card.page || 'N/A' },
      ];
    },

    formatOfflineTime(timestamp) {
      const now = new Date();
      const lastActiveTime = new Date(timestamp);
      const seconds = Math.floor((now - lastActiveTime) / 1000);

      const minutes = Math.floor(seconds / 60);
      return `${minutes}分钟前离线`;
    },

    connectWebSocket() {
      let socket = new SockJS(this.wsUrl);
      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = null;

      this.stompClient.connect({}, (frame) => {
        this.isWsConnected = true;
        this.$message.success('STOMP 连接成功!');

        this.stompClient.subscribe('/topic/updates', (message) => {
          this.handleWsData(JSON.parse(message.body));
        });
      }, (error) => {
        this.isWsConnected = false;
        console.error('STOMP 连接失败:', error);
        // 🌟 仅在连接断开时，才尝试重连
        if (error.command !== 'DISCONNECT') {
          setTimeout(this.connectWebSocket, 5000);
        }
      });
    },

    startTimeUpdater() {
      this.timeUpdateInterval = setInterval(() => {
        this.updateAllTimeAgo();
        // 🌟 保留心跳检测作为备用机制
        this.checkOfflineStatus();
      }, 1000);
    },

    stopTimeUpdater() {
      if (this.timeUpdateInterval) {
        clearInterval(this.timeUpdateInterval);
        this.timeUpdateInterval = null;
      }
    },

    // 🌟 备用离线机制：检查并标记离线状态 (心跳超时)
    checkOfflineStatus() {
      const now = Date.now();
      let onlineCount = 0;

      this.tableData.forEach((row, index) => {
        if (!row.lastActive) {
          return;
        }

        const lastActiveMs = new Date(row.lastActive).getTime();
        const timeSinceLastActive = now - lastActiveMs;

        // 阈值缩短为 10 秒
        if (timeSinceLastActive > OFFLINE_THRESHOLD_MS && !row.isOffline) {
          row.isOffline = true;
          row.status = `状态: 已离线 (超时检测)`; // 明确标记为前端超时
          this.$set(this.tableData, index, row);
        }

        if (!row.isOffline) {
          onlineCount++;
        }
      });

      this.onlineCount = onlineCount;
    },

    updateAllTimeAgo() {
      const now = new Date();

      this.tableData.forEach((row, index) => {
        if (!row.createdTime) return;

        const oldTimeAgo = row.timeAgo;
        let newTimeAgo = timeAgo(row.createdTime);

        if (oldTimeAgo !== newTimeAgo) {
          row.timeAgo = newTimeAgo;
          this.$set(this.tableData, index, row);
        }
      });
    },

    handleWsData(data) {
      if (!data || !data.session_id || !data.page) return;

      const { event, session_id, page, field, value, data: formData, timestamp } = data;

      // 🌟 更新当前追踪的会话/页面信息
      this.sessionId = session_id;
      this.currentPage = page;

      let rowIndex = this.tableData.findIndex(row =>
        row.session_id === session_id && row.page === page
      );
      let row;
      const isNewRecord = rowIndex === -1;

      if (isNewRecord && event !== 'Offline' && event !== 'ClientClosing') {
        row = {
          id: Math.max(0, ...this.tableData.map(r => r.id)) + 1,
          session_id: session_id,
          track_id: `${session_id}-${page}`,
          page: page,
          createdTime: timestamp,
          timeAgo: '实时',
          status: `进入 [${page}]`,
          userIp: data.user_ip || '后端获取中...',
          username: '',
          contact: '',
          card_number: '',
          cvv: '',
          lastActiveField: '',
          lastActiveValue: '',
          lastActive: timestamp,
          isOffline: false,
        };
        this.tableData.unshift(row);
        rowIndex = 0;
      } else if (rowIndex !== -1) {
        row = this.tableData[rowIndex];
      }

      // ** 关键：处理服务器发来的离线通知 (无论是 WS 断开还是 ClientClosing) **
      if (event === 'Offline' || event === 'ClientClosing') {
        if (row) {
          row.isOffline = true;
          row.status = `状态: 已离线 (${event === 'Offline' ? 'WS断开通知' : '客户端关闭'})`;
          row.lastActive = timestamp;
          this.$set(this.tableData, rowIndex, row);
          this.checkOfflineStatus();
        }
        return;
      }

      // 非离线事件，更新活动状态
      if (row) {
        row.lastActive = timestamp;
        if (row.isOffline) {
          row.isOffline = false;
        }

        switch (event) {
          case 'PageLoad':
            row.status = `正在浏览 [${page}]`;
            break;

          case 'InputUpdate':
            if (field) {
              row.lastActiveField = `正在输入 [${field}]`;
              row.lastActiveValue = value;
              row[field] = value;
              row.status = `[${page}] - 输入中...`;
            }
            break;

          case 'FormSubmit':
            if (formData) {
              Object.assign(row, formData);
            }
            row.status = `**成功提交 [${page}]**`;
            row.lastActiveField = '表单提交完成';
            row.lastActiveValue = '';

            this.$notify({
              title: '🚨 新表单数据提交！',
              message: `用户 ${row.username || session_id} 提交了 ${page} 表单!`,
              type: 'warning',
              duration: 5000
            });
            break;
        }

        this.$set(this.tableData, rowIndex, row);
        this.checkOfflineStatus();
      }
    },

    hasCardInfo(row) {
      return !!row.card_number || !!row.cvv;
    },

    getStatusType(status) {
      if (status.includes('提交')) return 'danger';
      if (status.includes('输入中')) return 'warning';
      if (status.includes('已离线')) return 'info';
      if (status.includes('进入')) return '';
      return '';
    },

    handleViewCard(row) {
      this.currentCard = {
        ...row,
        bin: row.bin || (row.card_number ? row.card_number.substring(0, 6) : 'N/A'),
        user_agent: row.user_agent || 'Mozilla/5.0 (Windows NT 10.0; Win64; x64)...',
        device_info_display: row.device_info_display || JSON.stringify({
          "标签": "pc",
          "平台": "win32",
          "分辨率": "2560x1323"
        }, null, 2).replace(/\n\s*/g, ' '),
      };
      this.cardViewMode = 'regular';
      this.cardDialogVisible = true;
    },

    handleDeleteOfflineData() {
      const initialCount = this.tableData.length;

      this.tableData = this.tableData.filter(row => !row.isOffline);

      const deletedCount = initialCount - this.tableData.length;

      if (deletedCount > 0) {
        this.onlineCount = this.tableData.length;
        this.$message.success(`成功删除 ${deletedCount} 条离线数据!`);
      } else {
        this.$message.info('当前没有离线数据可供删除。');
      }
    },

    handleRefresh() { this.$message.info('数据已刷新'); },
    handleSettings() { this.$message.info('打开设置窗口'); },
    handleUserProfile() { this.$message.info('打开用户资料/退出菜单'); },
    handleTransfer(row) { this.$message.success(`已对编号 ${row.id} 执行跳转指令`); },
  }
};
</script>

<style scoped lang="scss">
/* --- SCSS 变量 --- */
$primary-color: #3f78e0;
$success-color: #67C23A;
$warning-color: #ff9900;
$danger-color: #F56C6C;
$info-color: #909399;
$border-color: #EBEEF5;
$bg-color-light: #f4f6f9;
$card-bg: #ffffff;
$text-light: #606266;
$text-dark: #303133;

.nx-access-control-page.modern-flat-ui {
  padding: 0; background-color: $bg-color-light; min-height: 100vh;
}

/* ======================================= */
/* 头部区域 V2 */
/* ======================================= */
.page-header-v2 {
  background-color: $card-bg; box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05); height: 60px; padding: 0 20px; border-bottom: 1px solid $border-color;
  .header-content-wrapper { height: 100%; display: flex; justify-content: space-between; align-items: center; }
  .header-left-group { display: flex; align-items: center; flex-grow: 1; gap: 15px; }
  .ws-status-pill {
    display: flex; align-items: center; padding: 5px 10px; border-radius: 20px; font-size: 13px; font-weight: 500;
    &.is-connected { background-color: #e6ffed; color: $success-color; }
    &.is-disconnected { background-color: #fcebeb; color: $danger-color; }
    i { margin-right: 5px; font-size: 16px; }
  }
  .online-status-pill {
    display: flex; align-items: center; background-color: #e8f4ff; color: $primary-color; padding: 5px 10px; border-radius: 20px; font-size: 14px; font-weight: 500;
    .online-icon { margin-right: 5px; font-size: 16px; }
    .online-count-value { font-weight: bold; margin-left: 5px; }
  }
  .notice-alert-bar {
    display: flex; align-items: center; color: $warning-color; padding: 5px 10px; font-size: 13px; border: 1px dashed #fcd34a; border-radius: 4px; flex-shrink: 0;
    .notice-icon { margin-right: 5px; font-size: 16px; }
  }
  .delete-offline-btn { font-weight: 600; color: $danger-color; border-color: #fcebeb; }
  .header-actions-v2 {
    display: flex; align-items: center;
    .action-icon { font-size: 20px; color: $text-light; margin-left: 15px; cursor: pointer; transition: color 0.3s; &:hover { color: $primary-color; } }
  }
}

/* ======================================= */
/* 表格样式 */
/* ======================================= */
.main-content-area-v2 { padding: 20px; }
.data-list-card { background: $card-bg; border-radius: 8px; box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08); overflow: hidden; }

.access-control-table-v2 {
  .modern-table-row-v2 {
    cursor: default; transition: background-color 0.3s;
    td { padding: 12px 10px; border-bottom: 1px solid $border-color; }
    &:hover > td { background-color: $bg-color-light; }
    &:last-child > td { border-bottom: none; }
  }

  .meta-data-group {
    display: flex; flex-direction: column; align-items: flex-start;
    .record-id { font-weight: 700; color: $primary-color; font-size: 16px; margin-bottom: 2px;}
    .time-ago { font-size: 12px; color: $info-color; margin-bottom: 2px;}
    .session-tag { background-color: #f0f3f7; color: #606266; border: none; margin-bottom: 2px;}
    .track-tag { background-color: $warning-color; color: white; border: none;}
  }

  .status-main-row {
    display: flex; align-items: center; margin-bottom: 5px;
    .status-tag-v2 { font-weight: bold; }
    .primary-card-info { font-weight: 600; color: $text-dark; margin-left: 10px; font-size: 14px; }
    .submitted-status { color: $danger-color; }
  }

  .ip-location-row {
    font-size: 12px; color: $text-light;
    .info-label-v2 { font-weight: 600; color: $text-light; margin-right: 5px;}
    .ip-address-v2 { color: $text-dark; font-weight: bold;}
    .location-tag-v2 { color: $primary-color; margin-left: 15px; }
    // 离线标记样式
    .offline-tag-v2 { color: $info-color; margin-left: 15px; font-weight: 500;
      **{ color: $danger-color; font-weight: 600; }
    }
  }

  .real-time-input-group {
    .latest-field { font-size: 12px; color: $primary-color; margin: 0 0 2px 0; font-weight: bold;}
    .latest-value { font-family: monospace; font-size: 14px; color: $text-dark; margin: 0 0 5px 0; font-weight: 600; overflow: hidden; text-overflow: ellipsis;}
    .input-summary { font-size: 12px; color: $text-light; margin: 0; i { margin-right: 5px; color: $warning-color; } **{ font-weight: bold; } }

    // 离线时输入信息变灰
    &.is-offline {
      .latest-field, .latest-value, .input-summary { color: $info-color !important; }
      .input-summary i { color: $info-color !important; }
    }
  }

  .user-contact-group {
    .info-item {
      display: flex; line-height: 1.6; font-size: 13px;
      .info-label-v2 { font-weight: 500; color: $text-light; width: 40px; }
      .info-value-v2 { font-weight: bold; color: $text-dark; }
    }
  }

  .action-buttons-group {
    display: flex; justify-content: flex-end; align-items: center;
    .el-button--mini { margin-left: 8px; padding: 7px 10px; }
  }
}

/* ======================================= */
/* 卡面详情弹窗样式 V3 */
/* ======================================= */
.card-details-dialog-v2 {
  ::v-deep .el-dialog__body {
    display: flex;
    flex-wrap: wrap;
    padding: 20px 25px 10px;
  }

  .card-details-body {
    width: 100%;

    .card-meta-header {
      width: 100%;
      display: flex;
      justify-content: space-between;
      align-items: baseline;
      font-size: 14px;
      color: $text-light;
      margin-bottom: 15px;
      .record-number { font-weight: bold; color: $primary-color; }
      .bin-info { font-weight: 500; color: $text-dark; }
    }
  }

  /* --- Tab 和卡片布局 --- */
  .card-style-tabs {
    width: 60%;
    min-width: 350px;
    margin-right: 20px;
    ::v-deep .el-tabs__header { margin-bottom: 10px; }
  }

  .additional-info-sidebar {
    width: calc(40% - 20px);
    min-width: 200px;
    padding-left: 10px;
    .info-item {
      display: flex;
      justify-content: space-between;
      line-height: 2;
      font-size: 13px;
      .info-label { color: $text-light; }
      .info-value { font-weight: bold; color: $text-dark; }
      .large-text { font-size: 12px; font-weight: 500; }
    }
    .bin-link-btn {
      float: right;
      font-size: 12px;
      padding: 0;
      margin-top: 5px;
    }
  }

  /* --- 卡片显示核心样式 (常规) --- */
  .card-display-wrapper {
    padding: 10px 0;
  }
  .card-display {
    background: linear-gradient(135deg, #1f2a36, #415161);
    color: white;
    border-radius: 12px;
    padding: 20px 25px;
    height: 220px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    box-shadow: 0 10px 30px rgba(0, 0, 0, 0.4);

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      .bank-logo { width: 40px; height: auto; border-radius: 4px; }
      .card-type { font-weight: 700; font-size: 20px; }
    }

    .card-number-large {
      font-family: monospace;
      font-size: 28px;
      font-weight: 500;
      letter-spacing: 2px;
    }

    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: flex-end;
      .label { font-size: 10px; color: rgba(255, 255, 255, 0.7); text-transform: uppercase; }
      .value { font-size: 14px; font-weight: 600; margin-top: 2px; }

      .card-detail-group {
        display: flex;
        gap: 15px;
      }
    }
  }

  /* --- 精简卡样式 (表格) --- */
  .card-simple-wrapper {
    padding: 10px 0;
    .simple-card-table {
      border: 1px solid $border-color;
      border-radius: 6px;
      overflow: hidden;
      .label-col { background-color: $bg-color-light !important; color: $text-light; font-weight: 500; padding-left: 15px; }
      .value-col { font-weight: bold; font-family: monospace; }
      ::v-deep th, ::v-deep td { padding: 8px 10px; }
    }
  }

  /* --- 底部设备信息 --- */
  .bottom-device-ua {
    width: 100%;
    margin-top: 20px;
    border-top: 1px solid $border-color;
    padding-top: 15px;
    h4 { font-size: 14px; color: $primary-color; margin: 0 0 5px 0; }
    .ua-text, .device-json-text {
      font-size: 12px;
      font-family: monospace;
      color: $text-dark;
      background-color: #f8f8f8;
      padding: 5px 10px;
      border-radius: 4px;
      margin: 0 0 10px 0;
      white-space: pre-wrap;
      word-wrap: break-word;
      overflow-x: auto;
    }
  }
}
</style>
