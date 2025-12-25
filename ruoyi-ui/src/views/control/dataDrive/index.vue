<template>
  <div class="art-data-center">
    <!-- 搜索区 -->
    <header class="search-zone">
      <el-form :model="searchForm" size="mini" class="filter-form" @submit.prevent="handleQuery">
        <div class="filter-row">
          <el-form-item label="域名:" prop="domain">
            <el-input
              v-model="searchForm.domain"
              placeholder="请输入域名关键词"
              class="w-180"
              @input="handleInputDebounce"
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item label="卡头过滤:" prop="cardFilter">
            <el-input
              v-model="searchForm.cardFilter"
              placeholder="需包含空格如: 0000 00"
              class="w-180"
              clearable
              @input="handleInputDebounce"
            ></el-input>
          </el-form-item>
          <el-form-item label="数据详情:" prop="dataDetail">
            <el-input
              v-model="searchForm.dataDetail"
              placeholder="模糊查询卡/地址信息"
              class="w-240"
              @input="handleInputDebounce"
              clearable
            ></el-input>
          </el-form-item>
          <div class="switches">
            <span class="s-label">仅登录页</span>
            <el-switch v-model="searchForm.onlyLogin" @change="handleQuery"></el-switch>
            <span class="s-label">仅显示填卡</span>
            <el-switch v-model="searchForm.onlyShowCard" @change="handleQuery"></el-switch>
            <span class="s-label">仅验证码</span>
            <el-switch v-model="searchForm.onlySMS" @change="handleQuery"></el-switch>
          </div>
        </div>

        <div class="filter-row flex-between">
          <div class="time-part">
            <el-form-item label="时间:" v-show="isExpand">
              <el-date-picker
                v-model="searchForm.searchTime"
                type="datetimerange"
                range-separator="-"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                class="custom-picker"
                value-format="yyyy-MM-dd HH:mm:ss"
                @change="handleQuery"
              ></el-date-picker>
            </el-form-item>
          </div>

          <div class="btns">
            <el-button @click="resetSearch" icon="el-icon-refresh">重置</el-button>
            <el-button type="primary" class="b-blue" @click="handleQuery" icon="el-icon-search">查询</el-button>
            <el-button type="warning" class="b-orange" @click="exportData" icon="el-icon-download">导出</el-button>
            <el-button type="danger" class="b-red-light" @click="deleteSelected" icon="el-icon-delete">删除选中</el-button>
            <el-button type="danger" class="b-red" @click="clearAll" icon="el-icon-trash">清空全部</el-button>
            <el-button type="primary" class="b-blue" @click="isExpand = !isExpand">
              {{ isExpand ? '收起' : '展开' }}
              <i :class="isExpand ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
            </el-button>
          </div>
        </div>
      </el-form>
    </header>

    <!-- 表格区 -->
    <section class="table-zone">
      <div v-if="!loading && totalCount === 0" class="empty-container">
        <el-empty description="暂无数据，请调整查询条件"></el-empty>
      </div>

      <el-table
        v-else
        ref="table"
        :data="pagedData"
        v-loading="loading"
        class="art-table"
        style="width: 100%"
        highlight-current-row
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="45"></el-table-column>
        <el-table-column prop="sessionId" label="会话ID" width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="domain" label="域名" width="150" show-overflow-tooltip></el-table-column>
        <el-table-column label="IP" width="140">
          <template slot-scope="scope">
            <span class="ip-tag">{{ scope.row.ip }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userAgent" label="UA" min-width="280" show-overflow-tooltip></el-table-column>

        <el-table-column label="数据详情" min-width="280">
          <template slot-scope="scope">
            <div class="step-tags" v-if="scope.row.steps && scope.row.steps.length">
              <div v-for="(step, idx) in scope.row.steps" :key="idx" class="tag-unit">
                <el-popover
                  placement="left"
                  width="400"
                  trigger="hover"
                  :disabled="!step.data || step.data.length === 0"
                >
                  <div class="pop-content">
                    <div class="pop-title">{{ step.pageName }}（共{{ step.data.length }}条记录）</div>
                    <!-- 遍历该页面的所有历史数据（含最新） -->
                    <div v-for="(dataItem, dataIdx) in step.data" :key="dataIdx" class="data-item">
                      <div class="data-item-header">记录{{ dataIdx + 1 }}</div>
                      <div v-for="(val, key) in dataItem" :key="key" class="pop-kv">
                        <span class="k">{{ key }}</span>
                        <span class="v">{{ val }}</span>
                      </div>
                    </div>
                  </div>
                  <div slot="reference" class="d-tag">
                    <span class="tl">{{ step.pageName }}</span>
                    <span class="tr">共{{ step.data.length }}条</span>
                  </div>
                </el-popover>
              </div>
            </div>
            <div v-else class="no-step-tip">无步骤数据</div>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" width="190" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="180" align="right" fixed="right">
          <template slot-scope="scope">
            <div class="op-group">
              <div class="last-man" v-if="scope.row.lastOperator">最后操作者: {{ scope.row.lastOperator }}</div>
              <div class="icons">
                <el-button
                  size="mini"
                  icon="el-icon-view"
                  circle
                  @click="openDetail(scope.row)"
                  type="primary"
                  title="查看详情"
                ></el-button>
                <el-button
                  size="mini"
                  type="danger"
                  icon="el-icon-delete"
                  circle
                  @click="deleteSingle(scope.row.sessionId)"
                  title="删除"
                ></el-button>
              </div>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="totalCount > 0" class="pager">
        <span>共 {{ totalCount }} 条数据</span>
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="sizes, prev, pager, next, jumper, ->, total"
          :total="totalCount"
          background
        ></el-pagination>
      </div>
    </section>

    <!-- 详情弹窗 -->
    <el-dialog
      :visible.sync="dialogVisible"
      width="680px"
      custom-class="preview-modal"
      :show-header="false"
      :close-on-click-modal="false"
      @close="clearCurrentRow"
    >
      <div class="m-head">
        <span>预览</span>
        <i class="el-icon-close" @click="dialogVisible = false"></i>
      </div>

      <div class="m-body" v-if="currentRow">
        <!-- 基础信息 -->
        <div class="info-item"><label>域名</label><p>{{ currentRow.domain || '-' }}</p></div>
        <div class="info-item"><label>IP</label><p>{{ currentRow.ip || '-' }}</p></div>
        <div class="info-item"><label>UA</label><p class="ua-text">{{ currentRow.userAgent || '-' }}</p></div>
        <div class="info-item"><label>设备详情</label><div class="json-box">{{ JSON.stringify(currentRow.businessPreview || {}, null, 2) }}</div></div>

        <!-- 数据详情 -->
        <div class="info-item">
          <label>数据详情</label>
          <div class="step-btns">
            <el-button
              v-for="(step, idx) in currentRow.steps"
              :key="idx"
              type="default"
              size="mini"
              style="margin-right: 8px; margin-bottom: 8px;"
            >
              {{ step.pageName }}（{{ step.data.length }}条）
              <el-popover
                placement="top"
                width="400"
                trigger="hover"
              >
                <div class="pop-content">
                  <div v-for="(dataItem, dataIdx) in step.data" :key="dataIdx" class="data-item">
                    <div class="data-item-header">记录{{ dataIdx + 1 }}</div>
                    <div v-for="(val, key) in dataItem" :key="key" class="pop-kv">
                      <span class="k">{{ key }}</span>
                      <span class="v">{{ val }}</span>
                    </div>
                  </div>
                </div>
                <span slot="reference" style="margin-left: 4px;">查看全部</span>
              </el-popover>
            </el-button>
          </div>

          <!-- 银行卡展示（取最新一条填卡数据） -->
          <div v-if="getCardStepData()" class="card-display-row">
            <div class="visa-card">
              <div class="v-top">
                <div class="chip"></div>
                <div class="brand">VISA</div>
              </div>
              <div class="v-mid">{{ getCardStepData().card }}</div>
              <div class="v-bot">
                <div class="v-unit">
                  <span>Card Holder</span>
                  <p>{{ getCardStepData().holder || 'N/A' }}</p>
                </div>
                <div class="v-unit">
                  <span>CVV</span>
                  <p>{{ getCardStepData().cvv || '***' }}</p>
                </div>
                <div class="v-unit">
                  <span>Expires</span>
                  <p>{{ getCardStepData().exp || 'MM/YY' }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request';
// 手动实现防抖函数（避免依赖lodash，也可保留lodash但修正声明方式）
function debounce(fn, delay) {
  let timer = null;
  return function(...args) {
    if (timer) clearTimeout(timer);
    timer = setTimeout(() => {
      fn.apply(this, args);
    }, delay);
  };
}

export default {
  name: 'DataDrive',
  data() {
    return {
      searchForm: {
        domain: '',
        cardFilter: '',
        dataDetail: '',
        searchTime: [],
        onlyLogin: false,
        onlyShowCard: false,
        onlySMS: false,
        pageNum: 1,
        pageSize: 10,
        offset: 0
      },
      loading: false,
      currentPage: 1,
      pageSize: 10,
      totalCount: 0,
      allData: [],
      isExpand: true,
      dialogVisible: false,
      currentRow: null,
      selectedRows: []
    };
  },
  computed: {
    pagedData() {
      if (!this.allData.length) return [];
      const start = (this.currentPage - 1) * this.pageSize;
      const end = start + this.pageSize;
      return this.allData.slice(start, end);
    }
  },
  created() {
    // 初始化防抖查询方法（绑定到实例）
    this.handleInputDebounce = debounce(this.handleQuery, 500).bind(this);
    // 页面加载查询
    this.handleQuery();
  },
  beforeDestroy() {
    // 清理防抖定时器（可选）
    if (this.handleInputDebounce && this.handleInputDebounce.cancel) {
      this.handleInputDebounce.cancel();
    }
  },
  methods: {
    handleInputDebounce() {
      // 用防抖函数包装handleQuery，只初始化一次
      if (!this.debouncedQuery) {
        this.debouncedQuery = debounce(this.handleQuery, 500).bind(this);
      }
      this.debouncedQuery();
    },
    // 1. 处理表格选中事件
    handleSelectionChange(val) {
      this.selectedRows = val;
    },

    // 2. 核心查询方法
    async handleQuery() {
      if (this.searchForm.searchTime && this.searchForm.searchTime.length === 1) {
        this.$message.warning('请选择完整的时间范围');
        return;
      }

      this.loading = true;
      try {
        const queryParams = {
          ...this.searchForm,
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          offset: (this.currentPage - 1) * this.pageSize
        };

        const res = await request({
          url: '/api/track/page',
          method: 'post',
          data: queryParams
        });

        this.allData = res.data.records || [];
        this.totalCount = res.data.total || 0;
      } catch (error) {
        this.$message.error(`查询失败：${error.message || '服务器异常'}`);
      } finally {
        this.loading = false;
      }
    },

    // 3. 重置查询条件
    resetSearch() {
      this.searchForm = {
        domain: '',
        cardFilter: '',
        dataDetail: '',
        searchTime: [],
        onlyLogin: false,
        onlyShowCard: false,
        onlySMS: false,
        pageNum: 1,
        pageSize: 10,
        offset: 0
      };
      this.currentPage = 1;
      this.selectedRows = [];
      this.handleQuery();
    },

    // 4. 格式化银行卡号（仅加空格，无脱敏）
    formatCard(cardNo) {
      if (!cardNo) return '';
      return cardNo.replace(/(\d{4})(?=\d)/g, '$1 ');
    },

    // 5. 获取填卡步骤的最新数据
    getCardStepData() {
      if (!this.currentRow?.steps) return null;
      // 找到填卡步骤
      const cardStep = this.currentRow.steps.find(step => step.pageName.includes('填卡'));
      if (!cardStep || !cardStep.data || cardStep.data.length === 0) return null;
      // 返回最新一条（列表最后一条）
      return cardStep.data[cardStep.data.length - 1];
    },

    // 6. 分页：每页条数改变
    handleSizeChange(val) {
      this.pageSize = val;
      this.searchForm.pageSize = val;
      this.currentPage = 1;
      this.handleQuery();
    },

    // 7. 分页：当前页改变
    handleCurrentChange(val) {
      this.currentPage = val;
      this.searchForm.pageNum = val;
      this.handleQuery();
    },

    // 8. 查看详情
    openDetail(row) {
      this.currentRow = { ...row };
      this.dialogVisible = true;
    },

    // 9. 清空当前行数据
    clearCurrentRow() {
      this.currentRow = null;
    },

    // 10. 批量删除
    async deleteSelected() {
      if (this.selectedRows.length === 0) {
        this.$message.warning('请选择要删除的数据');
        return;
      }

      try {
        await this.$confirm('确定要删除选中的【' + this.selectedRows.length + '】条数据吗？', '警告', {
          type: 'warning'
        });

        const sessionIds = this.selectedRows.map(row => row.sessionId);
        await request({
          url: '/api/track/delete',
          method: 'post',
          data: sessionIds
        });

        this.$message.success('删除成功');
        this.handleQuery();
        this.selectedRows = [];
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(`删除失败：${error.message || '服务器异常'}`);
        }
      }
    },

    // 11. 单个删除
    async deleteSingle(sessionId) {
      try {
        await this.$confirm('确定要删除这条数据吗？', '警告', {
          type: 'warning'
        });

        await request({
          url: '/api/track/delete',
          method: 'post',
          data: [sessionId]
        });

        this.$message.success('删除成功');
        this.handleQuery();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(`删除失败：${error.message || '服务器异常'}`);
        }
      }
    },

    // 12. 清空所有数据
    async clearAll() {
      try {
        await this.$confirm('确定要清空所有数据吗？此操作不可恢复！', '危险', {
          type: 'error'
        });

        await request({
          url: '/api/track/clearAll',
          method: 'post'
        });

        this.$message.success('清空成功');
        this.handleQuery();
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error(`清空失败：${error.message || '服务器异常'}`);
        }
      }
    },

    // 13. 导出数据
    async exportData() {
      if (this.totalCount === 0) {
        this.$message.warning('暂无数据可导出');
        return;
      }

      this.loading = true;
      try {
        const queryParams = {
          ...this.searchForm,
          pageNum: 1,
          pageSize: this.totalCount
        };

        const res = await request({
          url: '/api/track/export',
          method: 'post',
          data: queryParams,
          responseType: 'blob',
          timeout: 60000
        });

        // 日期格式化兼容
        Date.prototype.format = Date.prototype.format || function(fmt) {
          const o = {
            "M+": this.getMonth() + 1,
            "d+": this.getDate(),
            "H+": this.getHours(),
            "m+": this.getMinutes(),
            "s+": this.getSeconds(),
            "q+": Math.floor((this.getMonth() + 3) / 3),
            "S": this.getMilliseconds()
          };
          if (/(y+)/.test(fmt)) fmt = fmt.replace(RegExp.$1, (this.getFullYear() + "").substr(4 - RegExp.$1.length));
          for (let k in o) {
            if (new RegExp("(" + k + ")").test(fmt)) {
              fmt = fmt.replace(RegExp.$1, (RegExp.$1.length === 1) ? (o[k]) : (("00" + o[k]).substr(("" + o[k]).length)));
            }
          }
          return fmt;
        };

        const blob = new Blob([res.data], {
          type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
        });
        const fileName = `追踪数据_${new Date().format('yyyyMMddHHmmss')}.xlsx`;
        const link = document.createElement('a');
        link.href = URL.createObjectURL(blob);
        link.download = fileName;
        link.click();
        URL.revokeObjectURL(link.href);
        this.$message.success('导出成功');
      } catch (error) {
        this.$message.error(`导出失败：${error.message || '服务器异常'}`);
      } finally {
        this.loading = false;
      }
    }
  }
};
</script>

<style scoped>
.art-data-center {
  padding: 15px;
  background: #fff;
  min-height: calc(100vh - 60px);
}
.search-zone {
  border-bottom: 1px solid #f2f2f2;
  padding-bottom: 15px;
  margin-bottom: 20px;
}
.filter-row {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  gap: 10px;
}
.flex-between {
  justify-content: space-between;
  align-items: flex-end;
}
.w-120 { width: 120px; }
.w-180 { width: 180px; }
.w-240 { width: 240px; }

.switches {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: 15px;
}
.s-label {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
}

.btns {
  display: flex;
  gap: 8px;
}
.b-blue {
  background: #3b82f6 !important;
  border-color: #3b82f6 !important;
}
.b-orange {
  background: #f59e0b !important;
  border-color: #f59e0b !important;
}
.b-red {
  background: #ef4444 !important;
  border-color: #ef4444 !important;
  color: #fff !important;
}
.b-red-light {
  background: #fee2e2 !important;
  border-color: #fecaca !important;
  color: #ef4444 !important;
}

/* 表格样式 */
.ip-tag {
  background: #3b82f6;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}
.step-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}
.tag-unit {
  margin-bottom: 4px;
}
.d-tag {
  display: inline-flex;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  min-height: 24px;
}
.tl {
  background: #f3f4f6;
  color: #9ca3af;
  padding: 2px 8px;
  font-size: 12px;
  border-right: 1px solid #e5e7eb;
  min-width: 65px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
}
.tr {
  background: #fff;
  color: #4b5563;
  padding: 2px 8px;
  font-size: 12px;
  display: flex;
  align-items: center;
}
.no-step-tip {
  font-size: 12px;
  color: #999;
  padding: 4px 0;
}

/* 空数据样式 */
.empty-container {
  padding: 40px 0;
  text-align: center;
}

/* 分页样式 */
.pager {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 15px;
  font-size: 13px;
  color: #606266;
}

/* 详情弹窗样式 */
.preview-modal {
  border-radius: 12px;
  box-shadow: 0 10px 20px rgba(0,0,0,0.15);
}
.m-head {
  padding: 20px 25px;
  display: flex;
  justify-content: space-between;
  font-size: 18px;
  color: #333;
  border-bottom: 1px solid #f2f2f2;
}
.m-head .el-icon-close {
  cursor: pointer;
  font-size: 20px;
  color: #999;
}
.m-body {
  padding: 20px 25px;
}
.info-item {
  margin-bottom: 18px;
}
.info-item label {
  display: block;
  font-weight: bold;
  font-size: 15px;
  color: #333;
  margin-bottom: 6px;
}
.info-item p {
  margin: 0;
  font-size: 14px;
  color: #333;
}
.ua-text {
  font-size: 12px;
  color: #666;
  word-break: break-all;
}
.json-box {
  font-family: monospace;
  font-size: 12px;
  color: #444;
  word-break: break-all;
  background: #f9f9f9;
  padding: 8px;
  border-radius: 4px;
}

/* 步骤按钮区 */
.step-btns {
  margin-top: 8px;
}

/* 银行卡样式 */
.card-display-row {
  margin: 15px 0;
}
.visa-card {
  width: 360px;
  height: 210px;
  background: linear-gradient(135deg, #242c3d 0%, #171d29 100%);
  border-radius: 12px;
  padding: 20px;
  color: #fff;
  box-shadow: 0 10px 20px rgba(0,0,0,0.15);
}
.v-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.chip {
  width: 40px;
  height: 30px;
  background: #e0e0e0;
  border-radius: 6px;
}
.brand {
  font-size: 16px;
  font-weight: bold;
}
.v-mid {
  font-size: 24px;
  text-align: center;
  margin: 30px 0;
  font-family: 'Courier New', Courier, monospace;
  letter-spacing: 2px;
}
.v-bot {
  display: flex;
  justify-content: space-between;
}
.v-unit span {
  font-size: 10px;
  opacity: 0.6;
  display: block;
  margin-bottom: 2px;
}
.v-unit p {
  font-size: 14px;
  font-weight: bold;
  margin: 0;
  color: #fff;
}

/* 弹层样式 */
.pop-content {
  font-size: 12px;
}
.pop-kv {
  display: flex;
  margin-bottom: 4px;
  font-size: 12px;
  border: 1px solid #f0f0f0;
}
.pop-kv .k {
  background: #f9f9f9;
  padding: 2px 8px;
  width: 80px;
  color: #999;
  border-right: 1px solid #f0f0f0;
}
.pop-kv .v {
  padding: 2px 8px;
  color: #333;
  flex: 1;
  word-break: break-all;
}
/* 历史数据项样式 */
.data-item {
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px dashed #eee;
}
.data-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}
.data-item-header {
  font-weight: bold;
  font-size: 12px;
  color: #666;
  margin-bottom: 4px;
}
</style>
