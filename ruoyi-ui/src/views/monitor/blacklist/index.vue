<template>
  <div class="access-config-container">
    <div class="action-bar">
      <div class="bar-left">
        <el-button size="small" @click="handleRefresh" :loading="loading">刷新</el-button>
        <el-button type="primary" size="small" class="btn-blue" @click="handleAdd">新增配置</el-button>
        <el-button
          type="danger"
          size="small"
          class="btn-red-plain"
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

      <div class="bar-center">
        <span class="warn-text">域名访问配置管理（含国家黑名单/设备拦截/IP类型拦截）</span>
      </div>

      <div class="bar-right">
        <el-button type="primary" size="small" class="btn-blue" @click="handleSearch">搜索</el-button>
      </div>
    </div>

    <div class="table-wrapper">
      <el-table
        v-loading="loading"
        :data="pagedData"
        style="width: 100%"
        @selection-change="handleSelectionChange"
        class="custom-table"
      >
        <el-table-column type="selection" width="50" align="center" />

        <el-table-column prop="configName" label="配置名称" align="center" min-width="150" show-overflow-tooltip />

        <el-table-column prop="domainName" label="域名" align="center" min-width="200" show-overflow-tooltip>
          <template slot-scope="scope">
            <span class="domain-tag" title="点击复制域名" @click="copyText(scope.row.domainName)">
              {{ scope.row.domainName }}
            </span>
          </template>
        </el-table-column>

        <el-table-column label="配置状态" align="center" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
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
                class="country-tag"
              >
                <!-- 回显字典标签（中文），如果后端存的是value -->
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
                class="client-tag"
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
                class="ip-type-tag"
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
            {{ scope.row.createTime ? formatDate(scope.row.createTime) : '-' }}
          </template>
        </el-table-column>

        <el-table-column label="操作" align="center" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="text"
              class="btn-edit"
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              type="text"
              class="btn-toggle"
              :style="{color: scope.row.status === 1 ? '#d92550' : '#28a745'}"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button
              type="text"
              class="btn-delete"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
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

    <!-- 新增/编辑配置弹窗 -->
    <el-dialog
      :title="dialogMode === 'add' ? '新增域名访问配置' : '编辑域名访问配置'"
      :visible.sync="dialogVisible"
      width="650px"
      append-to-body
      :close-on-click-modal="false"
    >
      <el-form :model="form" label-width="100px" size="small" ref="configForm">
        <el-form-item label="配置名称" prop="configName" :rules="[{required: true, message: '请输入配置名称', trigger: 'blur'}]">
          <el-input v-model="form.configName" placeholder="请输入配置名称（如：百度域名配置）"></el-input>
        </el-form-item>
        <el-form-item label="域名" prop="domainName" :rules="[{required: true, message: '请输入域名', trigger: 'blur'}]">
          <el-input v-model="form.domainName" placeholder="请输入完整域名（如：www.baidu.com）"></el-input>
        </el-form-item>
        <el-form-item label="办公网站地址" prop="officeWebAddress">
          <el-input v-model="form.officeWebAddress" placeholder="可选，输入办公网站地址"></el-input>
        </el-form-item>
        <el-form-item label="IP类型检查开关">
          <el-switch
            v-model="form.checkIpType"
            active-value="1"
            inactive-value="0"
            active-text="开启"
            inactive-text="关闭"
          />
        </el-form-item>
        <el-form-item label="IPregistry API开关">
          <el-switch
            v-model="form.openIpregistry"
            active-value="1"
            inactive-value="0"
            active-text="开启"
            inactive-text="关闭"
          />
        </el-form-item>

        <!-- 国家黑名单配置：替换为多选el-select -->
        <el-form-item label="国家黑名单">
          <div class="select-tag-wrapper">
            <!-- 多选下拉选择器：绑定表单数组，直接选择字典数据 -->
            <el-select
              v-model="form.countryBlackList"
              multiple
              collapse-tags
              size="small"
              placeholder="请选择国家（可多选）"
              style="width: 100%"
            >
              <el-option
                v-for="item in countryNameList"
                :key="item.value"
                :label="item.text"
                :value="item.value"
              />
            </el-select>
            <!-- 保留标签展示（可选，el-select已自带collapse-tags折叠标签） -->
            <div class="tag-list" style="margin-top: 8px;">
              <el-tag
                v-for="(item, index) in form.countryBlackList"
                :key="index"
                closable
                size="mini"
                class="country-tag"
                @close="removeTag('country', index)"
              >
                {{ getDictLabel('country', item) }}
              </el-tag>
            </div>
          </div>
          <div class="tip-text">提示：勾选国家后自动添加，点击标签关闭按钮可删除</div>
        </el-form-item>

        <!-- 设备拦截配置：替换为多选el-select -->
        <el-form-item label="设备拦截列表">
          <div class="select-tag-wrapper">
            <el-select
              v-model="form.clientInterceptList"
              multiple
              collapse-tags
              size="small"
              placeholder="请选择设备类型（可多选）"
              style="width: 100%"
            >
              <el-option
                v-for="item in equipmentTypeList"
                :key="item.value"
                :label="item.text"
                :value="item.value"
              />
            </el-select>
            <div class="tag-list" style="margin-top: 8px;">
              <el-tag
                v-for="(item, index) in form.clientInterceptList"
                :key="index"
                closable
                size="mini"
                class="client-tag"
                @close="removeTag('client', index)"
              >
                {{ getDictLabel('client', item) }}
              </el-tag>
            </div>
          </div>
          <div class="tip-text">提示：勾选设备类型后自动添加，点击标签关闭按钮可删除</div>
        </el-form-item>

        <!-- IP类型拦截配置：替换为多选el-select -->
        <el-form-item label="IP类型拦截列表">
          <div class="select-tag-wrapper">
            <el-select
              v-model="form.ipTypeInterceptList"
              multiple
              collapse-tags
              size="small"
              placeholder="请选择IP类型（可多选）"
              style="width: 100%"
            >
              <el-option
                v-for="item in ipTypeList"
                :key="item.value"
                :label="item.text"
                :value="item.value"
              />
            </el-select>
            <div class="tag-list" style="margin-top: 8px;">
              <el-tag
                v-for="(item, index) in form.ipTypeInterceptList"
                :key="index"
                closable
                size="mini"
                class="ip-type-tag"
                @close="removeTag('ipType', index)"
              >
                {{ getDictLabel('ipType', item) }}
              </el-tag>
            </div>
          </div>
          <div class="tip-text">提示：勾选IP类型后自动添加，点击标签关闭按钮可删除</div>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button size="small" @click="handleDialogCancel">取消</el-button>
        <el-button size="small" type="primary" class="btn-blue" @click="submitForm" :loading="submitLoading">确定</el-button>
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
        status: '1',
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
          this.totalCount = result.total || 0;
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
        openIpregistry: formData.openIpregistry ? String(formData.openIpregistry) : '1',
        status: formData.status ? String(formData.status) : '1',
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
.access-config-container {
  padding: 10px;
  background-color: #f8f9fa;
  min-height: calc(100vh - 50px);
}

/* 操作栏样式 */
.action-bar {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 12px 15px;
  border: 1px solid #ebeef5;
  border-bottom: none;
  gap: 15px;

  .bar-left {
    display: flex;
    align-items: center;
    gap: 15px;
  }

  .search-item {
    display: flex;
    align-items: center;
    gap: 8px;

    .label {
      font-size: 13px;
      color: #333;
      white-space: nowrap;
    }
  }

  .bar-center {
    flex: 1;
    text-align: center;

    .warn-text {
      color: #3f6ad8;
      font-size: 13px;
      font-weight: 500;
    }
  }

  .bar-right {
    display: flex;
    gap: 5px;
  }
}

/* 按钮样式 */
.btn-blue {
  background-color: #3f6ad8;
  border-color: #3f6ad8;
}

.btn-red-plain {
  background-color: #f8d7da;
  border-color: #f5c6cb;
  color: #721c24;
}

.btn-edit {
  color: #3f6ad8;
  background-color: #eef2ff;
  padding: 5px 12px;
  border-radius: 4px;
  font-size: 12px;

  &:hover {
    background-color: #dbeafe;
  }
}

.btn-toggle {
  padding: 5px 12px;
  border-radius: 4px;
  font-size: 12px;
  background-color: #f5f5f5;

  &:hover {
    opacity: 0.8;
  }
}

.btn-delete {
  color: #d92550;
  background-color: #fff1f1;
  padding: 5px 12px;
  border-radius: 4px;
  font-size: 12px;
  margin-left: 5px;

  &:hover {
    background-color: #ffe4e4;
  }
}

/* 标签样式 */
.domain-tag {
  background-color: #3f6ad8;
  color: #fff;
  padding: 2px 10px;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;

  &:hover {
    opacity: 0.9;
  }
}

.country-tag {
  background-color: #d63384;
  color: #fff;
  margin: 2px;
}

.client-tag {
  background-color: #28a745;
  color: #fff;
  margin: 2px;
}

.ip-type-tag {
  background-color: #ffc107;
  color: #212529;
  margin: 2px;
}

.empty-text {
  color: #999;
  font-size: 12px;
}

/* 多选select+标签容器样式 */
.select-tag-wrapper {
  width: 100%;

  .tag-list {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
  }
}

/* 表格样式 */
.custom-table {
  ::v-deep th {
    background-color: #f8f9fa !important;
    color: #333;
    height: 45px;
  }

  ::v-deep .el-table__row {
    height: 60px;
  }
}

/* 弹窗样式 */
.tip-text {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

/* 分页样式 */
.pagination-container {
  padding: 15px;
  background: #fff;
  border: 1px solid #ebeef5;
  display: flex;
  justify-content: flex-end;
}
</style>
