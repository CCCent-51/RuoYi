<template>
  <div class="art-data-center">
    <div class="glow-orb orb-1"></div>
    <div class="glow-orb orb-2"></div>

    <div class="main-content">
      <section class="glass-panel search-zone">
        <el-form :model="searchForm" class="compact-grid-form">
          <div class="form-row-top">
            <div class="input-grid">
              <div class="form-unit">
                <span class="unit-tag">域名 / IP</span>
                <el-input v-model="searchForm.domain" placeholder="查询目标" class="minimal-input"></el-input>
              </div>
              <div class="form-unit">
                <span class="unit-tag">卡头过滤</span>
                <el-input v-model="searchForm.cardFilter" placeholder="6位卡头" class="minimal-input"></el-input>
              </div>
              <div class="form-unit">
                <span class="unit-tag">数据详情</span>
                <el-input v-model="searchForm.dataDetail" placeholder="模糊搜索" class="minimal-input"></el-input>
              </div>
              <div class="form-unit date-range-unit">
                <span class="unit-tag">时间范围</span>
                <el-date-picker v-model="searchForm.searchTime" type="datetimerange" range-separator="-"
                                start-placeholder="开始时间" end-placeholder="结束时间"
                                class="minimal-date-picker"></el-date-picker>
              </div>
            </div>
          </div>

          <div class="form-row-bottom">
            <div class="filter-chips">
              <div class="chip-item" :class="{ active: searchForm.onlyLogin }" @click="searchForm.onlyLogin = !searchForm.onlyLogin">
                <i class="el-icon-user"></i> 仅登录
              </div>
              <div class="chip-item" :class="{ active: searchForm.onlyShowCard }" @click="searchForm.onlyShowCard = !searchForm.onlyShowCard">
                <i class="el-icon-credit-card"></i> 仅填卡
              </div>
              <div class="chip-item" :class="{ active: searchForm.onlySMS }" @click="searchForm.onlySMS = !searchForm.onlySMS">
                <i class="el-icon-message"></i> 仅验证码
              </div>
            </div>

            <div class="btn-group">
              <el-button plain round size="small" @click="resetSearchForm">重置条件</el-button>
              <el-button type="warning" plain round size="small">导出数据</el-button>
              <button class="action-btn-main" @click.prevent="handleSearch">
                <span class="btn-text">立即执行查询</span>
                <i class="el-icon-search"></i>
              </button>
              <el-button type="danger" plain round size="small" @click="resetForm">清空表格</el-button>
            </div>
          </div>
        </el-form>
      </section>

      <section class="table-scroll-wrapper">
        <el-table :data="tableData" v-loading="loading" row-class-name="art-row" class="minimal-table" style="width: 100%">
          <el-table-column type="selection" width="55"></el-table-column>
          <el-table-column label="编号" width="70"><template slot-scope="scope"><span class="id-mono">#{{ scope.row.id }}</span></template></el-table-column>
          <el-table-column label="域名" min-width="140"><template slot-scope="scope"><span class="domain-text-bold">{{ scope.row.domain }}</span></template></el-table-column>
          <el-table-column label="IP地址" min-width="140"><template slot-scope="scope"><span class="ip-badge-sharp">{{ scope.row.ip }}</span></template></el-table-column>
          <el-table-column label="UA" min-width="250"><template slot-scope="scope"><div class="ua-display-full">{{ scope.row.ua }}</div></template></el-table-column>

          <el-table-column label="数据详情" width="280">
            <template slot-scope="scope">
              <div class="img-style-flow">
                <div v-for="(step, idx) in scope.row.steps" :key="idx" class="flow-row-item">
                  <el-popover placement="left" width="300" trigger="hover" :open-delay="100" transition="el-fade-in-linear" popper-class="art-kv-mini-popper">
                    <div class="kv-card-pop">
                      <div class="kv-header">{{ step.pageName }}</div>
                      <div class="kv-body">
                        <div v-for="(v, k) in step.data" :key="k" class="kv-entry">
                          <span class="entry-key">{{ k }}</span>
                          <span class="entry-val">{{ k === 'card' ? formatCard(v) : v }}</span>
                        </div>
                      </div>
                    </div>
                    <div slot="reference" class="dual-tag-container">
                      <span class="tag-label" :class="{ 'is-active': step.isCurrent }">{{ step.pageName }}</span>
                      <span class="tag-value">查看更多{{ Object.keys(step.data).length }}</span>
                    </div>
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="时间" width="160" align="center"><template slot-scope="scope"><span class="time-txt-mono">{{ scope.row.createTime }}</span></template></el-table-column>
          <el-table-column label="操作" width="120" align="right" fixed="right">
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

    <el-dialog :visible.sync="dialogVisible" width="700px" custom-class="art-preview-modal" :append-to-body="true">
      <div v-if="currentRow" class="inspector-wrap">
        <header class="modal-head">
          <span>档案流水预览</span>
          <i class="el-icon-close" @click="dialogVisible = false"></i>
        </header>

        <div class="modal-scroll-body">
          <div class="preview-info-grid">
            <div class="p-item"><label>编号</label><p>#{{ currentRow.id }}</p></div>
            <div class="p-item"><label>目标域名</label><p>{{ currentRow.domain }}</p></div>
            <div class="p-item"><label>来源 IP</label><p class="blue-p">{{ currentRow.ip }}</p></div>
          </div>
          <div class="preview-item"><label>User-Agent</label><p class="ua-p">{{ currentRow.ua }}</p></div>
          <div class="preview-item"><label>环境指纹</label><div class="device-json-box">{{ deviceJson }}</div></div>

          <div class="preview-item">
            <label>行为轨迹数据</label>
            <div class="preview-data-layout">
              <div v-for="step in currentRow.steps.filter(s => s.pageName.includes('登录'))" :key="step.pageName" class="step-line">
                <el-popover placement="top" width="280" trigger="hover" :open-delay="100" popper-class="art-kv-mini-popper">
                  <div class="kv-card-pop">
                    <div class="kv-header">{{ step.pageName }}</div>
                    <div class="kv-body">
                      <div v-for="(v, k) in step.data" :key="k" class="kv-entry">
                        <span class="entry-key">{{ k }}</span>
                        <span class="entry-val">{{ v }}</span>
                      </div>
                    </div>
                  </div>
                  <div slot="reference" class="dual-tag-container">
                    <span class="tag-label">{{ step.pageName }}</span>
                    <span class="tag-value">查看更多{{ Object.keys(step.data).length }}</span>
                  </div>
                </el-popover>
              </div>

              <div class="card-side-layout" v-if="cardInfo">
                <div class="visual-card-model">
                  <div class="c-top">
                    <div class="chip"></div>
                    <div class="logo">{{ cardInfo.card.startsWith('4') ? 'VISA' : 'JCB' }}</div>
                  </div>
                  <div class="c-num">{{ formatCard(cardInfo.card) }}</div>
                  <div class="c-foot">
                    <div class="f-u"><span>HOLDER</span><p style="color: white">{{ cardInfo.holder }}</p></div>
                    <div class="f-u"><span>CVV</span><p style="color: white">{{ cardInfo.cvv }}</p></div>
                    <div class="f-u"><span>EXP</span><p style="color: white">{{ cardInfo.exp }}</p></div>
                  </div>
                </div>

                <div class="side-info-tags">
                  <div v-for="step in currentRow.steps.filter(s => !s.pageName.includes('登录'))" :key="step.pageName">
                    <el-popover placement="right" width="280" trigger="hover" :open-delay="100" popper-class="art-kv-mini-popper">
                      <div class="kv-card-pop">
                        <div class="kv-header">{{ step.pageName }}</div>
                        <div class="kv-body">
                          <div v-for="(v, k) in step.data" :key="k" class="kv-entry">
                            <span class="entry-key">{{ k }}</span>
                            <span class="entry-val">{{ k === 'card' ? formatCard(v) : v }}</span>
                          </div>
                        </div>
                      </div>
                      <div slot="reference" class="dual-tag-container">
                        <span class="tag-label" :class="{ 'is-active': step.isCurrent }">{{ step.pageName }}</span>
                        <span class="tag-value">查看更多{{ Object.keys(step.data).length }}</span>
                      </div>
                    </el-popover>
                  </div>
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
export default {
  data() {
    return {
      loading: false, dialogVisible: false, currentRow: null,
      searchForm: { domain: '', cardFilter: '', dataDetail: '', searchTime: [], onlyLogin: false, onlyShowCard: false, onlySMS: false },
      deviceJson: '{ "标签": "pc", "是否为PC": true, "宽度": 1536, "高度": 730, "版本": "537.36" }',
      tableData: [
        {
          id: 74, domain: '51chk.com', ip: '153.171.136.86', createTime: '2025-12-21 21:08:02',
          ua: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/139.0.0.0 Safari/537.36',
          steps: [
            {pageName: '在登录页', isCurrent: false, data: {userId: '09045821142', password: 'gfdf121fd'}},
            {pageName: '在填卡页', isCurrent: true, data: {card: '4980002783322581', holder: 'DADADADA', cvv: '000', exp: '11/29'}},
            {pageName: '验证码页', isCurrent: false, data: {code: '882912'}}
          ]
        }
      ]
    }
  },
  computed: {
    cardInfo() { return this.currentRow?.steps.find(s => s.data?.card)?.data; }
  },
  methods: {
    handleViewDetail(row) { this.currentRow = row; this.dialogVisible = true; },
    formatCard(n) { return n ? n.replace(/(\d{4})/g, '$1 ').trim() : ''; },
    handleSearch() { this.loading = true; setTimeout(() => this.loading = false, 500); },
    resetForm() { this.tableData = [] },
    resetSearchForm() { this.searchForm = { domain: '', cardFilter: '', dataDetail: '', searchTime: [], onlyLogin: false, onlyShowCard: false, onlySMS: false }; },
    handleSingleDelete() { this.$message.success('已移除'); }
  }
}
</script>

<style lang="scss" scoped>
/* 容器 */
.art-data-center { background: #F8FAFD; min-height: 100vh; padding: 35px; position: relative; }
.glow-orb { position: absolute; border-radius: 50%; filter: blur(100px); opacity: 0.5; z-index: 0; &.orb-1 { width: 600px; height: 600px; background: #E0E7FF; top: -150px; right: -100px; } &.orb-2 { width: 500px; height: 500px; background: #F5F3FF; bottom: -100px; left: -100px; } }
.main-content { max-width: 1600px; margin: 0 auto; position: relative; z-index: 1; }
.glass-panel { background: rgba(255, 255, 255, 0.8); backdrop-filter: blur(20px); border: 1px solid #FFFFFF; border-radius: 20px; padding: 25px; margin-bottom: 25px; box-shadow: 0 8px 30px rgba(0,0,0,0.03); }

/* 搜索布局：明确的两行结构 */
.compact-grid-form {
  .form-row-top {
    margin-bottom: 25px;
    .input-grid {
      display: grid; grid-template-columns: 1fr 1fr 1fr 1.5fr; gap: 20px;
      .form-unit .unit-tag { font-size: 11px; font-weight: 800; color: #94A3B8; margin-bottom: 6px; display: block; }
    }
  }
  .form-row-bottom {
    display: flex; justify-content: space-between; align-items: center; border-top: 1px solid #F1F5F9; padding-top: 20px;
    .btn-group { display: flex; gap: 10px; }
  }
}

/* 切换芯片样式 */
.filter-chips {
  display: flex; gap: 10px;
  .chip-item {
    padding: 8px 16px; border-radius: 8px; background: #F1F5F9; color: #64748B;
    font-size: 13px; font-weight: 800; cursor: pointer; transition: all 0.2s; border: 1px solid #E2E8F0;
    display: flex; align-items: center; gap: 6px;
    &:hover { background: #E2E8F0; }
    &.active { background: #4ADE80; color: #fff; border-color: #4ADE80; box-shadow: 0 4px 12px rgba(74, 222, 128, 0.25); }
  }
}

/* 表格标签 UI (还原图1) */
.img-style-flow { display: flex; flex-direction: column; gap: 8px; }
.dual-tag-container {
  display: inline-flex; align-items: center; border: 1px solid #E2E8F0; border-radius: 6px; overflow: hidden; height: 32px;
  .tag-label {
    padding: 0 12px; height: 100%; display: flex; align-items: center; font-size: 12px; font-weight: 700; background: #F1F5F9; color: #94A3B8; border-right: 1px solid #E2E8F0; min-width: 80px; justify-content: center;
    &.is-active { background: #4ADE80; color: #fff; border-right-color: rgba(255,255,255,0.2); }
  }
  .tag-value { padding: 0 12px; height: 100%; display: flex; align-items: center; font-size: 11px; font-weight: 700; background: #fff; color: #64748B; transition: all 0.2s; }
  &:hover .tag-value { color: #3B82F6; background: #F8FAFC; }
}

/* KV Popover */
.kv-card-pop {
  .kv-header { font-size: 13px; font-weight: 800; color: #1E293B; border-bottom: 1px solid #F1F5F9; padding-bottom: 8px; margin-bottom: 8px; }
  .kv-body { display: flex; flex-direction: column; gap: 4px; }
  .kv-entry {
    display: flex; align-items: stretch;
    .entry-key { background: #F8FAFC; color: #94A3B8; padding: 5px 10px; border-radius: 4px 0 0 4px; font-size: 11px; font-weight: 800; min-width: 85px; border: 1px solid #F1F5F9; }
    .entry-val { background: #fff; color: #334155; padding: 5px 10px; border-radius: 0 4px 4px 0; font-size: 11px; font-weight: 600; flex: 1; border: 1px solid #F1F5F9; border-left: none; word-break: break-all; }
  }
}

/* 预览样式 (图2) */
.preview-info-grid { display: flex; gap: 40px; margin-bottom: 20px; .p-item { flex: 1; } }
.card-side-layout {
  display: flex; align-items: center; gap: 40px; padding: 10px 0;
  .visual-card-model {
    width: 380px; height: 215px; border-radius: 16px; padding: 25px; color: #fff; background: linear-gradient(135deg, #1A202C 0%, #2D3748 100%);
    box-shadow: 0 15px 35px rgba(0,0,0,0.25); display: flex; flex-direction: column; justify-content: space-between;
    .c-top { display: flex; justify-content: space-between; .chip { width: 45px; height: 32px; background: #ECC94B; border-radius: 6px; } .logo { font-weight: 900; font-style: italic; font-size: 20px; } }
    .c-num { font-size: 22px; font-family: monospace; letter-spacing: 3px; text-align: center; }
    .c-foot { display: flex; justify-content: space-between; .f-u { span { font-size: 10px; opacity: 0.6; } p { font-size: 14px; font-weight: 800; margin-top: 4px; } } }
  }
  .side-info-tags { display: flex; flex-direction: column; gap: 12px; }
}

/* 通用 */
.minimal-input ::v-deep .el-input__inner { background: #F1F5F9 !important; border: 1px solid #E2E8F0 !important; border-radius: 8px; height: 42px; }
.action-btn-main { background: #1E293B; color: #fff; padding: 10px 24px; border-radius: 10px; font-weight: 700; border: none; cursor: pointer; display: flex; align-items: center; gap: 8px; font-size: 14px; }
.table-scroll-wrapper { background: #fff; border-radius: 16px; padding: 15px; box-shadow: 0 5px 20px rgba(0,0,0,0.02); }
.domain-text-bold { font-weight: 800; color: #1E293B; }
.ip-badge-sharp { background: #EFF6FF; color: #3B82F6; padding: 4px 10px; border-radius: 6px; font-family: monospace; font-weight: 700; font-size: 12px; }
.action-btns { display: flex; gap: 8px; justify-content: flex-end; .btn-circle-ui { width: 34px; height: 34px; background: #F8FAFC; border: 1px solid #E2E8F0; border-radius: 50%; display: flex; align-items: center; justify-content: center; cursor: pointer; color: #94A3B8; &:hover { background: #1E293B; color: #fff; } &.danger:hover { background: #EF4444; color: #fff; } } }

::v-deep .art-kv-mini-popper { padding: 12px !important; border-radius: 10px !important; box-shadow: 0 10px 30px rgba(0,0,0,0.12) !important; border: 1px solid #E2E8F0 !important; }
::v-deep .art-preview-modal {
  border-radius: 20px !important; .el-dialog__header { display: none; }
  .modal-head { display: flex; justify-content: space-between; padding: 25px; border-bottom: 1px solid #F1F5F9; span { font-weight: 800; font-size: 18px; color: #1E293B; } i { cursor: pointer; font-size: 18px; &:hover { color: #EF4444; } } }
  .modal-scroll-body { padding: 25px; max-height: 75vh; overflow-y: auto; .preview-item { margin-bottom: 20px; label { display: block; font-size: 11px; color: #94A3B8; font-weight: 800; text-transform: uppercase; margin-bottom: 6px; } p { margin: 0; font-weight: 700; color: #1E293B; &.blue-p { color: #3B82F6; } &.ua-p { font-size: 12px; line-height: 1.5; color: #475569; } } } .device-json-box { background: #F8FAFC; border: 1px solid #F1F5F9; padding: 15px; border-radius: 12px; font-size: 12px; color: #64748B; font-family: monospace; line-height: 1.6; } }
}
</style>
