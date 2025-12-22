<template>
  <div class="art-data-center">
    <header class="search-zone">
      <el-form :model="searchForm" size="mini" class="filter-form">
        <div class="filter-row">
          <el-form-item label="域名:">
            <el-input v-model="searchForm.domain" placeholder="请输入" class="w-120" @input="handleQuery"></el-input>
          </el-form-item>
          <el-form-item label="卡头过滤:">
            <el-input v-model="searchForm.cardFilter" placeholder="需包含空格如: 0000 00" class="w-180"></el-input>
          </el-form-item>
          <el-form-item label="数据详情:">
            <el-input v-model="searchForm.dataDetail" placeholder="需包含空格 模糊查询卡/地址信息" class="w-240" @input="handleQuery"></el-input>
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
              ></el-date-picker>
            </el-form-item>
          </div>

          <div class="btns">
            <el-button @click="resetSearch">重置</el-button>
            <el-button type="primary" class="b-blue" @click="handleQuery">查询</el-button>
            <el-button type="warning" class="b-orange">导出</el-button>
            <el-button type="primary" icon="el-icon-picture" class="b-blue"></el-button>
            <el-button type="danger" class="b-red-light">删除</el-button>
            <el-button type="danger" class="b-red" @click="clearAll">清空</el-button>

            <el-button type="primary" class="b-blue" @click="isExpand = !isExpand">
              {{ isExpand ? '收起' : '展开' }}
              <i :class="isExpand ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
            </el-button>
          </div>
        </div>
      </el-form>
    </header>

    <section class="table-zone">
      <el-table :data="pagedData" v-loading="loading" class="art-table" style="width: 100%">
        <el-table-column type="selection" width="45"></el-table-column>
        <el-table-column prop="id" label="编号" width="60"></el-table-column>
        <el-table-column prop="domain" label="域名" width="150"></el-table-column>
        <el-table-column label="IP" width="140">
          <template slot-scope="scope">
            <span class="ip-tag">{{ scope.row.ip }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="ua" label="UA" min-width="280"></el-table-column>

        <el-table-column label="数据详情" width="280">
          <template slot-scope="scope">
            <div class="step-tags" v-if="scope.row.steps && scope.row.steps.length">
              <div v-for="(step, idx) in scope.row.steps" :key="idx" class="tag-unit">
                <el-popover placement="left" width="320" trigger="hover">
                  <div class="pop-content">
                    <div class="pop-title">{{ step.pageName }}</div>
                    <div v-for="(val, key) in step.data" :key="key" class="pop-kv">
                      <span class="k">{{ key }}</span>
                      <span class="v">{{ key === 'card' ? formatCard(val) : val }}</span>
                    </div>
                  </div>
                  <div slot="reference" class="d-tag">
                    <span class="tl">{{ step.pageName }}</span>
                    <span class="tr">查看更多{{ Object.keys(step.data).length }}</span>
                  </div>
                </el-popover>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="创建时间" width="150"></el-table-column>
        <el-table-column label="操作" width="150" align="right" fixed="right">
          <template slot-scope="scope">
            <div class="op-group">
              <div class="last-man" v-if="scope.row.lastOperator">最后操作者: {{ scope.row.lastOperator }}</div>
              <div class="icons">
                <el-button size="mini" icon="el-icon-view" circle @click="openDetail(scope.row)"></el-button>
                <el-button size="mini" icon="el-icon-refresh" circle></el-button>
                <el-button size="mini" type="danger" icon="el-icon-delete" circle></el-button>
              </div>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <span>共 {{ filteredData.length }} 条</span>
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="currentPage"
          :page-sizes="[10, 20, 50]"
          :page-size="pageSize"
          layout="sizes, prev, pager, next"
          :total="filteredData.length"
        ></el-pagination>
        <div class="goto">前往 <el-input size="mini" v-model.number="jumpPage"></el-input> 页</div>
      </div>
    </section>

    <el-dialog :visible.sync="dialogVisible" width="680px" custom-class="preview-modal" :show-header="false">
      <div class="m-head">
        <span>预览</span>
        <i class="el-icon-close" @click="dialogVisible = false"></i>
      </div>

      <div class="m-body" v-if="currentRow">
        <div class="m-item"><label>编号</label><p>{{ currentRow.id }}</p></div>
        <div class="m-item"><label>域名</label><p>{{ currentRow.domain }}</p></div>
        <div class="m-item"><label>IP</label><p class="c-blue">{{ currentRow.ip }}</p></div>
        <div class="m-item"><label>UA</label><p class="ua-small">{{ currentRow.ua }}</p></div>
        <div class="m-item"><label>设备详情</label><div class="json-box">{{ currentRow.deviceInfo }}</div></div>

        <div class="m-item">
          <label>数据详情</label>
          <div v-if="!currentRow.steps || currentRow.steps.length === 0" class="empty-holder"></div>
          <div v-else class="detail-wrap">
            <div v-for="(step, idx) in currentRow.steps" :key="idx" class="step-container">
              <div v-if="step.data && step.data.card" class="card-display-row">
                <div class="visa-card">
                  <div class="v-top"><div class="chip"></div><div class="brand">VISA</div></div>
                  <div class="v-mid">{{ formatCard(step.data.card) }}</div>
                  <div class="v-bot">
                    <div class="v-unit"><span>Card Holder</span><p>{{ step.data.holder || 'N/A' }}</p></div>
                    <div class="v-unit"><span>CVV</span><p>{{ step.data.cvv || '***' }}</p></div>
                    <div class="v-unit"><span>Expires</span><p>{{ step.data.exp || 'MM/YY' }}</p></div>
                  </div>
                </div>
                <el-popover placement="right" width="300" trigger="hover">
                  <div class="pop-content">
                    <div class="pop-title">{{ step.pageName }}</div>
                    <div v-for="(val, key) in step.data" :key="key" class="pop-kv">
                      <span class="k">{{ key }}</span><span class="v">{{ key === 'card' ? formatCard(val) : val }}</span>
                    </div>
                  </div>
                  <div slot="reference" class="d-tag h-fit">
                    <span class="tl">{{ step.pageName }}</span><span class="tr">查看更多{{ Object.keys(step.data).length }}</span>
                  </div>
                </el-popover>
              </div>

              <el-popover v-else placement="right" width="300" trigger="hover">
                <div class="pop-content">
                  <div class="pop-title">{{ step.pageName }}</div>
                  <div v-for="(val, key) in step.data" :key="key" class="pop-kv">
                    <span class="k">{{ key }}</span><span class="v">{{ val }}</span>
                  </div>
                </div>
                <div slot="reference" class="d-tag">
                  <span class="tl">{{ step.pageName }}</span><span class="tr">查看更多{{ Object.keys(step.data).length }}</span>
                </div>
              </el-popover>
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
      isExpand: true,
      loading: false,
      dialogVisible: false,
      currentRow: null,
      currentPage: 1,
      pageSize: 10,
      jumpPage: 1,
      searchForm: { domain: '', cardFilter: '', dataDetail: '', searchTime: [], onlyLogin: false, onlyShowCard: false, onlySMS: false },
      allData: [
        {
          id: 75, domain: 'productims.com', ip: '194.223.192.47', createTime: '2025-12-2',
          ua: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36...',
          deviceInfo: '{ "标签": "pc", "是否为PC": true, "平台": "win32", "类型": "chrome", "是否为iOS": false, "宽度": 1536, "高度": 730, "版本": "537.36", "是否为移动设备": false }',
          steps: []
        },
        {
          id: 74, domain: '51chk.com', ip: '153.171.136.86', createTime: '2025-12-2', lastOperator: 'admin',
          ua: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36...',
          deviceInfo: '{ "标签": "pc", "是否为PC": true, "类型": "chrome", "版本": "537.36" }',
          steps: [
            { pageName: '在登录页', data: { user: 'admin', pass: '123456' } },
            { pageName: '在填卡页', data: { card: '4980002783322581', holder: 'DADADADA', cvv: '000', exp: '11/29' } },
            { pageName: '验证码页', data: { code: '882912' } }
          ]
        }
      ],
      filteredData: []
    };
  },
  computed: {
    pagedData() {
      const start = (this.currentPage - 1) * this.pageSize;
      return this.filteredData.slice(start, start + this.pageSize);
    }
  },
  created() { this.handleQuery(); },
  methods: {
    handleQuery() {
      this.loading = true;
      setTimeout(() => {
        this.filteredData = this.allData.filter(item => {
          const matchDomain = item.domain.toLowerCase().includes(this.searchForm.domain.toLowerCase());
          const matchCard = this.searchForm.onlyShowCard ? item.steps.some(s => s.data.card) : true;
          return matchDomain && matchCard;
        });
        this.currentPage = 1;
        this.loading = false;
      }, 200);
    },
    resetSearch() {
      this.searchForm = { domain: '', cardFilter: '', dataDetail: '', searchTime: [], onlyLogin: false, onlyShowCard: false, onlySMS: false };
      this.handleQuery();
    },
    clearAll() { this.allData = []; this.handleQuery(); },
    handleSizeChange(val) { this.pageSize = val; },
    handleCurrentChange(val) { this.currentPage = val; },
    formatCard(n) { return n ? n.replace(/(\d{4})/g, '$1 ').trim() : ''; },
    openDetail(row) { this.currentRow = row; this.dialogVisible = true; }
  }
};
</script>

<style scoped>
.art-data-center { padding: 15px; background: #fff; min-height: 100vh; }
.search-zone { border-bottom: 1px solid #f2f2f2; padding-bottom: 10px; margin-bottom: 15px; }
.filter-row { display: flex; align-items: center; margin-bottom: 10px; }
.flex-between { justify-content: space-between; align-items: flex-end; } /* 确保按钮在底部对齐 */
.w-120 { width: 120px; } .w-180 { width: 180px; } .w-240 { width: 240px; }
.switches { display: flex; align-items: center; gap: 8px; margin-left: 15px; }
.s-label { font-size: 12px; color: #909399; }
.btns { display: flex; gap: 5px; }
.b-blue { background: #3b82f6 !important; border-color: #3b82f6 !important; }
.b-orange { background: #f59e0b !important; border-color: #f59e0b !important; }
.b-red { background: #ef4444 !important; border-color: #ef4444 !important; }
.b-red-light { background: #fee2e2 !important; border-color: #fecaca !important; color: #ef4444 !important; }

.ip-tag { background: #3b82f6; color: #fff; padding: 2px 8px; border-radius: 4px; font-size: 12px; }
.d-tag { display: inline-flex; border: 1px solid #e5e7eb; border-radius: 4px; overflow: hidden; cursor: pointer; margin-bottom: 4px; }
.tl { background: #f3f4f6; color: #9ca3af; padding: 2px 8px; font-size: 12px; border-right: 1px solid #e5e7eb; min-width: 65px; text-align: center; }
.tr { background: #fff; color: #4b5563; padding: 2px 8px; font-size: 12px; }

::v-deep .preview-modal { border-radius: 12px; }
.m-head { padding: 20px 25px; display: flex; justify-content: space-between; font-size: 18px; color: #333; }
.m-body { padding: 0 25px 30px; }
.m-item { margin-bottom: 18px; }
.m-item label { display: block; font-weight: bold; font-size: 15px; color: #333; margin-bottom: 6px; }
.m-item p { margin: 0; font-size: 14px; color: #333; }
.json-box { font-family: monospace; font-size: 12px; color: #444; word-break: break-all; }

.card-display-row { display: flex; align-items: flex-start; gap: 20px; margin: 15px 0; }
.visa-card {
  width: 360px; height: 210px; background: linear-gradient(135deg, #242c3d 0%, #171d29 100%);
  border-radius: 12px; padding: 20px; color: #fff; box-shadow: 0 10px 20px rgba(0,0,0,0.15);
}
.v-mid { font-size: 24px; text-align: center; margin: 30px 0; font-family: 'Courier New', Courier, monospace; letter-spacing: 2px; }
.v-bot { display: flex; justify-content: space-between; }
.v-unit span { font-size: 10px; opacity: 0.6; display: block; margin-bottom: 2px; }
.v-unit p { font-size: 14px; font-weight: bold; margin: 0; color: #fff; }

.pop-kv { display: flex; margin-bottom: 4px; font-size: 12px; border: 1px solid #f0f0f0; }
.pop-kv .k { background: #f9f9f9; padding: 2px 8px; width: 80px; color: #999; border-right: 1px solid #f0f0f0; }
.pop-kv .v { padding: 2px 8px; color: #333; }

.pager { margin-top: 15px; display: flex; justify-content: flex-end; align-items: center; gap: 15px; font-size: 13px; color: #606266; }
.goto .el-input { width: 45px; }
</style>
