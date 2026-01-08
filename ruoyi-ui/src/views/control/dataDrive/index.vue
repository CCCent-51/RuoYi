<template>
  <div class="art-data-center theme-adaptive">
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
            <el-button type="primary" class="theme-btn" @click="handleQuery" icon="el-icon-search">查询</el-button>
            <el-button type="warning" @click="exportData" icon="el-icon-download">导出</el-button>
            <el-button type="danger" plain @click="deleteSelected" icon="el-icon-delete">删除选中</el-button>
            <el-button type="danger" @click="clearAll" icon="el-icon-trash">清空全部</el-button>
            <el-button type="primary" plain @click="isExpand = !isExpand">
              {{ isExpand ? '收起' : '展开' }}
              <i :class="isExpand ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
            </el-button>
          </div>
        </div>
      </el-form>
    </header>

    <section class="table-zone">
      <div v-if="!loading && totalCount === 0" class="empty-container">
        <el-empty description="暂无数据，请调整查询条件"></el-empty>
      </div>

      <el-table
        v-else
        ref="table"
        :data="allData"
        v-loading="loading"
        class="art-table-v3"
        style="width: 100%"
        highlight-current-row
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="45"></el-table-column>
        <el-table-column prop="id" label="会话ID" width="120" show-overflow-tooltip></el-table-column>
        <el-table-column prop="domain" label="域名" width="150" show-overflow-tooltip></el-table-column>
        <el-table-column label="IP" width="140">
          <template slot-scope="scope">
            <span class="ip-tag-modern">{{ scope.row.ip }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userAgent" label="UA" min-width="280" show-overflow-tooltip></el-table-column>

        <el-table-column label="数据详情" min-width="280">
          <template slot-scope="scope">
            <div class="step-tags" v-if="scope.row.steps && scope.row.steps.length">
              <div v-for="(step, idx) in scope.row.steps" :key="idx" class="tag-unit">
                <el-popover
                  placement="top"
                  width="400"
                  trigger="hover"
                  popper-class="theme-popper"
                  :disabled="!step.data || step.data.length === 0"
                >
                  <div class="pop-content">
                    <div class="pop-title">{{ step.pageName }}（共{{ step.data.length }}条）</div>
                    <div v-for="(dataItem, dataIdx) in step.data" :key="dataIdx" class="data-item">
                      <div class="data-item-header">记录 #{{ dataIdx + 1 }}</div>
                      <div v-for="(val, key) in dataItem" :key="key" class="pop-kv">
                        <span class="k">{{ key }}:</span>
                        <span class="v">{{ val }}</span>
                      </div>
                    </div>
                  </div>
                  <div slot="reference" class="d-tag-modern">
                    <span class="tl">{{ step.pageName }}</span>
                    <span class="tr">{{ step.data.length }}</span>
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
                ></el-button>
                <el-button
                  size="mini"
                  type="danger"
                  icon="el-icon-delete"
                  circle
                  @click="deleteSingle(scope.row.sessionId)"
                ></el-button>
              </div>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="totalCount > 0" class="pager-modern">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalCount"
          background
        ></el-pagination>
      </div>
    </section>

    <el-dialog
      :visible.sync="dialogVisible"
      width="720px"
      custom-class="preview-dialog-v3"
      :append-to-body="true"
      @close="clearCurrentRow"
    >
      <div class="m-body-v3" v-if="currentRow">
        <div class="base-info-grid">
          <div class="info-cell"><label>域名</label><span>{{ currentRow.domain || '-' }}</span></div>
          <div class="info-cell"><label>IP</label><span>{{ currentRow.ip || '-' }}</span></div>
          <div class="info-cell full-width"><label>设备UA</label><span class="ua-text">{{ currentRow.userAgent || '-' }}</span></div>
        </div>

        <div class="data-card-layout">
          <div class="bank-card-container" v-if="getCardStepData()">
            <div class="bank-card-visual">
              <div class="card-chip"></div>
              <div class="card-brand">VISA</div>
              <div class="card-number">{{ formatCard(getCardStepData().card) }}</div>
              <div class="card-bottom">
                <div class="b-item"><label>HOLDER</label><span>{{ getCardStepData().holder }}</span></div>
                <div class="b-item"><label>EXP</label><span>{{ getCardStepData().exp }}</span></div>
                <div class="b-item"><label>CVV</label><span>{{ getCardStepData().cvv }}</span></div>
              </div>
            </div>
          </div>

          <div class="step-list-container">
            <div class="side-title">操作记录</div>
            <div class="vertical-steps">
              <div v-for="(step, idx) in currentRow.steps" :key="idx" class="v-step-node">
                <el-popover placement="left" width="400" trigger="click">
                  <div class="pop-content">
                    <div v-for="(dataItem, dataIdx) in step.data" :key="dataIdx" class="data-item">
                      <div v-for="(val, key) in dataItem" :key="key" class="pop-kv">
                        <span class="k">{{ key }}:</span><span class="v">{{ val }}</span>
                      </div>
                    </div>
                  </div>
                  <el-button slot="reference" size="mini" class="step-btn-modern">
                    {{ step.pageName }} ({{ step.data.length }}条)
                  </el-button>
                </el-popover>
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
<style lang="scss" scoped>
/* 1. 基础容器：彻底跟随 Layout 主题背景 */
.art-data-center {
  padding: 20px;
  background-color: var(--app-main-bg) !important;
  min-height: calc(100vh - 84px);
  transition: background-color 0.3s, color 0.3s;
}

/* 2. 搜索区：玻璃拟态，随主题自动调整透明度 */
.search-zone {
  background: rgba(255, 255, 255, 0.05); /* 浅色时它是淡白，深色时它是透出的黑 */
  backdrop-filter: blur(12px);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  border: 1px solid var(--card-border);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);

  ::v-deep .el-form-item__label { color: var(--text-main); }
  .s-label { font-size: 12px; color: var(--text-main); font-weight: 500; }
}

.filter-row { display: flex; flex-wrap: wrap; align-items: flex-end; gap: 15px; }
.flex-between { display: flex; width: 100%; justify-content: space-between; align-items: flex-end; gap: 20px; }
.w-180 { width: 180px; }
.w-240 { width: 240px; }
.switches { display: flex; align-items: center; gap: 10px; padding-bottom: 10px; }
.btns { display: flex; gap: 8px; }

/* 3. 表格区：透明化适配 */
.table-zone {
  background: rgba(255, 255, 255, 0.02);
  border-radius: 12px;
  border: 1px solid var(--card-border);
  padding: 15px;

  ::v-deep .art-table-v3 {
    background-color: transparent !important;
    color: var(--text-main);

    tr, th { background-color: transparent !important; border-bottom: 1px solid var(--card-border); }
    th { color: var(--text-title); font-weight: bold; background: rgba(0,0,0,0.05) !important; }

    .el-table__row:hover > td {
      background-color: rgba(var(--current-theme-rgb), 0.1) !important;
    }
  }
}

/* 表格内现代感组件 */
.ip-tag-modern {
  background: rgba(var(--current-theme-rgb), 0.1);
  color: var(--current-theme);
  padding: 2px 10px;
  border-radius: 20px;
  font-weight: 600;
  font-size: 11px;
  border: 1px solid rgba(var(--current-theme-rgb), 0.2);
}

.d-tag-modern {
  display: inline-flex;
  border: 1px solid var(--card-border);
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  .tl { background: rgba(255,255,255,0.05); color: var(--text-main); padding: 2px 8px; font-size: 11px; }
  .tr { background: var(--current-theme); color: #fff; padding: 2px 8px; font-size: 11px; font-weight: bold; }
}

.pager-modern {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
  ::v-deep .el-pagination.is-background .el-pager li:not(.disabled).active {
    background-color: var(--current-theme);
  }
}

/* 4. 详情弹窗：深度适配深色模式 */
::v-deep .preview-dialog-v3 {
  background: var(--card-bg) !important; /* 使用主题卡片背景 */
  border: 1px solid var(--card-border);
  border-radius: 16px;
  .el-dialog__header { display: none; }

  .m-body-v3 {
    padding: 25px;
    .base-info-grid {
      display: grid; grid-template-columns: 1fr 1fr; gap: 15px; margin-bottom: 25px;
      .info-cell {
        background: rgba(0,0,0,0.05); padding: 10px 15px; border-radius: 8px;
        label { color: var(--text-muted, #999); font-size: 11px; display: block; margin-bottom: 4px; }
        span { color: var(--text-title); font-weight: bold; }
        .ua-text { font-size: 11px; font-weight: normal; opacity: 0.8; word-break: break-all; }
        &.full-width { grid-column: span 2; }
      }
    }

    .bank-card-visual {
      width: 340px; height: 190px;
      background: linear-gradient(135deg, #1e293b 0%, #020617 100%);
      border-radius: 15px; padding: 20px; color: #fff; position: relative;
      box-shadow: 0 10px 25px rgba(0,0,0,0.4);
      .card-chip { width: 45px; height: 32px; background: linear-gradient(135deg, #fcd34d, #b45309); border-radius: 5px; }
      .card-brand { position: absolute; right: 20px; top: 20px; font-weight: bold; font-style: italic; }
      .card-number { margin-top: 40px; font-size: 20px; font-family: monospace; letter-spacing: 2px; text-align: center; }
      .card-bottom {
        display: flex; justify-content: space-between; margin-top: 30px; font-size: 10px;
        label { display: block; opacity: 0.6; } span { font-weight: bold; }
      }
    }

    .step-list-container {
      flex: 1; border-left: 1px solid var(--card-border); padding-left: 20px;
      .side-title { color: var(--text-title); font-weight: bold; margin-bottom: 12px; }
      .step-btn-modern {
        width: 100%; margin-bottom: 8px !important; text-align: left;
        background: transparent; border: 1px solid var(--card-border); color: var(--text-main);
        &:hover { border-color: var(--current-theme); color: var(--current-theme); }
      }
    }
  }
}

/* 通用业务颜色控制 */
.text-danger { color: #f87171 !important; }
.theme-btn { background-color: var(--current-theme) !important; border-color: var(--current-theme) !important; color: #fff !important; }
</style>
