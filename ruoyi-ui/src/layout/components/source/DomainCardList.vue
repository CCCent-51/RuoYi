<template>
  <div class="domain-cards-container">
    <el-card v-if="domainList.length === 0" class="empty-card">
      <div class="empty-state">
        <i class="el-icon-folder-opened"></i>
        <p>暂无源码下载</p>
      </div>
    </el-card>

    <el-card
      v-else
      v-for="domain in domainList"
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
          <i class="el-icon-delete icon-btn" @click="removeCode(domain.id)"></i>
          <i class="el-icon-setting icon-btn" @click="$emit('open-config', domain)"></i>
        </div>
      </div>

      <div class="card-content">
        <div class="desc-line">{{ domain.remark || '暂无描述' }}</div>

        <div class="address-section">
          <div class="address-label">
            <span>{{ domain.frontendUrl && domain.frontendUrl.length > 0 ? '访问地址' : '未配置域名' }}</span>
            <div class="copy-btn-box" @click="showUrlList(domain)">
              <i class="el-icon-document-copy"></i>
            </div>
          </div>

          <div class="address-links-wrapper">
            <div v-if="!domain.frontendUrl || domain.frontendUrl.length === 0" class="no-domain-text">
              暂无访问链接
            </div>
            <div
              v-else
              class="link-item"
            >
              <div
                v-for="(frontendUrl, index) in domain.frontendUrl"
                :key="index">
                <a :href="frontendUrl" target="_blank" @click.prevent="visitLink(frontendUrl)">
                  {{ frontendUrl }}
                </a>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="card-footer">
        <el-button size="medium" class="footer-btn" @click="$emit('update-frontend', domain)">
          更新
        </el-button>
        <el-button size="medium" class="footer-btn primary-lite" @click="$emit('apply-certificate', domain)">
          申请证书
        </el-button>
      </div>
    </el-card>

    <el-dialog
      title="地址列表"
      :visible.sync="dialogVisible"
      width="400px"
      append-to-body
      custom-class="address-dialog"
    >
      <div class="dialog-content">
        <div v-for="(url, index) in currentUrls" :key="index" class="dialog-url-item">
          <a :href="url" target="_blank" class="dialog-link">{{ url }}</a>
          <i class="el-icon-document-copy dialog-copy-icon" @click="copyLink(url)"></i>
        </div>
        <div v-if="currentUrls.length === 0" class="dialog-empty">暂无可用地址</div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'DomainCardList',
  props: {
    currentPage: { type: Number, default: 1 },
    pageSize: { type: Number, default: 12 },
    domains: { type: Array, default: () => [] }
  },
  data() {
    return {
      allDomains: this.generateTestData(), // 抽离成方法
      dialogVisible: false,
      currentUrls: []
    };
  },
  computed: {
    domainList() {
      const currentPage = Number(this.currentPage) || 1;
      const pageSize = Number(this.pageSize) || 12;
      const startIndex = (currentPage - 1) * pageSize;
      const data = this.domains.length > 0 ? this.domains : this.allDomains;
      return data.slice(startIndex, startIndex + pageSize);
    },
    total() {
      return this.domains.length > 0 ? this.domains.length : this.allDomains.length;
    }
  },
  methods: {
    // 新增：打开弹窗
    showUrlList(domain) {
      this.currentUrls = domain.frontendUrl || [];
      this.dialogVisible = true;
    },

    // 保持原功能不变
    async copyLink(url) {
      if(!url) return;
      try {
        await navigator.clipboard.writeText(url);
        this.$message.success('复制成功');
      } catch (err) {
        const textArea = document.createElement('textarea');
        textArea.value = url;
        document.body.appendChild(textArea);
        textArea.select();
        document.execCommand('copy');
        document.body.removeChild(textArea);
        this.$message.success('复制成功');
      }
    },
    removeCode(id) {
      this.$confirm('确定要删除吗？', '提示', { type: 'warning' }).then(() => {
        this.allDomains = this.allDomains.filter(item => item.id !== id);
        this.$message.success('删除成功');
      });
    },
    visitLink(url) {
      window.open(url, '_blank');
    },
    generateTestData() {
      // 保持数据生成逻辑
      return [
        { id: 1, title: '亚马逊amazon无账单', version: "v1.0.2", frontendUrl: ['https://51chk.com/zon.jp'], remark: "https://www.amazon.co.jp/" },
        { id: 2, title: 'JCB引导版', version: "v1.0.2", frontendUrl: ['https://productims.com/ncpnjuup'], remark: "https://my.jcb.co.jp" },
        { id: 3, title: '日本aupay', version: "v1.0.2", frontendUrl: [], remark: "暂无描述" }
      ];
    }
  },
  watch: {
    total(newVal) { this.$emit('total-changed', newVal); }
  },
  mounted() { this.$emit('total-changed', this.total); }
};
</script>

<style lang="scss" scoped>
/* 1. 容器布局：采用响应式网格 */
.domain-cards-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  padding: 10px 2px;
}

/* 2. 空状态样式 */
.empty-card {
  grid-column: 1 / -1;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  border: 1px dashed rgba(var(--current-theme-rgb), 0.3);
  .empty-state {
    padding: 60px 0;
    text-align: center;
    color: #909399;
    i { font-size: 48px; margin-bottom: 15px; opacity: 0.5; }
  }
}

/* 3. 核心卡片样式：玻璃拟态 */
.ecommerce-card {
  background: rgba(255, 255, 255, 0.7) !important;
  backdrop-filter: blur(15px);
  border-radius: 20px !important;
  border: 1px solid rgba(255, 255, 255, 0.5) !important;
  box-shadow: 0 8px 32px -8px rgba(0, 0, 0, 0.08) !important;
  transition: all 0.4s cubic-bezier(0.165, 0.84, 0.44, 1);
  display: flex;
  flex-direction: column;
  position: relative;
  overflow: hidden;

  &::before {
    content: "";
    position: absolute;
    top: 0; left: 0; width: 100%; height: 4px;
    background: linear-gradient(90deg, var(--current-theme), transparent);
    opacity: 0;
    transition: 0.3s;
  }

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 15px 45px -10px rgba(var(--current-theme-rgb), 0.15) !important;
    border-color: rgba(var(--current-theme-rgb), 0.3) !important;
    &::before { opacity: 1; }
  }
}

/* 4. 卡片头部排版 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 20px;
  border-bottom: 1px solid rgba(0, 0, 0, 0.04);

  .header-left {
    display: flex;
    align-items: center;
    gap: 10px;
    .site-tag {
      font-size: 16px;
      font-weight: 800;
      color: #1d1d1f;
      letter-spacing: -0.5px;
    }
    .version-tag {
      background: rgba(var(--current-theme-rgb), 0.1);
      color: var(--current-theme);
      padding: 2px 8px;
      border-radius: 6px;
      font-size: 11px;
      font-weight: bold;
    }
  }

  .header-right {
    display: flex;
    gap: 8px;
    .icon-btn {
      width: 32px; height: 32px;
      display: flex; align-items: center; justify-content: center;
      border-radius: 8px;
      background: rgba(0, 0, 0, 0.03);
      color: #666;
      cursor: pointer;
      transition: all 0.2s;
      &:hover {
        background: rgba(var(--current-theme-rgb), 0.1);
        color: var(--current-theme);
        transform: rotate(15deg);
      }
    }
  }
}

/* 5. 卡片内容区 */
.card-content {
  padding: 20px;
  flex: 1;
  .desc-line {
    color: #636e72;
    font-size: 13px;
    line-height: 1.6;
    margin-bottom: 20px;
    min-height: 40px;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }
}

/* 6. 链接/地址区块优化 */
.address-section {
  background: rgba(var(--current-theme-rgb), 0.04);
  padding: 12px;
  border-radius: 12px;
  border: 1px solid rgba(var(--current-theme-rgb), 0.05);

  .address-label {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 10px;
    span { font-size: 12px; font-weight: 600; color: #888; text-transform: uppercase; }

    .copy-btn-box {
      color: var(--current-theme);
      cursor: pointer;
      font-size: 14px;
      padding: 4px;
      &:hover { transform: scale(1.2); }
    }
  }

  .link-list {
    display: flex;
    flex-direction: column;
    gap: 6px;
    .link-item a {
      color: #2d3436;
      text-decoration: none;
      font-size: 13px;
      font-weight: 500;
      word-break: break-all;
      &:hover { color: var(--current-theme); text-decoration: underline; }
    }
  }
}

/* 7. 底部按钮组 */
.card-footer {
  padding: 16px 20px;
  display: flex;
  gap: 12px;
  background: rgba(0, 0, 0, 0.02);

  .footer-btn {
    flex: 1;
    border-radius: 10px;
    font-weight: 600;
    transition: all 0.3s;

    &.el-button--primary {
      background: var(--current-theme) !important;
      border: none;
      box-shadow: 0 4px 12px rgba(var(--current-theme-rgb), 0.2);
      &:hover { box-shadow: 0 6px 16px rgba(var(--current-theme-rgb), 0.4); }
    }

    &.el-button--default {
      background: #fff !important;
      border: 1px solid rgba(0, 0, 0, 0.1);
      color: #555;
      &:hover { color: var(--current-theme); border-color: var(--current-theme); }
    }
  }
}
</style>
