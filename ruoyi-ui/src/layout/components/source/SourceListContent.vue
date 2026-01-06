<template>
  <div class="market-view-wrapper">
    <div class="market-action-bar">
      <div class="action-left">
        <el-select
          v-model="selectedCountries"
          multiple
          collapse-tags
          placeholder="通过国家筛选"
          class="art-select"
        >
          <el-option
            v-for="item in countryOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>

        <el-input
          v-model="searchQuery"
          placeholder="请输入关键字搜索描述..."
          class="art-input"
          clearable
        />
        <el-button type="primary" class="query-btn" @click="handleSearch">执行查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </div>

    <div class="viewport-container" v-loading="loading">
      <el-table
        :data="pagedData"
        style="width: 100%"
        height="calc(100vh - 280px)"
        class="market-art-table"
        stripe
      >
        <el-table-column
          label="源码名称"
          min-width="220"
        >
          <template slot-scope="scope">
            {{ scope.row.title }}
          </template>
        </el-table-column>

        <el-table-column
          label="官方地址"
          min-width="300"
        >
          <template slot-scope="scope">
            <a :href="scope.row.officialWebsite" target="_blank" class="url-link">
              {{ scope.row.officialWebsite }}
            </a>
          </template>
        </el-table-column>

        <el-table-column
          prop="description"
          label="技术描述"
          min-width="250"
          show-overflow-tooltip
        >
        </el-table-column>

        <el-table-column
          label="版本"
          width="120"
          align="center"
        >
          <template slot-scope="scope">
            <span class="version-tag">{{ scope.row.version }}</span>
          </template>
        </el-table-column>

        <el-table-column
          prop="updateTime"
          label="最后同步"
          width="180"
          align="center"
        >
        </el-table-column>

        <el-table-column
          label="操作"
          width="120"
          fixed="right"
          align="center"
        >
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              class="download-btn"
              @click="handleDownload(scope.row)"
            >
              <i class="el-icon-download"></i> 安装
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="market-footer">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[15, 30, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="filteredData.length"
      />
    </div>
  </div>
</template>

<script>
export default {
  name: 'SourceMarketTable',
  data() {
    return {
      loading: false,
      searchQuery: '',
      selectedCountries: [],
      currentPage: 1,
      pageSize: 15,
      countryOptions: [
        { label: '日本 Japan', value: 'Japan' },
        { label: '美国 USA', value: 'USA' },
        { label: '英国 UK', value: 'UK' }
      ],
      allData: [],
    };
  },
  computed: {
    // 搜索过滤
    filteredData() {
      return this.allData.filter(item => {
        const matchQuery = !this.searchQuery ||
          item.title.toLowerCase().includes(this.searchQuery.toLowerCase()) ||
          item.description.toLowerCase().includes(this.searchQuery.toLowerCase());
        const matchCountry = this.selectedCountries.length === 0 ||
          this.selectedCountries.includes(item.countryCode);
        return matchQuery && matchCountry;
      });
    },
    // 分页切片
    pagedData() {
      const start = (this.currentPage - 1) * this.pageSize;
      return this.filteredData.slice(start, start + this.pageSize);
    }
  },
  created() {
    this.generateMockData();
  },
  methods: {
    generateMockData() {
      const titles = ['亚马逊amazon', 'yodobashi', 'vpass支付', 'JCB引导版', 'visa官方库', 'aupay日本'];
      const countryList = ['Japan', 'USA', 'UK'];
      const data = [];
      for (let i = 1; i <= 100; i++) {
        data.push({
          id: i,
          title: titles[i % titles.length],
          officialWebsite: `https://www.${titles[i % titles.length]}.co.jp/portal`,
          description: `高性能源码资产 #${i}，支持全协议捕获，优化移动端显示`,
          version: 'v1.0.2',
          updateTime: '2025-12-22 10:20:00',
          countryCode: countryList[i%titles.length],
        });
      }
      this.allData = data;
    },
    handleSearch() {
      this.loading = true;
      this.currentPage = 1;
      setTimeout(() => { this.loading = false; }, 300);
    },
    handleReset() {
      this.searchQuery = '';
      this.selectedCountries = [];
      this.currentPage = 1;
    },
    handleSizeChange(val) { this.pageSize = val; },
    handleCurrentChange(val) { this.currentPage = val; },
    handleDownload(item) {
      this.$message.success(`正在安装: ${item.title}`);
    }
  }
};
</script>
<style lang="scss" scoped>
/* 1. 核心容器：强制占满 100% 宽度，去掉左右限制 */
.market-view-wrapper {
  background: transparent;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  box-sizing: border-box;
  overflow: hidden;
}

/* 2. 操作栏：采用 Flex 布局并拉伸 */
.market-action-bar {
  flex: none;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  padding: 16px 24px;
  border-radius: 12px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1px solid rgba(255, 255, 255, 0.4);

  .action-left {
    display: flex;
    flex: 1; // 让左侧搜索区可以自动拉伸
    gap: 15px;
    align-items: center;

    /* 适当增加输入框宽度，让其在大屏下不显得局促 */
    .art-select, .art-input {
      width: 280px;
      max-width: 25%; // 在小屏下自动适配
    }
  }
}

/* 3. 表格容器：锁定宽度 100% */
.viewport-container {
  flex: 1;
  width: 100%; // 强制占满
  min-height: 0;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(20px);
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.5);
  display: flex;
  flex-direction: column;
}

/* 4. 表格穿透优化：确保表格内容列自适应撑开 */
.market-art-table {
  background-color: transparent !important;
  width: 100% !important;

  ::v-deep .el-table__header-wrapper,
  ::v-deep .el-table__body-wrapper {
    width: 100% !important;
  }

  ::v-deep th {
    background: rgba(var(--current-theme-rgb), 0.03) !important;
    padding: 16px 0;
  }

  ::v-deep td {
    padding: 14px 0;
  }
}

/* 5. 页脚美化 */
.market-footer {
  flex: none;
  padding: 15px 24px;
  background: rgba(255, 255, 255, 0.3);
  display: flex;
  justify-content: flex-end;
}
</style>
