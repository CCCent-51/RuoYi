<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
      <el-form-item label="操作地址" prop="operIp">
        <el-input
          v-model="queryParams.operIp"
          placeholder="请输入操作地址"
          clearable
          style="width: 240px;"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="系统模块" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入系统模块"
          clearable
          style="width: 240px;"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="类型" prop="businessType">
        <el-select
          v-model="queryParams.businessType"
          placeholder="操作类型"
          clearable
          style="width: 240px"
        >
          <el-option
            v-for="dict in dict.type.sys_oper_type"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="拦截状态" prop="isInterception">
        <el-select
          v-model="queryParams.isInterception"
          placeholder="拦截状态"
          clearable
          style="width: 240px"
        >
          <el-option label="未拦截" value="0" />
          <el-option label="已拦截" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item label="访问域名" prop="domainUrl">
        <el-input
          v-model="queryParams.domainUrl"
          placeholder="请输入访问域名"
          clearable
          style="width: 240px;"
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="操作时间">
        <el-date-picker
          v-model="dateRange"
          style="width: 240px"
          value-format="yyyy-MM-dd HH:mm:ss"
          type="daterange"
          range-separator="-"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          :default-time="['00:00:00', '23:59:59']"
        ></el-date-picker>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['monitor:operlog:remove']"
        >删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          @click="handleClean"
          v-hasPermi="['monitor:operlog:remove']"
        >清空</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['monitor:operlog:export']"
        >导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table ref="tables" v-loading="loading" :data="list" @selection-change="handleSelectionChange" :default-sort="defaultSort" @sort-change="handleSortChange">
      <el-table-column type="selection" width="50" align="center" />
      <el-table-column label="日志编号" align="center" prop="id" />
      <el-table-column label="系统模块" align="center" prop="title" :show-overflow-tooltip="true" />
      <el-table-column label="操作类型" align="center" prop="businessType">
        <template slot-scope="scope">
          <dict-tag :options="dict.type.sys_oper_type" :value="scope.row.businessType"/>
        </template>
      </el-table-column>
      <el-table-column label="操作地址" align="center" prop="operIp" width="130" :show-overflow-tooltip="true" />
      <el-table-column label="访问域名" align="center" prop="domainUrl" :show-overflow-tooltip="true" />
      <el-table-column label="拦截状态" align="center" prop="isInterception">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.isInterception === 0" type="success">未拦截</el-tag>
          <el-tag v-else-if="scope.row.isInterception === 1" type="danger">已拦截</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="拦截信息" align="center" prop="interceptionMessage" :show-overflow-tooltip="true" />
      <el-table-column label="操作日期" align="center" prop="operTime" width="160" sortable="custom" :sort-orders="['descending', 'ascending']">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.operTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-view"
            @click="handleView(scope.row,scope.index)"
            v-hasPermi="['monitor:operlog:query']"
          >详细</el-button>
          <!-- 一键拉黑按钮：无弹窗，点击即触发自动拉黑 -->
          <el-button
            size="mini"
            type="text"
            icon="el-icon-ban"
            class="btn-blacklist"
            @click="handleAutoBlacklist(scope.row)"
            v-hasPermi="['monitor:operlog:blacklist']"
            style="color: #d92550;"
          >拉黑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 操作日志详细弹窗：适配新表字段 -->
    <el-dialog title="系统访问控制日志详细" :visible.sync="open" width="800px" append-to-body>
      <el-form ref="form" :model="form" label-width="100px" size="mini">
        <el-row>
          <el-col :span="12">
            <el-form-item label="操作模块：">{{ form.title }} / {{ typeFormat(form) }}</el-form-item>
            <el-form-item label="操作地址：">{{ form.operIp }} / {{ form.domainUrl }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="拦截状态：">
              <el-tag v-if="form.isInterception === 0" type="success">未拦截</el-tag>
              <el-tag v-else-if="form.isInterception === 1" type="danger">已拦截</el-tag>
            </el-form-item>
            <el-form-item label="操作时间：">{{ parseTime(form.operTime) }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="业务类型：">{{ form.businessType }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="User-Agent：">{{ form.userAgent || '未知' }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="客户端扩展信息：">{{ form.clientInfo || '无' }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="拦截提示信息：" v-if="form.isInterception === 1">
              {{ form.interceptionMessage || '无' }}
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="open = false">关 闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { selectSysControlLogList, delSysControlLog, cleanSysControlLog, exportSysControlLog } from "@/api/monitor/sysControlLog"
import request from "@/utils/request"; // 引入request，用于调用拉黑接口

export default {
  name: "ControlLog",
  dicts: ['sys_oper_type', 'sys_common_status'],
  data() {
    return {
      // 遮罩层
      loading: true,
      // 选中数组
      ids: [],
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 表格数据
      list: [],
      // 是否显示弹出层
      open: false,
      // 日期范围
      dateRange: [],
      // 默认排序
      defaultSort: { prop: "operTime", order: "descending" },
      // 表单参数
      form: {},
      // 查询参数：适配新Controller，移除无效字段，新增isInterception/domainUrl
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        operIp: undefined,
        title: undefined,
        businessType: undefined,
        isInterception: undefined,
        domainUrl: undefined
      }
    }
  },
  created() {
    this.getList()
  },
  methods: {
    /** 查询系统访问控制日志 */
    getList() {
      this.loading = true
      // 2. 调用新接口，适配IPage分页返回格式（records对应数据列表，total对应总条数）
      selectSysControlLogList(this.addDateRange(this.queryParams, this.dateRange)).then( response => {
          // 适配MyBatis-Plus分页返回格式
          this.list = response.result.records
          this.total = response.result.total
          this.loading = false
        }
      )
    },
    // 操作日志类型字典翻译
    typeFormat(row) {
      return this.selectDictLabel(this.dict.type.sys_oper_type, row.businessType)
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1
      this.getList()
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.dateRange = []
      this.resetForm("queryForm")
      this.queryParams.pageNum = 1
      this.$refs.tables.sort(this.defaultSort.prop, this.defaultSort.order)
      this.getList() // 重置后重新查询
    },
    /** 多选框选中数据 */
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.id) // 替换operId为id
      this.multiple = !selection.length
    },
    /** 排序触发事件（保留，若后端需自定义排序可扩展） */
    handleSortChange(column) {
      this.queryParams.orderByColumn = column.prop
      this.queryParams.isAsc = column.order === 'ascending' ? 'asc' : 'desc'
      this.getList()
    },
    /** 详细按钮操作 */
    handleView(row) {
      this.open = true
      this.form = row
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const logIds = row.id || this.ids // 替换operId为id
      this.$modal.confirm('是否确认删除日志编号为"' + logIds + '"的数据项？').then(function() {
        return delSysControlLog(logIds)
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("删除成功")
      }).catch(() => {})
    },
    /** 清空按钮操作 */
    handleClean() {
      this.$modal.confirm('是否确认清空所有系统访问控制日志数据项？').then(function() {
        return cleanSysControlLog()
      }).then(() => {
        this.getList()
        this.$modal.msgSuccess("清空成功")
      }).catch(() => {})
    },
    /** 导出按钮操作 */
    handleExport() {
      exportSysControlLog(this.queryParams).then( response => {
        // 关键：此时response是原始响应对象，blob流在response.data中
        const blobData = response.data;
        // 过滤无效blob（异常场景下的兜底）
        if (!blobData || blobData.size === 0) {
          this.$modal.msgError("导出失败：无有效数据");
          return;
        }

        // 创建blob（无需手动指定type，使用后端响应头默认类型）
        const blob = new Blob([blobData]);

        // 创建临时下载链接
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;

        // 从响应头中解析后端返回的文件名（避免中文乱码）
        let fileName = `系统访问控制日志_${new Date().getTime()}.xlsx`;
        const contentDisposition = response.headers['content-disposition'];
        if (contentDisposition) {
          try {
            const fileNameMatch = contentDisposition.match(/filename\*=UTF-8''(.*)/);
            if (fileNameMatch && fileNameMatch.length > 1) {
              fileName = decodeURIComponent(fileNameMatch[1]);
            }
          } catch (e) {
            console.warn("解析文件名失败，使用默认文件名", e);
          }
        }
        a.download = fileName;

        // 触发下载
        document.body.appendChild(a);
        a.click();

        // 清理资源
        window.URL.revokeObjectURL(url);
        document.body.removeChild(a);
        this.$modal.msgSuccess("日志导出成功");
      }).catch( error => {
        this.$modal.msgError("日志导出失败：" + (error.message || "未知错误"));
      })
    },
    /** 自动拉黑：点击即提交，无需填写任何信息 */
    async handleAutoBlacklist(row) {
      // 1. 基础校验：确保IP和域名有效，避免无效提交
      if (!row.operIp || !row.domainUrl) {
        this.$modal.msgError("拉黑失败：缺少有效IP或域名信息");
        return;
      }

      // 2. 二次确认：防止用户误操作（可按需删除此段，实现无确认直接拉黑）
      try {
        await this.$modal.confirm(`确认永久拉黑IP【${row.operIp}】及对应域名【${row.domainUrl}】吗？`, "拉黑确认", {
          confirmButtonText: "确定拉黑",
          cancelButtonText: "取消",
          type: "warning"
        });
      } catch (error) {
        // 用户点击取消，终止拉黑流程
        return;
      }

      // 3. 显示加载状态，提升用户体验
      const loadingInstance = this.$modal.loading("正在执行拉黑操作，请稍候...");

      try {
        // 4. 自动构造黑名单提交参数（与原黑名单接口完全兼容）
        const autoBlacklistData = {
          accessConfiguration: {
            id: null, // 新增配置，id为null
            configName: `自动拉黑-${row.operIp}-${new Date().getTime()}`, // 自动命名，避免重复
            domainName: row.domainUrl, // 取自日志行的域名
            officeWebAddress: "", // 非必填项，留空即可
            checkIpType: 1, // 强制开启IP类型检查，确保IP拦截生效
            openIpregistry: 0, // 关闭IPregistry API（默认配置，可按需调整）
            status: 1 // 配置启用状态，拉黑后立即生效
          },
          countryBlackList: [], // 无国家黑名单限制
          clientInterceptList: [], // 无设备拦截限制
          ipTypeInterceptList: [row.operIp] // 核心：将当前日志的IP加入拦截列表
        };

        // 5. 调用原黑名单新增接口，完成自动拉黑
        const response = await request({
          url: "/domain/addConfig",
          method: "post",
          data: autoBlacklistData
        });

        // 6. 结果提示
        if (response.code === 200) {
          this.$modal.msgSuccess(`IP【${row.operIp}】及域名【${row.domainUrl}】已成功拉黑！`);
          // 可选：刷新日志列表，无需额外操作黑名单列表（接口已自动同步）
          // this.getList();
        } else {
          this.$modal.msgError(`拉黑失败：${response.msg || "接口返回异常"}`);
        }
      } catch (error) {
        // 异常捕获：网络错误/接口报错等
        console.error("自动拉黑接口调用异常：", error);
        this.$modal.msgError(`拉黑失败：${error.message || "网络异常，请稍后重试"}`);
      } finally {
        // 7. 关闭加载状态，无论成功失败都执行
        loadingInstance.close();
      }
    }
  }
}
</script>

<style lang="scss" scoped>
// 原有样式不变
.app-container {
  padding: 15px;
}

.mb8 {
  margin-bottom: 8px;
}

.dialog-footer {
  text-align: center;
}

// 拉黑按钮样式优化，保持视觉一致性
.btn-blacklist {
  &:hover {
    opacity: 0.8;
    text-decoration: underline;
  }
}
</style>
