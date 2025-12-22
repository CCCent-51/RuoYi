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

<style scoped lang="scss">
.domain-cards-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  padding: 16px;
  background-color: #fff;
}

.ecommerce-card {
  border: 1px solid #f0f0f0;
  border-radius: 8px;
  height: 280px;
  display: flex;
  flex-direction: column;
  &:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.05); }

  ::v-deep .el-card__body {
    padding: 16px;
    height: 100%;
    display: flex;
    flex-direction: column;
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  .header-left {
    display: flex;
    gap: 8px;
    .site-tag { background: #3f6ad8; color: #fff; padding: 4px 10px; border-radius: 4px; font-size: 13px; }
    .version-tag { background: #69c027; color: #fff; padding: 4px 8px; border-radius: 4px; font-size: 12px; }
  }
  .header-right {
    display: flex;
    gap: 12px;
    color: #999;
    .icon-btn { cursor: pointer; font-size: 18px; &:hover { color: #3f6ad8; } }
  }
}

.card-content {
  flex: 1;
  .desc-line { color: #666; font-size: 14px; margin-bottom: 20px; }
}

.address-section {
  border-top: 1px solid #f5f5f5;
  padding-top: 12px;
  .address-label {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #333;
    font-size: 13px;
    margin-bottom: 8px;
    .copy-btn-box {
      border: 1px solid #e0e0e0;
      border-radius: 4px;
      padding: 2px 6px;
      cursor: pointer;
      color: #666;
      background: #fafafa;
      &:hover { background: #f0f0f0; color: #3f6ad8; }
    }
  }
  .link-item a { color: #3f6ad8; text-decoration: none; font-size: 13px; }
}

.card-footer {
  display: flex;
  justify-content: space-between;
  margin-top: auto;
  .footer-btn {
    border-radius: 20px;
    padding: 8px 20px;
    &.primary-lite { margin-left: auto; }
  }
}

/* 弹窗特有样式 */
.dialog-content {
  padding: 10px 0;
  .dialog-url-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 0;
    border-bottom: 1px solid #f5f5f5;
    &:last-child { border-bottom: none; }

    .dialog-link {
      color: #3f6ad8;
      text-decoration: none;
      word-break: break-all;
      flex: 1;
      margin-right: 15px;
    }

    .dialog-copy-icon {
      color: #999;
      cursor: pointer;
      &:hover { color: #3f6ad8; }
    }
  }
}
</style>
