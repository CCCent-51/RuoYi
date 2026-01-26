<template>
  <div class="nx-monitor-v3 modern-compact-ui">
    <header class="monitor-header">
      <div class="header-left">
        <div class="brand">控制台 <span class="version">V3.0</span></div>
        <div class="stat-group">
          <div class="stat-item" :class="isWsConnected ? 'online' : 'offline'">
            <span class="dot"></span> {{ isWsConnected ? '实时连接中' : '连接已断开' }}
          </div>
          <div class="stat-item">
            <i class="el-icon-monitor"></i> 活跃终端: <span class="highlight">{{ onlineCount }}</span>
          </div>
        </div>
      </div>
      <div class="header-right">
        <el-button size="mini" type="danger" icon="el-icon-delete" @click="handleDeleteOfflineData">清理冗余</el-button>
        <el-divider direction="vertical"></el-divider>
        <i class="el-icon-refresh action-icon" @click="handleRefresh"></i>
        <i class="el-icon-full-screen action-icon" @click="toggleFullScreen"></i>
      </div>
    </header>

    <main class="monitor-body">
      <transition-group name="staggered-list" tag="div" class="user-grid">
        <div v-for="user in userList" :key="user.sessionId"
             class="compact-card list-complete-item"
             v-if="!isCardNeedHide(user)"
             :class="{ 'offline-card': user.isOffline, 'online-card': !user.isOffline }">
          <!-- 顶部区域 -->
          <div class="top-section">
            <!-- 左侧信息区 -->
            <div class="top-left-info">
              <span class="id-box">编号{{ user.id }}</span>
              <span v-if="user.isOffline" class="offline-tag">离线</span>
              <span v-else class="online-tag">在线</span>
              <span class="time-text">{{ user.relativeTime }}前</span>
              <span class="domain-text" v-if="user.domainUrl">{{ user.domainUrl }}</span>
              <span class="device-text" v-if="user.deviceInfo && typeof user.deviceInfo === 'object' && user.deviceInfo['标签']">{{ user.deviceInfo['标签'] }}</span>
              <span class="device-text" v-else-if="user.deviceInfo && typeof user.deviceInfo === 'string'">{{ JSON.parse(user.deviceInfo)['标签'] }}</span>
              <span class="device-text" v-else-if="user.userAgent">{{ user.userAgent.split(' ')[0] }}</span>
            </div>

            <!-- 右侧操作按钮区 -->
            <div class="top-right-actions">
              <div class="main-actions">
                <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, user)" class="action-dropdown">
                  <el-button size="mini" type="primary" icon="el-icon-position">跳转控制</el-button>
                  <el-dropdown-menu slot="dropdown" class="monitor-dropdown">
                    <el-dropdown-item v-for="opt in jumpOptions" :key="opt.label" :command="opt.command" :divided="opt.divided" :class="opt.customClass">
                      <i :class="opt.icon"></i> {{ opt.label }}
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </el-dropdown>

                <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, user)" class="action-dropdown">
                  <el-button size="mini" type="warning" plain icon="el-icon-warning-outline">拒绝/错误</el-button>
                  <el-dropdown-menu slot="dropdown" class="monitor-dropdown danger-menu">
                    <el-dropdown-item v-for="opt in rejectOptions" :key="opt.label" :command="opt.command" :divided="opt.divided" :class="opt.customClass">
                      <i :class="opt.icon"></i> {{ opt.label }}
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </el-dropdown>
              </div>

              <div class="icon-actions">
                <i class="el-icon-time icon-btn" @click="toggleDetails(user)" title="展开/收起完整历史"></i>
                <i class="el-icon-delete icon-btn disconnect" @click="confirmDisconnect(user)" title="断开连接"></i>
              </div>
            </div>
          </div>

          <!-- 中间业务数据区 -->
          <div class="center-content">
            <div class="card-info-row">
              <!-- 卡片详情弹窗（使用拆分后的组件） -->
              <el-popover
                placement="top-start"
                width="780"
                trigger="click"
                popper-class="card-detail-popover"
                :key="user.sessionId"
              >
                <BankCardPopover
                  :user="user"
                  :isCardVerified="isCardVerified"
                  :showBinInfo="backendForm.showBinInfo"
                  :binInfoList="binInfoList"
                  :current-theme="currentTheme"
                />
                <div
                  slot="reference"
                  class="card-type-tag"
                  :class="getCardTypeClass(user)"
                >
                  <i class="el-icon-bank-card"></i>
                  <span class="type-text">{{ getCardTypeText(user) }}</span>
                </div>
              </el-popover>

              <div v-if="getCardHeadRemark(user)" class="pill remark-pill" @click="copyToClipboard(getCardHeadRemark(user), '卡备注')">
                <i class="el-icon-info"></i> {{ getCardHeadRemark(user) }}
              </div>
              <div class="pill business-pill clickable-copy" @click="copyToClipboard(getCardLevel(user), '卡级')" v-if="getCardLevel(user)">
                {{ getCardLevel(user) }}
              </div>
              <div class="pill business-pill clickable-copy" @click="copyToClipboard(getCardIssuer(user), '银行名')" v-if="getCardIssuer(user)">
                {{ getCardIssuer(user) }}
              </div>
              <div class="pill ip-pill">
                <i class="el-icon-location-information"></i> {{ user.userIp }}
              </div>

              <template v-for="(val, key) in getLatestBusinessData(user)">
                <div
                  class="pill business-pill clickable-copy"
                  :class="{ 'highlight-card-pill': (key === 'cardNumber' || key === 'card') && getCardHighlightStatus(user) }"
                  @click="copyToClipboard(val, translateKey(key))"
                  :style="getFieldPillStyle(key)"
                >
                  <span class="p-key">{{ translateKey(key) }}:</span>
                  <span class="p-val">{{ val }}</span>
                  <i v-if="(key === 'cardNumber' || key === 'card') && getCardHighlightStatus(user)"
                     class="el-icon-star-on highlight-icon"
                     title="重点卡头"></i>
                </div>
              </template>

              <div v-if="Object.keys(getLatestBusinessData(user)).length === 0" class="pill empty-pill">
                等待交互数据...
              </div>
            </div>

            <!-- 底部状态和页面路径区 -->
            <div class="bottom-status-row">
              <span class="current-status-tag">
                <i class="el-icon-loading" v-if="user.currentStatus && user.currentStatus.includes('填写')"></i>
                状态: {{ user.currentStatus || '待机' }}
              </span>
              <span class="status-divider"></span>
              <span class="path-chain">
                <!-- 页面路径弹窗（使用拆分后的组件） -->
                <template v-for="(node, idx) in (user.pathExpanded ? user.pageLink : user.pageLink.slice(0, 5))">
                  <PagePathPopover
                    :node="node"
                    :idx="idx"
                    :is-last="user.lastActivePage === node.page"
                    :key="`path-${idx}`"
                  />
                  <i v-if="idx < (user.pathExpanded ? user.pageLink.length - 1 : 4)" class="el-icon-arrow-right path-chain__arrow" :key="'arrow'+idx"></i>
                </template>
                <template v-if="user.pageLink.length > 5">
                  <span
                    v-if="!user.pathExpanded"
                    class="path-ellipsis"
                    @click="togglePathExpanded(user)"
                  >
                    ...
                  </span>
                  <span
                    v-else
                    class="path-ellipsis"
                    @click="togglePathExpanded(user)"
                  >
                    ...
                  </span>
                </template>
              </span>
            </div>
          </div>


        </div>
      </transition-group>
      <el-empty v-if="userList.length === 0" description="等待终端接入..." :image-size="120"></el-empty>
    </main>

    <el-dialog title="远程URL指派" :visible.sync="redirectDialogVisible" width="380px">
      <el-form label-position="top">
        <el-form-item label="请输入目标页面路径">
          <el-input v-model="redirectUrl" placeholder="/login_auth.html" clearable>
            <template slot="prepend">URL</template>
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="redirectDialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" @click="executeRedirect">确认跳转</el-button>
      </div>
    </el-dialog>

    <el-dialog title="完整交互历史" :visible.sync="historyDialogVisible" width="600px" custom-class="history-dialog">
      <div class="history-content" v-if="currentUser">
        <el-timeline size="small">
          <el-timeline-item v-for="(node, nIdx) in currentUser.pageLink" :key="nIdx" :timestamp="formatTime(node.entryTime)">
            <div class="node-detail">
              <span class="node-page">{{ node.page }}</span>
              <div class="snapshot-mini-list">
                <div v-for="(snapshot, sIdx) in node.dataList" :key="sIdx" class="mini-snapshot" v-if="hasRealData(snapshot)">
                  <span class="snap-time">[{{ formatTime(snapshot._updateTime) }}]</span>
                  <span v-for="(v, k) in filterBusinessData(snapshot)" :key="k" class="snap-kv" @click="copyToClipboard(v, k)">
                    {{ translateKey(k) }}: {{ v }}
                  </span>
                </div>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
      <div slot="footer">
        <el-button size="small" @click="historyDialogVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import SockJS from 'sockjs-client';
import Stomp from 'stompjs';
import { getSystemConfig } from "@/api/system/userConfig";
// 引入拆分后的组件
import BankCardPopover from '@/components/VisitControl/BankCardPopover.vue';
import PagePathPopover from '@/components/VisitControl/PagePathPopover.vue';

export default {
  name: 'TrackerMonitorV3',
  components: {
    BankCardPopover,
    PagePathPopover
  },
  data() {
    return {
      rejectHeads: [],
      cardHighlightList: [],
      backendForm: { showSourceNameDomain: true, showBinInfo: true, showClientNamePassword: true },
      userList: [],
      isCardVerified: false,
      isWsConnected: false,
      stompClient: null,
      onlineCount: 0,
      redirectDialogVisible: false,
      redirectUrl: '',
      activeUser: null,
      historyDialogVisible: false,
      currentUser: null,
      timer: null,
      currentTheme: '#000000',
      fieldColorMap: {
        // 基础信息类 - 蓝色系（信任、专业）
        'username': { bg: '#e8f4f8', text: '#1976d2' },      // 账号：浅蓝底+深蓝字
        'realName': { bg: '#e3f2fd', text: '#0d47a1' },      // 姓名：更浅蓝底+深蓝字
        'idCard': { bg: '#bbdefb', text: '#1565c0' },        // 身份证：淡蓝底+宝蓝字

        // 银行卡信息类 - 绿色/青色系（安全、稳定）
        'cardNumber': { bg: '#e8f5e9', text: '#2e7d32' },    // 卡号：浅绿底+深绿字
        'expiryDate': { bg: '#e0f2f1', text: '#00695c' },    // 过期时间：浅青底+深青字
        'cvv': { bg: '#f1f8e9', text: '#558b2f' },           // CVV：淡黄绿底+橄榄绿字
        'amexCvv': { bg: '#dcedc8', text: '#33691e' },       // 运通CVV：浅黄绿底+深绿字

        // 通用验证码类 - 橙色/琥珀色系（提醒、重要）
        'smsCode': { bg: '#fff3e0', text: '#f57c00' },       // 验证码：浅橙底+橙字
        'loginSmsCode': { bg: '#ffe0b2', text: '#ef6c00' },  // 登录验证码：淡橙底+深橙字
        'appCode': { bg: '#ffcc80', text: '#e65100' },       // APP验证码：浅橙黄底+深橙字
        'pinCode': { bg: '#ffebee', text: '#d32f2f' },       // PIN验证码：浅红底+红字
        'callCode': { bg: '#fce4ec', text: '#c2185b' },      // 拨号验证码：浅粉底+玫红字
        'threeDCode': { bg: '#f3e5f5', text: '#7b1fa2' },    // 3D Secure验证码：浅紫底+深紫字
        'unlockCode': { bg: '#fafafa', text: '#424242' },    // 解除限制验证码：浅灰底+深灰字

        // 默认兜底样式
        'default': { bg: '#f5f5f5', text: '#666666' }        // 默认：浅灰底+深灰字
      },
      binInfoList: [
        { label: 'BIN/IIN', key: 'bin' },
        { label: '卡牌', key: 'brand' },
        { label: '种类', key: 'type' },
        { label: '级别', key: 'level' },
        { label: '发行行', key: 'issuer' }
      ],
      jumpOptions: [
        { label: '登录页', command: 'to_login', icon: 'el-icon-user' },
        { label: '信息页', command: 'to_billing', icon: 'el-icon-bank-card' },
        { label: '填卡页', command: 'to_card', icon: 'el-icon-edit-outline' },
        { label: '验证码验证', command: 'to_sms', icon: 'el-icon-message' },
        { label: '登录验证码验证', command: 'to_login_sms', icon: 'el-icon-mobile-phone' },
        { label: 'APP验证', command: 'to_app', icon: 'el-icon-set-up' },
        { label: 'PING验证', command: 'to_pin', icon: 'el-icon-cpu' },
        { label: '运通CVV验证', command: 'to_amex', icon: 'el-icon-key' },
        { label: '拨号验证', command: 'to_call', icon: 'el-icon-phone-outline' },
        { label: '3D Secure验证', command: 'to_3d', icon: 'el-icon-lock' },
        { label: '解除使用限制页', command: 'to_unlock', icon: 'el-icon-unlock' },
        { label: '跳转完成', command: 'to_success', icon: 'el-icon-circle-check', customClass: 'text-success' }
      ],
      rejectOptions: [
        { label: '账号密码错误', command: 'err_login', icon: 'el-icon-circle-close' },
        { label: '拒绝卡号', command: 'err_card', icon: 'el-icon-warning' },
        { label: '验证码错误', command: 'err_sms', icon: 'el-icon-chat-dot-square' },
        { label: '登录验证码错误', command: 'err_login_sms', icon: 'el-icon-error', divided: true },
        { label: 'APP认证失败', command: 'err_app', icon: 'el-icon-remove-outline' },
        { label: 'PIN码错误', command: 'err_pin', icon: 'el-icon-monitor' },
        { label: '运通AMEX码错误', command: 'err_amex', icon: 'el-icon-key' },
        { label: '拨号认证错误', command: 'err_call', icon: 'el-icon-phone' },
        { label: '3D Secure验证错误', command: 'err_3d', icon: 'el-icon-circle-close' },
        { label: '解除使用限制错误', command: 'err_unlock', icon: 'el-icon-warning-outline' },
        { label: '强制切断连接', command: 'disconnect', icon: 'el-icon-switch-button', customClass: 'text-danger', divided: true }
      ],
      cardHeadRemarkMap: {},
      cardHeadRemarkList: []
    };
  },
  created() {
    this.initWebSocket();
    this.startTimeTick();
    this.getSysUserConfig();
    // 模拟从主题配置获取当前主题色（实际项目中替换为真实的主题配置）
    this.getCurrentTheme();
  },
  beforeDestroy() {
    this.timer && clearInterval(this.timer);
    // 检查 stompClient 是否存在且已连接
    if (this.stompClient && this.stompClient.connected) {
      this.stompClient.disconnect();
    }
  },
  methods: {
    // 获取当前主题色（示例方法，根据实际项目修改）
    getCurrentTheme() {
      // 从CSS变量获取
      const rootStyle = getComputedStyle(document.documentElement);
      const themeColor = rootStyle.getPropertyValue('--current-theme').trim();
      if (themeColor) {
        this.currentTheme = themeColor;
      }
    },
    // 获取字段Pill样式
    getFieldPillStyle(key) {
      const colorConfig = this.fieldColorMap[key] || this.fieldColorMap.default;
      return {
        'background-color': colorConfig.bg,
        'color': colorConfig.text,
        'border-color': colorConfig.text
      };
    },
    startTimeTick() {
      this.timer = setInterval(() => {
        const now = new Date().getTime();
        this.userList.forEach(user => {
          if (!user.createTime) return;
          const diff = Math.floor((now - new Date(user.createTime).getTime()) / 1000);
          let display = '';
          if (diff < 60) display = `${diff}秒`;
          else if (diff < 3600) display = `${Math.floor(diff / 60)}分钟`;
          else if (diff < 86400) display = `${Math.floor(diff / 3600)}小时`;
          else display = `${Math.floor(diff / 86400)}天`;
          this.$set(user, 'relativeTime', display);
        });
      }, 1000);
    },
    copyToClipboard(text, label) {
      if (!text) return this.$message.warning(`暂无${label}可复制`);
      try {
        navigator.clipboard.writeText(text).then(() => {
          this.$message({ message: `${label} 已成功复制到剪贴板`, type: 'success', duration: 1500 });
        });
      } catch (e) {
        const input = document.createElement('textarea');
        input.value = text;
        document.body.appendChild(input);
        input.select();
        document.execCommand('copy');
        document.body.removeChild(input);
        this.$message({ message: `${label} 已成功复制到剪贴板`, type: 'success', duration: 1500 });
      }
    },

    // 切换页面路径展开/收缩状态
    togglePathExpanded(user) {
      this.$set(user, 'pathExpanded', !user.pathExpanded);
    },
    getCardHighlightStatus(user) {
      if (!this.cardHighlightList || this.cardHighlightList.length === 0) return false;
      if (!user || !user.businessPreview || !user.businessPreview.cardNumber) return false;
      const pureCardNum = user.businessPreview.cardNumber.replace(/\s/g, "");
      return this.cardHighlightList.some(highlightHead => {
        const head = highlightHead.toString().trim();
        return head && pureCardNum.startsWith(head);
      });
    },
    getCardHeadRemark(user) {
      if (!user || !user.businessPreview || !user.businessPreview.cardNumber) {
        return "";
      }
      const pureCardNum = user.businessPreview.cardNumber.replace(/\s/g, "");
      if (!pureCardNum) {
        return "";
      }
      for (const [cardHead, remark] of Object.entries(this.cardHeadRemarkMap)) {
        if (!cardHead) continue;
        if (pureCardNum.startsWith(cardHead)) {
          return remark;
        }
      }
      return "";
    },
    splitSafe(str, separator = '|') {
      if (typeof str !== 'string' || str.trim() === '') {
        return [];
      }
      return str.split(separator)
        .map(item => item.trim())
        .filter(item => item !== '');
    },
    async getSysUserConfig() {
      const res = await getSystemConfig();
      const result = res.result;
      if (result.cardHeadConfig) {
        if (result.cardHeadConfig.highlightHeads1) {
          this.cardHighlightList = this.splitSafe(result.cardHeadConfig.highlightHeads1 + "", "|");
        }
        if (result.cardHeadConfig.hideInControl) {
          this.rejectHeads = this.splitSafe(result.cardHeadConfig.rejectHeads + "");
        }
        this.userList = [...this.userList];
      }
      if (result.cardHeadConfig && result.cardHeadConfig.remark1) {
        this.cardHeadRemarkList = this.splitSafe(result.cardHeadConfig.remark1 + "", "\n");
        this.cardHeadRemarkMap = {};
        this.cardHeadRemarkList.forEach(line => {
          if (!line) return;
          const lineArr = this.splitSafe(line, "|");
          if (lineArr.length >= 3) {
            const cardHead = lineArr[0].trim();
            const region = lineArr[1].trim();
            const remark = lineArr[2].trim();
            this.cardHeadRemarkMap[cardHead] = `${region} - ${remark}`;
          }
        });
      }
      if (result.backendConfig) {
        this.backendForm.showBinInfo = result.backendConfig.showBinInfo
        this.backendForm.showClientNamePassword = result.backendConfig.showClientNamePassword
        this.backendForm.showSourceNameDomain = result.backendConfig.showSourceNameDomain
      }
      if (result.backendConfig) this.backendForm = { ...this.backendForm, ...result.backendConfig };
      // 按照编号倒序排序
      this.userList.sort((a, b) => {
        const idA = parseInt(a.id) || 0;
        const idB = parseInt(b.id) || 0;
        return idB - idA;
      });
    },
    initWebSocket() {
      const adminId = 'ADM-' + Math.random().toString(36).substr(2, 4).toUpperCase();
      const socket = new SockJS(`${process.env.VUE_APP_BASE_API}/ws/tracker?session-id=${adminId}`);
      this.stompClient = Stomp.over(socket);
      this.stompClient.debug = null;
      this.stompClient.connect({ 'session-id': adminId }, () => {
        this.isWsConnected = true;
        this.stompClient.subscribe('/topic/updates', (msg) => {
          try {
            if (!msg || !msg.body || typeof msg.body !== 'string' || msg.body.trim() === '') {
              console.warn('收到无效的WebSocket消息体：', msg);
              return;
            }
            let messageData;
            try {
              messageData = JSON.parse(msg.body.trim());
            } catch (parseErr) {
              console.error('JSON解析失败，消息体：', msg.body, '错误信息：', parseErr);
              return;
            }
            if (!messageData || typeof messageData !== 'object') {
              console.warn('解析后的WebSocket数据无效：', messageData);
              return;
            }
            this.updateUserList(messageData);
          } catch (err) {
            console.error('处理WebSocket消息失败：', err);
          }
        });
        this.stompClient.subscribe('/topic/online_stats', (msg) => {
          this.onlineCount = JSON.parse(msg.body).frontOnline || 0;
        });
        this.stompClient.send("/app/request_history", {}, "{}");
        this.stompClient.send("/app/request_online_stats", {}, "{}");
      }, () => {
        this.isWsConnected = false;
        setTimeout(() => this.initWebSocket(), 5000);
      });
    },
    updateUserList(data) {
      if (!data || typeof data !== 'object') {
        console.warn('updateUserList入参无效：', data);
        return;
      }
      const sid = data.sessionId || data.session_id;

      const index = this.userList.findIndex(u => u.sessionId === sid);
      const showDetails = index > -1 ? this.userList[index].showDetails : false;
      const cardData = data.businessPreview || {};
      const updatedUser = {
        ...JSON.parse(JSON.stringify(data)),
        sessionId: sid,
        showDetails,
        cardInfo: {
          cardNumber: cardData.cardNumber,
          type: data.card_type,
          level: data.card_level,
          brand: data.card_brand,
          bin: cardData.bin,
          issuer: (() => {
            try {
              if (data.card_issuer && typeof data.card_issuer === 'string') {
                return JSON.parse(data.card_issuer)?.name || '';
              }
              return '';
            } catch (err) {
              console.warn('解析card_issuer失败：', data.card_issuer, err);
              return '';
            }
          })(),
          card_holder: cardData.realName,
          cvv: cardData.cvv,
          expiry_date: cardData.expiryDate,
          deviceInfo: data.deviceInfo,
          userAgent: data.userAgent,
        }
      };
      if (this.isCardNeedHide(updatedUser)) {
        if (index > -1) this.userList.splice(index, 1);
        return;
      }
      if (index > -1) {
        this.userList.splice(index, 1, updatedUser);
      } else {
        this.userList.push(updatedUser);
      }
      // 按照编号倒序排序
      this.userList.sort((a, b) => {
        const idA = parseInt(a.id) || 0;
        const idB = parseInt(b.id) || 0;
        return idB - idA;
      });
    },
    isCardNeedHide(user) {
      if (!this.rejectHeads || this.rejectHeads.length === 0) return false;
      if (!user || !user.businessPreview) return false;
      const cardNumber = user.businessPreview.cardNumber || '';
      const pureCardNum = cardNumber.replace(/\s/g, '');
      const isMatchPrefix = this.rejectHeads.some(rejectPrefix => {
        const purePrefix = rejectPrefix.trim();
        return pureCardNum.startsWith(purePrefix);
      });
      return isMatchPrefix;
    },
    getLatestBusinessData(user) {
      const result = {};
      // 只显示指定的字段
      const allowedFields = {
        'cardNumber': '卡号',
        'expiryDate': '日期',
        'cvv': 'cvv',
        'realName': '姓名',
        'password': '密码',
        'email': '邮箱',
        'phone': '电话',
        'smsCode': '验证码'
      };

      if (user.businessPreview) {
        const business = user.businessPreview;
        Object.keys(business).forEach(key => {
          if (allowedFields[key]) {
            if (!this.backendForm.showClientNamePassword && key === 'password') {
              result[key] = "*********";
            } else {
              result[key] = business[key];
            }
          }
        });
        return result
      }
      if (!user.pageLink) return result;

      [...user.pageLink].reverse().forEach(node => {
        if (node.dataList) {
          [...node.dataList].reverse().forEach(snap => {
            Object.keys(snap).forEach(key => {
              if (allowedFields[key] && !result[key] && snap[key]) {
                result[key] = snap[key];
              }
            });
          });
        }
      });
      return result;
    },
    translateKey(key) {
      const maps = {
        'username': '账号',
        'realName': '姓名',
        'idCard': '身份证',
        'cardNumber': '卡号',
        'expiryDate': '过期时间',
        'cvv': 'CVV',
        'smsCode': '验证码',
        'loginSmsCode': '登录验证码',
        'appCode': ' app验证码',
        'pinCode': 'pin验证码',
        'amexCvv': '运通CVV',
        'callCode': '拨号验证码',
        'threeDCode': '3D Secure验证码',
        'unlockCode': '解除使用限制验证码',
      };
      return maps[key] || key;
    },
    toggleDetails(user) {
      this.currentUser = user;
      this.historyDialogVisible = true;
    },
    handleCommand(cmd, user) {
      if (cmd === 'disconnect') {
        this.$confirm('确定切断该会话连接吗?', '警告', { type: 'error' }).then(() => {
          this.stompClient.send("/app/disconnect", {}, user.sessionId);
        }).catch(() => {});
      } else {
        this.sendRemoteCommand(user.sessionId, 'Redirect', cmd);
      }
    },
    sendRemoteCommand(sessionId, command, value = null) {
      if (!this.stompClient) return;
      this.stompClient.send("/app/send_command", {}, JSON.stringify({
        session_id: sessionId,
        event: command,
        target_url: value
      }));
      this.$message.success(`指令 [${command}] 已下发`);
    },
    executeRedirect() {
      if (!this.activeUser) return this.$message.warning('请选择目标终端');
      this.stompClient.send("/app/send_command", {}, JSON.stringify({
        event: 'Redirect',
        session_id: this.activeUser.sessionId,
        target_url: this.redirectUrl
      }));
      this.redirectDialogVisible = false;
      this.$message.success('指令已送达终端');
    },
    filterBusinessData(snapshot) {
      const filtered = {};
      Object.keys(snapshot).forEach(key => {
        if (!key.startsWith('_')) {
          filtered[key] = snapshot[key];
        }
      });
      return filtered;
    },
    hasRealData(snapshot) {
      return Object.keys(snapshot).some(key => !key.startsWith('_'));
    },
    formatTime(timeStr) {
      if (!timeStr) return '--:--';
      const date = new Date(timeStr);
      return date.toTimeString().split(' ')[0];
    },
    handleDeleteOfflineData() {
      this.stompClient.send("/app/delete_offline", {}, "{}");
      this.$message.warning('正在清理离线缓存');
      const { fullPath } = this.$route;
      this.$router.replace({
        path: fullPath,
        query: { ...this.$route.query, t: Date.now() } // 加时间戳避免缓存
      }).then(() => {
        this.$message.success('刷新成功');
      });
    },
    handleRefresh() {
      const { fullPath } = this.$route;
      this.$router.replace({
        path: fullPath,
        query: { ...this.$route.query, t: Date.now() } // 加时间戳避免缓存
      }).then(() => {
        this.$message.success('刷新成功');
      });
    },
    toggleFullScreen() {
      if (!document.fullscreenElement) {
        document.documentElement.requestFullscreen().catch(err => {});
      } else {
        document.exitFullscreen().catch(err => {});
      }
    },
    confirmDisconnect(user) {
      this.$confirm('确定强制切断此连接？用户端将停止所有追踪。', '安全警告', { type: 'error' }).then(() => {
        this.stompClient.send("/app/disconnect", {}, user.sessionId);
      }).catch(() => {});
    },
    getCardTypeClass(user) {
      const cardType = user.cardInfo?.type;
      if (!user.cardInfo?.cardNumber) return 'empty-card';
      switch (cardType) {
        case 'CREDIT': return 'credit-card';
        case 'DEBIT': return 'debit-card';
        case 'PREPAID': return 'prepaid-card';
        default: return 'other-card';
      }
    },
    getCardTypeText(user) {
      if (!user.cardInfo?.cardNumber) return '无卡信息';
      const typeMap = {
        'CREDIT': 'C卡',
        'DEBIT': 'D卡',
        'PREPAID': 'P卡'
      };
      return typeMap[user.cardInfo?.type] || user.cardInfo?.brand || '未知卡片';
    },
    formatCardNumber(num) {
      if (!num) return '';
      return num.replace(/\s/g, '').replace(/(\d{4})(?=\d)/g, '$1 ');
    },
    getCardLevel(user) {
      return user.cardInfo?.level || '';
    },
    getCardIssuer(user) {
      return user.cardInfo?.issuer || '';
    },
    getBinValue(key, cardInfo) {
      if (!cardInfo) return '';
      return cardInfo[key] || '未知';
    }
  }
};
</script>

<style lang="scss" scoped>
/* 定义深色模式适配变量 */
.nx-monitor-v3 {
  /* 文本颜色 */
  --text-primary: var(--text-title, #333);
  --text-secondary: var(--text-main, #666);
  --text-muted: #999;
  --current-theme: #1890ff;
  --current-theme-rgb: 24, 144, 255;
  /* 新增：主题色的浅色/深色变体（用RGB计算，避免Sass函数） */
  --current-theme-light: rgba(24, 144, 255, 0.9); /* 浅色变体 */
  --current-theme-dark: rgba(19, 115, 204, 1);    /* 深色变体 */

  /* 背景与边框 */
  --header-bg: transparent;
  --card-bg: rgba(255, 255, 255, 0.05);
  --card-border: var(--card-border, #e8e8e8);
  --item-bg-hover: rgba(var(--current-theme-rgb), 0.08);

  background: transparent;
  min-height: 100vh;
  display: flex;
  flex-direction: column;

  .monitor-header {
    background: var(--header-bg);
    height: 50px;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 20px;
    box-shadow: 0 1px 10px rgba(0, 0, 0, 0.1);
    position: sticky;
    top: 0;
    z-index: 100;

    .brand { font-weight: bold; color: var(--text-primary); }
    .stat-group {
      display: flex; gap: 15px; font-size: 12px; color: var(--text-secondary);
      .online .dot { background: #52c41a; box-shadow: 0 0 8px #52c41a; }
      .dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; margin-right: 5px; }
      .highlight { color: var(--current-theme); font-weight: bold; }
    }
    .action-icon { margin-left: 15px; cursor: pointer; color: var(--text-muted); &:hover { color: var(--current-theme); } }
  }

  .monitor-body {
    padding: 15px; flex: 1;
    .user-grid { display: flex; flex-direction: column; gap: 10px; }
  }

  .compact-card {
    background: var(--card-bg);
    border: 1px solid var(--card-border);
    backdrop-filter: blur(4px);
    border-radius: 8px;
    display: flex;
    flex-direction: column;
    position: relative;
    padding: 15px 20px;
    margin-bottom: 10px;
    min-height: 120px;
    transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);

    &:hover {
      border-color: var(--current-theme);
      box-shadow: 0 4px 15px rgba(0,0,0,0.2);
      transform: translateY(-1px);
    }

    // 顶部区域
    .top-section {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 15px;
      width: 100%;

      // 左侧信息区
      .top-left-info {
        display: flex;
        align-items: center;
        gap: 8px;
        flex-wrap: wrap;
        max-width: 70%;

        .id-box {
          display: inline-block;
          padding: 2px 8px;
          border: 1px solid var(--current-theme);
          border-radius: 4px;
          font-size: 12px;
          font-weight: bold;
          color: var(--current-theme);
          background: rgba(var(--current-theme-rgb), 0.1);
        }

        .time-text {
          display: inline-block;
          padding: 2px 8px;
          border: 1px solid var(--text-secondary);
          border-radius: 4px;
          font-size: 12px;
          color: var(--text-secondary);
          background: rgba(102, 102, 102, 0.1);
        }

        .domain-text {
          display: inline-block;
          padding: 2px 8px;
          border: 1px solid #1890ff;
          border-radius: 4px;
          font-size: 12px;
          color: #1890ff;
          background: rgba(24, 144, 255, 0.1);
        }

        .device-text {
          display: inline-block;
          padding: 2px 8px;
          border: 1px solid #52c41a;
          border-radius: 4px;
          font-size: 12px;
          color: #52c41a;
          background: rgba(82, 196, 26, 0.1);
        }

        .offline-tag {
          display: inline-block;
          padding: 2px 8px;
          border: 1px solid #f5222d;
          border-radius: 4px;
          font-size: 12px;
          color: #f5222d;
          background: rgba(245, 34, 45, 0.1);
        }
        .online-tag {
          display: inline-block;
          padding: 2px 8px;
          border: 1px solid #6fc146;
          border-radius: 4px;
          font-size: 12px;
          color: #6fc146;
          background: rgba(111, 193, 70, 0.1);
        }
      }

      // 右侧操作按钮区
      .top-right-actions {
        display: flex;
        gap: 10px;
        align-items: flex-start;

        .main-actions {
          display: flex;
          gap: 8px;

          .action-dropdown {
            .el-button {
              width: 120px;
              border-radius: 4px;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
            }
          }
        }

        .icon-actions {
          display: flex;
          gap: 10px;
          margin-top: 0;

          .icon-btn {
            font-size: 16px;
            color: var(--text-muted);
            cursor: pointer;
            width: 30px;
            height: 30px;
            display: flex;
            align-items: center;
            justify-content: center;
            border-radius: 4px;
            background: rgba(var(--current-theme-rgb), 0.05);

            &:hover {
              color: #fff;
              background: var(--current-theme);
            }

            &.disconnect:hover {
              background: #ff4d4f;
            }
          }
        }
      }
    }

    // 中间内容区
    .center-content {
      flex: 1;
      width: 100%;
      margin-right: 0; // 移除右侧边距，确保内容占据整个宽度

      .card-info-row {
        display: flex;
        flex-wrap: wrap;
        gap: 8px;
        margin-bottom: 12px;
      }

      .bottom-status-row {
        display: flex;
        align-items: center;
        gap: 12px;
        font-size: 12px;
        flex-wrap: wrap;

        .current-status-tag {
          color: #ff7a45;
          background: rgba(255, 122, 69, 0.1);
          padding: 2px 8px;
          border-radius: 4px;
          flex: 0 0 auto;
          min-width: 120px;
      }

          .status-divider {
            width: 3px;
            height: 16px;
            background-color: #e8e8e8;
            border-radius: 2px;
            flex-shrink: 0;
          }

        .path-chain {
          display: flex;
          align-items: center;
          flex-wrap: wrap;
          gap: 8px;
          padding: 8px 12px;
          border-radius: 8px;
          // 关键修改：继承外部背景色
          background: transparent !important;

          &__arrow {
            color: #CCCCCC;
            font-size: 14px;
            flex-shrink: 0;
            opacity: 0.7;
          }
        }

          .path-ellipsis {
            color: #999;
            font-size: 14px;
            cursor: pointer;
            padding: 0 4px;
            border-radius: 4px;
            transition: all 0.2s;

          &:hover {
            color: var(--current-theme);
            background: rgba(var(--current-theme-rgb), 0.1);
          }
        }
      }
    }



    .pill {
      padding: 2px 10px;
      font-size: 12px;
      border-radius: 4px;
      border: 1px solid transparent; // 初始透明边框
      transition: all 0.2s;

      &.business-pill {
        cursor: pointer;
        &:hover {
          // 悬停时加深背景色，保持文字对比
          filter: brightness(0.95);
          transform: translateY(-1px);
        }
        .p-key {
          font-weight: 500;
          margin-right: 4px;
        }
        .p-val {
          font-weight: bold;
        }
      }

      &.highlight-card-pill {
        // 重点卡头样式叠加（保证对比）
        border: 1.5px solid #f59e0b !important;
        background: rgba(245, 158, 11, 0.1) !important;
        color: #f59e0b !important;
        .p-val {
          color: #f59e0b !important;
        }
      }

      &.ip-pill {
        background: rgba(var(--current-theme-rgb), 0.05);
        color: var(--current-theme);
        border-color: var(--current-theme);
      }

      &.remark-pill {
        background: rgba(var(--current-theme-rgb), 0.1);
        border-color: var(--current-theme);
        color: var(--current-theme);
      }
    }

    .card-type-tag {
      padding: 2px 10px; border-radius: 4px; font-size: 12px; cursor: pointer; color: #fff;
      /* 修复：移除Sass的lighten/darken函数，改用预定义的CSS变量变体 */
      &.credit-card {
        background: var(--current-theme);
        border: 1px solid var(--current-theme-light);
      }
      &.debit-card {
        background: var(--current-theme-dark);
        border: 1px solid var(--current-theme);
      }
      &.empty-card {
        background: #334155;
        color: #94a3b8;
      }
      &.other-card {
        background: #9a9999;
        border: 1px solid #9a9999;
      }
    }

    // 展开的历史面板
    .expanded-history-panel {
      width: 100%;
      margin-top: 15px;
      padding: 15px;
      border-radius: 8px;
      background: rgba(0,0,0,0.1);
      border: 1px solid var(--card-border);
      margin-left: 0;
      margin-right: 0;

      .node-page { color: var(--current-theme); font-weight: bold; }
      .snap-kv {
        background: rgba(255,255,255,0.05);
        padding: 2px 8px;
        border-radius: 4px;
        margin-right: 6px;
        cursor: pointer;

        &:hover {
          background: var(--current-theme);
          color: #fff;
        }
      }
    }
  }

  // 离线卡片样式
  .offline-card {
    opacity: 0.7;
    background: rgba(245, 245, 245, 0.05) !important;
    border: 2px solid #999999 !important;
  }

  // 离线卡片hover不触发动效
  .offline-card:hover {
    border-color: #999999 !important;
    box-shadow: none !important;
    transform: none !important;
  }

  // 在线卡片添加绿色边框
  .online-card {
    border: 2px solid #52c41a !important;
    box-shadow: 0 0 10px rgba(82, 196, 26, 0.3);
  }

  // 离线时长样式
  .offline-time {
    font-size: 10px;
    color: #f5222d;
    margin-left: 4px;
  }
}

/* Popover 样式适配 */
.card-detail-popover {
  padding: 0 !important;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15) !important;
  border: 1px solid #ebeef5;
}

/* 滚动条美化 */
.monitor-body::-webkit-scrollbar { width: 6px; }
.monitor-body::-webkit-scrollbar-thumb { background: var(--card-border); border-radius: 10px; }

/* 历史记录弹窗样式 */
.history-dialog {
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.history-content {
  padding: 10px 0;
}

.node-detail {
  padding: 10px;
  background: rgba(245, 245, 245, 0.05);
  border-radius: 6px;
  border-left: 3px solid var(--current-theme);
}

.node-page {
  font-size: 14px;
  font-weight: bold;
  color: var(--current-theme);
  margin-bottom: 8px;
  display: block;
}

.snapshot-mini-list {
  margin-top: 8px;
}

.mini-snapshot {
  margin-bottom: 8px;
  padding: 8px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 4px;
}

.snap-time {
  font-size: 12px;
  color: var(--text-secondary);
  margin-right: 8px;
}

.snap-kv {
  font-size: 12px;
  padding: 2px 6px;
  background: rgba(var(--current-theme-rgb), 0.1);
  border-radius: 4px;
  margin-right: 6px;
  margin-bottom: 4px;
  display: inline-block;
  cursor: pointer;

  &:hover {
    background: var(--current-theme);
    color: #fff;
  }
}
</style>
