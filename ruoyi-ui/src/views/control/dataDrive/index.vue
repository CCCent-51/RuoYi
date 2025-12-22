<template>
  <div class="art-data-center">
    <div class="glow-orb orb-1"></div>
    <div class="glow-orb orb-2"></div>

    <div class="main-content">
      <section class="glass-panel search-zone">
        <div class="zone-header">
          <div class="title-group">
            <span class="logic-label">CORE NETWORK MONITOR</span>
            <h1 class="main-title"><i class="el-icon-cpu"></i> 数据中心</h1>
          </div>
          <div class="action-cluster">
            <div class="action-item" @click="handleExport"><i class="el-icon-share"></i> 导出</div>
            <div class="action-item danger" @click="handleDeleteAll"><i class="el-icon-refresh"></i> 清空</div>
          </div>
        </div>

        <el-form :model="searchForm" class="art-grid-form">
          <div class="flex-wrap-container">
            <div class="form-unit">
              <span class="unit-tag">DOMAIN / IP</span>
              <el-input v-model="searchForm.domain" placeholder="查询目标" class="minimal-input"></el-input>
            </div>
            <div class="form-unit">
              <span class="unit-tag">CARD BIN</span>
              <el-input v-model="searchForm.cardFilter" placeholder="6位卡头" class="minimal-input"></el-input>
            </div>
            <div class="form-unit">
              <span class="unit-tag">METADATA</span>
              <el-input v-model="searchForm.dataDetail" placeholder="全局模糊搜索" class="minimal-input"></el-input>
            </div>
            <div class="form-unit date-unit">
              <span class="unit-tag">TIMELINE</span>
              <el-date-picker
                v-model="searchForm.searchTime"
                type="datetimerange"
                range-separator="-"
                start-placeholder="开始时间"
                end-placeholder="结束时间"
                class="minimal-date-picker"
              ></el-date-picker>
            </div>
          </div>

          <div class="form-sub-row">
            <div class="switch-group">
              <el-checkbox v-model="searchForm.onlyLogin">仅登录</el-checkbox>
              <el-checkbox v-model="searchForm.onlyShowCard">仅填卡</el-checkbox>
              <el-checkbox v-model="searchForm.onlySMS">仅验证码</el-checkbox>
            </div>
            <button class="action-btn-main" @click.prevent="handleSearch">
              <span class="btn-text">执行全局检索</span>
              <i class="el-icon-right"></i>
            </button>
          </div>
        </el-form>
      </section>

      <section class="table-container">
        <el-table :data="tableData" v-loading="loading" row-class-name="art-row" class="minimal-table">
          <el-table-column type="selection" width="55"></el-table-column>

          <el-table-column label="编号" width="70">
            <template slot-scope="scope"><span class="id-mono">#{{ scope.row.id }}</span></template>
          </el-table-column>

          <el-table-column label="来源节点" width="180">
            <template slot-scope="scope">
              <div class="node-cell">
                <span class="domain-main">{{ scope.row.domain }}</span>
                <span class="ip-sub">{{ scope.row.ip }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="用户代理 (AGENT)" min-width="250">
            <template slot-scope="scope">
              <div class="ua-box">{{ scope.row.ua }}</div>
            </template>
          </el-table-column>

          <el-table-column label="流程监控" width="240">
            <template slot-scope="scope">
              <div class="step-line">
                <div class="step-pill" v-if="scope.row.dataDetails.step1">
                  在登录页 <span class="badge">2</span>
                </div>
                <div class="step-pill active" v-if="scope.row.dataDetails.step3">
                  在填卡页 <span class="badge">4</span>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="创建时间" width="180" align="center">
            <template slot-scope="scope">
              <span class="time-txt-mono">{{ scope.row.createTime }}</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="100" align="right" fixed="right">
            <template slot-scope="scope">
              <div class="action-btns">
                <div class="btn-circle-ui" @click="handleViewDetail(scope.row)"><i class="el-icon-monitor"></i></div>
                <div class="btn-circle-ui danger" @click="handleSingleDelete"><i class="el-icon-close"></i></div>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </section>
    </div>

    <el-dialog :visible.sync="dialogVisible" width="600px" custom-class="art-light-dialog" :append-to-body="true" center>
      <div v-if="currentRow" class="inspector-wrap">
        <header class="ins-header">
          <span class="ins-badge">DEEP ANALYSIS</span>
          <h2 class="ins-title">数据包深度解析</h2>
        </header>

        <div class="ins-grid">
          <div class="grid-box">
            <label>SOURCE HOST</label>
            <p>{{ currentRow.domain }}</p>
          </div>
          <div class="grid-box">
            <label>CLIENT IP</label>
            <p class="highlight-text">{{ currentRow.ip }}</p>
          </div>
        </div>

        <div class="terminal-container">
          <div class="terminal-bar"><span>FINGERPRINT DATA</span></div>
          <div class="terminal-content">{{ currentRow.ua }}</div>
        </div>

        <div class="asset-card-preview" v-if="currentRow.dataDetails.step3">
          <div class="card-inner">
            <div class="card-top">
              <div class="chip"></div>
              <span class="card-brand">CREDIT CARD</span>
            </div>
            <div class="card-mid">{{ formatCard(currentRow.dataDetails.step3.data.card) }}</div>
            <div class="card-bot">
              <div class="bot-unit"><span>HOLDER</span><p>{{ currentRow.dataDetails.step3.data.holder }}</p></div>
              <div class="bot-unit"><span>EXPIRES</span><p>{{ currentRow.dataDetails.step3.data.exp }}</p></div>
              <div class="bot-unit"><span>CVV</span><p>{{ currentRow.dataDetails.step3.data.cvv }}</p></div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      loading: false, dialogVisible: false, currentRow: null,
      searchForm: { domain: '', cardFilter: '', dataDetail: '', searchTime: [], onlyLogin: false, onlyShowCard: false, onlySMS: false },
      tableData: [
        {
          id: 60, domain: 'rvsuy.cyou', ip: '153.242.50.3', createTime: '2025-12-08 09:08:02',
          ua: 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.6 Safari/605.1.15',
          dataDetails: {
            step1: { data: { user: 'boo1961@docomo.ne.jp', pass: 'goma1954b' } },
            step3: { data: { card: '3587510107500251', holder: 'フジモト ヒロシ', cvv: '0251', exp: '11/30' } }
          }
        }
      ]
    }
  },
  methods: {
    handleViewDetail(row) { this.currentRow = row; this.dialogVisible = true; },
    formatCard(n) { return n ? n.replace(/(\d{4})/g, '$1 ').trim() : '**** **** **** ****'; },
    handleSearch() { this.loading = true; setTimeout(() => this.loading = false, 600); },
    resetSearchForm() { this.searchForm = { domain: '', cardFilter: '', dataDetail: '', searchTime: [], onlyLogin: false, onlyShowCard: false, onlySMS: false }; },
    handleSingleDelete() { this.$message.success('记录已移除'); },
    handleExport() {}, handleDeleteAll() {}
  }
}
</script>

<style lang="scss" scoped>
/* 全局背景 */
.art-data-center {
  background: #F8FAFD; min-height: 100vh; padding: 35px; position: relative; overflow: hidden;
  color: #334155; font-family: 'Inter', system-ui, sans-serif;
}

.glow-orb {
  position: absolute; border-radius: 50%; filter: blur(100px); opacity: 0.5; z-index: 0;
  &.orb-1 { width: 600px; height: 600px; background: #E0E7FF; top: -150px; right: -100px; }
  &.orb-2 { width: 500px; height: 500px; background: #F5F3FF; bottom: -100px; left: -100px; }
}

.main-content { max-width: 1440px; margin: 0 auto; position: relative; z-index: 1; }

/* 玻璃面板 */
.glass-panel {
  background: rgba(255, 255, 255, 0.7); backdrop-filter: blur(20px);
  border: 1px solid #FFFFFF; border-radius: 24px;
  padding: 30px; margin-bottom: 30px; box-shadow: 0 10px 40px rgba(0,0,0,0.03);
}

.zone-header {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px;
  .logic-label { font-size: 10px; font-weight: 900; color: #94A3B8; letter-spacing: 3px; }
  .main-title { font-size: 24px; font-weight: 800; color: #1E293B; margin-top: 5px; }
  .action-cluster {
    display: flex; gap: 20px;
    .action-item { font-size: 12px; font-weight: 700; color: #94A3B8; cursor: pointer; &:hover { color: #3B82F6; } &.danger:hover { color: #EF4444; } }
  }
}

/* 搜索表单布局 */
.flex-wrap-container {
  display: flex; flex-wrap: wrap; gap: 20px; margin-bottom: 25px;
  .form-unit {
    flex: 1; min-width: 200px;
    &.date-unit { flex: 2; min-width: 400px; }
    .unit-tag { font-size: 10px; font-weight: 800; color: #94A3B8; margin-bottom: 8px; display: block; }
  }
}

.minimal-input ::v-deep .el-input__inner {
  background: #F1F5F9 !important; border: 1px solid #E2E8F0 !important;
  color: #1E293B; border-radius: 12px; height: 45px; font-weight: 600;
  &:focus { border-color: #3B82F6 !important; background: #fff !important; }
}

.minimal-date-picker {
  background: #F1F5F9 !important; border: 1px solid #E2E8F0 !important;
  border-radius: 12px !important; width: 100% !important;
  ::v-deep .el-range-input { background: transparent !important; color: #1E293B !important; font-weight: 600; }
}

.form-sub-row {
  display: flex; justify-content: space-between; align-items: center; padding-top: 20px; border-top: 1px solid #F1F5F9;
  ::v-deep .el-checkbox__label { color: #64748B; font-weight: 600; }
}

.action-btn-main {
  background: #1E293B; color: #fff; border: none; padding: 12px 30px; border-radius: 12px;
  font-weight: 700; cursor: pointer; display: flex; align-items: center; gap: 10px; transition: 0.3s;
  &:hover { background: #3B82F6; transform: translateY(-2px); box-shadow: 0 10px 20px rgba(59, 130, 246, 0.2); }
}

/* 表格样式 */
.minimal-table {
  background: transparent !important;
  ::v-deep th { background: transparent !important; color: #94A3B8; font-size: 11px; font-weight: 800; border: none; padding: 15px 0; }
  ::v-deep .art-row {
    background: #FFFFFF !important; transition: 0.3s;
    td { border-bottom: 10px solid #F8FAFD !important; padding: 15px 0; }
    &:hover { transform: translateY(-3px); box-shadow: 0 12px 30px rgba(0,0,0,0.06); td { background: #fff !important; } }
  }
}

.id-mono { font-family: 'JetBrains Mono', monospace; color: #CBD5E1; font-weight: 700; }
.domain-main { display: block; font-weight: 800; color: #1E293B; }
.ip-sub { font-size: 11px; color: #3B82F6; font-family: monospace; font-weight: 700; }
.ua-box { font-size: 12px; color: #94A3B8; max-width: 300px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

/* 流程监控 */
.step-line {
  display: flex; gap: 8px;
  .step-pill {
    background: #F1F5F9; padding: 4px 12px; border-radius: 20px; font-size: 11px; color: #64748B; font-weight: 700;
    .badge { margin-left: 5px; opacity: 0.5; }
    &.active { background: #E0F2FE; color: #0284C7; .badge { opacity: 1; } }
  }
}

/* 创建时间字体美化 */
.time-txt-mono { font-family: 'JetBrains Mono', monospace; font-size: 12px; color: #64748B; font-weight: 500; }

.action-btns {
  display: flex; gap: 10px; justify-content: flex-end;
  .btn-circle-ui {
    width: 34px; height: 34px; background: #F8FAFC; border: 1px solid #E2E8F0; border-radius: 50%;
    display: flex; align-items: center; justify-content: center; cursor: pointer; color: #64748B; transition: 0.3s;
    &:hover { background: #1E293B; color: #fff; border-color: #1E293B; }
    &.danger:hover { background: #EF4444; border-color: #EF4444; }
  }
}

/* 弹窗样式 */
::v-deep .art-light-dialog {
  border-radius: 28px !important; box-shadow: 0 40px 80px rgba(0,0,0,0.1) !important;
  .el-dialog__header { display: none; }
}

.ins-badge { font-size: 10px; font-weight: 900; color: #3B82F6; letter-spacing: 2px; }
.ins-title { color: #1E293B; margin: 10px 0 30px; font-size: 22px; font-weight: 800; }

.ins-grid {
  display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 25px;
  .grid-box {
    background: #F8FAFC; padding: 18px; border-radius: 16px;
    label { font-size: 10px; color: #94A3B8; font-weight: 800; display: block; margin-bottom: 6px; }
    p { font-weight: 700; color: #1E293B; margin: 0; }
    .highlight-text { color: #3B82F6; }
  }
}

.terminal-container {
  background: #1E293B; border-radius: 16px; overflow: hidden; margin-bottom: 25px;
  .terminal-bar { background: rgba(255,255,255,0.05); padding: 10px 20px; font-size: 10px; color: #94A3B8; font-weight: 800; }
  .terminal-content { padding: 20px; font-family: 'JetBrains Mono'; font-size: 12px; color: #E2E8F0; line-height: 1.6; }
}

/* 卡片预览 */
.asset-card-preview {
  .card-inner {
    background: linear-gradient(135deg, #1E293B 0%, #334155 100%);
    padding: 30px; border-radius: 20px; color: #fff; box-shadow: 0 20px 40px rgba(0,0,0,0.2);
    .card-top { display: flex; justify-content: space-between; .chip { width: 45px; height: 32px; background: #FBBF24; border-radius: 6px; } .card-brand { font-size: 10px; font-weight: 900; opacity: 0.5; } }
    .card-mid { font-size: 24px; font-family: 'JetBrains Mono'; letter-spacing: 4px; text-align: center; margin: 35px 0; }
    .card-bot { display: flex; justify-content: space-between; .bot-unit { span { font-size: 9px; opacity: 0.4; } p { font-size: 12px; font-weight: 800; margin-top: 3px; } } }
  }
}
</style>
