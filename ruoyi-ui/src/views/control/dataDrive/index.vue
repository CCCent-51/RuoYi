<template>
  <div class="art-data-center">
    <!-- 搜索区（保持不变） -->
    <header class="search-zone">
      <el-form :model="searchForm" size="mini" class="filter-form" @submit.prevent="handleQuery">
        <div class="filter-row">
          <el-form-item label="域名:" prop="domain">
            <el-input
              v-model="searchForm.domain"
              placeholder="请输入域名关键词"
              class="w-180"
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item label="卡头过滤:" prop="cardFilter">
            <el-input
              v-model="searchForm.cardFilter"
              placeholder="需包含空格如: 0000 00"
              class="w-180"
              clearable
            ></el-input>
          </el-form-item>
          <el-form-item label="数据详情:" prop="dataDetail">
            <el-input
              v-model="searchForm.dataDetail"
              placeholder="模糊查询卡/地址信息"
              class="w-240"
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

    <!-- 表格区（保持不变） -->
    <section class="table-zone">
      <div v-if="!loading && totalCount === 0" class="empty-container">
        <el-empty description="暂无数据，请调整查询条件"></el-empty>
      </div>

      <el-table
        v-else
        ref="table"
        :data="allData"
        v-loading="loading"
        class="art-table"
        style="width: 100%"
        highlight-current-row
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="45"></el-table-column>
        <el-table-column prop="id" label="会话ID" width="120" show-overflow-tooltip></el-table-column>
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
        <el-table-column label="操作" width="180" align="center" fixed="right">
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

    <!-- 详情弹窗（核心优化区域） -->
    <el-dialog
      title="预览"
      :visible.sync="dialogVisible"
      width="680px"
      custom-class="preview-modal"
      :show-header="false"
      :close-on-click-modal="false"
      @close="clearCurrentRow"
    >
      <div class="m-body" v-if="currentRow">
        <!-- 基础信息（保持不变） -->
        <div class="info-item"><label>域名</label><p>{{ currentRow.domain || '-' }}</p></div>
        <div class="info-item"><label>IP</label><p>{{ currentRow.ip || '-' }}</p></div>
        <div class="info-item"><label>UA</label><p class="ua-text">{{ currentRow.userAgent || '-' }}</p></div>
        <div class="info-item"><label>设备详情</label><p>{{ currentRow.deviceInfo || '-' }}</p></div>

        <!-- 数据详情（核心优化：银行卡左 + 步骤右 + 卡号完整展示） -->
        <div class="info-item">
          <label>数据详情</label>
          <!-- 核心：横向布局容器 - 银行卡（左） + 步骤（右，竖列） -->
          <div class="data-card-layout">
            <!-- 银行卡区域（左：仅当有卡信息时显示，卡号完整一行展示） -->
            <div class="bank-card-container" v-if="getCardStepData()">
              <div class="bank-card-normal">
                <!-- 左上角芯片 -->
                <div class="card-chip"></div>
                <!-- 右上角品牌 -->
                <div class="card-brand">VISA</div>
                <!-- 卡号（完整展示 + 不换行 + 自适应宽度） -->
                <div class="card-number-display">{{ formatCard(getCardStepData().card) }}</div>
                <!-- 底部信息 -->
                <div class="card-footer-info">
                  <div class="info-block">
                    <span class="label">Card Holder</span>
                    <span class="value">{{ getCardStepData().holder || 'N/A' }}</span>
                  </div>
                  <div class="info-block">
                    <span class="label">CVV</span>
                    <span class="value">{{ getCardStepData().cvv || '***' }}</span>
                  </div>
                  <div class="info-block">
                    <span class="label">Expires</span>
                    <span class="value">{{ getCardStepData().exp || 'MM/YY' }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 步骤区域（右：竖列展示 + 修正链路顺序，不反转） -->
            <div class="step-list-container">
              <el-button
                v-for="(step, idx) in currentRow.steps"
                :key="idx"
                type="default"
                size="mini"
                class="step-btn-vertical"
                :disabled="!step.data || step.data.length === 0"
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
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request';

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
  },
  created() {
    // 页面加载查询
    this.handleQuery();
  },
  methods: {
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

    // 4. 格式化银行卡号（与访问控制页面一致，4位分隔）
    formatCard(cardNo) {
      if (!cardNo) return '';
      // 去除原有空格，重新按4位分隔
      return cardNo.replace(/\s/g, '').replace(/(\d{4})(?=\d)/g, '$1 ');
    },

    // 5. 获取填卡步骤的最新数据（优化：增强校验，确保返回有效卡信息）
    getCardStepData() {
      if (!this.currentRow?.steps || !Array.isArray(this.currentRow.steps)) return null;
      // 找到所有包含“填卡”/“卡”关键字的步骤（兼容不同命名）
      const businessPreview = this.currentRow.businessPreview;
      // 校验是否包含核心卡号信息（确保有卡信息才返回）
      if (businessPreview && (businessPreview.card || businessPreview.card_number)) {
        // 兼容不同的字段名（card / card_number）
        return {
          card: businessPreview.card || businessPreview.card_number,
          holder: businessPreview.holder || businessPreview.card_holder || '',
          cvv: businessPreview.cvv || '',
          exp: businessPreview.exp || businessPreview.expiry_date || ''
        };
      }
      return null;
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
        await this.handleQuery();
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
        await this.handleQuery();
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
        await this.handleQuery();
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
/* 1. 基础容器：设为透明，确保透传 Layout 的背景 */
.art-data-center {
  padding: 15px;
  background: transparent; /* 关键：改为透明 */
  min-height: calc(100vh - 84px); /* 动态计算高度，防止溢出 */
  box-sizing: border-box;
}

/* 2. 搜索区优化：半透明白，增加磨砂感 */
.search-zone {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
}

.filter-row {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 15px;
}
.flex-between {
  display: flex;
  width: 100%; /* 占满整行 */
  justify-content: space-between;
  align-items: flex-end;
  gap: 20px;
}
.time-picker-item {
  flex: 1; /* 自动占据剩余所有空间 */
  min-width: 300px; /* 保证时间选择器有足够的展示宽度 */
  margin-bottom: 0 !important;
}
::v-deep .el-range-editor.el-input__inner {
  width: 100% !important; /* 让 Element 的时间组件填满父容器 */
  max-width: 480px; /* 但不要过大，保持美感 */
}
.w-180 { width: 180px; }
.w-240 { width: 240px; }

.switches {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 10px;
  flex-shrink: 0;
}
.s-label { font-size: 12px; color: #606266; font-weight: 500; }
.btns {
  display: flex;
  flex-shrink: 0; /* 关键：禁止按钮区被挤压 */
  gap: 8px;
  margin-bottom: 2px; /* 微调与输入框底部的对齐 */
}
.b-blue { background: #3b82f6 !important; border-color: #3b82f6 !important; }
.b-orange { background: #f59e0b !important; border-color: #f59e0b !important; }
.b-red { background: #ef4444 !important; border-color: #ef4444 !important; color: #fff !important; }
.b-red-light { background: #fee2e2 !important; border-color: #fecaca !important; color: #ef4444 !important; }

/* 3. 表格区穿透优化：彻底透出背景色 */
.table-zone {
  background: rgba(255, 255, 255, 0.7); /* 表格容器半透明 */
  backdrop-filter: blur(10px);
  padding: 15px;
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

/* 深度选择器：强制修改 ElementUI 表格内部背景 */
::v-deep .art-table {
  background-color: transparent !important;
}
::v-deep .art-table tr,
::v-deep .art-table th {
  background-color: transparent !important;
}
::v-deep .art-table .el-table__row:hover > td {
  background-color: rgba(var(--current-theme-rgb), 0.1) !important; /* 悬浮时显示主题色淡背景 */
}

/* 表格内标签样式 */
.ip-tag {
  background: var(--current-theme); /* 使用系统主题色 */
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  box-shadow: 0 2px 6px rgba(var(--current-theme-rgb), 0.3);
}

.step-tags { display: flex; flex-wrap: wrap; gap: 4px; }
.d-tag {
  display: inline-flex;
  border: 1px solid rgba(0,0,0,0.05);
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
}
.tl { background: rgba(0,0,0,0.05); color: #666; padding: 2px 8px; font-size: 12px; }
.tr { background: #fff; color: #333; padding: 2px 8px; font-size: 12px; }

/* 分页样式透明化 */
.pager {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 15px;
  padding: 10px;
}
::v-deep .el-pagination button,
::v-deep .el-pagination .el-pager li {
  background-color: rgba(255, 255, 255, 0.5) !important;
}
/* 4. 预览弹窗样式优化 */
.m-body { padding: 20px 25px; }
.info-item { margin-bottom: 18px; }
.info-item label { display: block; font-weight: bold; font-size: 14px; color: #1d1d1f; margin-bottom: 8px; }
.ua-text { font-size: 12px; color: #86868b; word-break: break-all; }

/* 银行卡布局（保持您之前的核心逻辑） */
.data-card-layout { display: flex; align-items: flex-start; gap: 20px; margin-top: 8px; }
.bank-card-normal {
  width: 360px; height: 210px;
  background: linear-gradient(135deg, #1a1a2e 0%, #0f0f1a 100%);
  border-radius: 15px;
  padding: 20px;
  color: #fff;
  box-shadow: 0 10px 30px rgba(0,0,0,0.3);
  position: relative;
}
.card-chip {
  width: 50px; height: 38px;
  background: linear-gradient(145deg, #d4b86a 0%, #f9e272 50%, #b8860b 100%);
  border-radius: 6px;
}
.card-number-display {
  font-family: 'Courier New', monospace;
  font-size: 22px;
  margin-top: 60px;
  text-align: center;
  letter-spacing: 2px;
}
.card-footer-info { display: flex; justify-content: space-between; margin-top: 30px; }
.info-block .label { font-size: 9px; color: rgba(255,255,255,0.5); text-transform: uppercase; }
.info-block .value { font-size: 13px; font-weight: 600; }
.pop-content {
  font-size: 12px;
}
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
.step-list-container { display: flex; flex-direction: column; gap: 8px; width: 200px; }
.step-btn-vertical { width: 100%; justify-content: space-between; margin: 0 !important; }
</style>
