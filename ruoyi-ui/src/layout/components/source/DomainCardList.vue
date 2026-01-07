<template>
  <div class="domain-cards-container">
    <el-card v-if="domains.length === 0" class="empty-card">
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
      class="ecommerce-card"
    >
      <div class="card-header">
        <div class="header-left">
          <span class="site-tag">{{ domain.title }}</span>
          <span class="version-tag">{{ domain.version }}</span>
        </div>
        <div class="header-right">
          <el-tooltip content="移除资产" placement="top">
            <i class="el-icon-delete icon-btn" @click="handleRemove(domain)"></i>
          </el-tooltip>
          <el-tooltip content="配置中心" placement="top">
            <i class="el-icon-setting icon-btn" @click="$emit('open-config', domain)"></i>
          </el-tooltip>
        </div>
      </div>

      <div class="card-content">
        <div class="mini-phone-box">
          <div class="phone-frame">
            <el-image
              :src="domain.cover"
              fit="cover"
              :preview-src-list="[domain.cover]"
            >
              <div slot="error" class="image-slot"><i class="el-icon-mobile-phone"></i></div>
            </el-image>
          </div>
        </div>

        <div class="desc-line">{{ domain.remark || '系统运行中，监控已实时同步。' }}</div>

        <div class="address-section">
          <div class="address-label">
            <span>入口域名监控 ({{ domain.domain_list ? domain.domain_list.length : 0 }})</span>
            <div class="monitor-tip">实时刷新</div>
          </div>

          <div class="address-scroll-area">
            <div v-if="!domain.domain_list || domain.domain_list.length === 0" class="no-domain-text">
              等待配置域名...
            </div>
            <div v-else class="link-item-wrapper">
              <div v-for="(urlObj, index) in domain.domain_list" :key="index" class="link-row">
                <el-tooltip
                  :content="urlObj.is_online ? `在线 - 延迟 ${urlObj.response_ms || 0}ms` : '离线 - 无法访问'"
                  placement="left"
                >
                  <span :class="['status-dot', urlObj.is_online ? 'online' : 'offline']"></span>
                </el-tooltip>
                <a :href="'http://' + urlObj.full_url" target="_blank" class="url-text">{{ urlObj.full_url }}</a>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="card-footer">
        <el-button
          size="medium"
          class="footer-btn"
          icon="el-icon-refresh"
          @click="$emit('update-code', domain.id)"
        >更新代码</el-button>
        <el-button
          size="medium"
          class="footer-btn primary-lite"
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
    // 严格从父组件 index.vue 接收数据，不在此处生成 Mock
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

.ecommerce-card {
  background: #ffffff !important;
  border-radius: 20px !important;
  border: 1px solid #eef2f6 !important;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05) !important;
  transition: all 0.3s ease;
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 20px 35px -10px rgba(0, 0, 0, 0.1) !important;
  }
}

.card-header {
  display: flex; justify-content: space-between; align-items: center; padding: 24px 24px 12px;
  .header-left {
    display: flex; align-items: center; gap: 10px;
    .site-tag { font-size: 17px; font-weight: 800; color: #0f172a; }
    .version-tag { background: #f1f5f9; color: #64748b; padding: 2px 8px; border-radius: 6px; font-size: 11px; font-weight: bold; }
  }
  .header-right {
    display: flex; gap: 10px;
    .icon-btn { cursor: pointer; color: #94a3b8; font-size: 18px; transition: 0.2s; &:hover { color: #3b82f6; } }
  }
}

/* 核心改动：状态灯样式 */
.status-dot {
  display: inline-block;
  width: 8px; height: 8px;
  border-radius: 50%;
  margin-right: 10px;
  position: relative;
  &.online {
    background: #10b981;
    box-shadow: 0 0 8px rgba(16, 185, 129, 0.6);
    &::after {
      content: ''; position: absolute; width: 100%; height: 100%;
      border-radius: 50%; background: inherit; animation: pulse 2s infinite;
    }
  }
  &.offline { background: #ef4444; box-shadow: 0 0 8px rgba(239, 68, 68, 0.6); }
}

@keyframes pulse {
  0% { transform: scale(1); opacity: 0.8; }
  100% { transform: scale(2.5); opacity: 0; }
}

.address-section {
  background: #f8fafc; padding: 16px; border-radius: 16px; border: 1px solid #f1f5f9;
  .address-label {
    display: flex; justify-content: space-between; margin-bottom: 12px;
    span { font-size: 12px; color: #64748b; font-weight: 800; text-transform: uppercase; letter-spacing: 0.5px; }
    .monitor-tip { font-size: 11px; color: #3b82f6; font-weight: bold; }
  }
}

.address-scroll-area {
  max-height: 100px; overflow-y: auto;
  .link-row {
    display: flex; align-items: center; margin-bottom: 8px;
    .url-text { font-size: 13px; color: #1e293b; font-weight: 600; text-decoration: none; &:hover { color: #3b82f6; } }
  }
}

/* 手机预览模型 */
.mini-phone-box {
  float: right; margin-left: 15px;
  .phone-frame {
    width: 65px; aspect-ratio: 9/19; background: #000; border-radius: 12px; padding: 4px; border: 2px solid #1e293b;
    .el-image { width: 100%; height: 100%; border-radius: 8px; display: block; }
  }
}

.card-footer {
  padding: 12px 24px 24px; display: flex; gap: 12px;
  .footer-btn {
    flex: 1; border-radius: 12px; font-weight: 700; height: 42px;
    &.primary-lite { background: #eff6ff; color: #3b82f6; border: none; &:hover { background: #dbeafe; } }
  }
}

.empty-card {
  grid-column: 1 / -1; padding: 80px 0; text-align: center; border-radius: 20px;
  .empty-state i { font-size: 60px; color: #e2e8f0; margin-bottom: 20px; }
  .empty-state p { color: #94a3b8; font-weight: 600; }
}
</style>
