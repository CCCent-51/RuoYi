<template>
  <div class="market-view-wrapper">
    <div class="market-action-bar">
      <div class="action-left">
        <el-select
          v-model="selectedCategory"
          clearable
          placeholder="源码分类"
          class="art-select"
        >
          <el-option label="全部支付" value="payment" />
          <el-option label="社交引导" value="social" />
          <el-option label="电商平台" value="ecommerce" />
        </el-select>

        <el-input
          v-model="searchQuery"
          placeholder="搜索名称或描述..."
          class="art-input"
          clearable
        />
        <el-button type="primary" class="query-btn" @click="fetchMarketData">执行查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </div>

    <div class="viewport-container" v-loading="loading">
      <el-table
        :data="marketData"
        style="width: 100%"
        height="calc(100vh - 280px)"
        class="market-art-table"
        stripe
      >
        <el-table-column label="预览" width="120" align="center">
          <template slot-scope="scope">
            <el-image
              :src="scope.row.cover"
              class="table-preview-img"
              :preview-src-list="[scope.row.cover]"
              fit="cover"
            >
              <div slot="error" class="image-slot">
                <i class="el-icon-picture-outline"></i>
              </div>
            </el-image>
          </template>
        </el-table-column>

        <el-table-column label="源码名称" min-width="150">
          <template slot-scope="scope">
            <span style="font-weight: 700; color: #1e293b;">{{ scope.row.title }}</span>
          </template>
        </el-table-column>

        <el-table-column label="官方参考地址" min-width="220">
          <template slot-scope="scope">
            <a v-if="scope.row.officialWebsite" :href="scope.row.officialWebsite" target="_blank" class="url-link">
              {{ scope.row.officialWebsite }}
            </a>
            <span v-else>-</span>
          </template>
        </el-table-column>

        <el-table-column prop="description" label="技术描述" min-width="250" show-overflow-tooltip />

        <el-table-column label="版本" width="100" align="center">
          <template slot-scope="scope">
            <span class="version-tag-lite">{{ scope.row.currentVersion }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              class="download-btn"
              :loading="installingId === scope.row.id"
              @click="handleInstall(scope.row)"
            >
              <i class="el-icon-download" v-show="installingId !== scope.row.id"></i> 安装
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
        :page-sizes="[10, 30, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
      </el-pagination>
    </div>
  </div>
</template>

<script>
// 导入 API
import { installSource } from '@/api/system/source';
import { getMarketList } from '@/api/system/market';
import {fingerprintGenerator} from "@/utils/fingerprint";

export default {
  name: 'SourceMarketTable',
  data() {
    return {
      loading: false,
      installingId: null, // 记录正在安装的ID
      searchQuery: '',
      selectedCategory: '',
      currentPage: 1,
      pageSize: 10,
      total: 0,
      marketData: [],
    };
  },
  created() {
    this.fetchMarketData();
  },
  methods: {
    // 【对接后端】加载市场数据
    async fetchMarketData() {
      this.loading = true;
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          query: this.searchQuery,
          category: this.selectedCategory
        };
        const res = await getMarketList(params);
        if (res.code === 200) {
          this.marketData = res.data.records;
          this.total = res.data.total;
          this.currentPage = res.data.current;
        }
      } catch (err) {
        this.$message.error('加载市场列表失败');
      } finally {
        this.loading = false;
      }
    },

    // 【对接后端】执行安装动作
    async handleInstall(item) {
      try {
        await this.$confirm(`确定要安装 "${item.title}" 到您的资产列表吗?`, '安装确认', {
          confirmButtonText: '立即安装',
          cancelButtonText: '取消',
          type: 'info'
        });

        this.installingId = item.id;
        const hardwareHash = await fingerprintGenerator.generateStableFingerprint();
        const res = await installSource(item.id, hardwareHash);

        if (res.code === 200) {
          this.$message.success('安装成功！正在前往资产管理...');
          // 触发父组件事件，让 index.vue 切换 Tab 并刷新列表
          this.$emit('installed-success');
        }
      } catch (err) {
        if (err !== 'cancel') {
          this.$message.error('安装过程中出现错误');
        }
      } finally {
        this.installingId = null;
      }
    },

    handleReset() {
      this.searchQuery = '';
      this.selectedCategory = '';
      this.currentPage = 1;
      this.fetchMarketData();
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.fetchMarketData();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.fetchMarketData();
    }
  }
};
</script>

<style lang="scss" scoped>
/* 核心颜色变量 */
$primary-color: #3b82f6;

.table-preview-img {
  width: 80px;
  height: 50px;
  border-radius: 6px;
  cursor: zoom-in;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  background-color: #f1f5f9;
}

.url-link {
  color: $primary-color;
  text-decoration: none;
  font-size: 13px;
  &:hover { text-decoration: underline; }
}

.version-tag-lite {
  background: #f1f5f9;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 700;
  color: #475569;
}

.market-action-bar {
  background: white;
  padding: 16px 24px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
  border: 1px solid #e2e8f0;
  .action-left {
    display: flex;
    gap: 12px;
    align-items: center;
    .art-select { width: 180px; }
    .art-input { width: 320px; }
  }
}

.viewport-container {
  background: white;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  overflow: hidden;
}

.market-art-table {
  ::v-deep {
    .el-table__header th {
      background-color: #f8fafc;
      color: #64748b;
      font-weight: 800;
      font-size: 13px;
      padding: 12px 0;
    }
    .el-table__row td {
      padding: 12px 0;
    }
  }
}

.download-btn {
  border-radius: 8px;
  font-weight: 700;
  padding: 8px 16px;
  transition: all 0.2s;
  &:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
  }
}

.market-footer {
  padding: 20px 0;
  display: flex;
  justify-content: center;
}
</style>
