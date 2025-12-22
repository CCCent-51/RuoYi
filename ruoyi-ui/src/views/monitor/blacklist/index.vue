<template>
  <div class="blacklist-container">
    <div class="action-bar">
      <div class="bar-left">
        <el-button size="small" @click="handleRefresh" :loading="loading">刷新</el-button>
        <el-button type="primary" size="small" class="btn-blue" @click="handleAdd">新增</el-button>
        <el-button
          type="danger"
          size="small"
          class="btn-red-plain"
          :disabled="!selectedRows.length"
          @click="handleBatchDelete"
        >删除</el-button>

        <div class="search-item">
          <span class="label">类型</span>
          <el-select v-model="searchForm.type" size="small" placeholder="选择搜索" style="width: 120px" clearable>
            <el-option label="黑名单" value="black" />
          </el-select>
        </div>

        <div class="search-item">
          <span class="label">IP来源</span>
          <el-select v-model="searchForm.source" size="small" placeholder="选择搜索" style="width: 120px" clearable>
            <el-option label="手动添加" value="手动添加" />
            <el-option label="系统采集" value="系统采集" />
          </el-select>
        </div>
      </div>

      <div class="bar-center">
        <span class="warn-text">只针对前端源码的IP访问，对后台登录没有影响</span>
      </div>

      <div class="bar-right">
        <el-input
          v-model="searchForm.ipOrAdder"
          placeholder="IP地址、添加者"
          size="small"
          style="width: 180px"
          clearable
          @keyup.enter.native="handleSearch"
        />
        <el-button type="primary" size="small" class="btn-blue" @click="handleSearch">搜索</el-button>
      </div>
    </div>

    <div class="table-wrapper">
      <el-table
        v-loading="loading"
        :data="pagedData"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        class="custom-table"
      >
        <el-table-column type="selection" width="50" align="center" />

        <el-table-column label="IP地址" align="center" min-width="180">
          <template slot-scope="scope">
            <span class="ip-tag" title="点击复制" @click="copyText(scope.row.ipAddress)">
              {{ scope.row.ipAddress }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="类型" align="center" width="100">
          <template>
            <span class="tag-black">黑名单</span>
          </template>
        </el-table-column>

        <el-table-column label="IP来源" align="center" width="120">
          <template slot-scope="scope">
            <span class="tag-purple">{{ scope.row.ipSource }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="adder" label="添加者" align="center" width="120" />

        <el-table-column prop="description" label="描述" align="center" min-width="150" show-overflow-tooltip />

        <el-table-column label="创建时间" align="center" width="180">
          <template slot-scope="scope">
            <div class="time-cell">
              {{ scope.row.createTime }}
              <i class="el-icon-caret-bottom sort-icon"></i>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" class="btn-edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="text" class="btn-delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pagination.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredData.length"
        />
      </div>
    </div>

    <el-dialog
      :title="dialogMode === 'add' ? '新增黑名单' : '编辑黑名单'"
      :visible.sync="dialogVisible"
      width="450px"
      append-to-body
    >
      <el-form :model="form" label-width="80px" size="small">
        <el-form-item label="IP地址">
          <el-input v-model="form.ipAddress" placeholder="支持单个IP或网段"></el-input>
        </el-form-item>
        <el-form-item label="备注描述">
          <el-input v-model="form.description" type="textarea" rows="3" placeholder="拦截原因"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="dialogVisible = false">取消</el-button>
        <el-button size="small" type="primary" class="btn-blue" @click="submitForm">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'BlacklistManager',
  data() {
    return {
      loading: false,
      dialogVisible: false,
      dialogMode: 'add',
      searchForm: {
        type: 'black',
        source: '',
        ipOrAdder: ''
      },
      form: {
        id: null,
        ipAddress: '',
        description: ''
      },
      selectedRows: [],
      pagination: {
        currentPage: 1,
        pageSize: 20
      },
      // 模拟原始数据
      allTableData: [
        { id: 1, ipAddress: '153.171.136.86', ipSource: '手动添加', adder: 'admin', description: '恶意攻击IP', createTime: '2025-12-21 20:09:31' },
        { id: 2, ipAddress: '240b:10ea:a0:200:0:5f:5453:e4b2', ipSource: '系统采集', adder: 'system', description: '高频访问封禁', createTime: '2025-12-20 18:53:36' }
      ]
    };
  },
  computed: {
    // 搜索过滤逻辑
    filteredData() {
      return this.allTableData.filter(item => {
        const matchSource = !this.searchForm.source || item.ipSource === this.searchForm.source;
        const matchKeyword = !this.searchForm.ipOrAdder ||
          item.ipAddress.includes(this.searchForm.ipOrAdder) ||
          item.adder.includes(this.searchForm.ipOrAdder);
        return matchSource && matchKeyword;
      });
    },
    // 分页切片
    pagedData() {
      const start = (this.pagination.currentPage - 1) * this.pagination.pageSize;
      return this.filteredData.slice(start, start + this.pagination.pageSize);
    }
  },
  methods: {
    // 1. 刷新功能
    handleRefresh() {
      this.loading = true;
      setTimeout(() => {
        this.loading = false;
        this.$message.success('数据同步成功');
      }, 500);
    },
    // 2. 搜索功能
    handleSearch() {
      this.pagination.currentPage = 1;
      this.handleRefresh();
    },
    // 3. 复制功能
    async copyText(text) {
      try {
        await navigator.clipboard.writeText(text);
        this.$message.success('IP已复制到剪贴板');
      } catch (err) {
        this.$message.error('复制失败');
      }
    },
    // 4. 新增功能
    handleAdd() {
      this.dialogMode = 'add';
      this.form = { id: null, ipAddress: '', description: '' };
      this.dialogVisible = true;
    },
    // 5. 编辑功能
    handleEdit(row) {
      this.dialogMode = 'edit';
      this.form = { ...row };
      this.dialogVisible = true;
    },
    // 6. 表单提交
    submitForm() {
      if (!this.form.ipAddress) return this.$message.warning('请填写IP地址');
      this.dialogVisible = false;
      this.$message.success(this.dialogMode === 'add' ? '新增成功' : '修改成功');
      // 这里应当调用API，此处省略...
    },
    // 7. 单行删除
    handleDelete(row) {
      this.$confirm(`确认将 IP ${row.ipAddress} 移出黑名单吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.allTableData = this.allTableData.filter(item => item.id !== row.id);
        this.$message.success('已解除封禁');
      }).catch(() => {});
    },
    // 8. 批量删除
    handleBatchDelete() {
      const count = this.selectedRows.length;
      this.$confirm(`确认批量删除选中的 ${count} 条记录吗？`, '警告', {
        type: 'error'
      }).then(() => {
        const ids = this.selectedRows.map(r => r.id);
        this.allTableData = this.allTableData.filter(item => !ids.includes(item.id));
        this.$message.success('批量删除成功');
      });
    },
    // 多选回调
    handleSelectionChange(val) {
      this.selectedRows = val;
    },
    // 分页回调
    handleSizeChange(val) { this.pagination.pageSize = val; },
    handleCurrentChange(val) { this.pagination.currentPage = val; }
  }
};
</script>

<style lang="scss" scoped>
.blacklist-container {
  padding: 10px;
  background-color: #f8f9fa;
  min-height: calc(100vh - 50px);
}

/* 操作栏 */
.action-bar {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 12px 15px;
  border: 1px solid #ebeef5;
  border-bottom: none;
  gap: 15px;

  .bar-left { display: flex; align-items: center; gap: 8px; }
  .search-item {
    display: flex; align-items: center; gap: 8px;
    .label { font-size: 13px; color: #333; white-space: nowrap; }
  }
  .bar-center { flex: 1; text-align: center; .warn-text { color: #f39c12; font-size: 13px; font-weight: 500; } }
  .bar-right { display: flex; gap: 5px; }
}

/* 标签与按钮还原 */
.btn-blue { background-color: #3f6ad8; border-color: #3f6ad8; }
.btn-red-plain { background-color: #f8d7da; border-color: #f5c6cb; color: #721c24; }

.ip-tag {
  background-color: #3f6ad8; color: #fff;
  padding: 2px 10px; border-radius: 4px;
  font-size: 12px; cursor: pointer;
  &:hover { opacity: 0.9; }
}
.tag-black { background-color: #000; color: #fff; padding: 2px 10px; border-radius: 4px; font-size: 12px; }
.tag-purple { background-color: #d63384; color: #fff; padding: 2px 10px; border-radius: 4px; font-size: 12px; }

/* 表格内文字链接按钮 */
.btn-edit {
  color: #3f6ad8; background-color: #eef2ff;
  padding: 5px 12px; border-radius: 4px; font-size: 12px;
  &:hover { background-color: #dbeafe; }
}
.btn-delete {
  color: #d92550; background-color: #fff1f1;
  padding: 5px 12px; border-radius: 4px; font-size: 12px;
  margin-left: 5px;
  &:hover { background-color: #ffe4e4; }
}

.custom-table {
  ::v-deep th { background-color: #f8f9fa !important; color: #333; height: 45px; }
  ::v-deep .el-table__row { height: 50px; }
}

.time-cell { display: flex; align-items: center; justify-content: center; gap: 5px; color: #666; }
.sort-icon { color: #ccc; font-size: 14px; }

.pagination-container {
  padding: 15px; background: #fff;
  border: 1px solid #ebeef5;
  display: flex; justify-content: flex-end;
}
</style>
