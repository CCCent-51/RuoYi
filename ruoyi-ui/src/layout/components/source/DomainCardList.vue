<template>
  <div class="domain-cards-container">
    <!-- 空状态 -->
    <el-card
      v-if="domainList.length === 0"
      class="empty-card"
    >
      <div class="empty-state">
        <i class="el-icon-folder-opened"></i>
        <p>暂无源码下载</p>
      </div>
    </el-card>

    <!-- 电商卡片 -->
    <el-card
      v-else
      v-for="domain in domainList"
      :key="domain.id"
      shadow="hover"
      class="ecommerce-card"
    >
      <!-- 卡片头部：站点名称和版本号 -->
      <div class="card-header">
        <div class="site-title-section">
          <div
            class="site-title-wrapper"
            :style="{
              background: getTitleGradient(domain.title)
            }"
          >
            <span class="site-title">{{ domain.title }}</span>
          </div>
          <span class="site-version">{{ domain.version }}</span>
        </div>
        <div class="header-actions">
          <el-button
            type="text"
            icon="el-icon-setting"
            class="action-btn"
            @click="$emit('open-config', domain)"
          />
          <el-button
            type="text"
            icon="el-icon-delete"
            class="action-btn"
            @click="removeCode(domain.id)"
          />
        </div>
      </div>

      <!-- 功能描述 -->
      <div class="function-description">
        <p>{{ domain.remark }}</p>
      </div>

      <!-- 访问地址区域 -->
      <div class="access-address-section">
        <div class="section-title">
          <i class="el-icon-link"></i>
          <span>访问地址</span>
        </div>
        <div
          class="address-scroll-container"
          :class="{ 'has-scroll': shouldShowScroll(domain.frontendUrl) }"
        >
          <div class="address-list">
            <div
              v-for="(frontendUrl, index) in domain.frontendUrl"
              :key="index"
              class="address-item"
            >
              <el-tooltip effect="dark" :content="frontendUrl" placement="top">
                <a
                  :href="frontendUrl"
                  target="_blank"
                  class="address-link"
                  @click.prevent="visitLink(frontendUrl)"
                >
                  <i class="el-icon-link link-icon"></i>
                  <span class="link-text">{{ truncateUrl(frontendUrl) }}</span>
                </a>
              </el-tooltip>
              <i
                class="el-icon-document-copy copy-icon"
                @click="copyLink(frontendUrl)"
              ></i>
            </div>
          </div>
        </div>
      </div>

      <!-- 操作按钮区域 -->
      <div class="action-buttons">
        <el-button
          size="small"
          class="update-btn"
          @click="$emit('update-frontend', domain)"
        >
          <i class="el-icon-refresh"></i>
          更新
        </el-button>
        <el-button
          size="small"
          class="certificate-btn"
          @click="$emit('apply-certificate', domain)"
        >
          <i class="el-icon-document"></i>
          申请证书
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'DomainCardList',
  props: {
    currentPage: {
      type: Number,
      default: 1
    },
    pageSize: {
      type: Number,
      default: 12
    },
    domains: {
      type: Array,
      default: () => []
    }
  },
  data() {
    // 生成测试数据
    const generateTestData = () => {
      const data = [];
      const titles = ['电商平台', '社交应用', '新闻网站', '博客系统', '论坛社区', '教育平台', '金融应用', '医疗系统'];
      
      // 添加原始数据
      data.push(
        {
          id: 1,
          title: '亚马逊amazon',
          version: "v1.0.2",
          frontendEntry: 'ngxhgckt',
          frontendUrl: [
            'https://www.amazan-cojp.online/ngxhgckt',
            'https://amazuo-products.com/ngxhgckt',
            'https://www.amazan-jp-com.online/ngxhgckt',
            'https://www.amazan-ad-com.online/ngxhgckt',
            'https://www.amazan-jpwr-com.online/ngxhgckt',
            'https://www.amazan-jpsad-com.online/ngxhgckt',
            'https://www.amazan-sag-com.online/ngxhgckt',
            'https://www.amazan-htrh-com.online/ngxhgckt',
            'com.online/ngxhgckt'
          ],
          remark: "可钓账户/钓卡，钓账户需要在设置中开启登录同步",
        },
        {
          id: 2,
          title: '叮咚鸡',
          version: "v0.1.2",
          frontendUrl: [
            'https://amazuo-products.com/AKFDUK',
          ],
          remark: "叮咚鸡电商平台，支持多种支付方式，提供优质的商品和服务",
        }
      );
      
      // 生成测试数据，确保id不重复
      for (let i = 3; i <= 152; i++) {
        const title = `${titles[Math.floor(Math.random() * titles.length)]} ${i}`;
        data.push({
          id: i,
          title: title,
          version: `v${Math.floor(Math.random() * 10)}.${Math.floor(Math.random() * 10)}.${Math.floor(Math.random() * 10)}`,
          frontendUrl: [`https://example.com/${title.toLowerCase().replace(/\s+/g, '-')}`],
          remark: `${title}是一个功能完整的应用系统，支持多种业务场景和用户需求。`,
        });
      }
      
      return data;
    };
    
    return {
      allDomains: generateTestData(),
    };
  },
  computed: {
    domainList() {
      // 分页逻辑，添加边界检查确保安全
      const currentPage = Number(this.currentPage) || 1;
      const pageSize = Number(this.pageSize) || 100;
      const startIndex = Math.max(0, (currentPage - 1) * pageSize);
      const endIndex = startIndex + pageSize;
      const data = this.domains.length > 0 ? this.domains : this.allDomains;
      return data.slice(startIndex, endIndex);
    },
    total() {
      return this.domains.length > 0 ? this.domains.length : this.allDomains.length;
    }
  },
  watch: {
    // 监听总条数变化，向父组件发送事件
    total(newVal) {
      this.$emit('total-changed', newVal);
    }
  },
  mounted() {
    // 初始化时发送总条数
    this.$emit('total-changed', this.total);
  },
  methods: {
    /**
     * 生成渐变背景色
     */
    getTitleGradient(title) {
      // 计算字符串哈希值
      let hash = 0;
      for (let i = 0; i < title.length; i++) {
        hash = title.charCodeAt(i) + ((hash << 5) - hash);
      }

      // 使用哈希值生成起始颜色
      const hue1 = Math.abs(hash % 360);

      // 计算互补色（相隔120度的和谐颜色）
      const hue2 = (hue1 + 120) % 360;

      // 转换为HSL颜色
      const color1 = this.hslToHex(hue1, 60, 60);
      const color2 = this.hslToHex(hue2, 60, 60);

      return `linear-gradient(90deg, ${color1}, ${color2})`;
    },

    /**
     * HSL转HEX颜色
     */
    hslToHex(h, s, l) {
      h /= 360;
      s /= 100;
      l /= 100;

      let r, g, b;

      if (s === 0) {
        r = g = b = l;
      } else {
        const hue2rgb = (p, q, t) => {
          if (t < 0) t += 1;
          if (t > 1) t -= 1;
          if (t < 1/6) return p + (q - p) * 6 * t;
          if (t < 1/2) return q;
          if (t < 2/3) return p + (q - p) * (2/3 - t) * 6;
          return p;
        };

        const q = l < 0.5 ? l * (1 + s) : l + s - l * s;
        const p = 2 * l - q;

        r = hue2rgb(p, q, h + 1/3);
        g = hue2rgb(p, q, h);
        b = hue2rgb(p, q, h - 1/3);
      }

      const toHex = x => {
        const hex = Math.round(x * 255).toString(16);
        return hex.length === 1 ? '0' + hex : hex;
      };

      return `#${toHex(r)}${toHex(g)}${toHex(b)}`;
    },

    async copyLink(url) {
      try {
        await navigator.clipboard.writeText(url);
        this.$message.success('链接已复制到剪贴板！');
      } catch (err) {
        // 降级方案
        const textArea = document.createElement('textarea');
        textArea.value = url;
        document.body.appendChild(textArea);
        textArea.select();
        document.execCommand('copy');
        document.body.removeChild(textArea);
        this.$message.success('链接已复制！');
      }
    },

    removeCode(id) {
      this.$confirm('确定要删除这个项目吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.allDomains = this.allDomains.filter(item => item.id !== id);
        this.$message.success('删除成功！');
      }).catch(() => {
        // 用户取消操作
      });
    },

    visitLink(url) {
      window.open(url, '_blank');
    },

    truncateUrl(url) {
      if (url.length <= 40) return url;
      return url.substring(0, 20) + '...' + url.substring(url.length - 15);
    },

    /**
     * 判断是否应该显示滚动条
     * 当有多个链接时显示滚动条
     */
    shouldShowScroll(urls) {
      return urls && urls.length > 3;
    }
  },
};
</script>

<style scoped lang="scss">
/* 容器样式 */
.domain-cards-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
  padding: 20px;
  background-color: #f8f9fa;
  min-height: calc(100vh - 100px);
}

/* 电商卡片样式 */
.ecommerce-card {
  border-radius: 8px;
  border: 1px solid #e8e8e8;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  height: 100%;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
    border-color: #d9e7ff;
  }

  ::v-deep .el-card__body {
    padding: 0;
    display: flex;
    flex-direction: column;
    flex: 1;
  }
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-bottom: 1px solid #f0f0f0;
  min-height: 60px;

  .site-title-section {
    display: flex;
    align-items: center;
    gap: 10px;
    flex: 1;
    min-width: 0; /* 防止溢出 */

    .site-title-wrapper {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      padding: 8px 16px;
      border-radius: 4px;
      min-width: 0; /* 防止溢出 */
      box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
      height: 36px; /* 固定高度确保垂直居中 */

      .site-title {
        font-weight: 600;
        font-size: 16px;
        color: #333; /* 深色文字确保可读性 */
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        max-width: 200px; /* 防止标题过长 */
        line-height: 1.2; /* 确保单行文字垂直居中 */
      }
    }

    .site-version {
      font-size: 12px;
      color: #666;
      background: #f0f0f0;
      padding: 4px 8px;
      border-radius: 4px;
      font-family: 'Courier New', monospace;
      white-space: nowrap;
    }
  }

  .header-actions {
    display: flex;
    gap: 5px;
    flex-shrink: 0; /* 防止按钮被压缩 */

    .action-btn {

      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.3s ease;

      &:hover {
        background-color: #f5f5f5;
        transform: scale(1.1);
      }
    }
  }
}

/* 功能描述 */
.function-description {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  flex-shrink: 0; /* 固定高度 */

  p {
    margin: 0;
    color: #666;
    font-size: 13px;
    line-height: 1.6;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}

/* 访问地址区域 */
.access-address-section {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  flex: 1; /* 占据剩余空间 */
  min-height: 0; /* 关键：允许内容区域收缩 */
  display: flex;
  flex-direction: column;

  .section-title {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 8px;
    flex-shrink: 0; /* 固定标题高度 */

    i {
      color: #409EFF;
      font-size: 16px;
    }

    span {
      font-weight: 600;
      color: #333;
      font-size: 14px;
    }
  }

  .address-scroll-container {
    flex: 1;
    min-height: 0;
    overflow: hidden; /* 重要：确保滚动容器正确 */
    border: 1px solid #e8e8e8;
    border-radius: 4px;
    background: #f8fafc;

    /* 当有多个链接时显示滚动条 */
    &.has-scroll {
      max-height: 200px; /* 限制最大高度 */
      overflow-y: auto; /* 垂直滚动 */

      /* 自定义滚动条样式 */
      &::-webkit-scrollbar {
        width: 6px;
      }

      &::-webkit-scrollbar-track {
        background: #f1f1f1;
        border-radius: 3px;
      }

      &::-webkit-scrollbar-thumb {
        background: #c1c1c1;
        border-radius: 3px;

        &:hover {
          background: #a8a8a8;
        }
      }
    }
  }

  .address-list {
    padding: 8px;
  }

  .address-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 8px 12px;
    background: white;
    border-radius: 4px;
    border: 1px solid #e8e8e8;
    transition: all 0.3s ease;
    margin-bottom: 8px;

    &:last-child {
      margin-bottom: 0;
    }

    &:hover {
      background: #f0f7ff;
      border-color: #b3d8ff;
    }

    .address-link {
      display: flex;
      align-items: center;
      gap: 8px;
      flex: 1;
      text-decoration: none;
      color: #409EFF;
      font-size: 12px;
      font-family: 'Courier New', monospace;
      cursor: pointer;
      min-width: 0; /* 重要：允许文本溢出 */

      &:hover {
        color: #0066cc;
      }

      .link-icon {
        font-size: 12px;
        flex-shrink: 0;
      }

      .link-text {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        flex: 1;
      }
    }

    .copy-icon {
      color: #909399;
      cursor: pointer;
      padding: 4px;
      border-radius: 4px;
      transition: all 0.3s ease;
      flex-shrink: 0;
      margin-left: 8px;

      &:hover {
        color: #409EFF;
        background-color: #f0f7ff;
        transform: scale(1.1);
      }
    }
  }
}

/* 操作按钮区域 */
.action-buttons {
  padding: 12px 16px;
  display: flex;
  gap: 12px;
  flex-shrink: 0; /* 固定按钮区域高度 */

  .el-button {
    flex: 1;
    height: 36px;
    border-radius: 4px;
    font-weight: 500;
    transition: all 0.3s ease;

    i {
      margin-right: 6px;
    }
  }

  .update-btn {
    color: #666;
    border-color: #d9d9d9;
    background-color: #f5f5f5;

    &:hover {
      color: #333;
      border-color: #ccc;
      background-color: #e8e8e8;
      transform: translateY(-1px);
    }
  }

  .certificate-btn {
    color: #666;
    border-color: #d9d9d9;
    background-color: #f5f5f5;

    &:hover {
      color: #333;
      border-color: #ccc;
      background-color: #e8e8e8;
      transform: translateY(-1px);
    }
  }
}

/* 空状态样式 */
.empty-card {
  width: 100%;
  min-height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border: 2px dashed #d9e7ff;
  border-radius: 8px;

  .empty-state {
    text-align: center;

    i {
      font-size: 60px;
      color: #c0c4cc;
      margin-bottom: 20px;
    }

    p {
      color: #909399;
      font-size: 16px;
      margin: 0;
    }
  }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .domain-cards-container {
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  }

  .card-header .site-title-section .site-title-wrapper .site-title {
    max-width: 150px;
  }
}

@media (max-width: 768px) {
  .domain-cards-container {
    grid-template-columns: 1fr;
    padding: 10px;
  }

  .ecommerce-card {
    margin-bottom: 10px;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .action-buttons {
    flex-direction: column;
  }
}
</style>
