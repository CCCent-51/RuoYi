<template>
  <div class="art-page-container">
    <div class="minimal-bg"></div>

    <div class="layout-wrapper">
      <div class="market-action-bar">
        <div class="action-left">
          <el-button class="art-btn-ghost" icon="el-icon-refresh" @click="handleRefresh">刷新</el-button>
          <el-button class="art-btn-primary" icon="el-icon-plus" @click="handleAdd">新增黑名单</el-button>
          <el-button type="danger" plain icon="el-icon-delete" @click="handleDeleteSelected">批量删除</el-button>

          <div class="divider-v"></div>

          <el-select v-model="searchForm.source" placeholder="IP 来源选择" class="art-select-mini" clearable>
            <el-option label="手动添加" value="manual"></el-option>
            <el-option label="系统采集" value="system"></el-option>
          </el-select>
        </div>

        <div class="action-right">
          <el-input
            v-model="searchForm.ipOrAdder"
            placeholder="搜索 IP 地址、添加者..."
            class="art-input"
            clearable
            style="width: 260px"
          />
          <el-button class="art-btn-special" icon="el-icon-search" @click="handleSearch">执行查询</el-button>

          <div class="icon-tool-group">
            <el-tooltip content="导出当前页" placement="top">
              <el-button icon="el-icon-download" circle size="mini" @click="handleExport('current')"></el-button>
            </el-tooltip>
            <el-tooltip content="导出全部" placement="top">
              <el-button icon="el-icon-document-copy" circle size="mini" @click="handleExport('all')"></el-button>
            </el-tooltip>
          </div>
        </div>
      </div>

      <el-alert
        title="黑名单拦截提醒：此处配置仅针对源站前端 IP 访问进行禁用。此操作不会影响管理员对后台系统的登录权限。"
        type="warning"
        :closable="false"
        show-icon
        class="art-alert"
      />

      <div class="viewport-container" v-loading="loading">
        <el-table
          :data="tableData"
          class="art-table-clean"
          border
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" align="center"></el-table-column>

          <el-table-column prop="ipAddress" label="黑名单 IP 地址" min-width="220">
            <template slot-scope="scope">
              <div class="ip-cell">
                <i class="el-icon-warning-outline" style="color: #F56C6C; margin-right: 8px;"></i>
                <span class="table-bold-text">{{ scope.row.ipAddress }}</span>
              </div>
            </template>
          </el-table-column>

          <el-table-column prop="ipSource" label="来源渠道" width="130" align="center">
            <template slot-scope="scope">
              <el-tag effect="plain" size="mini" :type="scope.row.ipSource === '系统采集' ? 'warning' : 'info'">
                {{ scope.row.ipSource }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column prop="adder" label="添加者" width="120" align="center">
            <template slot-scope="scope">
              <span class="user-info-tag"><i class="el-icon-user"></i> {{ scope.row.adder }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="description" label="拦截描述 / 备注" min-width="200" show-overflow-tooltip></el-table-column>

          <el-table-column prop="createTime" label="加入时间" width="180" align="center">
            <template slot-scope="scope">
              <span class="time-text">{{ scope.row.createTime }}</span>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="160" fixed="right" align="center">
            <template slot-scope="scope">
              <div class="table-ops">
                <el-tooltip content="复制 IP" placement="top">
                  <el-button type="text" icon="el-icon-copy-document" @click="copyIp(scope.row.ipAddress)"></el-button>
                </el-tooltip>
                <el-button class="table-action-btn mini" @click="handleEdit(scope.row)">编辑</el-button>
                <el-button class="table-action-btn mini danger" @click="handleDelete(scope.row)">删除</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="market-footer">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.currentPage"
          :page-sizes="[20, 50, 100]"
          :page-size="pagination.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          class="flat-pagination"
        />
      </div>
    </div>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="460px" custom-class="art-dialog">
      <el-form :model="form" ref="form" label-position="top">
        <el-form-item label="待拦截 IP 地址" prop="ipAddress">
          <el-input v-model="form.ipAddress" placeholder="例如: 192.168.1.1 或 240b:10ea..."></el-input>
          <p class="form-tip">支持单个 IP 或 CIDR (192.168.1.0/24) 格式</p>
        </el-form-item>
        <el-form-item label="封禁原因备注">
          <el-input type="textarea" :rows="3" v-model="form.description" placeholder="请输入此 IP 被加入黑名单的具体原因..."></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false" class="art-btn-ghost">取 消</el-button>
        <el-button type="primary" @click="handleSubmit" class="art-btn-primary">确 定 执 行</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'BlacklistManager',
  data() {
    return {
      loading: false,
      searchForm: { ipOrAdder: '', source: '' },
      tableData: [
        { id: 1, ipAddress: '240b:10ea:a0:200:0:5f:5453:e4b2', ipSource: '手动添加', adder: 'admin', description: '检测到恶意爆破攻击', createTime: '2025-12-21 20:09:31' },
        { id: 2, ipAddress: '131.200.163.161', ipSource: '系统采集', adder: 'system', description: '访问频率过高触发自动封禁', createTime: '2025-12-20 18:53:36' },
        { id: 3, ipAddress: '153.171.136.86', ipSource: '手动添加', adder: 'admin', description: '已确认的恶意爬虫来源', createTime: '2025-12-15 14:12:05' }
      ],
      selectedRows: [],
      pagination: { currentPage: 1, pageSize: 20, total: 3 },
      dialogVisible: false,
      dialogTitle: '新增黑名单策略',
      form: { id: null, ipAddress: '', description: '' }
    };
  },
  methods: {
    handleRefresh() {
      this.loading = true;
      setTimeout(() => { this.loading = false; this.$message.success('同步最新策略成功'); }, 500);
    },
    handleSearch() { this.handleRefresh(); },
    handleSelectionChange(val) { this.selectedRows = val; },
    handleAdd() {
      this.dialogTitle = '新增黑名单策略';
      this.form = { id: null, ipAddress: '', description: '' };
      this.dialogVisible = true;
    },
    handleEdit(row) {
      this.dialogTitle = '编辑黑名单';
      this.form = { ...row };
      this.dialogVisible = true;
    },
    handleDelete(row) {
      this.$confirm(`确认解除对 IP [${row.ipAddress}] 的拦截吗？`, '安全警告', {
        type: 'warning', confirmButtonClass: 'art-btn-primary', cancelButtonClass: 'art-btn-ghost'
      }).then(() => { this.$message.success('拦截已解除'); });
    },
    handleDeleteSelected() {
      if (!this.selectedRows.length) return this.$message.warning('请选择需要删除的记录');
      this.$confirm(`确定批量解除选中的 ${this.selectedRows.length} 项拦截吗？`, '操作确认').then(() => {
        this.$message.success('批量移除成功');
      });
    },
    handleExport(mode) { this.$message.info(`正在导出${mode === 'all' ? '全部' : '选中'}黑名单记录...`); },
    copyIp(ip) {
      navigator.clipboard.writeText(ip);
      this.$message.success('IP 已成功复制');
    },
    handleSubmit() { this.dialogVisible = false; this.$message.success('安全策略已下发成功'); },
    handleSizeChange(val) { this.pagination.pageSize = val; },
    handleCurrentChange(val) { this.pagination.currentPage = val; }
  }
};
</script>

<style lang="scss" scoped>
/* 延续 SourceListContent.vue 的工业白设计语言 */
.art-page-container {
  background: #FFFFFF; min-height: 100vh; position: relative; padding: 25px;
}
.minimal-bg {
  position: absolute; top: 0; left: 0; width: 100%; height: 280px;
  background: linear-gradient(180deg, #F8FAFF 0%, #FFFFFF 100%); z-index: 0;
}
.layout-wrapper { position: relative; z-index: 1; }

/* 顶部操作栏 */
.market-action-bar {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 25px;
  .action-left, .action-right { display: flex; align-items: center; gap: 12px; }
}
.divider-v { width: 1px; height: 20px; background: #E2E8F0; margin: 0 8px; }

/* 导出图标组 */
.icon-tool-group {
  display: flex; gap: 8px; margin-left: 10px;
  ::v-deep .el-button--mini.is-circle { background: #F1F5F9; border: none; color: #64748B; &:hover { background: #E2E8F0; } }
}

/* 统一表单样式 */
.art-select-mini ::v-deep .el-input__inner,
.art-input ::v-deep .el-input__inner {
  border-radius: 10px; background: #F8FAFC; border: 1px solid #E2E8F0;
  &:focus { border-color: #3B82F6; background: #fff; }
}

.art-btn-primary { background: #1E293B; border-color: #1E293B; color: #fff; font-weight: 700; border-radius: 10px; }
.art-btn-ghost { border-radius: 10px; font-weight: 700; color: #64748B; border: 1px solid #E2E8F0; }
.art-btn-special { background: #3B82F6; border-color: #3B82F6; color: #fff; font-weight: 700; border-radius: 10px; }

/* 警告提示 */
.art-alert { border-radius: 12px; margin-bottom: 25px; border: 1px solid #FEE2E2; background: #FEF2F2; color: #B91C1C; }

/* 表格样式美化 */
.art-table-clean {
  border-radius: 16px; overflow: hidden; border: 1px solid #F1F5F9;
  ::v-deep {
    th { background: #F8FAFC !important; color: #64748B; font-weight: 800; font-size: 13px; height: 50px; }
    .el-table__row { transition: 0.3s; &:hover td { background: #F9FBFF !important; } }
  }
}
.ip-cell { display: flex; align-items: center; font-family: 'Inter', monospace; }
.table-bold-text { font-weight: 800; color: #1E293B; font-size: 14px; }
.time-text { color: #94A3B8; font-size: 12px; }
.user-info-tag { font-size: 12px; color: #64748B; display: flex; align-items: center; gap: 4px; }

.table-ops { display: flex; align-items: center; gap: 8px; justify-content: center; }
.table-action-btn {
  background: #F1F5F9; border: none; padding: 6px 14px; border-radius: 8px;
  color: #1E293B; font-weight: 700; font-size: 12px; cursor: pointer;
  &.danger { color: #EF4444; &:hover { background: #EF4444; color: #fff; } }
  &:hover:not(.danger) { background: #1E293B; color: #fff; }
}

/* 分页器样式 */
.market-footer { display: flex; justify-content: center; padding: 40px 0; }
::v-deep .flat-pagination {
  .el-pager li, button {
    background: #F1F5F9 !important; border-radius: 8px !important; margin: 0 4px; font-weight: 700;
    &.active { background: #1E293B !important; color: #fff !important; }
  }
}

/* 弹窗样式 */
.form-tip { font-size: 11px; color: #94A3B8; margin-top: 5px; }
::v-deep .art-dialog {
  border-radius: 20px;
  .el-dialog__header { padding: 25px 25px 10px; .el-dialog__title { font-weight: 900; color: #1E293B; } }
  .el-form-item__label { font-weight: 800; color: #475569; padding-bottom: 4px; }
}
</style>
