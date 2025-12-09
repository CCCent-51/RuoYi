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

        <el-table-column label="数据详情" width="200" align="left">
          <template slot-scope="scope">
            <DataDetailInfo
              :infoData="scope.row.dataDetails"
              :rowData="scope.row"
              @view-detail="handleOpenDetailDrawer"
            />
          </template>
        </el-table-column>

        <el-table-column label="操作" width="150" align="center">
          <template slot-scope="scope">
            <el-button icon="el-icon-view" type="text" size="mini" @click="handleViewCard(scope.row)"/>
            <el-button icon="el-icon-delete" type="text" size="small" style="color: #F56C6C;" @click="handleSingleDelete(scope.row)"/>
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

    <DetailDrawer
      :visible.sync="drawerVisible"
      :detailData="currentDetail"
    />

  </div>
</template>

<script>
// 🌟 导入单独的 Vue 文件，替换了之前的本地模板定义
import DataDetailInfo from '@/layout/components/dialog/DataDetailInfo.vue';
import DetailDrawer from '@/layout/components/dialog/DetailDrawer.vue';

export default {
  name: 'DataCenter',
  components: {
    DataDetailInfo,
    DetailDrawer
  },
  data() {
    return {
      drawerVisible: false,
      currentDetail: null,  // 存储当前要显示的详情数据

      // 搜索表单数据 (模拟)
      searchForm: {
        domain: '', cardFilter: '', emptyCard: '0', dataDetail: '',
        startTime: null, endTime: null, onlyShowCard: false, onlyShowVerify: false
      },

      // 🌟 表格数据：模拟后端 Redis 查询结果的复杂结构
      tableData: [
        {
          id: 1,
          domain: 'amozanjp.online',
          ip: '126.141.224.74',
          ua: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36',
          deviceInfo: {
            "os": "pc", "type": "windows", "resolution": "2560x1333",
            "full_details": "{\"os\":\"pc\", \"是否为PC\":\"true\", \"平台\":\"win32\", \"类型\":\"chrome\", \"是否为iOS\":\"false\", \"宽度\":\"2560\", \"高度\":\"1323\", \"是否为迷你\":\"false\", \"前缀\":\"webkit\", \"屏幕尺寸\":\"full\", \"版本\":\"537.36\", \"是否为移动设备\":\"false\", \"是否为安卓\":\"false\"}"
          },
          dataDetails: {
            step1: {
              count: 2,
              status: 'history',
              data: { username: 'user_A', contact: '12345678' }
            },
            step2: {
              count: 1,
              status: 'online', // 当前用户正在该页
              data: { password: 'password_123' }
            },
            step3: {
              count: 3,
              status: 'history',
              data: {
                username: 'jhbddgashj',
                card_number: '4980205612023156',
                cvv: '000',
                expires: '02/36'
              }
            },
            card_history: {
              count: 1,
              status: 'history',
              data: { old_card: '5500...0000', time: '2025-12-01' }
            }
          }
        },
        {
          id: 2,
          domain: 'bankofamerica.com',
          ip: '203.0.113.45',
          ua: 'Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1',
          deviceInfo: {
            "os": "ios", "type": "mobile", "resolution": "393x852",
            "full_details": "{\"os\":\"ios\", \"类型\":\"iphone\", \"屏幕尺寸\":\"small\"}"
          },
          dataDetails: {
            step1: { count: 1, status: 'history', data: { email: 'test@example.com' } },
            step2: { count: 0, status: 'history', data: {} },
            step3: { count: 0, status: 'history', data: {} },
            card_history: { count: 0, status: 'history', data: {} }
          }
        }
      ],

      multipleSelection: [],
      pagination: { currentPage: 1, pageSize: 10, total: 2 }
    };
  },
  methods: {
    /**
     * 处理 DataDetailInfo 组件发出的查看详情事件
     * @param {Object} payload - { pageKey, detail, rowData }
     */
    handleOpenDetailDrawer(payload) {
      this.currentDetail = payload;
      this.drawerVisible = true;
    },

    /**
     * 处理操作列中的“查看”按钮点击事件（保持原功能）
     */
    handleViewCard(row) {
      // 默认显示第一个有数据的详情，或弹出提示
      const firstKey = Object.keys(row.dataDetails).find(key => row.dataDetails[key].count > 0);
      if (firstKey) {
        this.handleOpenDetailDrawer({
          pageKey: firstKey,
          detail: row.dataDetails[firstKey],
          rowData: row
        });
      } else {
        this.$message.info('该记录无有效数据详情可查看。');
      }
    },

    // 处理 IP 地址点击或 "在地扯"
    handleDetail(row, type) {
      if (type === '地址') {
        this.$alert(`IP ${row.ip} 详情：[地理位置信息]`, '地理位置详情', {
          confirmButtonText: '确定'
        });
      }
    },

    // --- 其他方法保持不变 ---
    handleSearch() { console.log('执行查询', this.searchForm); },
    handleExport() { this.$message.success('数据开始导出...'); },
    handleDeleteAll() {
      this.$confirm('此操作将清空所有数据，是否继续?', '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'error' }).then(() => {
        this.$message.success('所有数据已清空!');
        this.tableData = [];
        this.pagination.total = 0;
      }).catch(() => {});
    },
    handleBatchBlock() {
      if (this.multipleSelection.length === 0) { this.$message.warning('请先选择要拉黑的数据!'); return; }
      this.$message.warning(`已对选中的 ${this.multipleSelection.length} 条数据执行批量拉黑操作。`);
    },
    handleBatchTransfer() {
      if (this.multipleSelection.length === 0) { this.$message.warning('请先选择要跳转的数据!'); return; }
      this.$message.success(`已对选中的 ${this.multipleSelection.length} 条数据执行批量跳转操作。`);
    },
    handleSelectionChange(val) { this.multipleSelection = val; },
    handleSingleDelete(row) {
      this.$confirm(`确定删除编号 ${row.id} 的记录吗?`, '警告', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'error' }).then(() => {
        this.$message.success(`记录 ${row.id} 删除成功!`);
        this.tableData = this.tableData.filter(item => item.id !== row.id);
        this.pagination.total--;
      }).catch(() => {});
    },
    handleSizeChange(val) { this.pagination.pageSize = val; },
    handleCurrentChange(val) { this.pagination.currentPage = val; }
  }
};
</script>

<style scoped lang="scss">
/* 此处的样式是 index.vue 自身的样式，不包含 DataDetailInfo 和 DetailDrawer 的样式 */

.data-center-page {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 80px);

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
</style>
