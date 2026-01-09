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
            </div>
            <div class="desc-text-snippet">{{ domain.officialWebsite || '' }}</div>
            <div class="desc-text-snippet">{{ domain.description || '暂无描述' }}</div>
          </div>
        </div>

        <div class="header-right">
          <el-tooltip content="移除资产" placement="top">
            <i class="el-icon-delete icon-btn danger" @click="handleRemove(domain)"></i>
          </el-tooltip>
          <el-tooltip content="配置中心" placement="top">
            <i class="el-icon-setting icon-btn" @click="$emit('open-config', domain)"></i>
          </el-tooltip>
        </div>
      </div>

      <div class="card-content">
        <div class="address-section-v3">
          <div class="address-label">
            <span class="title-text">入口域名监控 ({{ domain.domain_list ? domain.domain_list.length : 0 }})</span>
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
          icon="el-icon-refresh"
          @click="$emit('update-code', domain.id)"
        >更新代码</el-button>
        <el-button
          size="medium"
          class="footer-btn theme-primary-btn"
          icon="el-icon-lock"
          @click="$emit('apply-ssl', domain.id)"
        >申请证书</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'DomainCardList',
  props: {
    domains: { type: Array, default: () => [] }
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
      }).catch(() => {});
    }
  }
};
</script>

<style lang="scss" scoped>
.domain-cards-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 24px;
}

/* 1. 卡片容器 */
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
    border-color: var(--current-theme) !important;
  }
}

/* 2. 核心：标题行布局调整 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start; /* 改为顶对齐 */
  padding: 24px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px; /* 头像与文字的间距 */

    .site-avatar {
      flex-shrink: 0;
      width: 54px;
      height: 54px;
      border-radius: 12px;
      overflow: hidden;
      border: 1px solid var(--card-border, #e2e8f0);
      background: #f8fafc;
      box-shadow: 0 4px 10px rgba(0,0,0,0.05);

      .el-image { width: 100%; height: 100%; }
      .avatar-error {
        height: 100%; display: flex; align-items: center; justify-content: center;
        background: var(--card-bg, #f1f5f9);
        color: var(--text-muted, #94a3b8);
        font-size: 24px;
      }
    }

    .site-info {
      .title-row {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 4px;
      }
      .site-tag {
        font-size: 17px;
        font-weight: 800;
        color: var(--text-title, #0f172a) !important;
      }
      .version-tag {
        background: rgba(var(--current-theme-rgb), 0.12);
        color: var(--current-theme);
        padding: 1px 6px; border-radius: 4px; font-size: 10px; font-weight: bold;
      }
      .desc-text-snippet {
        font-size: 12px;
        color: var(--text-title, #475569) !important;
        opacity: 0.8;
        display: -webkit-box;
        -webkit-line-clamp: 1;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
    }
  }

  .header-right {
    display: flex; gap: 12px; padding-top: 4px;
    .icon-btn {
      cursor: pointer;
      color: var(--text-muted, #94a3b8) !important;
      font-size: 19px; transition: 0.2s;
      &:hover { color: var(--current-theme) !important; }
      &.danger:hover { color: #ef4444 !important; }
    }
  }
}

/* 3. 卡片主体内容 */
.card-content {
  padding: 0 24px 20px;

  .address-section-v3 {
    background: rgba(var(--current-theme-rgb), 0.05) !important;
    padding: 16px;
    border-radius: 16px;
    border: 1px solid var(--card-border, #cbd5e1) !important;

    .address-label {
      display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px;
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
    max-height: 110px; overflow-y: auto;
    .url-text-bold {
      font-size: 13px;
      color: var(--text-title, #1e293b) !important;
      font-weight: 700 !important;
      text-decoration: none;
      word-break: break-all;
      &:hover { color: var(--current-theme) !important; text-decoration: underline; }
    }
    .no-domain-text { font-size: 12px; color: var(--text-muted, #64748b); text-align: center; padding: 10px; }
  }
}

.link-row { display: flex; align-items: center; margin-bottom: 10px; }

/* 4. 状态灯与脉冲动画 */
.status-dot-v3 {
  display: inline-block;
  width: 10px; height: 10px;
  border-radius: 50%;
  margin-right: 12px;
  flex-shrink: 0;
  position: relative;
  &.online {
    background: #10b981 !important;
    box-shadow: 0 0 10px rgba(16, 185, 129, 0.4);
    &::after {
      content: ''; position: absolute; width: 100%; height: 100%;
      border-radius: 50%; background: inherit; animation: pulse 2.2s infinite;
    }
  }
  &.offline { background: #ef4444 !important; box-shadow: 0 0 10px rgba(239, 68, 68, 0.4); }
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 0.8; }
  100% { transform: scale(3); opacity: 0; }
}

/* 5. 页脚按钮 */
.card-footer {
  padding: 0 24px 24px; display: flex; gap: 12px;
  .footer-btn {
    flex: 1; border-radius: 12px; font-weight: 800; height: 44px; border: 1px solid var(--card-border, #cbd5e1);
    &.theme-outline-btn {
      background: transparent;
      color: var(--text-title, #1e293b) !important;
      &:hover { border-color: var(--current-theme); color: var(--current-theme) !important; }
    }
    &.theme-primary-btn {
      background: var(--current-theme);
      color: #fff !important;
      border: none;
      &:hover { opacity: 0.9; transform: translateY(-1px); }
    }
  }
}

/* 6. 空状态 */
.empty-card-modern {
  grid-column: 1 / -1; padding: 80px 0; text-align: center;
  background: var(--card-bg) !important;
  border-radius: 20px !important;
  border: 1px solid var(--card-border) !important;
  .empty-state i { font-size: 70px; color: var(--card-border); margin-bottom: 20px; }
  .empty-state p { color: var(--text-muted); font-size: 15px; font-weight: 700; }
}
</style>
