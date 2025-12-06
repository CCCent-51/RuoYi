<template>
  <div class="data-center-page">

    <div class="search-panel">
      <el-form :inline="true" :model="searchForm" class="demo-form-inline">

        <el-form-item label="域名:">
          <el-input v-model="searchForm.domain" placeholder="请输入域名"></el-input>
        </el-form-item>

        <el-form-item label="卡头过滤:">
          <el-input v-model="searchForm.cardFilter" placeholder="请输入卡头"></el-input>
        </el-form-item>

        <el-form-item label="包含空卡:">
          <el-select v-model="searchForm.emptyCard" placeholder="请选择">
            <el-option label="0000.00" value="0"></el-option>
            <el-option label="非空卡" value="1"></el-option>
            <el-option label="全部" value="-1"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="数据详情:">
          <el-input v-model="searchForm.dataDetail" placeholder="请输入数据详情"></el-input>
        </el-form-item>

        <el-form-item label="开始时间:">
          <el-date-picker
            v-model="searchForm.startTime"
            type="datetime"
            placeholder="选择开始时间">
          </el-date-picker>
        </el-form-item>

        <el-form-item label="结束时间:">
          <el-date-picker
            v-model="searchForm.endTime"
            type="datetime"
            placeholder="选择结束时间">
          </el-date-picker>
        </el-form-item>

        <el-form-item class="filter-options">
          <el-checkbox v-model="searchForm.onlyShowCard">仅显示卡数据</el-checkbox>
          <el-switch v-model="searchForm.onlyShowVerify" active-text="仅验证码"></el-switch>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>

      <div class="action-buttons">
        <el-button type="info" icon="el-icon-download" @click="handleExport">导出</el-button>
        <el-button type="danger" icon="el-icon-delete" @click="handleDeleteAll">清空</el-button>
        <el-button type="warning" @click="handleBatchBlock">拉黑</el-button>
        <el-button type="success" @click="handleBatchTransfer">跳转</el-button>
      </div>
    </div>

    <div class="data-table-wrapper">
      <el-table
        :data="tableData"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        class="data-center-table"
        border
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="编号" width="80"></el-table-column>
        <el-table-column prop="domain" label="域名" width="180"></el-table-column>
        <el-table-column prop="ip" label="IP" width="150">
          <template slot-scope="scope">
            <span class="ip-highlight" @click="handleDetail(scope.row, '地址')">{{ scope.row.ip }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="ua" label="UA" min-width="250">
          <template slot-scope="scope">
            <el-tooltip :content="scope.row.ua" placement="top">
              <span class="ua-text">{{ scope.row.ua }}</span>
            </el-tooltip>
          </template>
        </el-table-column>

        <el-table-column label="数据详情" width="160" align="center">
          <template slot-scope="scope">
            <el-button type="text" size="mini" @click="handleViewCard(scope.row)">查**看更多**</el-button>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="150" align="center">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="handleComment(scope.row)">批注</el-button>
            <el-button type="text" size="small" style="color: #F56C6C;" @click="handleSingleDelete(scope.row)">删除</el-button>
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
          :total="pagination.total"
        >
        </el-pagination>
      </div>
    </div>

    <el-drawer
      title="预览"
      :visible.sync="drawerVisible"
      direction="rtl"
      size="450px"
      :with-header="true"
    >
      <div class="drawer-content" v-if="currentDetail">
        <p>---</p>

        <div class="detail-block">
          <p><span class="label">编号:</span> {{ currentDetail.id }}</p>
          <p><span class="label">域名:</span> {{ currentDetail.domain }}</p>
          <p><span class="label">IP:</span> {{ currentDetail.ip }}</p>
          <p><span class="label">UA:</span> {{ currentDetail.ua }}</p>
        </div>

        <el-card class="device-card" shadow="never">
          <h4>设备详情</h4>
          <pre>{{ JSON.stringify(currentDetail.deviceInfo, null, 2) }}</pre>
        </el-card>

        <div class="card-section">
          <h4 class="card-title">数据详情</h4>
          <div class="card-tabs">
            <el-button size="mini" :type="cardTab === '卡面' ? 'primary' : ''" @click="cardTab = '卡面'">看卡面</el-button>
            <el-button size="mini" :type="cardTab === '历史' ? 'primary' : ''" @click="cardTab = '历史'">查看卡史</el-button>
            <el-button size="mini" :type="cardTab === '更多' ? 'primary' : ''" @click="cardTab = '更多'">更多</el-button>
          </div>

          <div class="card-display" v-if="cardTab === '卡面'">
            <div class="visa-card-mock">
              <div class="card-header">VISA</div>
              <div class="card-number">
                {{ currentDetail.cardInfo.number || '4980 2056 1202 3156' }}
              </div>
              <div class="card-footer">
                <div class="footer-item">
                  <span class="small-label">CARD HOLDER</span>
                  <span class="large-value">{{ currentDetail.cardInfo.holder || 'jhbddgashj' }}</span>
                </div>
                <div class="footer-item">
                  <span class="small-label">CVV</span>
                  <span class="large-value">{{ currentDetail.cardInfo.cvv || '000' }}</span>
                </div>
                <div class="footer-item">
                  <span class="small-label">EXPIRES</span>
                  <span class="large-value">{{ currentDetail.cardInfo.expires || '02/36' }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

      </div>
    </el-drawer>

  </div>
</template>

<script>
export default {
  name: 'DataCenter',
  data() {
    return {
      // --- 新增状态 ---
      drawerVisible: false, // 控制右侧抽屉的显示/隐藏
      currentDetail: null,  // 存储当前要显示的详情数据
      cardTab: '卡面',      // 抽屉内卡面详情的 Tab 切换
      // --- 新增状态 End ---

      // 搜索表单数据
      searchForm: {
        domain: '',
        cardFilter: '',
        emptyCard: '0',
        dataDetail: '',
        startTime: null,
        endTime: null,
        onlyShowCard: false,
        onlyShowVerify: false
      },

      // 表格数据
      tableData: [
        {
          id: 1,
          domain: 'amozanjp.online',
          ip: '126.141.224.74',
          ua: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36',
          // 模拟完整的详情数据，包括设备信息和卡面信息
          deviceInfo: {
            "os": "pc",
            "type": "windows",
            "resolution": "2560x1333"
          },
          cardInfo: {
            number: '4980 2056 1202 3156',
            holder: 'jhbddgashj',
            cvv: '000',
            expires: '02/36'
          }
        },
        // ... 更多模拟数据
      ],

      multipleSelection: [],

      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 10
      }
    };
  },
  methods: {
    // --- 新增/修改的方法 ---

    // 点击 "查看更多" 按钮，显示右侧抽屉
    handleViewCard(row) {
      // 实际场景中，这里可能需要调用 API 加载该行的完整详情数据
      // 假设 row 中已包含所有详情数据
      this.currentDetail = row;
      this.drawerVisible = true;
      this.cardTab = '卡面'; // 默认显示卡面
    },

    // 处理 IP 地址点击或 "在地扯"
    handleDetail(row, type) {
      if (type === '地址') {
        this.$alert(`IP ${row.ip} 详情：[日本某地址信息]`, '地理位置详情', {
          confirmButtonText: '确定'
        });
      }
      // 如果点击的是 IP 地址，同样触发抽屉
      if (type === '卡面' || type === '更多') {
        this.handleViewCard(row);
      }
    },

    // --- 其他方法保持不变 ---
    handleSearch() {
      console.log('执行查询', this.searchForm);
    },
    handleExport() {
      this.$message.success('数据开始导出...');
    },
    handleDeleteAll() {
      this.$confirm('此操作将清空所有数据，是否继续?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        this.$message.success('所有数据已清空!');
        this.tableData = [];
        this.pagination.total = 0;
      }).catch(() => {});
    },
    handleBatchBlock() {
      if (this.multipleSelection.length === 0) {
        this.$message.warning('请先选择要拉黑的数据!');
        return;
      }
      this.$message.warning(`已对选中的 ${this.multipleSelection.length} 条数据执行批量拉黑操作。`);
    },
    handleBatchTransfer() {
      if (this.multipleSelection.length === 0) {
        this.$message.warning('请先选择要跳转的数据!');
        return;
      }
      this.$message.success(`已对选中的 ${this.multipleSelection.length} 条数据执行批量跳转操作。`);
    },
    handleSelectionChange(val) {
      this.multipleSelection = val;
    },
    handleComment(row) {
      this.$prompt('请输入对该数据的批注:', '批注', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
      }).then(({ value }) => {
        this.$message.success(`已为编号 ${row.id} 添加批注: ${value}`);
      }).catch(() => {});
    },
    handleSingleDelete(row) {
      this.$confirm(`确定删除编号 ${row.id} 的记录吗?`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }).then(() => {
        this.$message.success(`记录 ${row.id} 删除成功!`);
        this.tableData = this.tableData.filter(item => item.id !== row.id);
        this.pagination.total--;
      }).catch(() => {});
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val;
    },
    handleCurrentChange(val) {
      this.pagination.currentPage = val;
    }
  }
};
</script>

<style scoped lang="scss">
.data-center-page {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 80px);

  /* 搜索和过滤栏样式 (保持不变) */
  .search-panel {
    background: #fff;
    padding: 15px;
    margin-bottom: 20px;
    border-radius: 4px;
    display: flex;
    flex-wrap: wrap;
    .el-form-item {
      margin-bottom: 10px;
      margin-right: 15px;
    }
    .filter-options {
      .el-checkbox, .el-switch {
        margin-right: 15px;
      }
    }
    .action-buttons {
      margin-left: auto;
      display: flex;
      align-items: center;
      height: 40px;
    }
  }

  /* 数据表格样式 */
  .data-table-wrapper {
    background: #fff;
    padding: 15px;
    border-radius: 4px;

    .data-center-table {
      .ua-text {
        display: block;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
        max-width: 100%;
      }
      .ip-highlight {
        color: #409EFF;
        font-weight: bold;
        cursor: pointer;
      }
    }
  }
  .pagination-container {
    padding: 15px 0;
    text-align: right;
  }
}

/* 右侧抽屉样式 */
.drawer-content {
  padding: 0 20px 20px 20px;
  overflow-y: auto;

  .detail-block {
    padding: 10px 0;
    border-bottom: 1px solid #EBEEF5;
    p {
      margin: 5px 0;
      line-height: 1.5;
    }
    .label {
      font-weight: bold;
      color: #303133;
      margin-right: 10px;
    }
  }

  .device-card {
    margin-top: 20px;
    pre {
      background: #f5f7fa;
      padding: 10px;
      border-radius: 4px;
      overflow-x: auto;
      white-space: pre-wrap;
      word-wrap: break-word;
      font-size: 12px;
      color: #606266;
    }
  }

  .card-section {
    margin-top: 20px;

    .card-title {
      border-bottom: 1px solid #EBEEF5;
      padding-bottom: 10px;
      margin-bottom: 10px;
    }

    .card-tabs {
      margin-bottom: 20px;
    }

    /* 模拟图片中的 VISA 卡片样式 */
    .visa-card-mock {
      background: linear-gradient(135deg, #384252, #1f2731);
      color: white;
      padding: 20px;
      border-radius: 15px;
      box-shadow: 0 10px 20px rgba(0, 0, 0, 0.3);
      font-family: monospace;

      .card-header {
        text-align: right;
        font-size: 24px;
        font-weight: bold;
        margin-bottom: 30px;
      }
      .card-number {
        font-size: 20px;
        letter-spacing: 3px;
        margin-bottom: 20px;
      }
      .card-footer {
        display: flex;
        justify-content: space-between;
        font-size: 10px;

        .footer-item {
          display: flex;
          flex-direction: column;

          .small-label {
            text-transform: uppercase;
            opacity: 0.7;
            margin-bottom: 3px;
          }
          .large-value {
            font-size: 14px;
            font-weight: bold;
          }
        }
      }
    }
  }
}
</style>
