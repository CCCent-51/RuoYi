<template>
  <div class="access-config-container">
    <div class="action-bar">
      <div class="bar-left">
        <el-button size="small" icon="el-icon-refresh" @click="handleRefresh" :loading="loading">刷新</el-button>
        <el-button type="primary" size="small" class="btn-blue-solid" icon="el-icon-plus" @click="handleAdd">新增配置</el-button>
        <el-button
          type="danger"
          size="small"
          class="btn-red-plain-new"
          icon="el-icon-delete"
          :disabled="!selectedRows.length"
          @click="handleBatchDelete"
        >批量删除</el-button>

        <div class="search-item">
          <span class="label">域名</span>
          <el-input
            v-model="searchForm.domainName"
            placeholder="请输入域名查询"
            size="small"
            style="width: 200px"
            clearable
          />
        </div>

        <div class="search-item">
          <span class="label">配置状态</span>
          <el-select v-model="searchForm.status" size="small" placeholder="全部状态" style="width: 120px" clearable>
            <el-option label="启用" value="1" />
            <el-option label="禁用" value="0" />
          </el-select>
        </div>
      </div>

      <div class="bar-right">
        <el-button type="primary" size="small" class="btn-search-blue" icon="el-icon-search" @click="handleSearch">搜索</el-button>
      </div>
    </div>

    <div class="table-wrapper">
      <el-table
        v-loading="loading"
        :data="pagedData"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        class="custom-table-refined"
        stripe
      >
        <el-table-column type="selection" width="50" align="center" />

        <el-table-column prop="configName" label="配置名称" align="center" min-width="150" show-overflow-tooltip />

        <el-table-column prop="domainName" label="域名" align="center" min-width="200" show-overflow-tooltip>
          <template slot-scope="scope">
            <span class="domain-click-tag" title="点击复制域名" @click="copyText(scope.row.domainName)">
              {{ scope.row.domainName }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="配置状态" align="center" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'" size="mini" effect="dark">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="国家黑名单" align="center" min-width="180" show-overflow-tooltip>
          <template slot-scope="scope">
            <div v-if="scope.row.countryBlackList && scope.row.countryBlackList.length > 0">
              <el-tag
                v-for="(country, index) in scope.row.countryBlackList"
                :key="index"
                size="mini"
                class="inner-country-tag"
              >
                {{ getDictLabel('country', country) }}
              </el-tag>
            </div>
            <span v-else class="empty-text">无配置</span>
          </template>
        </el-table-column>

        <el-table-column label="设备拦截" align="center" min-width="180" show-overflow-tooltip>
          <template slot-scope="scope">
            <div v-if="scope.row.clientInterceptList && scope.row.clientInterceptList.length > 0">
              <el-tag
                v-for="(client, index) in scope.row.clientInterceptList"
                :key="index"
                size="mini"
                class="inner-client-tag"
              >
                {{ getDictLabel('client', client) }}
              </el-tag>
            </div>
            <span v-else class="empty-text">无配置</span>
          </template>
        </el-table-column>

        <el-table-column label="IP类型拦截" align="center" min-width="180" show-overflow-tooltip>
          <template slot-scope="scope">
            <div v-if="scope.row.ipTypeInterceptList && scope.row.ipTypeInterceptList.length > 0">
              <el-tag
                v-for="(ipType, index) in scope.row.ipTypeInterceptList"
                :key="index"
                size="mini"
                class="inner-ip-tag"
              >
                {{ getDictLabel('ipType', ipType) }}
              </el-tag>
            </div>
            <span v-else class="empty-text">无配置</span>
          </template>
        </el-table-column>

        <el-table-column prop="createBy" label="创建人" align="center" width="120" />

        <el-table-column prop="createTime" label="创建时间" align="center" width="180">
          <template slot-scope="scope">
            <span class="time-dim">{{ scope.row.createTime ? formatDate(scope.row.createTime) : '-' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" width="220" fixed="right" class-name="fixed-op-column">
          <template slot-scope="scope">
            <div class="solid-op-container">
              <el-button type="text" class="btn-op-edit" @click="handleEdit(scope.row)">
                编辑
              </el-button>
              <el-button
                type="text"
                class="btn-op-toggle"
                :style="{color: scope.row.status === 1 ? '#d92550' : '#28a745', background: scope.row.status === 1 ? '#fff1f1' : '#f0fff4'}"
                @click="handleToggleStatus(scope.row)"
              >
                {{ scope.row.status === 1 ? '禁用' : '启用' }}
              </el-button>
              <el-button type="text" class="btn-op-delete" @click="handleDelete(scope.row)">
                删除
              </el-button>
            </div>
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
          :total="totalCount"
        />
      </div>
    </div>

    <el-dialog
      :title="dialogMode === 'add' ? '新增域名访问配置' : '编辑域名访问配置'"
      :visible.sync="dialogVisible"
      width="720px"
      append-to-body
      :close-on-click-modal="false"
      custom-class="art-modern-dialog"
    >
      <el-form :model="form" label-width="120px" size="small" ref="configForm" class="dialog-form-layout">
        <div class="form-section-title">核心信息</div>
        <div class="form-row-grid">
          <el-form-item label="配置名称" prop="configName" :rules="[{required: true, message: '请输入配置名称', trigger: 'blur'}]">
            <el-input v-model="form.configName" placeholder="如：百度域名配置"></el-input>
          </el-form-item>
          <el-form-item label="域名" prop="domainName" :rules="[{required: true, message: '请输入域名', trigger: 'blur'}]">
            <el-input v-model="form.domainName" placeholder="如：www.baidu.com"></el-input>
          </el-form-item>
        </div>

        <div class="form-section-title">拦截策略</div>
        <el-form-item label="国家黑名单">
          <el-select v-model="form.countryBlackList" multiple collapse-tags style="width: 100%" placeholder="请选择国家（可多选）">
            <el-option v-for="item in countryNameList" :key="item.value" :label="item.text" :value="item.value" />
          </el-select>
          <div class="tip-text">提示：勾选后自动添加，点击标签可快速删除</div>
          <div class="modern-tag-wall">
            <el-tag v-for="(item, index) in form.countryBlackList" :key="index" closable size="mini" class="country-tag-refined" @close="removeTag('country', index)">
              {{ getDictLabel('country', item) }}
            </el-tag>
          </div>
        </el-form-item>

        <div class="form-row-grid">
          <el-form-item label="设备拦截列表">
            <el-select v-model="form.clientInterceptList" multiple collapse-tags style="width: 100%" placeholder="选择设备">
              <el-option v-for="item in equipmentTypeList" :key="item.value" :label="item.text" :value="item.value" />
            </el-select>
            <div class="modern-tag-wall">
              <el-tag v-for="(item, index) in form.clientInterceptList" :key="index" closable size="mini" class="country-tag-refined" @close="removeTag('client', index)">
                {{ getDictLabel('client', item) }}
              </el-tag>
            </div>
          </el-form-item>
          <el-form-item label="IP类型拦截列表">
            <el-select v-model="form.ipTypeInterceptList" multiple collapse-tags style="width: 100%" placeholder="选择IP类型">
              <el-option v-for="item in ipTypeList" :key="item.value" :label="item.text" :value="item.value" />
            </el-select>
            <div class="modern-tag-wall">
              <el-tag v-for="(item, index) in form.ipTypeInterceptList" :key="index" closable size="mini" class="country-tag-refined" @close="removeTag('ipType', index)">
                {{ getDictLabel('ipType', item) }}
              </el-tag>
            </div>
          </el-form-item>
        </div>

        <div class="form-section-title">高级设置</div>
        <div class="switch-grid">
          <div class="switch-item-card">
            <span class="s-label">IP类型检查</span>
            <el-switch v-model="form.checkIpType" active-value="1" inactive-value="0" />
          </div>
          <div class="switch-item-card">
            <span class="s-label">Ipregistry API</span>
            <el-switch v-model="form.openIpregistry" active-value="1" inactive-value="0" />
          </div>
          <div class="switch-item-card">
            <span class="s-label">初始状态</span>
            <el-radio-group v-model="form.status">
              <el-radio label="1">启用</el-radio>
              <el-radio label="0">禁用</el-radio>
            </el-radio-group>
          </div>
        </div>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button size="small" @click="handleDialogCancel" round>取消</el-button>
        <el-button size="small" type="primary" class="btn-submit-glow" @click="submitForm" :loading="submitLoading" round>确定保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import request from "@/utils/request";
import { formatDate } from "@/utils/dateUtil";
import { getDicts } from "@/api/system/dict/data";

export default {
  name: 'AccessConfigManager',
  data() {
    return {
      loading: false,
      submitLoading: false,
      dialogVisible: false,
      dialogMode: 'add', // add:新增，edit:编辑
      searchForm: {
        domainName: '',
        status: ''
      },
      countryNameList: [],
      equipmentTypeList: [],
      ipTypeList: [],
      // 移除临时输入框变量（不再需要）
      // tempCountry: '',
      // tempClient: '',
      // tempIpType: '',
      // 表单数据
      form: {
        id: null,
        configName: '',
        domainName: '',
        officeWebAddress: '',
        checkIpType: '0',
        openIpregistry: '1',
        status: '0',
        countryBlackList: [], // 直接绑定多选select的v-model
        clientInterceptList: [],
        ipTypeInterceptList: []
      },
      selectedRows: [],
      pagination: {
        currentPage: 1,
        pageSize: 20
      },
      allTableData: [],
      totalCount: 0,
    };
  },
  computed: {
    pagedData() {
      return this.allTableData;
    }
  },
  created() {
    this.loadDictData();
  },
  mounted() {
    this.handleRefresh();
  },
  methods: {
    formatDate,
    // 加载字典数据
    async loadDictData() {
      try {
        const [countryRes, equipmentRes, ipTypeRes] = await Promise.all([
          getDicts("country_name"),
          getDicts("equipment_type"),
          getDicts("ip_type")
        ]);
        this.countryNameList = countryRes.data.map(item => ({
          value: item.dictValue,
          text: item.dictLabel
        }));
        this.equipmentTypeList = equipmentRes.data.map(item => ({
          value: item.dictValue,
          text: item.dictLabel
        }));
        this.ipTypeList = ipTypeRes.data.map(item => ({
          value: item.dictValue,
          text: item.dictLabel
        }));
      } catch (error) {
        console.error("加载字典数据失败：", error);
        this.$message.error("字典数据加载失败");
      }
    },
    // 根据value获取字典标签（用于回显中文）
    getDictLabel(type, value) {
      let list = [];
      switch (type) {
        case 'country':
          list = this.countryNameList;
          break;
        case 'client':
          list = this.equipmentTypeList;
          break;
        case 'ipType':
          list = this.ipTypeList;
          break;
        default:
          return value;
      }
      const item = list.find(item => item.value === value);
      return item ? item.text : value;
    },
    // 1. 刷新/查询数据
    async handleRefresh() {
      this.loading = true;
      try {
        const queryParams = {
          pageNum: this.pagination.currentPage,
          pageSize: this.pagination.pageSize,
          domainName: this.searchForm.domainName.trim() || null,
          status: this.searchForm.status ? Number(this.searchForm.status) : null
        };

        const response = await request({
          url: '/domain/listConfig',
          method: "get",
          params: queryParams
        });

        if (response.code === 200) {
          var result = response.result;
          this.allTableData = result.records || [];
          this.totalCount = result.total;
        } else {
          this.$message.error('配置数据查询失败：' + (response.msg || '未知错误'));
          this.allTableData = [];
          this.totalCount = 0;
        }
      } catch (error) {
        console.error('查询配置数据异常：', error);
        this.$message.error('配置数据查询失败：网络异常');
        this.allTableData = [];
        this.totalCount = 0;
      } finally {
        this.loading = false;
      }
    },

    // 2. 搜索功能
    handleSearch() {
      this.pagination.currentPage = 1;
      this.handleRefresh();
    },

    // 3. 复制域名
    async copyText(text) {
      try {
        await navigator.clipboard.writeText(text);
        this.$message.success(`域名${text}已复制到剪贴板`);
      } catch (err) {
        console.error('复制失败：', err);
        this.$message.error('复制失败，请手动复制');
      }
    },

    // 4. 新增配置
    handleAdd() {
      this.dialogMode = 'add';
      this.resetForm();
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.configForm?.clearValidate();
      });
    },

    // 5. 编辑配置
    handleEdit(row) {
      this.dialogMode = 'edit';
      // 深拷贝行数据
      const formData = JSON.parse(JSON.stringify(row));
      this.form = {
        id: formData.id,
        configName: formData.configName || '',
        domainName: formData.domainName || '',
        officeWebAddress: formData.officeWebAddress || '',
        checkIpType: formData.checkIpType ? String(formData.checkIpType) : '0',
        openIpregistry: formData.openIpregistry ? String(formData.openIpregistry) : '0',
        status: String(formData.status),
        // 直接赋值数组，适配多选select
        countryBlackList: formData.countryBlackList || [],
        clientInterceptList: formData.clientInterceptList || [],
        ipTypeInterceptList: formData.ipTypeInterceptList || []
      };
      this.dialogVisible = true;
      this.$nextTick(() => {
        this.$refs.configForm?.clearValidate();
      });
    },

    // 6. 切换配置状态
    async handleToggleStatus(row) {
      const targetStatus = row.status === 1 ? 0 : 1;
      const statusText = targetStatus === 1 ? '启用' : '禁用';

      try {
        await this.$confirm(`确认${statusText}该域名配置吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: targetStatus === 1 ? 'success' : 'warning'
        });

        const statusData = {
          id: row.id,
          status: targetStatus
        };

        const response = await request({
          url: '/domain/updateStatus',
          method: 'post',
          data: statusData
        });

        if (response.code === 200) {
          this.allTableData = this.allTableData.map(item => {
            if (item.id === row.id) {
              return { ...item, status: targetStatus };
            }
            return item;
          });
          this.$message.success(`配置已${statusText}`);
        } else {
          this.$message.error(`配置${statusText}失败：` + (response.msg || '未知错误'));
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error(`更新配置状态异常：`, error);
          this.$message.error(`配置${statusText}失败：网络异常或接口错误`);
        }
      }
    },

    // 移除标签（保留，用于手动删除标签）
    removeTag(type, index) {
      switch (type) {
        case 'country':
          this.form.countryBlackList.splice(index, 1);
          break;
        case 'client':
          this.form.clientInterceptList.splice(index, 1);
          break;
        case 'ipType':
          this.form.ipTypeInterceptList.splice(index, 1);
          break;
        default:
          return;
      }
    },

    // 重置表单
    resetForm() {
      this.form = {
        id: null,
        configName: '',
        domainName: '',
        officeWebAddress: '',
        checkIpType: '0',
        openIpregistry: '1',
        status: '1',
        countryBlackList: [],
        clientInterceptList: [],
        ipTypeInterceptList: []
      };
    },

    // 表单提交
    async submitForm() {
      try {
        await this.$refs.configForm.validate();
      } catch (error) {
        this.$message.warning('请完善必填项后提交');
        return;
      }

      this.submitLoading = true;

      const submitData = {
        accessConfiguration: {
          id: this.form.id,
          configName: this.form.configName,
          domainName: this.form.domainName,
          officeWebAddress: this.form.officeWebAddress,
          checkIpType: Number(this.form.checkIpType),
          openIpregistry: Number(this.form.openIpregistry),
          status: Number(this.form.status)
        },
        countryBlackList: this.form.countryBlackList,
        clientInterceptList: this.form.clientInterceptList,
        ipTypeInterceptList: this.form.ipTypeInterceptList
      };

      try {
        let response;
        if (this.dialogMode === 'add') {
          response = await request({
            url: '/domain/addConfig',
            method: 'post',
            data: submitData
          });
        } else {
          response = await request({
            url: '/domain/editConfig',
            method: 'post',
            data: submitData
          });
        }

        if (response.code === 200) {
          const tipText = this.dialogMode === 'add' ? '新增' : '编辑';
          this.$message.success(`${tipText}域名配置成功`);
          this.dialogVisible = false;
          this.handleRefresh();
        } else {
          this.$message.error(`${this.dialogMode === 'add' ? '新增' : '编辑'}域名配置失败：` + (response.msg || '未知错误'));
        }
      } catch (error) {
        console.error('提交配置异常：', error);
        this.$message.error(`${this.dialogMode === 'add' ? '新增' : '编辑'}域名配置失败：网络异常或接口错误`);
      } finally {
        this.submitLoading = false;
      }
    },

    // 弹窗取消
    handleDialogCancel() {
      this.dialogVisible = false;
      this.$nextTick(() => {
        this.$refs.configForm?.clearValidate();
      });
    },

    // 单行删除
    async handleDelete(row) {
      try {
        await this.$confirm(`确认删除域名【${row.domainName}】的访问配置吗？删除后不可恢复！`, '警告', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'error'
        });

        const response = await request({
          url: `/domain/deleteConfig/${row.id}`,
          method: 'post'
        });

        if (response.code === 200) {
          this.$message.success('配置删除成功');
          this.handleRefresh();
        } else {
          this.$message.error('配置删除失败：' + (response.msg || '未知错误'));
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除配置异常：', error);
          this.$message.error('配置删除失败：网络异常或接口错误');
        }
      }
    },

    // 批量删除
    async handleBatchDelete() {
      const count = this.selectedRows.length;
      if (count === 0) {
        return this.$message.warning('请选择要删除的配置');
      }

      try {
        await this.$confirm(`确认批量删除选中的 ${count} 条域名配置吗？删除后不可恢复！`, '危险警告', {
          confirmButtonText: '确定批量删除',
          cancelButtonText: '取消',
          type: 'error'
        });

        const batchDeleteData = {
          ids: this.selectedRows.map(r => r.id)
        };

        const response = await request({
          url: '/domain/batchDeleteConfig',
          method: 'post',
          data: batchDeleteData
        });

        if (response.code === 200) {
          this.$message.success(`批量删除${count}条配置成功`);
          this.selectedRows = [];
          this.handleRefresh();
        } else {
          this.$message.error('批量删除配置失败：' + (response.msg || '未知错误'));
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除配置异常：', error);
          this.$message.error('批量删除配置失败：网络异常或接口错误');
        }
      }
    },

    // 分页回调
    handleSizeChange(val) {
      this.pagination.pageSize = val;
      this.handleRefresh();
    },
    handleCurrentChange(val) {
      this.pagination.currentPage = val;
      this.handleRefresh();
    },

    // 多选回调
    handleSelectionChange(val) {
      this.selectedRows = val;
    }
  }
};
</script>

<style lang="scss" scoped>
/* 1. 基础布局容器 */
.access-config-container {
  padding: 20px;
  background-color: transparent;
  min-height: calc(100vh - 40px);
}

/* 2. 操作栏美化 */
.action-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: transparent;
  padding: 15px 25px;
  border-radius: 12px 12px 0 0;
  border: 1px solid #e8e8e8;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
  gap: 20px;

  .bar-left { display: flex; align-items: center; gap: 15px; }
  .search-item {
    display: flex; align-items: center; gap: 8px;
    .label { font-size: 13px; font-weight: 600; color: #555; white-space: nowrap; }
  }
}

/* 3. 表格与操作列：修复重叠 */
.table-wrapper {
  background: transparent;
  border-radius: 0 0 12px 12px;
  border: 1px solid #e8e8e8;
  border-top: none;
  overflow: hidden;
}

/* 核心修复：操作列增加实色背景和投影，防止透明穿透 */
::v-deep .fixed-op-column {
  background-color: #ffffff !important;
  box-shadow: -4px 0 10px rgba(0,0,0,0.06);
}

.solid-op-container {
  display: flex;
  justify-content: center;
  gap: 8px;
  background: transparent;
}

.btn-op-edit, .btn-op-toggle, .btn-op-delete {
  padding: 6px 12px !important;
  border-radius: 6px !important;
  font-weight: 600 !important;
  font-size: 12px !important;
  transition: all 0.3s;
  &:hover { filter: brightness(0.9); transform: translateY(-1px); }
}

.btn-op-edit { color: #3f6ad8; background: #eef2ff; }
.btn-op-delete { color: #d92550; background: #fff1f1; }

/* 4. 标签风格优化 */
.domain-click-tag {
  background: #3f6ad8; color: #fff;
  padding: 3px 10px; border-radius: 6px;
  cursor: pointer; font-weight: 500;
  &:hover { box-shadow: 0 3px 6px rgba(63, 106, 216, 0.3); }
}

.inner-country-tag { background: #fdf2f7; color: #d63384; border-color: #fbcce1; margin: 2px; }
.inner-client-tag { background: #f0fff4; color: #28a745; border-color: #c6f6d5; margin: 2px; }
.inner-ip-tag { background: #fffaf0; color: #d69e2e; border-color: #fef3c7; margin: 2px; }

/* 5. Dialog 深度美化 */
::v-deep .art-modern-dialog {
  border-radius: 16px !important;
  overflow: hidden;
  .el-dialog__header { background: #f8f9fb; padding: 20px 25px; border-bottom: 1px solid #eee; }
  .el-dialog__title { font-weight: bold; color: #333; }
  .el-dialog__body { padding: 25px 35px; }
}

.form-section-title {
  font-size: 14px; font-weight: 800; color: #3f6ad8;
  margin: 20px 0 15px 0; padding-left: 10px;
  border-left: 4px solid #3f6ad8;
  &:first-child { margin-top: 0; }
}

.form-row-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
.modern-tag-wall { margin-top: 10px; display: flex; flex-wrap: wrap; gap: 6px; }

.switch-grid {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 15px;
  .switch-item-card {
    background: #f8f9fb; padding: 12px; border-radius: 10px;
    display: flex; flex-direction: column; align-items: center; gap: 8px;
    border: 1px solid #eee;
    .s-label { font-size: 12px; font-weight: bold; color: #666; }
  }
}

/* 按钮发光效果 */
.btn-blue-solid { background: #3f6ad8; border: none; color: #fff; }
.btn-search-blue { background: linear-gradient(135deg, #4f7df5 0%, #3f6ad8 100%); border: none; }
.btn-submit-glow {
  background: #3f6ad8; border: none; padding: 10px 25px !important;
  box-shadow: 0 4px 12px rgba(63, 106, 216, 0.4);
}
.time-dim { color: #999; font-size: 12px; }
.tip-text { font-size: 11px; color: #bbb; margin-top: 4px; }
</style>
