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
        <el-table-column prop="id" label="会话ID" min-width="140" show-overflow-tooltip></el-table-column>
        <el-table-column prop="domain" label="域名" min-width="180" show-overflow-tooltip></el-table-column>
        <el-table-column label="IP" min-width="160">
          <template slot-scope="scope">
            <span class="ip-tag-modern">{{ scope.row.ip }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userAgent" label="UA" min-width="450"></el-table-column>

        <el-table-column label="数据详情" min-width="200">
          <template slot-scope="scope">
            <div v-if="scope.row.steps && scope.row.steps.length">
              <!-- 使用 el-popover 实现点击出现悬浮框 -->
              <el-popover
                trigger="click"
                placement="top"
                :width="500"
                popper-class="data-details-popover"
              >
                <div slot="reference" class="data-details-trigger">
                  <span class="steps-count">{{ scope.row.steps.length }}个步骤</span>
                  <i class="el-icon-view"></i>
                </div>
                
                <!-- 悬浮框内容 -->
                <div class="popover-content">
                  <div class="popover-header">
                    <h4>数据详情</h4>
                    <span class="step-total">(共{{ scope.row.steps.length }}个步骤)</span>
                  </div>
                  
                  <div class="popover-body">
                    <div 
                      v-for="(step, idx) in scope.row.steps" 
                      :key="idx" 
                      class="step-item"
                    >
                      <div class="step-header">
                        <span class="step-index">{{ idx + 1 }}</span>
                        <span class="step-name">{{ step.pageName }}</span>
                        <span class="step-data-count">({{ step.data.length }}条数据)</span>
                      </div>
                      
                      <div v-if="step.data && step.data.length" class="step-data">
                        <div 
                          v-for="(dataItem, dataIdx) in step.data" 
                          :key="dataIdx" 
                          class="data-item"
                        >
                          <div class="data-item-header">记录 #{{ dataIdx + 1 }}</div>
                          <div class="data-item-content">
                            <div 
                              v-for="(val, key) in dataItem" 
                              :key="key" 
                              class="data-row"
                            >
                              <span class="data-key">{{ key }}:</span>
                              <span class="data-value">{{ val }}</span>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </el-popover>
            </div>
            <div v-else class="no-data-tip">无步骤数据</div>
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
      width="780px"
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
            <div class="side-title">操作记录列表</div>
            <div class="vertical-steps">
              <div v-for="(step, idx) in currentRow.steps" :key="idx" class="v-step-node">
                <el-popover placement="left" width="400" trigger="click" popper-class="theme-popper">
                  <div class="pop-content">
                    <div class="pop-title">{{ step.pageName }}</div>
                    <div v-for="(dataItem, dataIdx) in step.data" :key="dataIdx" class="data-item">
                      <div class="data-item-header">数据条目 #{{ dataIdx + 1 }}</div>
                      <div v-for="(val, key) in dataItem" :key="key" class="pop-kv">
                        <span class="k">{{ key }}:</span><span class="v">{{ val }}</span>
                      </div>
                    </div>
                  </div>
                  <el-button slot="reference" size="small" class="step-btn-modern">
                    <i class="el-icon-document"></i>
                    <span class="btn-text">{{ step.pageName }}</span>
                    <el-badge :value="step.data.length" class="btn-badge" type="primary" />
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
  created() {
    this.handleQuery();
  },
  methods: {
    handleSelectionChange(val) {
      this.selectedRows = val;
    },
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
    resetSearch() {
      this.searchForm = {
        domain: '', cardFilter: '', dataDetail: '', searchTime: [],
        onlyLogin: false, onlyShowCard: false, onlySMS: false,
        pageNum: 1, pageSize: 10, offset: 0
      };
      this.currentPage = 1;
      this.selectedRows = [];
      this.handleQuery();
    },
    formatCard(cardNo) {
      if (!cardNo) return '';
      return cardNo.replace(/\s/g, '').replace(/(\d{4})(?=\d)/g, '$1 ');
    },
    getCardStepData() {
      if (!this.currentRow?.steps) return null;
      
      // 先检查 businessPreview
      const businessPreview = this.currentRow.businessPreview;
      if (businessPreview && (businessPreview.card || businessPreview.cardNumber)) {
        return {
          card: businessPreview.card || businessPreview.cardNumber,
          holder: businessPreview.holder || businessPreview.card_holder || 'UNKNOWN',
          cvv: businessPreview.cvv || '***',
          exp: businessPreview.exp || businessPreview.expiry_date || '**/**'
        };
      }
      
      // 从 steps 数组中查找填卡页数据
      const cardStep = this.currentRow.steps.find(step => 
        step.pageName === '填卡页' && step.data && step.data.length > 0
      );
      
      if (cardStep) {
        const cardData = cardStep.data[0];
        if (cardData.cardNumber) {
          return {
            card: cardData.cardNumber,
            holder: cardData.holder || cardData.card_holder || 'UNKNOWN',
            cvv: cardData.cvv || '***',
            exp: cardData.expiryDate || cardData.exp || '**/**'
          };
        }
      }
      
      return null;
    },
    handleSizeChange(val) {
      this.pageSize = val;
      this.searchForm.pageSize = val;
      this.currentPage = 1;
      this.handleQuery();
    },
    handleCurrentChange(val) {
      this.currentPage = val;
      this.searchForm.pageNum = val;
      this.handleQuery();
    },
    openDetail(row) {
      this.currentRow = { ...row };
      this.dialogVisible = true;
    },
    clearCurrentRow() {
      this.currentRow = null;
    },
    async deleteSelected() {
      if (this.selectedRows.length === 0) {
        this.$message.warning('请选择要删除的数据');
        return;
      }
      try {
        await this.$confirm('确定要删除选中的数据吗？', '提示', { type: 'warning' });
        const sessionIds = this.selectedRows.map(row => row.sessionId);
        await request({ url: '/api/track/delete', method: 'post', data: sessionIds });
        this.$message.success('删除成功');
        this.handleQuery();
      } catch (e) {}
    },
    async deleteSingle(sessionId) {
      try {
        await this.$confirm('确定删除吗？', '提示', { type: 'warning' });
        await request({ url: '/api/track/delete', method: 'post', data: [sessionId] });
        this.$message.success('删除成功');
        this.handleQuery();
      } catch (e) {}
    },
    async clearAll() {
      try {
        await this.$confirm('危险：确定清空全部数据？', '警告', { type: 'error' });
        await request({ url: '/api/track/clearAll', method: 'post' });
        this.$message.success('清空成功');
        this.handleQuery();
      } catch (e) {}
    },
    async exportData() {
      if (this.totalCount === 0) return this.$message.warning('暂无数据');
      this.loading = true;
      try {
        const res = await request({
          url: '/api/track/export',
          method: 'post',
          data: { ...this.searchForm, pageNum: 1, pageSize: this.totalCount },
          responseType: 'blob'
        });
        const url = window.URL.createObjectURL(new Blob([res.data]));
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', `Data_${Date.now()}.xlsx`);
        document.body.appendChild(link);
        link.click();
        this.$message.success('导出完成');
      } catch (e) {
        this.$message.error('导出失败');
      } finally {
        this.loading = false;
      }
    },

  }
};
</script>

<style lang="scss" scoped>
/* 1. 基础容器 */
.art-data-center {
  padding: 20px;
  background-color: var(--app-main-bg) !important;
  min-height: calc(100vh - 84px);
}

/* 2. 搜索区 */
.search-zone {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(12px);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  border: 1px solid var(--card-border);
  ::v-deep .el-form-item__label { color: var(--text-main); }
  .s-label { font-size: 12px; color: var(--text-main); margin-right: 5px;}
}

.filter-row { display: flex; flex-wrap: wrap; gap: 15px; margin-bottom: 10px; }
.flex-between { display: flex; width: 100%; justify-content: space-between; align-items: flex-end; }
.w-180 { width: 180px; }
.w-240 { width: 240px; }
.switches { display: flex; align-items: center; gap: 15px; }
.btns { display: flex; gap: 8px; }

/* 3. 表格区 */
.table-zone {
  background: rgba(255, 255, 255, 0.02);
  border-radius: 12px;
  border: 1px solid var(--card-border);
  padding: 15px;
  ::v-deep .art-table-v3 {
    background: var(--card-bg, rgba(255, 255, 255, 0.05)) !important;
    th { background: rgba(0,0,0,0.05) !important; color: var(--text-title); }
    td { 
      border-bottom: 1px solid var(--card-border);
      background: var(--card-bg, rgba(255, 255, 255, 0.02)) !important;
    }
  }
}

.ip-tag-modern {
  background: rgba(var(--current-theme-rgb), 0.1);
  color: var(--current-theme);
  padding: 2px 10px; border-radius: 20px; font-weight: 600; font-size: 11px;
}

/* 数据详情列样式优化 */
.data-steps-wrapper {
  padding: 6px 0;
}

.data-steps-scroll {
  overflow-x: auto;
  white-space: nowrap;
  padding-bottom: 4px;
  
  /* 隐藏滚动条但保留功能 */
  &::-webkit-scrollbar {
    height: 4px;
  }
  
  &::-webkit-scrollbar-track {
    background: rgba(255, 255, 255, 0.05);
    border-radius: 2px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.2);
    border-radius: 2px;
  }
  
  &::-webkit-scrollbar-thumb:hover {
    background: var(--current-theme);
  }
}

.data-steps {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
}

.data-step-item {
  flex: 0 0 auto;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.data-step-tag {
  display: inline-flex;
  align-items: center;
  border: 1px solid var(--card-border);
  border-radius: 6px;
  padding: 4px 10px;
  font-size: 11px;
  background: var(--card-bg, rgba(255, 255, 255, 0.02));
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  min-width: 100px;
  justify-content: space-between;
  
  &:hover {
    border-color: var(--current-theme);
    background: var(--card-bg, rgba(255, 255, 255, 0.05));
    box-shadow: 0 2px 4px rgba(var(--current-theme-rgb), 0.1);
  }
  
  .step-name {
    color: var(--text-main);
    margin-right: 8px;
    font-weight: 500;
    font-size: 11px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    max-width: 120px;
  }
  
  .step-count {
    background: var(--current-theme);
    color: #fff;
    border-radius: 10px;
    padding: 1px 6px;
    font-size: 10px;
    font-weight: 600;
    min-width: 16px;
    text-align: center;
    line-height: 14px;
    flex-shrink: 0;
  }
}

.data-step-more {
  flex: 0 0 auto;
  white-space: nowrap;
}

.data-step-more-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1px solid var(--card-border);
  border-radius: 6px;
  padding: 4px 10px;
  font-size: 11px;
  color: var(--text-muted);
  background: var(--card-bg, rgba(255, 255, 255, 0.02));
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  min-width: 60px;
  
  &:hover {
    border-color: var(--current-theme);
    color: var(--current-theme);
    background: var(--card-bg, rgba(255, 255, 255, 0.05));
    box-shadow: 0 2px 4px rgba(var(--current-theme-rgb), 0.1);
  }
}

.no-data-tip {
  color: var(--text-muted);
  font-size: 12px;
  padding: 10px 0;
  font-style: italic;
  opacity: 0.7;
}

/* 数据详情悬浮框样式 */
.data-details-trigger {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border: 1px solid var(--card-border);
  border-radius: 6px;
  background: var(--card-bg, rgba(255, 255, 255, 0.02));
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 12px;
  color: var(--text-main);
  width: fit-content;
  
  &:hover {
    border-color: var(--current-theme);
    background: var(--current-theme);
    color: white;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  }
  
  i {
    font-size: 14px;
    transition: transform 0.2s ease;
  }
  
  &:hover i {
    transform: scale(1.1);
  }
}

.steps-count {
  font-weight: 500;
}

/* 悬浮框样式 */
.data-details-popover {
  border: 1px solid var(--current-theme) !important;
  border-radius: 8px !important;
  background: var(--card-bg, rgba(255, 255, 255, 0.98)) !important;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2) !important;
  padding: 0 !important;
  overflow: hidden !important;
}

.popover-content {
  width: 100%;
}

.popover-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 16px;
  border-bottom: 2px solid var(--current-theme);
  background: var(--current-theme);
  
  h4 {
    margin: 0;
    font-size: 15px;
    font-weight: 600;
    color: white;
  }
  
  .step-total {
    font-size: 12px;
    color: rgba(255, 255, 255, 0.8);
  }
}

.popover-body {
  padding: 16px;
  max-height: 450px;
  overflow-y: auto;
  
  &::-webkit-scrollbar {
    width: 6px;
  }
  
  &::-webkit-scrollbar-track {
    background: var(--card-bg, rgba(255, 255, 255, 0.05));
    border-radius: 3px;
  }
  
  &::-webkit-scrollbar-thumb {
    background: var(--current-theme);
    border-radius: 3px;
    
    &:hover {
      background: var(--current-theme);
      opacity: 0.8;
    }
  }
}

.step-item {
  margin-bottom: 16px;
  padding: 12px;
  border: 2px solid var(--card-border);
  border-radius: 8px;
  background: var(--card-bg, rgba(255, 255, 255, 0.02));
  transition: all 0.3s ease;
  
  &:hover {
    border-color: var(--current-theme);
    background: var(--card-bg, rgba(255, 255, 255, 0.05));
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  }
  
  &:last-child {
    margin-bottom: 0;
  }
}

.step-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
  
  .step-index {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 24px;
    height: 24px;
    border-radius: 50%;
    background: var(--current-theme);
    color: white;
    font-size: 12px;
    font-weight: 600;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }
  
  .step-name {
    flex: 1;
    font-size: 14px;
    font-weight: 600;
    color: var(--text-main);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .step-data-count {
    font-size: 12px;
    color: var(--current-theme);
    font-weight: 500;
    background: rgba(0, 122, 255, 0.1);
    padding: 2px 8px;
    border-radius: 10px;
  }
}

.step-data {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 2px dashed var(--card-border);
}

.data-item {
  margin-bottom: 10px;
  padding: 10px;
  border: 1px solid var(--card-border);
  border-radius: 6px;
  background: var(--card-bg, rgba(255, 255, 255, 0.03));
  transition: all 0.3s ease;
  
  &:hover {
    border-color: var(--current-theme);
    background: var(--card-bg, rgba(255, 255, 255, 0.06));
  }
  
  &:last-child {
    margin-bottom: 0;
  }
}

.data-item-header {
  font-size: 12px;
  color: var(--current-theme);
  margin-bottom: 8px;
  font-weight: 600;
  background: rgba(0, 122, 255, 0.1);
  padding: 2px 8px;
  border-radius: 4px;
  display: inline-block;
}

.data-item-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.data-row {
  display: flex;
  gap: 12px;
  font-size: 13px;
  align-items: flex-start;
  
  .data-key {
    min-width: 90px;
    flex-shrink: 0;
    color: var(--text-main);
    font-weight: 600;
    background: rgba(0, 0, 0, 0.05);
    padding: 2px 6px;
    border-radius: 4px;
  }
  
  .data-value {
    flex: 1;
    color: var(--text-main);
    font-weight: 500;
    word-break: break-all;
    overflow-wrap: break-word;
    line-height: 1.5;
    background: rgba(0, 122, 255, 0.05);
    padding: 2px 6px;
    border-radius: 4px;
  }
}

/* 操作栏样式优化 */
.op-group {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
}

.last-man {
  font-size: 10px;
  color: var(--text-muted);
  text-align: center;
  line-height: 1.2;
}

.icons {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* 4. Popover 样式优化（全局加固） */
.pop-content {
  padding: 10px;
  .pop-title {
    color: var(--current-theme); font-weight: bold; margin-bottom: 10px;
    border-bottom: 1px solid var(--card-border); padding-bottom: 5px;
  }
  .data-item {
    background: rgba(255,255,255,0.03); border: 1px solid var(--card-border);
    padding: 8px; border-radius: 4px; margin-bottom: 8px;
    .data-item-header { font-size: 10px; color: var(--text-muted); margin-bottom: 5px; }
  }
  .pop-kv {
    font-size: 12px; display: flex; margin-bottom: 3px;
    .k { color: var(--text-muted); width: 70px; flex-shrink: 0; }
    .v { color: var(--text-main); word-break: break-all; }
  }
}

/* 5. 弹窗样式优化：解决透明背景问题 */
::v-deep .preview-dialog-v3 {
  /* 强制背景色，防止某些主题下变为透明 */
  background: var(--card-bg, #ffffff) !important;
  box-shadow: 0 15px 50px rgba(0,0,0,0.3) !important;
  border-radius: 16px;
  overflow: hidden;

  /* 适配深色主题模式下的背景回退 */
  [data-theme='dark'] & {
    background: #1d1e23 !important;
  }

  .el-dialog__header { display: none; }
  .el-dialog__body { padding: 0; color: var(--text-main); }

  .m-body-v3 {
    padding: 30px;
    background: var(--card-bg, #ffffff);

    .base-info-grid {
      display: grid; grid-template-columns: 1fr 1fr; gap: 15px; margin-bottom: 30px;
      .info-cell {
        background: rgba(0,0,0,0.03); padding: 12px; border-radius: 8px; border: 1px solid var(--card-border);
        label { color: var(--text-muted); font-size: 11px; display: block; margin-bottom: 4px; }
        span { color: var(--text-title); font-weight: bold; font-size: 13px; }
        &.full-width { grid-column: span 2; }
      }
    }

    /* 左右布局核心 */
    .data-card-layout {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      gap: 25px;
      padding-top: 10px;
    }

    .bank-card-container {
      flex: 0 0 340px;
    }

    .bank-card-visual {
      width: 340px; height: 210px;
      background: linear-gradient(135deg, #1e293b 0%, #020617 100%);
      border-radius: 15px; padding: 25px; color: #fff; position: relative;
      box-shadow: 0 12px 30px rgba(0,0,0,0.2);
      .card-chip { width: 48px; height: 35px; background: linear-gradient(135deg, #fcd34d, #b45309); border-radius: 6px; }
      .card-brand { position: absolute; right: 25px; top: 25px; font-size: 18px; font-weight: bold; italic: true; }
      .card-number { margin-top: 45px; font-size: 20px; letter-spacing: 2px; font-family: 'Courier New', monospace; }
      .card-bottom {
        display: flex; justify-content: space-between; margin-top: 35px;
        label { font-size: 9px; opacity: 0.6; display: block; }
        span { font-size: 12px; font-weight: bold; }
      }
    }

    .step-list-container {
      flex: 1;
      min-width: 0;
      background: rgba(0,0,0,0.02);
      border-radius: 12px;
      padding: 15px;
      border: 1px solid var(--card-border);
      max-height: 250px;
      overflow-y: auto;

      .side-title {
        font-weight: bold; font-size: 14px; margin-bottom: 15px; color: var(--text-title);
        display: flex; align-items: center;
        &::before { content: ''; width: 4px; height: 14px; background: var(--current-theme); margin-right: 8px; border-radius: 2px; }
      }

      .vertical-steps {
        display: flex; flex-direction: column; gap: 10px;
      }

      .step-btn-modern {
        width: 100%; display: flex; align-items: center; justify-content: flex-start;
        padding: 10px 15px; background: var(--app-main-bg); border: 1px solid var(--card-border);
        transition: all 0.3s;
        &:hover { border-color: var(--current-theme); background: rgba(var(--current-theme-rgb), 0.05); }
        .btn-text { flex: 1; text-align: left; margin-left: 10px; font-size: 13px; }
        .btn-badge { margin-left: 10px; }
      }
    }
  }
}

.pager-modern { margin-top: 20px; display: flex; justify-content: flex-end; }
.theme-btn { background: var(--current-theme) !important; border-color: var(--current-theme) !important; color: #fff; }
</style>
