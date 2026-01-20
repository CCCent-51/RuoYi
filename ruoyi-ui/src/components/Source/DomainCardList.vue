<template>
  <div class="domain-cards-container theme-adaptive">
    <el-card v-if="domains.length === 0" class="empty-card-modern">
      <div class="empty-state">
        <i class="el-icon-receiving"></i>
        <p>暂无已安装资产，请前往源码市场下载</p>
      </div>
    </el-card>

    <el-card
      v-else
      v-for="domain in domains"
      :key="domain.id"
      shadow="never"
      class="ecommerce-card-v3"
    >
      <div class="card-header">
        <div class="header-left">
          <div class="site-avatar">
            <el-image
              :src="domain.marketCover"
              fit="marketCover"
              :preview-src-list="[domain.marketCover]"
            >
              <div slot="error" class="avatar-error">
                <i class="el-icon-picture-outline"></i>
              </div>
            </el-image>
          </div>

          <div class="site-info">
            <div class="title-row">
              <span class="site-tag">{{ domain.title }}</span>
              <span class="version-tag">{{ domain.version }}</span>
              <el-tag
                :type="getDeployStatusType(domain.deployStatus)"
                size="mini"
                effect="light"
                class="status-tag"
              >
                {{ getDeployStatusText(domain.deployStatus) }}
              </el-tag>
            </div>

            <!-- 增强版官方网址显示 -->
            <div class="official-website-enhanced" v-if="domain.officialWebsite">
              <el-tooltip
                :content="`点击访问: ${domain.officialWebsite}`"
                placement="top"
              >
                <span
                  class="website-link"
                  @click="openWebsite(domain.officialWebsite)"
                >
                  <i class="el-icon-link"></i>
                  <span class="website-url">{{ truncateWebsite(domain.officialWebsite) }}</span>
                  <i class="el-icon-arrow-right external-icon"></i>
                </span>
              </el-tooltip>
            </div>

            <div class="desc-text-snippet">{{ domain.description || '暂无描述' }}</div>
          </div>
        </div>

        <div class="header-right">
          <el-tooltip content="部署日志" placement="top"
                      v-if="domain.deployStatus !== undefined && domain.deployStatus !== 0">
            <i class="el-icon-document icon-btn" @click="showDeployLog(domain)"></i>
          </el-tooltip>
          <el-tooltip content="移除资产" placement="top">
            <i class="el-icon-delete icon-btn danger" @click="handleRemove(domain)"></i>
          </el-tooltip>
          <el-tooltip content="配置中心" placement="top">
            <i class="el-icon-setting icon-btn" @click="$emit('open-config', domain)"></i>
          </el-tooltip>
        </div>
      </div>

      <!-- 部署信息区域 -->
      <div class="deploy-info-section" v-if="domain.deployStatus !== undefined">
        <div class="deploy-info-grid">
          <div class="info-item">
            <span class="info-label">部署状态：</span>
            <el-tag :type="getDeployStatusType(domain.deployStatus)" size="small">
              {{ getDeployStatusText(domain.deployStatus) }}
            </el-tag>
          </div>

          <div class="info-item" v-if="domain.deployPath">
            <span class="info-label">部署路径：</span>
            <span
              class="info-value path-value"
              :title="getPathTooltip(domain.deployPath)"
              @click="copyDeployPath(domain.deployPath)"
            >
        <i class="el-icon-folder-opened"></i>
        <span class="path-text" :class="{ 'copyable': domain.deployPath }">
          {{ truncatePath(domain.deployPath) }}
        </span>
        <i v-if="domain.deployPath" class="el-icon-document-copy copy-icon"></i>
      </span>
          </div>

          <div class="info-item" v-if="domain.lastDeployTime">
            <span class="info-label">最后部署：</span>
            <span class="info-value">
        {{ formatDate(domain.lastDeployTime) }}
      </span>
          </div>

          <div class="info-item" v-if="domain.serverInfo">
            <span class="info-label">服务器：</span>
            <span class="info-value">
        {{ getServerInfo(domain.serverInfo) }}
      </span>
          </div>
        </div>
      </div>

      <div class="card-content">
        <div class="address-section-v3">
          <div class="address-label">
            <span class="title-text">入口域名监控 ({{ domain.domains ? domain.domains.length : 0 }})</span>
            <div class="monitor-badge">实时刷新</div>
          </div>

          <div class="address-scroll-area">
            <div v-if="!domain.domains || domain.domains.length === 0" class="no-domain-text">
              等待配置域名...
            </div>
            <div v-else class="link-item-wrapper">
              <div v-for="(urlObj, index) in domain.domains" :key="index" class="link-row">
                <el-tooltip
                  :content="urlObj.isOnline ? `在线 - 延迟 ${urlObj.responseMs || 0}ms` : '离线 - 无法访问'"
                  placement="left"
                >
                  <span :class="['status-dot-v3', urlObj.isOnline ? 'online' : 'offline']"></span>
                </el-tooltip>
                <a :href="'http://' + urlObj.fullUrl" target="_blank" class="url-text-bold">
                  {{ urlObj.fullUrl }}
                </a>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="card-footer">
        <el-button
          size="medium"
          class="footer-btn theme-outline-btn"
          :icon="getUpdateButtonIcon(domain.deployStatus)"
          :type="getUpdateButtonType(domain.deployStatus)"
          @click="handleUpdateClick(domain)"
          :loading="domain.deployStatus === 1"
          :disabled="domain.deployStatus === 1"
        >
          {{ getUpdateButtonText(domain.deployStatus) }}
        </el-button>
        <el-button
          size="medium"
          class="footer-btn theme-primary-btn"
          icon="el-icon-lock"
          @click="$emit('apply-ssl', domain.id)"
          :disabled="domain.deployStatus !== 2"
          :title="domain.deployStatus !== 2 ? '请先完成部署' : '申请SSL证书'"
        >
          申请证书
        </el-button>
      </div>
    </el-card>

    <!-- 部署日志弹窗 -->
    <el-dialog
      :visible.sync="logDialogVisible"
      :title="`部署日志 - ${selectedDomain ? selectedDomain.title : ''}`"
      width="700px"
      append-to-body
    >
      <div v-if="selectedDomain" class="deploy-log-content">
        <div class="log-header">
          <div class="log-info-item">
            <span class="label">部署状态：</span>
            <el-tag :type="getDeployStatusType(selectedDomain.deployStatus)" size="small">
              {{ getDeployStatusText(selectedDomain.deployStatus) }}
            </el-tag>
          </div>
          <div class="log-info-item" v-if="selectedDomain.lastDeployTime">
            <span class="label">部署时间：</span>
            <span class="value">{{ formatDate(selectedDomain.lastDeployTime) }}</span>
          </div>
          <div class="log-info-item" v-if="selectedDomain.deployPath">
            <span class="label">部署路径：</span>
            <span class="value">{{ selectedDomain.deployPath }}</span>
          </div>
        </div>

        <div class="log-content">
          <div v-if="deployLogList!=[]">
            <pre v-for="deployLog in deployLogList">{{ deployLog.message }}</pre>
          </div>
          <div v-else class="no-log">暂无部署日志</div>
        </div>
      </div>
    </el-dialog>

    <el-dialog
      title="部署服务器配置"
      :visible.sync="serverConfigVisible"
      width="500px"
      append-to-body
    >
      <el-form :model="serverForm" label-width="100px" size="small">
        <el-alert
          title="留空则默认部署在当前管理后台所在的服务器"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        ></el-alert>
        <el-form-item label="服务器IP">
          <el-input v-model="serverForm.ip" placeholder="例如: 1.1.1.1"></el-input>
        </el-form-item>
        <el-form-item label="SSH端口">
          <el-input-number v-model="serverForm.port" :min="1" :max="65535"></el-input-number>
        </el-form-item>
        <el-form-item label="登录用户">
          <el-input v-model="serverForm.user" placeholder="默认为 root"></el-input>
        </el-form-item>
        <el-form-item label="认证方式">
          <el-radio-group v-auto v-model="authType">
            <el-radio label="password">密码</el-radio>
            <el-radio label="key">RSA密钥</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="authType === 'password'" label="登录密码">
          <el-input v-model="serverForm.password" type="password" show-password></el-input>
        </el-form-item>
        <el-form-item v-else label="RSA私钥">
          <el-input
            v-model="serverForm.privateKey"
            type="textarea"
            :rows="4"
            placeholder="-----BEGIN RSA PRIVATE KEY-----"
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="serverConfigVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDeployWithServer">确认并开始部署</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {getDeployLog} from "@/api/system/source";

export default {
  name: 'DomainCardList',
  props: {
    domains: {type: Array, default: () => []}
  },
  data() {
    return {
      logDialogVisible: false,
      selectedDomain: null,
      deployLogList: [],
      serverConfigVisible: false,
      authType: 'password',
      serverForm: {
        ip: '',
        port: 22,
        user: 'root',
        password: '',
        privateKey: ''
      },
      currentDeployingId: null
    };
  },
  methods: {
    handleRemove(domain) {
      this.$confirm(`确定要移除资产 "${domain.title}" 吗？此操作不可撤销。`, '安全警示', {
        confirmButtonText: '确定移除',
        cancelButtonText: '取消',
        type: 'warning',
        roundButton: true
      }).then(() => {
        this.$emit('remove-asset', domain.id);
      }).catch(() => {
      });
    },

    // 专门处理网址截断
    truncateWebsite(url) {
      if (!url) return '';

      // 移除协议头
      let cleanUrl = url.replace(/^(https?:\/\/)?(www\.)?/, '');

      // 根据屏幕宽度动态调整
      const screenWidth = window.innerWidth;
      let maxLength = 25;

      if (screenWidth < 480) {
        maxLength = 20;
      } else if (screenWidth < 768) {
        maxLength = 22;
      }

      if (cleanUrl.length <= maxLength) return cleanUrl;

      return cleanUrl.substring(0, maxLength) + '...';
    },

    // 点击网址跳转
    openWebsite(url) {
      if (!url) return;

      // 确保有协议头
      let fullUrl = url;
      if (!url.startsWith('http')) {
        fullUrl = 'https://' + url;
      }

      window.open(fullUrl, '_blank', 'noopener,noreferrer');
    },

    handleUpdateClick(domain) {
      if (domain.deployStatus === 0 || domain.deployStatus === 3) {
        // 首次部署或重新部署，先弹出服务器配置
        this.currentDeployingId = domain.id;
        // 如果之前配置过，则回显数据
        if (domain.serverInfo) {
          try {
            const info = typeof domain.serverInfo === 'string' ? JSON.parse(domain.serverInfo) : domain.serverInfo;
            this.serverForm = { ...this.serverForm, ...info };
            this.authType = info.privateKey ? 'key' : 'password';
          } catch (e) { console.error(e); }
        }
        this.serverConfigVisible = true;
      } else if (domain.deployStatus === 2) {
        // 仅更新代码，直接通知父级（父级已有确认逻辑）
        this.$emit('update-code', domain.id);
      }
    },

    // 确认配置并发送给父级
    async confirmDeployWithServer() {
      // 构造 serverInfo 对象
      const serverInfo = {
        ip: this.serverForm.ip,
        port: this.serverForm.port,
        user: this.serverForm.user || 'root',
        password: this.authType === 'password' ? this.serverForm.password : '',
        privateKey: this.authType === 'key' ? this.serverForm.privateKey : ''
      };

      // 如果 IP 为空，视为本地部署，传空字符串或空对象
      const finalServerInfo = serverInfo.ip ? JSON.stringify(serverInfo) : "{}";

      this.serverConfigVisible = false;

      // 关键：将配置好的 domain 数据传回给父级
      // 我们触发一个新的事件，或者修改父级的 handleDeploy 接收参数
      this.$emit('deploy-with-config', {
        assetId: this.currentDeployingId,
        serverInfo: finalServerInfo
      });
    },

    async showDeployLog(domain) {
      const deployLog = {
        assetId: domain.id
      }
      const getData = await getDeployLog(deployLog);
      this.deployLogList = getData.data;
      this.selectedDomain = domain;
      this.logDialogVisible = true;
    },

    getDeployStatusType(status) {
      const statusMap = {
        0: 'info',     // 未部署
        1: 'warning',  // 部署中
        2: 'success',  // 已部署
        3: 'danger'    // 部署失败
      };
      return statusMap[status] || 'info';
    },

    getDeployStatusText(status) {
      const textMap = {
        0: '未部署',
        1: '部署中',
        2: '已部署',
        3: '部署失败'
      };
      return textMap[status] || '未知状态';
    },

    getUpdateButtonText(status) {
      const textMap = {
        0: '开始部署',
        1: '部署中...',
        2: '更新代码',
        3: '重新部署'
      };
      return textMap[status] || '开始部署';
    },

    getUpdateButtonIcon(status) {
      const iconMap = {
        0: 'el-icon-video-play',
        1: 'el-icon-loading',
        2: 'el-icon-refresh',
        3: 'el-icon-refresh-right'
      };
      return iconMap[status] || 'el-icon-video-play';
    },

    getUpdateButtonType(status) {
      if (status === 3) return 'danger';
      return status === 2 ? 'warning' : 'primary';
    },

    // 优化路径显示处理
    truncatePath(path, maxLength = 25) {
      if (!path) return '';

      // 根据屏幕宽度动态调整截断长度
      const screenWidth = window.innerWidth;
      let dynamicMaxLength = maxLength;

      if (screenWidth < 480) {
        dynamicMaxLength = 35; // 移动端显示更多字符
      } else if (screenWidth < 768) {
        dynamicMaxLength = 30; // 平板端适中长度
      }

      if (path.length <= dynamicMaxLength) return path;

      // 智能截断：尝试在路径分隔符处截断
      const segments = path.split('/');
      if (segments.length > 2) {
        // 保留首尾部分
        const firstPart = segments[0];
        const lastPart = segments[segments.length - 1];
        return `${firstPart}/.../${lastPart}`;
      }

      return '...' + path.substring(path.length - dynamicMaxLength);
    },
    // 新增：完整路径提示
    getPathTooltip(path) {
      if (!path) return '无部署路径';
      return `完整路径: ${path}`;
    },

    // 新增：复制路径功能
    async copyDeployPath(path) {
      if (!path) return;

      try {
        await navigator.clipboard.writeText(path);
        this.$message.success('部署路径已复制到剪贴板');
      } catch (err) {
        // 降级方案
        const textArea = document.createElement('textarea');
        textArea.value = path;
        document.body.appendChild(textArea);
        textArea.select();
        document.execCommand('copy');
        document.body.removeChild(textArea);
        this.$message.success('部署路径已复制');
      }
    },

    formatDate(date) {
      if (!date) return '';
      const d = new Date(date);
      return `${d.getFullYear()}-${(d.getMonth() + 1).toString().padStart(2, '0')}-${d.getDate().toString().padStart(2, '0')} ${d.getHours().toString().padStart(2, '0')}:${d.getMinutes().toString().padStart(2, '0')}`;
    },

    getServerInfo(serverInfo) {
      if (!serverInfo) return '';
      try {
        const info = typeof serverInfo === 'string' ? JSON.parse(serverInfo) : serverInfo;
        return `${info.ip || ''}${info.port ? ':' + info.port : ''}`;
      } catch (e) {
        return serverInfo;
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.domain-cards-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); /* 最小宽度减小 */
  gap: 20px;
}

/* 卡片容器 */
.ecommerce-card-v3 {
  background: var(--card-bg, #ffffff) !important;
  border-radius: 20px !important;
  border: 1px solid var(--card-border, #e2e8f0) !important;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05) !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: visible;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 20px 35px -10px rgba(0, 0, 0, 0.15) !important;
    border-color: rgba(var(--current-theme-rgb), 0.2);
    background: rgba(var(--current-theme-rgb), 0.02);
  }
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 20px 24px 16px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;

    .site-avatar {
      flex-shrink: 0;
      width: 54px;
      height: 54px;
      border-radius: 12px;
      overflow: hidden;
      border: 1px solid var(--card-border, #e2e8f0);
      background: #f8fafc;
      box-shadow: 0 4px 10px rgba(0, 0, 0, 0.05);

      .el-image {
        width: 100%;
        height: 100%;
      }

      .avatar-error {
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: center;
        background: var(--card-bg, #f1f5f9);
        color: var(--text-muted, #94a3b8);
        font-size: 24px;
      }
    }

    .site-info {
      flex: 1;
      min-width: 0;

      .title-row {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 6px;
        flex-wrap: wrap;
      }

      .site-tag {
        font-size: 17px;
        font-weight: 800;
        color: var(--text-title, #0f172a) !important;
        /* 添加文本截断 */
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        max-width: 150px; /* 根据实际调整 */
      }

      .version-tag {
        background: rgba(var(--current-theme-rgb), 0.12);
        color: var(--current-theme);
        padding: 2px 8px;
        border-radius: 4px;
        font-size: 11px;
        font-weight: bold;
      }

      .status-tag {
        margin-left: 4px;
        font-size: 10px;
        height: 20px;
        line-height: 18px;
      }

      .desc-text-snippet {
        font-size: 12px;
        color: var(--text-title, #475569) !important;
        opacity: 0.8;
        line-height: 1.4;
        margin-bottom: 2px;
        display: -webkit-box;
        -webkit-line-clamp: 1;
        -webkit-box-orient: vertical;
        overflow: hidden;

        /* 确保描述文本不会影响布局 */
        min-width: 0;
        flex-shrink: 1;
      }
    }
  }

  .header-right {
    display: flex;
    gap: 12px;
    padding-top: 4px;

    .icon-btn {
      cursor: pointer;
      color: var(--text-muted, #94a3b8) !important;
      font-size: 19px;
      transition: 0.2s;

      &:hover {
        color: var(--current-theme) !important;
      }

      &.danger:hover {
        color: #ef4444 !important;
      }
    }
  }
}

/* 部署信息区域 */
.deploy-info-section {
  padding: 16px 24px;
  border-top: 1px solid var(--card-border, #e2e8f0);
  border-bottom: 1px solid var(--card-border, #e2e8f0);
  background: rgba(var(--current-theme-rgb), 0.03);

  .deploy-info-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
    gap: 12px;

    .info-item {
      display: flex;
      align-items: flex-start; /* 改为顶部对齐 */
      font-size: 12px;
      min-width: 0; /* 关键：允许收缩 */

      .info-label {
        color: var(--text-muted, #64748b);
        margin-right: 6px;
        white-space: nowrap;
        flex-shrink: 0; /* 标签不收缩 */
        min-width: 60px; /* 标签最小宽度 */
      }

      .info-value {
        color: var(--text-title, #1e293b);
        font-weight: 500;
        flex: 1;
        min-width: 0; /* 关键：允许文本截断 */

        /* 文本溢出处理 */
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;

        &.path-value {
          display: flex;
          align-items: center;
          gap: 4px;
          min-width: 0;

          i {
            color: var(--current-theme);
            flex-shrink: 0; /* 图标不收缩 */
          }

          /* 路径文本特殊处理 */
          span {
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            min-width: 0;
            flex: 1;
          }
        }
      }
    }
  }
}

.path-value {
  position: relative;
  cursor: pointer;
  transition: all 0.3s ease;
  padding: 2px 6px;
  border-radius: 4px;

  &:hover {
    background: rgba(var(--current-theme-rgb), 0.05);

    .copy-icon {
      opacity: 1;
      transform: translateX(0);
    }

    .path-text {
      color: var(--current-theme);
    }
  }

  &.copyable {
    cursor: pointer;

    &:active {
      background: rgba(var(--current-theme-rgb), 0.1);
      transform: scale(0.98);
    }
  }
}

.copy-icon {
  opacity: 0;
  transform: translateX(-5px);
  transition: all 0.3s ease;
  font-size: 12px;
  color: var(--current-theme);
  margin-left: 4px;
}

.path-text {
  transition: color 0.3s ease;
}

/* 移动端触摸优化 */
@media (max-width: 768px) {
  .site-info {
    .site-tag {
      max-width: 120px; /* 移动端标题更短 */
    }

    .official-website .website-text,
    .official-website-enhanced .website-link {
      max-width: 90%; /* 移动端网址显示更多 */
    }
  }
}

@media (max-width: 480px) {
  .site-info {
    .site-tag {
      max-width: 100px;
    }

    .title-row {
      gap: 6px;
    }

    .official-website .website-text,
    .official-website-enhanced .website-link {
      padding: 3px 8px;
      font-size: 10px;
    }
  }
}

/* 中等屏幕适配 */
@media (max-width: 768px) and (min-width: 481px) {
  .deploy-info-section .deploy-info-grid {
    grid-template-columns: repeat(2, 1fr);

    .info-item .info-value.path-value {
      /* 中等屏幕下路径显示优化 */
      white-space: normal;
      word-break: break-word;
    }
  }
}

/* 超小屏幕适配 */
@media (max-width: 375px) {
  .domain-cards-container {
    grid-template-columns: 1fr; /* 单列布局 */
    gap: 16px;
  }
}

/* 响应式断点优化 */
@media (max-width: 1200px) {
  .domain-cards-container {
    grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  }
}

@media (max-width: 992px) {
  .domain-cards-container {
    grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    gap: 18px;
  }
}

@media (max-width: 768px) {
  .domain-cards-container {
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 16px;
  }

  .card-header {
    padding: 16px 20px 12px;
    flex-direction: column;

    .header-left {
      width: 100%;
      margin-bottom: 12px;
    }

    .header-right {
      align-self: flex-end;
    }
  }
}

@media (max-width: 480px) {
  .domain-cards-container {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .ecommerce-card-v3 {
    margin: 0 8px;
  }
}

/* 卡片内容区域 */
.card-content {
  padding: 20px 24px;

  .address-section-v3 {
    background: rgba(var(--current-theme-rgb), 0.05) !important;
    padding: 16px;
    border-radius: 16px;
    border: 1px solid var(--card-border, #cbd5e1) !important;

    .address-label {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 14px;

      .title-text {
        font-size: 12px;
        color: var(--text-title, #0f172a) !important;
        font-weight: 800;
      }

      .monitor-badge {
        font-size: 10px;
        background: var(--current-theme);
        color: #fff !important;
        padding: 2px 7px;
        border-radius: 4px;
        font-weight: bold;
      }
    }
  }

  .address-scroll-area {
    max-height: 110px;
    overflow-y: auto;

    .url-text-bold {
      font-size: 13px;
      color: var(--text-title, #1e293b) !important;
      font-weight: 700 !important;
      text-decoration: none;
      word-break: break-all;

      &:hover {
        color: var(--current-theme) !important;
        text-decoration: underline;
      }
    }

    .no-domain-text {
      font-size: 12px;
      color: var(--text-muted, #64748b);
      text-align: center;
      padding: 10px;
    }
  }
}

.link-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

/* 状态灯与脉冲动画 */
.status-dot-v3 {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  margin-right: 12px;
  flex-shrink: 0;
  position: relative;

  &.online {
    background: #10b981 !important;
    box-shadow: 0 0 10px rgba(16, 185, 129, 0.4);

    &::after {
      content: '';
      position: absolute;
      width: 100%;
      height: 100%;
      border-radius: 50%;
      background: inherit;
      animation: pulse 2.2s infinite;
    }
  }

  &.offline {
    background: #ef4444 !important;
    box-shadow: 0 0 10px rgba(239, 68, 68, 0.4);
  }
}

@keyframes pulse {
  0% {
    transform: scale(1);
    opacity: 0.8;
  }
  100% {
    transform: scale(3);
    opacity: 0;
  }
}

/* 页脚按钮 */
.card-footer {
  padding: 0 24px 20px;
  display: flex;
  gap: 12px;

  .footer-btn {
    flex: 1;
    border-radius: 12px;
    font-weight: 800;
    height: 44px;
    border: 1px solid var(--card-border, #cbd5e1);

    &.theme-outline-btn {
      background: transparent;
      color: var(--text-title, #1e293b) !important;

      &:hover {
        border-color: var(--current-theme);
        color: var(--current-theme) !important;
      }
    }

    &.theme-primary-btn {
      background: var(--current-theme);
      color: #fff !important;
      border: none;

      &:hover {
        opacity: 0.9;
        transform: translateY(-1px);
      }
    }

    &:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }
  }
}

/* 部署日志弹窗样式 */
.deploy-log-content {
  .log-header {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    margin-bottom: 20px;
    padding-bottom: 16px;
    border-bottom: 1px solid #e8e8e8;

    .log-info-item {
      display: flex;
      flex-direction: column;
      gap: 4px;

      .label {
        font-size: 12px;
        color: #666;
      }

      .value {
        font-size: 13px;
        color: #333;
        font-weight: 500;
        word-break: break-all;
      }
    }
  }

  .log-content {
    max-height: 300px;
    overflow-y: auto;
    background: #f8f9fa;
    border-radius: 8px;
    padding: 16px;

    pre {
      margin: 0;
      font-family: 'Monaco', 'Consolas', monospace;
      font-size: 12px;
      line-height: 1.5;
      color: #333;
      white-space: pre-wrap;
      word-break: break-all;
    }

    .no-log {
      text-align: center;
      color: #999;
      font-size: 14px;
      padding: 20px;
    }
  }
}

/* 空状态 */
.empty-card-modern {
  grid-column: 1 / -1;
  padding: 80px 0;
  text-align: center;
  background: var(--card-bg) !important;
  border-radius: 20px !important;
  border: 1px solid var(--card-border) !important;

  .empty-state i {
    font-size: 70px;
    color: var(--card-border);
    margin-bottom: 20px;
  }

  .empty-state p {
    color: var(--text-muted);
    font-size: 15px;
    font-weight: 700;
  }
}
.official-website-enhanced {
  margin-bottom: 4px;

  .website-link {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    font-size: 11px;
    color: var(--current-theme);
    background: rgba(var(--current-theme-rgb), 0.08);
    padding: 4px 10px;
    border-radius: 14px;
    max-width: 100%;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s ease;
    border: 1px solid transparent;

    &:hover {
      background: rgba(var(--current-theme-rgb), 0.12);
      border-color: rgba(var(--current-theme-rgb), 0.2);
      transform: translateY(-1px);
      box-shadow: 0 2px 8px rgba(var(--current-theme-rgb), 0.15);
    }

    .website-url {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      max-width: 120px;
    }

    .external-icon {
      font-size: 10px;
      opacity: 0.7;
      flex-shrink: 0;
    }

    i:first-child {
      font-size: 10px;
      flex-shrink: 0;
    }
  }
}

</style>
