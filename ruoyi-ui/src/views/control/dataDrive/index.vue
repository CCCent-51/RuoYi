<template>
  <div class="art-data-center">
    <div class="bg-glow"></div>

    <div class="main-content">
      <section class="glass-card search-zone">
        <div class="zone-header">
          <div class="zone-title"><i class="el-icon-aim"></i> 核心数据链路监测</div>
          <div class="action-bar-mini">
            <el-button type="text" icon="el-icon-upload2" @click="handleExport">导出</el-button>
            <el-button type="text" icon="el-icon-warning-outline">拉黑</el-button>
            <el-button type="text" icon="el-icon-refresh-right" class="danger-link" @click="handleDeleteAll">清空缓存</el-button>
          </div>
        </div>

        <el-form :model="searchForm" size="mini" class="art-compact-form">
          <div class="search-grid">
            <div class="grid-item">
              <label class="item-label">域名查询</label>
              <el-input v-model="searchForm.domain" placeholder="搜索域名/IP" class="art-input"></el-input>
            </div>
            <div class="grid-item">
              <label class="item-label">卡头特征</label>
              <el-input v-model="searchForm.cardFilter" placeholder="6位BIN" class="art-input"></el-input>
            </div>
            <div class="grid-item">
              <label class="item-label">详情搜索</label>
              <el-input v-model="searchForm.dataDetail" placeholder="内容关键词" class="art-input"></el-input>
            </div>
            <div class="grid-item date-item">
              <label class="item-label">时间跨度</label>
              <el-date-picker v-model="searchForm.searchTime" type="datetimerange" range-separator="→" class="art-date-picker"></el-date-picker>
            </div>
          </div>
          <div class="form-footer">
            <div class="filter-pills">
              <el-checkbox v-model="searchForm.onlyLogin">仅登陆页</el-checkbox>
              <el-checkbox v-model="searchForm.onlyShowCard">仅填卡页</el-checkbox>
            </div>
            <div class="btn-group">
              <el-button @click="resetSearchForm" class="art-btn-reset">重置</el-button>
              <el-button type="primary" @click="handleSearch" class="art-btn-submit glow">执行检索</el-button>
            </div>
          </div>
        </el-form>
      </section>

      <section class="glass-card table-zone">
        <el-table :data="tableData" style="width: 100%" row-class-name="art-row" v-loading="loading">
          <el-table-column type="selection" width="50" align="center"></el-table-column>

          <el-table-column label="编号" width="70" align="left">
            <template slot-scope="scope"><span class="mono-id">#{{ scope.row.id }}</span></template>
          </el-table-column>

          <el-table-column label="来源节点" width="180" align="left">
            <template slot-scope="scope">
              <div class="source-cell">
                <span class="domain-text">{{ scope.row.domain }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="IP" width="180" align="left">
            <template slot-scope="scope">
              <div class="source-cell">
                <span class="ip-badge">{{ scope.row.ip }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="用户代理 (UA)" min-width="320" align="left">
            <template slot-scope="scope">
              <div class="ua-box-minimal">{{ scope.row.ua }}</div>
            </template>
          </el-table-column>

          <el-table-column label="流程监控" width="220" align="left">
            <template slot-scope="scope">
              <div class="status-wrap">
                <div class="tag-pair" v-if="scope.row.dataDetails.step1">
                  <span class="pill-gray">在登录页</span>
                  <el-popover placement="top" width="280" trigger="hover" popper-class="art-popover-main">
                    <div class="pop-header">在登录页</div>
                    <div class="pop-content">
                      <div class="pop-item"><span class="pop-label">userId</span><span class="pop-val">{{ scope.row.dataDetails.step1.data.user }}</span></div>
                      <div class="pop-item"><span class="pop-label">password</span><span class="pop-val">{{ scope.row.dataDetails.step1.data.pass }}</span></div>
                    </div>
                    <span slot="reference" class="pill-action">查看更多2</span>
                  </el-popover>
                </div>
                <div class="tag-pair" v-if="scope.row.dataDetails.step3">
                  <span class="pill-green">在填卡页</span>
                  <el-popover placement="top" width="320" trigger="hover" popper-class="art-popover-main">
                    <div class="pop-header">在填卡页</div>
                    <div class="pop-content">
                      <div class="pop-item"><span class="pop-label">cardholder</span><span class="pop-val">{{ scope.row.dataDetails.step3.data.holder }}</span></div>
                      <div class="pop-item"><span class="pop-label-green">cardNumber</span><span class="pop-val">{{ scope.row.dataDetails.step3.data.card }}</span></div>
                      <div class="pop-item"><span class="pop-label">expire</span><span class="pop-val">{{ scope.row.dataDetails.step3.data.exp }}</span></div>
                    </div>
                    <span slot="reference" class="pill-action">查看更多4</span>
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column label="创建时间" width="180" align="center">
            <template slot-scope="scope"><span class="time-col">{{ scope.row.createTime }}</span></template>
          </el-table-column>

          <el-table-column label="操作" width="120" align="center" fixed="right">
            <template slot-scope="scope">
              <div class="op-btns">
                <el-tooltip content="深度解析"><div class="icon-btn-art" @click="handleViewDetail(scope.row)"><i class="el-icon-monitor"></i></div></el-tooltip>
                <el-tooltip content="删除"><div class="icon-btn-art danger" @click="handleSingleDelete"><i class="el-icon-delete"></i></div></el-tooltip>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </section>
    </div>

    <el-drawer :visible.sync="drawerVisible" :size="drawerWidth" custom-class="art-inspector-drawer">
      <div v-if="currentRow" class="drawer-art-body">
        <h3 class="drawer-main-title">预览</h3>

        <div class="meta-grid">
          <div class="meta-item"><label>编号</label><p>#{{ currentRow.id }}</p></div>
          <div class="meta-item"><label>采集域名</label><p>{{ currentRow.domain }}</p></div>
          <div class="meta-item full"><label>网络 IP</label><p class="blue-neon">{{ currentRow.ip }}</p></div>
        </div>

        <div class="code-section">
          <label class="section-label">USER AGENT</label>
          <div class="code-terminal">{{ currentRow.ua }}</div>
        </div>

        <div class="code-section">
          <label class="section-label">设备详情 (DEVICE INFO)</label>
          <div class="code-terminal device-mode">{{ currentRow.deviceInfo }}</div>
        </div>

        <div class="divider-title">数据详情</div>

        <div class="detail-row">
          <span class="status-pill gray">在登录页</span>
          <el-popover placement="left" width="300" trigger="click" popper-class="art-popover-main">
            <div class="pop-header">在登录页</div>
            <div class="pop-content">
              <div class="pop-item"><span class="pop-label">userId</span><span class="pop-val">{{ currentRow.dataDetails.step1.data.user }}</span></div>
              <div class="pop-item"><span class="pop-label">password</span><span class="pop-val">{{ currentRow.dataDetails.step1.data.pass }}</span></div>
            </div>
            <span slot="reference" class="btn-more-ghost">查看更多2</span>
          </el-popover>
        </div>

        <div class="financial-nexus" v-if="currentRow.dataDetails.step3">
          <div class="glass-card-3d">
            <div class="c-header">
              <div class="c-chip"></div>
              <div class="c-type">JCB</div>
            </div>
            <div class="c-number">{{ formatCard(currentRow.dataDetails.step3.data.card) }}</div>
            <div class="c-bottom">
              <div class="cb-item"><span>HOLDER</span><p>{{ currentRow.dataDetails.step3.data.holder }}</p></div>
              <div class="cb-item"><span>CVV</span><p>{{ currentRow.dataDetails.step3.data.cvv }}</p></div>
              <div class="cb-item"><span>EXP</span><p>{{ currentRow.dataDetails.step3.data.exp }}</p></div>
            </div>
          </div>
        </div>

        <div class="detail-row" style="margin-top: 15px">
          <span class="status-pill gray">在填卡页</span>
          <el-popover placement="left" width="320" trigger="click" popper-class="art-popover-main">
            <div class="pop-header">在填卡页</div>
            <div class="pop-content">
              <div class="pop-item"><span class="pop-label">cardholder</span><span class="pop-val">{{ currentRow.dataDetails.step3.data.holder }}</span></div>
              <div class="pop-item"><span class="pop-label-green">cardNumber</span><span class="pop-val">{{ currentRow.dataDetails.step3.data.card }}</span></div>
              <div class="pop-item"><span class="pop-label">expire</span><span class="pop-val">{{ currentRow.dataDetails.step3.data.exp }}</span></div>
            </div>
            <span slot="reference" class="btn-more-ghost">查看更多4</span>
          </el-popover>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script>
export default {
  data() {
    return {
      loading: false, drawerVisible: false, currentRow: null, drawerWidth: '520px',
      searchForm: { domain: '', cardFilter: '', dataDetail: '', searchTime: [] },
      tableData: [
        {
          id: 60, domain: 'rvsuy.cyou', ip: '153.242.50.3', createTime: '2025-12-08 09:08:02',
          ua: 'Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.6 Safari/605.1.15',
          deviceInfo: '{ "标签": "pc", "是否为PC": true, "平台": "macintel", "类型": "safari", "宽度": 760, "高度": 707, "是否为移动端": false, "内核": "webkit" }',
          dataDetails: {
            step1: { data: { user: 'boo1961@docomo.ne.jp', pass: 'goma1954b' } },
            step3: { data: { card: '3587510107500251', holder: 'フジモト ヒロシ', cvv: '0251', exp: '11/30' } }
          }
        }
      ]
    }
  },
  methods: {
    handleViewDetail(row) { this.currentRow = row; this.drawerVisible = true; },
    formatCard(n) { return n ? n.replace(/(\d{4})/g, '$1 ').trim() : '****'; },
    handleSearch() { this.loading = true; setTimeout(() => this.loading = false, 500); },
    resetSearchForm() { this.searchForm = { domain: '', cardFilter: '', dataDetail: '', searchTime: [] }; },
    handleSingleDelete() { this.$message.success('已从矩阵中移除'); },
    handleExport() {}, handleDeleteAll() {}
  }
}
</script>

<style lang="scss" scoped>
/* 基础风格 */
.art-data-center { background: #f4f7f9; min-height: 100vh; padding: 20px; position: relative; }
.bg-glow { position: absolute; top: -5%; right: -5%; width: 400px; height: 400px; background: radial-gradient(circle, rgba(59,130,246,0.06) 0%, transparent 70%); pointer-events: none; }
.main-content { max-width: 1600px; margin: 0 auto; z-index: 10; position: relative; }

/* 玻璃卡片 */
.glass-card { background: #fff; border-radius: 12px; padding: 20px; margin-bottom: 20px; border: 1px solid #f1f5f9; box-shadow: 0 4px 12px rgba(0,0,0,0.02); }

/* 搜索网格样式保持 */
.search-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px;
  .item-label { font-size: 11px; font-weight: 700; color: #94a3b8; margin-bottom: 5px; display: block; }
  .art-input ::v-deep .el-input__inner { border: none; border-bottom: 2px solid #f1f5f9; border-radius: 0; padding: 0; font-weight: 600; }
}
.form-footer { margin-top: 15px; display: flex; justify-content: space-between; align-items: center;
  .art-btn-submit { background: #0f172a; border: none; padding: 8px 24px; font-weight: 600; border-radius: 6px; }
}

/* 列表字段美化 */
.mono-id { color: #cbd5e1; font-weight: 800; font-family: monospace; }
.domain-text { font-weight: 700; color: #1e293b; }
.ip-badge { background: #3b82f6; color: #fff; padding: 1px 6px; border-radius: 4px; font-size: 11px; margin-top: 4px; display: inline-block; }
.ua-box-minimal { font-size: 12px; color: #64748b; line-height: 1.6; padding: 10px 0; word-break: break-all; }

.status-wrap { display: flex; flex-direction: column; gap: 8px; }
.tag-pair { display: flex; gap: 8px; align-items: center;
  .pill-gray { background: #f1f5f9; color: #64748b; border: 1px solid #e2e8f0; padding: 2px 8px; border-radius: 4px; font-size: 11px; }
  .pill-green { background: #f0fdf4; color: #16a34a; border: 1px solid #dcfce7; padding: 2px 8px; border-radius: 4px; font-size: 11px; }
  .pill-action { background: #fff; border: 1px solid #e2e8f0; color: #3b82f6; padding: 2px 8px; border-radius: 4px; font-size: 11px; cursor: pointer; &:hover { background: #3b82f6; color: #fff; } }
}
.time-col { color: #94a3b8; font-size: 12px; font-family: monospace; }

.op-btns { display: flex; gap: 10px; justify-content: center;
  .icon-btn-art { width: 34px; height: 34px; border-radius: 8px; background: #f8fafc; border: 1px solid #e2e8f0; display: flex; align-items: center; justify-content: center; cursor: pointer; color: #64748b; transition: 0.3s;
    &:hover { border-color: #3b82f6; color: #3b82f6; transform: translateY(-2px); }
    &.danger:hover { border-color: #ef4444; color: #ef4444; }
  }
}

/* 抽屉艺术布局 (重点修复) */
.art-inspector-drawer ::v-deep .el-drawer__body { padding: 0; background: #fff; }
.drawer-art-body { padding: 35px; }
.drawer-main-title { font-size: 22px; font-weight: 900; color: #0f172a; margin-bottom: 30px; }

.meta-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 30px;
  .meta-item { label { font-size: 12px; font-weight: 800; color: #94a3b8; display: block; margin-bottom: 6px; } p { font-size: 14px; font-weight: 700; color: #1e293b; margin: 0; } &.full { grid-column: span 2; } .blue-neon { color: #3b82f6; } }
}

.code-section { margin-bottom: 25px;
  .section-label { font-size: 12px; font-weight: 900; color: #1e293b; display: block; margin-bottom: 10px; }
  .code-terminal { background: #0f172a; color: #94a3b8; padding: 20px; border-radius: 12px; font-size: 12px; line-height: 1.6; font-family: 'SF Mono', monospace; word-break: break-all;
    &.device-mode { color: #38bdf8; background: #1e293b; }
  }
}

.divider-title { font-size: 15px; font-weight: 900; color: #0f172a; margin: 40px 0 20px; border-bottom: 2px solid #f1f5f9; padding-bottom: 10px; }

/* 数据详情行对齐 */
.detail-row { display: flex; justify-content: space-between; align-items: center;
  .status-pill { background: #f1f5f9; color: #64748b; padding: 4px 12px; border-radius: 6px; font-size: 12px; font-weight: 700; border: 1px solid #e2e8f0; }
  .btn-more-ghost { border: 1px solid #e2e8f0; color: #64748b; padding: 4px 12px; border-radius: 6px; font-size: 12px; cursor: pointer; transition: 0.3s; &:hover { background: #3b82f6; color: #fff; border-color: #3b82f6; } }
}

/* 3D 资产卡片镜像 */
.financial-nexus { margin: 25px 0; perspective: 1000px;
  .glass-card-3d { background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%); border-radius: 18px; padding: 25px; color: #fff; box-shadow: 0 20px 40px rgba(0,0,0,0.1); transition: 0.5s;
    &:hover { transform: translateY(-5px) rotateX(2deg); box-shadow: 0 25px 50px rgba(0,0,0,0.2); }
    .c-header { display: flex; justify-content: space-between; .c-chip { width: 45px; height: 35px; background: linear-gradient(135deg, #fde68a, #f59e0b); border-radius: 6px; } .c-type { font-size: 20px; font-weight: bold; font-style: italic; } }
    .c-number { font-size: 24px; font-family: monospace; letter-spacing: 2px; text-align: center; margin: 30px 0; }
    .c-bottom { display: flex; justify-content: space-between; .cb-item { span { font-size: 9px; opacity: 0.5; display: block; } p { font-size: 12px; font-weight: bold; margin-top: 2px; } } }
  }
}

/* 气泡美化 (通用) */
::v-deep .art-popover-main { border-radius: 12px !important; border: none !important; box-shadow: 0 10px 30px rgba(0,0,0,0.1) !important; padding: 20px !important;
  .pop-header { font-size: 18px; font-weight: 800; color: #0f172a; margin-bottom: 15px; }
  .pop-content { display: flex; flex-direction: column; gap: 10px; }
  .pop-item { display: flex; align-items: center; gap: 12px;
    .pop-label { background: #f1f5f9; color: #64748b; padding: 2px 8px; border-radius: 4px; font-size: 11px; min-width: 75px; text-align: center; }
    .pop-label-green { background: #22c55e; color: #fff; padding: 2px 8px; border-radius: 4px; font-size: 11px; min-width: 75px; text-align: center; }
    .pop-val { color: #0f172a; font-family: monospace; font-size: 14px; font-weight: 600; }
  }
}
</style>
