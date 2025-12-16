<template>
  <div class="domain-cards-container">
    <el-card
      v-if="domainList.length === 0"
      class="empty-card"
    >
      <div class="empty-state">
        <i class="el-icon-folder-opened"></i>
        <p>暂无域名配置</p>
        <el-button type="primary" @click="$emit('add-domain')">
          添加第一个域名
        </el-button>
      </div>
    </el-card>
    <el-card
      v-else
      v-for="domain in domainList"
      :key="domain.id"
      shadow="hover"
      class="box-card"
    >
      <!-- 卡片内容保持不变 -->
      <div slot="header" class="clearfix">
        <span>{{ domain.title }}</span>
        <el-button style="float: right; padding: 3px 0" type="text">操作按钮</el-button>
      </div>
      <p class="official-site">官网: {{ domain.officialWebsite }}</p>
      <div class="site-link-container">
        <span>前台地址:</span>
        <div class="link-wrapper">
          <span class="link-text">{{ domain.frontendUrl }}</span>
          <i class="el-icon-document-copy link-copy" @click="copyLink(domain.frontendUrl)"></i>
        </div>
      </div>
      <el-button size="small" @click="$emit('open-config', domain)">配置</el-button>
      <el-button size="small">更新前台</el-button>
      <el-button size="small" type="danger" plain>删除</el-button>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'DomainCardList',
  data() {
    return {
      domainList: [
        {
          id: 1,
          title: '叮咚鸡',
          officialWebsite: '链接',
          frontendUrl: 'https://amazuo-products.com/AKFDUK',
        },
        {
          id: 2,
          title: '哈哈嗨',
          officialWebsite: '链接',
          frontendUrl: 'https://amazuo-products.com/AKFDUK',
        },
      ],
    };
  },
  methods: {
    async copyLink(url) {
      try {
        await navigator.clipboard.writeText(url);
        this.$message.success('前台地址已复制到剪贴板！');
      } catch (err) {
        // 降级方案
        const textArea = document.createElement('textarea');
        textArea.value = url;
        document.body.appendChild(textArea);
        textArea.select();
        document.execCommand('copy');
        document.body.removeChild(textArea);
        this.$message.success('前台地址已复制！');
      }
    },
  },
};
</script>

<style scoped>
/* 🌟🌟 新增：卡片容器使用Flex布局 */
.domain-cards-container {
  display: flex;
  flex-wrap: wrap; /* 允许换行 */
  gap: 20px; /* 卡片间距 */
  padding: 20px;
}

.box-card {
  width: 300px; /* 固定宽度，可以根据需要调整 */
  min-width: 280px; /* 最小宽度 */
  flex: 0 0 auto; /* 不伸缩，不收缩，自动基础大小 */
  transition: all 0.3s ease;
}

.box-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15) !important;
}

.clearfix:before,
.clearfix:after {
  display: table;
  content: "";
}
.clearfix:after {
  clear: both
}

/* 链接样式优化 */
.site-link-container {
  margin: 15px 0;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
}

.link-wrapper {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 5px;
}

.link-text {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  margin-right: 8px;
}

.link-copy {
  color: #409eff;
  cursor: pointer;
  font-size: 14px;
  transition: color 0.3s;
}

.link-copy:hover {
  color: #67c23a;
}

.official-site {
  margin: 10px 0;
  color: #909399;
  font-size: 13px;
}

/* 响应式设计 */
/* 超大屏幕：4列 */
@media (min-width: 1200px) {
  .domain-cards-container {
    grid-template-columns: repeat(4, 1fr);
  }
}

/* 大屏幕：3列 */
@media (min-width: 992px) and (max-width: 1199px) {
  .domain-cards-container {
    grid-template-columns: repeat(3, 1fr);
  }
}

/* 中等屏幕：2列 */
@media (min-width: 768px) and (max-width: 991px) {
  .domain-cards-container {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* 小屏幕：1列 */
@media (max-width: 767px) {
  .domain-cards-container {
    grid-template-columns: 1fr;
  }
}
.empty-card {
  width: 100%;
  text-align: center;
  padding: 40px;
}

.empty-state {
  color: #909399;
}

.empty-state i {
  font-size: 48px;
  margin-bottom: 16px;
}

.empty-state p {
  margin: 16px 0;
}
</style>
