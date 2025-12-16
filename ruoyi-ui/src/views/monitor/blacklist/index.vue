<template>
  <div class="black-white-list-page">

    <div class="top-header-bar">
      <div class="tab-and-tip-container">
        <el-form :inline="true" :model="searchForm" size="small" class="demo-form-inline">
          <el-form-item label="IP 地址，添加者">
            <el-input v-model="searchForm.ipOrAdder" placeholder="IP 地址，添加者"></el-input>
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="searchForm.type" placeholder="选择类型" style="width: 120px;">
              <el-option label="黑名单" value="blacklist"></el-option>
              <el-option label="白名单" value="whitelist"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="IP 来源">
            <el-select v-model="searchForm.source" placeholder="选择来源" style="width: 120px;">
              <el-option label="手动添加" value="manual"></el-option>
              <el-option label="系统采集" value="system"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </el-form-item>
        </el-form>
        <span class="tip-text">只针对源站的IP禁用，对后台管理没有影响</span>
      </div>

      <div class="action-buttons">
        <el-button icon="el-icon-refresh" size="small" @click="handleRefresh">刷新</el-button>
        <el-button type="primary" icon="el-icon-plus" size="small" @click="handleAdd">新增</el-button>
        <el-button type="danger" icon="el-icon-delete" size="small" @click="handleDeleteSelected">删除</el-button>
      </div>
    </div>

    <div class="data-table-container">
      <el-table
        :data="tableData"
        style="width: 100%"
        border
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>

        <el-table-column prop="ipAddress" label="IP 地址" min-width="200">
          <template slot-scope="scope">
            <span class="ip-highlight">{{ scope.row.ipAddress }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="type" label="类型" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.type === '黑名单' ? 'danger' : 'success'" size="small">
              {{ scope.row.type }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="ipSource" label="IP 来源" width="120">
          <template slot-scope="scope">
            <el-tag type="info" size="small">{{ scope.row.ipSource }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="adder" label="添加者" width="100"></el-table-column>
        <el-table-column prop="description" label="描述" min-width="150"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>

        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="scope">
            <el-button @click="handleEdit(scope.row)" type="text" size="small">编辑</el-button>
            <el-button @click="handleDelete(scope.row)" type="text" size="small" style="color: #F56C6C;">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination-container">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.currentPage"
        :page-sizes="[20, 50, 100]"
        :page-size="pagination.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
      >
      </el-pagination>
    </div>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="500px">
      <el-form :model="form" ref="form" label-width="100px" size="small">
        <el-form-item label="IP 地址" prop="ipAddress">
          <el-input v-model="form.ipAddress" placeholder="支持单个IP或CIDR格式"></el-input>
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio label="黑名单">黑名单</el-radio>
            <el-radio label="白名单">白名单</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="form.description"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
            <el-button @click="dialogVisible = false">取 消</el-button>
            <el-button type="primary" @click="handleSubmit">确 定</el-button>
        </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'BlackWhiteList',
  data() {
    return {

      currentTab: 'blackWhite',

      // 搜索表单
      searchForm: {
        ipOrAdder: '',
        type: 'blacklist', // 默认选中黑名单
        source: ''
      },

      // 表格数据
      tableData: [
        {
          id: 1,
          ipAddress: '240b:10ea:a0:200:0:5f:5453:e4b2:fbfd',
          type: '黑名单',
          ipSource: '手动添加',
          adder: 'admin',
          description: '恶意爬虫IP',
          createTime: '2025-11-27 20:09:31'
        },
        {
          id: 2,
          ipAddress: '131.200.163.161',
          type: '黑名单',
          ipSource: '手动添加',
          adder: 'admin',
          description: '频繁访问',
          createTime: '2025-11-22 18:53:36'
        },
        {
          id: 3,
          ipAddress: '27.136.66.91',
          type: '白名单',
          ipSource: '手动添加',
          adder: 'admin',
          description: '运维人员IP',
          createTime: '2025-11-22 18:03:39'
        }
      ],
      selectedRows: [], // 存储选中的行

      // 分页信息
      pagination: {
        currentPage: 1,
        pageSize: 20,
        total: 3 // 模拟总条数
      },

      // 弹窗状态
      dialogVisible: false,
      dialogTitle: '新增黑白名单',
      form: {
        id: null,
        ipAddress: '',
        type: '黑名单', // 默认新增黑名单
        description: ''
      }
    };
  },
  methods: {
    handleRefresh() {
      this.$message.success('数据已刷新');
      // 实际：调用 API 重新加载表格数据
    },
    handleAdd() {
      this.dialogTitle = '新增黑白名单';
      this.form = {
        id: null,
        ipAddress: '',
        type: '黑名单',
        description: ''
      };
      this.dialogVisible = true;
    },
    handleDeleteSelected() {
      if (this.selectedRows.length === 0) {
        this.$message.warning('请先选择要删除的记录');
        return;
      }
      const ips = this.selectedRows.map(row => row.ipAddress).join(', ');
      this.$confirm(`确定删除选中的 ${this.selectedRows.length} 条记录吗? IP: ${ips}`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$message.success('删除成功！');
        // 实际：调用 API 删除，并更新 tableData
      }).catch(() => {});
    },

    // --- 筛选操作 ---
    handleSearch() {
      // console.log('搜索参数:', this.searchForm);
      this.pagination.currentPage = 1;
      // 实际：调用 API 重新加载数据
      this.$message.info('正在执行搜索...');
    },

    // --- 表格操作 ---
    handleSelectionChange(val) {
      this.selectedRows = val;
    },
    handleEdit(row) {
      this.dialogTitle = `编辑 ${row.ipAddress}`;
      this.form = Object.assign({}, row); // 浅拷贝数据到表单
      this.dialogVisible = true;
    },
    handleDelete(row) {
      this.$confirm(`确定删除 IP 地址为 ${row.ipAddress} 的记录吗?`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        this.$message.success(`记录 ${row.ipAddress} 删除成功!`);
        // 实际：调用 API 删除记录，并更新 tableData
      }).catch(() => {});
    },

    // --- 弹窗提交 ---
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          // console.log('提交的数据:', this.form);
          this.$message.success(`${this.form.id ? '更新' : '新增'}成功！`);
          this.dialogVisible = false;
          this.handleRefresh(); // 刷新列表
        } else {
          this.$message.error('请检查表单输入');
          return false;
        }
      });
    },

    // --- 分页操作 ---
    handleSizeChange(val) {
      this.pagination.pageSize = val;
      this.handleRefresh(); // 重新加载数据
    },
    handleCurrentChange(val) {
      this.pagination.currentPage = val;
      // 实际：调用 API 加载对应页数据
    }
  }
};
</script>

<style lang="scss" scoped>
.black-white-list-page {
  padding: 20px;
  background-color: #ffffff;
  min-height: calc(100vh - 40px); // 确保在没有菜单栏时有足够的背景
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

// 顶部 Tab 和操作区域
.top-header-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #EBEEF5;

  .tab-and-tip-container {
    display: flex;
    align-items: center;

    .el-tag {
      margin-right: 15px;
      cursor: pointer;
      border: 1px solid transparent;
      &.active-tab {
        border-color: #409EFF;
        background-color: #ecf5ff;
        color: #409EFF;
      }
    }

    .tip-text {
      font-size: 13px;
      color: #909399;
      margin-left: 20px;
      padding-left: 20px;
      border-left: 1px solid #EBEEF5;
    }
  }

  .action-buttons {
    .el-button {
      margin-left: 10px;
    }
  }
}

// 筛选区域
.search-filter-area {
  background-color: #f5f7fa;
  padding: 15px 20px 5px;
  margin-bottom: 20px;
  border-radius: 4px;

  .el-form-item {
    margin-bottom: 10px;
    margin-right: 20px;
  }
}

// 数据表格
.data-table-container {
  .ip-highlight {
    font-weight: bold;
    color: #303133;
  }
}

// 分页区域
.pagination-container {
  padding: 20px 0;
  text-align: right;
}
</style>
