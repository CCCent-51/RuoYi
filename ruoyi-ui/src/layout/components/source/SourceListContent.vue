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
.market-view-wrapper {
  background: #fff;
  padding: 20px;
}

.market-action-bar {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;

  .action-left {
    display: flex;
    gap: 12px;
  }

  .art-select, .art-input {
    width: 220px;
  }

  .query-btn {
    background-color: #3f6ad8;
    border-color: #3f6ad8;
  }
}

/* 表格内部样式增强 */
.market-art-table {
  border: 1px solid #ebeef5;

  ::v-deep th {
    background-color: #fafafa !important;
    color: #333;
    font-weight: 600;
  }
}

/* 绿色版本标签 */
.version-tag {
  background-color: #69c027;
  color: #fff;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-family: 'Courier New', monospace;
  font-weight: bold;
}

.url-link {
  color: #3f6ad8;
  text-decoration: none;
  &:hover {
    text-decoration: underline;
  }
}

/* 下载按钮 */
.download-btn {
  background-color: #3f6ad8;
  border-color: #3f6ad8;
  border-radius: 4px;

  &:hover {
    background-color: #3458b8;
    border-color: #3458b8;
  }
}

.market-footer {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
