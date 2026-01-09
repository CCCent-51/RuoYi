<template>
  <div class="source-admin-wrapper">
    <!-- 操作栏 -->
    <div class="admin-action-bar">
      <div class="action-left">
        <el-button type="primary" icon="el-icon-plus" @click="handleCreate">
          新增源码
        </el-button>
        <el-button
          type="danger"
          icon="el-icon-delete"
          :disabled="selectedRows.length === 0"
          @click="handleBatchDelete"
        >
          批量删除
        </el-button>
      </div>

      <div class="action-right">
        <el-select
          v-model="searchParams.category"
          clearable
          placeholder="源码分类"
          class="search-select"
          @change="handleSearch"
        >
          <el-option label="全部" value="" />
          <el-option label="支付" value="payment" />
          <el-option label="社交引导" value="social" />
          <el-option label="电商平台" value="ecommerce" />
          <el-option label="其他" value="default" />
        </el-select>

        <el-input
          v-model="searchParams.title"
          placeholder="搜索源码名称"
          class="search-input"
          clearable
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <el-button slot="append" icon="el-icon-search" @click="handleSearch" />
        </el-input>

        <el-button @click="handleReset">重置</el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="admin-table-container">
      <el-table
        ref="dataTable"
        :data="tableData"
        style="width: 100%"
        height="calc(100vh - 280px)"
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" align="center" />

        <el-table-column label="ID" prop="id" width="80" align="center" />

        <el-table-column label="封面" width="120" align="center">
          <template slot-scope="scope">
            <el-image
              :src="scope.row.cover"
              class="table-cover-img"
              :preview-src-list="[scope.row.cover]"
              fit="cover"
            >
              <div slot="error" class="image-slot">
                <i class="el-icon-picture-outline"></i>
              </div>
            </el-image>
          </template>
        </el-table-column>

        <el-table-column label="源码信息" min-width="200">
          <template slot-scope="scope">
            <div class="source-info">
              <div class="source-title">{{ scope.row.title }}</div>
              <div class="source-category">
                <el-tag :type="getCategoryType(scope.row.category)" size="small">
                  {{ getCategoryName(scope.row.category) }}
                </el-tag>
              </div>
              <div class="source-desc" :title="scope.row.description">
                {{ scope.row.description }}
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="技术信息" min-width="180">
          <template slot-scope="scope">
            <div class="tech-info">
              <div class="tech-version">
                <span class="label">版本:</span>
                <el-tag type="info" size="mini">{{ scope.row.currentVersion }}</el-tag>
              </div>
              <div class="tech-path">
                <span class="label">路径:</span>
                <span class="path-text">{{ scope.row.basePath || '未配置' }}</span>
              </div>
              <div class="tech-status">
                <span class="label">状态:</span>
                <el-tag :type="getStatusType(scope.row.status)" size="mini">
                  {{ getStatusName(scope.row.status) }}
                </el-tag>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="官网地址" min-width="200">
          <template slot-scope="scope">
            <a
              v-if="scope.row.officialWebsite"
              :href="scope.row.officialWebsite"
              target="_blank"
              class="website-link"
            >
              <i class="el-icon-link"></i>
              {{ formatWebsite(scope.row.officialWebsite) }}
            </a>
            <span v-else class="no-website">-</span>
          </template>
        </el-table-column>

        <el-table-column label="创建时间" width="160" align="center">
          <template slot-scope="scope">
            <span class="create-time">{{ formatDate(scope.row.createTime) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              icon="el-icon-edit"
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              size="mini"
              icon="el-icon-delete"
              @click="handleDelete(scope.row.id)"
            >
              删除
            </el-button>
            <el-tooltip :content="scope.row.status === 1 ? '停用' : '启用'" placement="top">
              <el-button
                :type="scope.row.status === 1 ? 'warning' : 'success'"
                size="mini"
                :icon="scope.row.status === 1 ? 'el-icon-close' : 'el-icon-check'"
                @click="handleToggleStatus(scope.row)"
              >
                {{ scope.row.status === 1 ? '停用' : '启用' }}
              </el-button>
            </el-tooltip>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="admin-pagination">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.current"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pagination.size"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
      />
    </div>

    <!-- 新增/编辑对话框 -->
    <source-market-dialog
      :visible="dialogVisible"
      :data="currentItem"
      :mode="dialogMode"
      @close="handleDialogClose"
      @confirm="handleDialogConfirm"
    />
  </div>
</template>

<script>
import {
  getMarketList,
  createMarket,
  updateMarket,
  deleteMarket,
  batchDeleteMarket,
  toggleMarketStatus
} from '@/api/system/market';
import SourceMarketDialog from "@/layout/components/source/SourceMarketDialog.vue";

export default {
  name: 'SourceMarketAdmin',
  components: { SourceMarketDialog },
  data() {
    return {
      loading: false,
      tableData: [],
      selectedRows: [],
      searchParams: {
        title: '',
        category: ''
      },
      pagination: {
        current: 1,
        size: 20,
        total: 0
      },
      dialogVisible: false,
      dialogMode: 'create',
      currentItem: null
    };
  },
  created() {
    this.fetchData();
  },
  methods: {
    // 获取数据 [6,8](@ref)
    async fetchData() {
      this.loading = true;
      try {
        const params = {
          page: this.pagination.current,
          size: this.pagination.size,
          title: this.searchParams.title,
          category: this.searchParams.category
        };

        const res = await getMarketList(params);
        if (res.code === 200) {
          this.tableData = res.data.records || [];
          this.pagination.total = res.data.total || 0;
        } else {
          this.$message.error(res.msg || '获取数据失败');
        }
      } catch (error) {
        console.error('获取数据失败:', error);
        this.$message.error('网络错误，请稍后重试');
      } finally {
        this.loading = false;
      }
    },

    // 搜索
    handleSearch() {
      this.pagination.current = 1;
      this.fetchData();
    },

    // 重置
    handleReset() {
      this.searchParams = {
        title: '',
        category: ''
      };
      this.pagination.current = 1;
      this.fetchData();
    },

    // 新增
    handleCreate() {
      this.dialogMode = 'create';
      this.currentItem = null;
      this.dialogVisible = true;
    },

    // 编辑
    handleEdit(item) {
      this.dialogMode = 'edit';
      this.currentItem = { ...item };
      this.dialogVisible = true;
    },

    // 删除 [8](@ref)
    async handleDelete(id) {
      try {
        await this.$confirm('确定要删除这条源码记录吗？此操作不可撤销。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          confirmButtonClass: 'el-button--danger'
        });

        const res = await deleteMarket(id);
        if (res.code === 200) {
          this.$message.success('删除成功');
          this.fetchData();
          // 如果删除的是当前页最后一条数据，且不是第一页，则跳转到上一页
          if (this.tableData.length === 1 && this.pagination.current > 1) {
            this.pagination.current -= 1;
          }
        } else {
          this.$message.error(res.msg || '删除失败');
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error);
          this.$message.error('删除失败');
        }
      }
    },

    // 批量删除
    async handleBatchDelete() {
      if (this.selectedRows.length === 0) {
        this.$message.warning('请选择要删除的记录');
        return;
      }

      try {
        await this.$confirm(`确定要删除选中的 ${this.selectedRows.length} 条记录吗？此操作不可撤销。`, '批量删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          confirmButtonClass: 'el-button--danger'
        });

        const ids = this.selectedRows.map(item => item.id);
        const res = await batchDeleteMarket(ids);
        if (res.code === 200) {
          this.$message.success(`成功删除 ${this.selectedRows.length} 条记录`);
          this.selectedRows = [];
          this.fetchData();
        } else {
          this.$message.error(res.msg || '批量删除失败');
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除失败:', error);
          this.$message.error('批量删除失败');
        }
      }
    },

    // 切换状态
    async handleToggleStatus(item) {
      try {
        const action = item.status === 1 ? '停用' : '启用';
        await this.$confirm(`确定要${action} "${item.title}" 吗？`, `确认${action}`, {
          confirmButtonText: `确定${action}`,
          cancelButtonText: '取消',
          type: 'warning'
        });

        const res = await toggleMarketStatus(item.id);
        if (res.code === 200) {
          this.$message.success(`${action}成功`);
          this.fetchData();
        } else {
          this.$message.error(res.msg || `${action}失败`);
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('状态切换失败:', error);
          this.$message.error('操作失败');
        }
      }
    },

    // 对话框关闭
    handleDialogClose() {
      this.dialogVisible = false;
      this.currentItem = null;
    },

    // 对话框确认 [8](@ref)
    async handleDialogConfirm(data) {
      try {
        let res;
        if (this.dialogMode === 'create') {
          res = await createMarket(data);
        } else {
          res = await updateMarket(data.id, data);
        }

        if (res.code === 200) {
          this.$message.success(this.dialogMode === 'create' ? '新增成功' : '更新成功');
          this.dialogVisible = false;
          this.fetchData();
        } else {
          this.$message.error(res.msg || '操作失败');
        }
      } catch (error) {
        console.error('操作失败:', error);
        this.$message.error('网络错误，请稍后重试');
      }
    },

    // 选择变化
    handleSelectionChange(selection) {
      this.selectedRows = selection;
    },

    // 分页大小变化
    handleSizeChange(size) {
      this.pagination.size = size;
      this.pagination.current = 1;
      this.fetchData();
    },

    // 当前页变化
    handleCurrentChange(current) {
      this.pagination.current = current;
      this.fetchData();
    },

    // 工具方法
    getCategoryType(category) {
      const types = {
        'payment': 'success',
        'social': 'warning',
        'ecommerce': 'danger',
        'default': 'info'
      };
      return types[category] || 'info';
    },

    getCategoryName(category) {
      const names = {
        'payment': '支付',
        'social': '社交引导',
        'ecommerce': '电商平台',
        'default': '其他'
      };
      return names[category] || '其他';
    },

    getStatusType(status) {
      return status === 1 ? 'success' : 'info';
    },

    getStatusName(status) {
      return status === 1 ? '启用' : '停用';
    },

    formatDate(date) {
      if (!date) return '-';
      try {
        return new Date(date).toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        });
      } catch (e) {
        return '-';
      }
    },

    formatWebsite(url) {
      if (!url) return '';
      // 移除协议头，简化显示
      return url.replace(/^(https?:\/\/)?(www\.)?/, '');
    }
  }
};
</script>

<style lang="scss" scoped>
.source-admin-wrapper {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.admin-action-bar {
  background: white;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  border: 1px solid #e8e8e8;

  .action-left {
    display: flex;
    gap: 10px;
  }

  .action-right {
    display: flex;
    gap: 12px;
    align-items: center;

    .search-input {
      width: 280px;
    }

    .search-select {
      width: 130px;
    }
  }

  @media (max-width: 768px) {
    flex-direction: column;
    gap: 16px;

    .action-left, .action-right {
      width: 100%;
      justify-content: flex-start;
    }

    .search-input {
      width: 200px;
    }
  }
}

.admin-table-container {
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  border: 1px solid #e8e8e8;
}

.table-cover-img {
  width: 80px;
  height: 60px;
  border-radius: 6px;
  cursor: pointer;
  transition: transform 0.2s ease;

  &:hover {
    transform: scale(1.05);
  }
}

.source-info {
  .source-title {
    font-weight: 600;
    font-size: 14px;
    color: #303133;
    margin-bottom: 6px;
    line-height: 1.4;
  }

  .source-category {
    margin-bottom: 6px;
  }

  .source-desc {
    font-size: 12px;
    color: #909399;
    line-height: 1.5;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
  }
}

.tech-info {
  .tech-version, .tech-path, .tech-status {
    display: flex;
    align-items: center;
    margin-bottom: 6px;

    .label {
      font-size: 12px;
      color: #909399;
      margin-right: 6px;
      min-width: 32px;
    }
  }
}

.website-link {
  color: #409eff;
  text-decoration: none;
  font-size: 12px;
  display: flex;
  align-items: center;
  transition: color 0.2s ease;

  &:hover {
    color: #67c23a;
    text-decoration: underline;
  }

  i {
    margin-right: 4px;
    font-size: 14px;
  }
}

.no-website {
  color: #c0c4cc;
  font-style: italic;
  font-size: 12px;
}

.create-time {
  font-size: 12px;
  color: #909399;
  font-family: 'Monaco', 'Consolas', monospace;
}

.admin-pagination {
  padding: 20px;
  background: white;
  border-radius: 8px;
  margin-top: 20px;
  display: flex;
  justify-content: center;
  border: 1px solid #e8e8e8;
}

.image-slot {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f8f9fa;
  color: #dcdfe6;
  font-size: 24px;
  border-radius: 4px;
}

// 表格样式优化
::v-deep .el-table {
  .el-table__header th {
    background-color: #f8f9fa;
    color: #606266;
    font-weight: 600;
  }

  .el-table__row:hover td {
    background-color: #f5f7fa;
  }
}

// 加载状态优化
::v-deep .el-loading-mask {
  background-color: rgba(255, 255, 255, 0.9);
}
</style>
