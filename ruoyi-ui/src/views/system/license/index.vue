<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" label-width="80px">
      <el-form-item label="状态" prop="isActive">
        <el-select v-model="queryParams.isActive" placeholder="激活状态" clearable>
          <el-option label="未激活" :value="0" />
          <el-option label="已激活" :value="1" />
          <el-option label="已吊销" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="硬件指纹" prop="boundHardwareHash">
        <el-input v-model="queryParams.boundHardwareHash" placeholder="请输入指纹" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd">生成激活码</el-button>
      </el-col>
    </el-row>

    <el-table v-loading="loading" :data="licenseList">
      <el-table-column label="ID" align="center" prop="id" width="60" />
      <el-table-column label="激活码" align="center" width="160">
        <template slot-scope="scope">
          <el-button type="text" @click="copyLicense(scope.row)">点击复制激活码</el-button>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="isActive">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.isActive === 0" type="info">未激活</el-tag>
          <el-tag v-else-if="scope.row.isActive === 1" type="success">已激活</el-tag>
          <el-tag v-else-if="scope.row.isActive === 2" type="danger">已吊销</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时长(天)" align="center" prop="durationDays" />
      <el-table-column label="下载(余/总)" align="center">
        <template slot-scope="scope">
          {{ scope.row.remainingDownloads }} / {{ scope.row.maxDownloads }}
        </template>
      </el-table-column>
      <el-table-column label="授权到期" align="center" prop="tokenExpiryDate" width="160">
        <template slot-scope="scope">
          <span>{{ parseTime(scope.row.tokenExpiryDate, '{y}-{m}-{d} {h}:{i}:{s}') }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" :show-overflow-tooltip="true" />
      <el-table-column label="操作" align="center">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdateRemark(scope.row)"
          >备注</el-button>
          <el-button
            v-if="scope.row.isActive !== 2"
            size="mini"
            type="text"
            icon="el-icon-circle-close"
            style="color: #f56c6c"
            @click="handleRevoke(scope.row)"
          >吊销</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total>0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <el-dialog title="批量生成激活码" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="授权天数" prop="durationDays">
          <el-input-number v-model="form.durationDays" :min="1" :max="3650" />
        </el-form-item>
        <el-form-item label="下载次数" prop="maxDownloads">
          <el-input-number v-model="form.maxDownloads" :min="0" />
        </el-form-item>
        <el-form-item label="激活截止" prop="activationExpiryDate">
          <el-date-picker v-model="form.activationExpiryDate" type="date" value-format="yyyy-MM-dd HH:mm:ss" placeholder="在此日期前必须激活" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="发给哪个客户的？" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {listLicense, delLicense, generateLicense, revokeLicense, updateRemark} from "@/api/system/license";
import {parseTime} from "../../../utils/ruoyi";

export default {
  name: "License",
  data() {
    return {
      loading: true,
      total: 0,
      licenseList: [],
      open: false,
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        isActive: undefined,
        boundHardwareHash: undefined
      },
      form: {},
      rules: {
        durationDays: [{ required: true, message: "时长不能为空", trigger: "blur" }],
        activationExpiryDate: [{ required: true, message: "截止日期不能为空", trigger: "blur" }]
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    parseTime,
    handleRevoke(row) {
      this.$modal.confirm('吊销后该设备将立即失去授权，是否确认吊销？').then(() => {
        return revokeLicense(row.id);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("已成功吊销该授权");
      });
    },
    getList() {
      this.loading = true;
      listLicense(this.queryParams).then(response => {
        this.licenseList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 修改备注按钮操作 */
    handleUpdateRemark(row) {
      this.$prompt('请输入当前激活码的新备注', '修改备注', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputValue: row.remark, // 默认显示当前备注
        inputPlaceholder: '请输入备注信息'
      }).then(({ value }) => {
        // 调用 API 接口
        updateRemark(row.id, value).then(response => {
          this.$modal.msgSuccess("备注修改成功");
          this.getList(); // 刷新列表
        });
      }).catch(() => {
        // 点击取消，不执行任何操作
      });
    },
    // 一键复制激活码的核心逻辑
    copyLicense(row) {
      // 这里的组合逻辑必须和后端 generate 时一致
      const fullCode = row.codeData + "." + row.codeSignature;
      if (!fullCode) return;
      try {
        navigator.clipboard.writeText(fullCode).then(() => {
          this.$message({ message: `激活码复制成功`, type: 'success', duration: 1500 });
        });
      } catch (e) {
        // 兼容低版本浏览器
        const input = document.createElement('textarea');
        input.value = fullCode;
        document.body.appendChild(input);
        input.select();
        document.execCommand('copy');
        document.body.removeChild(input);
        this.$message({ message: `激活码复制成功`, type: 'success', duration: 1500 });
      }
    },
    cancel() {
      this.open = false;
      this.reset();
    },
    reset() {
      this.form = {
        durationDays: 30,
        maxDownloads: 100,
        activationExpiryDate: null,
        remark: null
      };
      this.resetForm("form");
    },
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    handleAdd() {
      this.reset();
      this.open = true;
    },
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          generateLicense(this.form).then(response => {
            this.$modal.msgSuccess("激活码生成成功");
            this.open = false;
            this.getList();
          });
        }
      });
    },
    handleDelete(row) {
      if (row.isActive === 1){
        this.$modal.msgWarning('当前激活码已激活，不可删除')
        return;
      }
      this.$modal.confirm('是否确认删除编号为"' + row.id + '"的数据项？').then(() => {
        return delLicense(row.id);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      });
    }
  }
};
</script>
