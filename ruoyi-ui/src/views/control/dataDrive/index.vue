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
        <el-form-item label="数据详情:">
          <el-input v-model="searchForm.dataDetail" placeholder="请输入数据详情"></el-input>
        </el-form-item>
        <el-form-item label="仅登陆页">
          <el-switch v-model="searchForm.onlyLogin" active-color="#13ce66"
                     inactive-color="#999999">
          </el-switch>
        </el-form-item>
        <el-form-item label="仅显示填卡">
          <el-switch v-model="searchForm.onlyShowCard" active-color="#13ce66"
                     inactive-color="#999999">
          </el-switch>
        </el-form-item>
        <el-form-item label="仅验证码">
          <el-switch v-model="searchForm.onlyShowVerify" active-color="#13ce66"
                     inactive-color="#999999">
          </el-switch>
        </el-form-item>
        <el-form-item label="时间">
          <el-date-picker
            v-model="searchForm.searchTime"
            type="datetimerange"
            :picker-options="pickerOptions"
            range-separator="-"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            align="right">
          </el-date-picker>
        </el-form-item>
      </el-form>

      <div class="action-buttons">
        <el-button @click="resetSearchForm">重置</el-button>
        <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
        <el-button type="info" icon="el-icon-download" @click="handleExport">导出</el-button>
        <el-button type="danger" icon="el-icon-delete" @click="handleDeleteAll">清空</el-button>
        <el-button type="warning" @click="handleBatchBlock">拉黑</el-button>
      </div>
    </div>
      <el-table
        :data="tableData"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        border
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="编号" width="80"></el-table-column>
        <el-table-column prop="domain" label="域名" width="180"></el-table-column>
        <el-table-column prop="ip" label="IP" width="150">
          <template slot-scope="scope">
            <el-button type="primary" size="small">{{ scope.row.ip }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="ua" label="UA" min-width="250">
          <template slot-scope="scope">
            {{ scope.row.ua }}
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

        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template slot-scope="scope">
            <el-tooltip class="item" effect="dark" content="查看卡详情" placement="bottom">
              <el-button icon="el-icon-view" @click="handleViewCard(scope.row)"/>
            </el-tooltip>
            <el-tooltip class="item" effect="dark" content="删除当前记录" placement="bottom">
              <el-button type="danger" icon="el-icon-delete" @click="handleSingleDelete(scope.row)"/>
            </el-tooltip>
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
        domain: '',
        cardFilter: '',
        dataDetail: '',
        startTime: null,
        endTime: null,
        onlyLogin: false,
        onlyShowCard: false,
        onlyShowVerify: false,
        searchTime: [],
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
              data: {username: 'user_A', contact: '12345678'}
            },
            step2: {
              count: 1,
              status: 'online', // 当前用户正在该页
              data: {password: 'password_123'}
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
              data: {old_card: '5500...0000', time: '2025-12-01'}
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
            step1: {count: 1, status: 'history', data: {email: 'test@example.com'}},
            step2: {count: 0, status: 'history', data: {}},
            step3: {count: 0, status: 'history', data: {}},
            card_history: {count: 0, status: 'history', data: {}}
          }
        }
      ],

      multipleSelection: [],
      pagination: {currentPage: 1, pageSize: 10, total: 2},
      pickerOptions: {
        shortcuts: [{
          text: '最近一天',
          onClick(picker) {
            const end = new Date();
            const start = new Date();
            start.setTime(start.getTime() - 3600 * 1000 * 24);
            picker.$emit('pick', [start, end]);
          }
        }, {
          text: '最近一周',
          onClick(picker) {
            const end = new Date();
            const start = new Date();
            start.setTime(start.getTime() - 3600 * 1000 * 24 * 7);
            picker.$emit('pick', [start, end]);
          }
        }, {
          text: '最近一个月',
          onClick(picker) {
            const end = new Date();
            const start = new Date();
            start.setTime(start.getTime() - 3600 * 1000 * 24 * 30);
            picker.$emit('pick', [start, end]);
          }
        }]
      },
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

    // --- 其他方法保持不变 ---
    handleSearch() {
      // console.log('执行查询', this.searchForm);
    },
    resetSearchForm() {
      this.searchForm = {
        domain: '',
        cardFilter: '',
        dataDetail: '',
        startTime: null,
        endTime: null,
        onlyLogin: false,
        onlyShowCard: false,
        onlyShowVerify: false,
        searchTime: [],
      }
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
      }).catch(() => {
      });
    },
    handleBatchBlock() {
      if (this.multipleSelection.length === 0) {
        this.$message.warning('请先选择要拉黑的数据!');
        return;
      }
      this.$message.warning(`已对选中的 ${this.multipleSelection.length} 条数据执行批量拉黑操作。`);
    },
    handleSelectionChange(val) {
      this.multipleSelection = val;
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
      }).catch(() => {
      });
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

}
</style>
