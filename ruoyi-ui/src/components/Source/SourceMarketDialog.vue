<template>
  <el-dialog
    :title="dialogTitle"
    :visible.sync="localVisible"
    width="680px"
    append-to-body
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      label-position="left"
      status-icon
    >
      <el-form-item label="源码名称" prop="title">
        <el-input
          v-model="formData.title"
          placeholder="请输入源码名称，2-50个字符"
          maxlength="50"
          show-word-limit
          clearable
        />
      </el-form-item>

      <el-form-item label="分类" prop="category">
        <el-select
          v-model="formData.category"
          placeholder="请选择分类"
          style="width: 100%"
          clearable
        >
          <el-option label="支付" value="payment" />
          <el-option label="社交引导" value="social" />
          <el-option label="电商平台" value="ecommerce" />
          <el-option label="其他" value="default" />
        </el-select>
      </el-form-item>

      <el-form-item label="封面图片" prop="cover">
        <div class="cover-uploader">
          <el-input
            v-model="formData.cover"
            placeholder="请输入封面图片URL地址"
            maxlength="255"
            clearable
            class="url-input"
          >
            <template slot="append">
              <el-button
                icon="el-icon-picture"
                @click="handlePreview"
                :disabled="!formData.cover"
              >
                预览
              </el-button>
            </template>
          </el-input>
          <div v-if="formData.cover" class="cover-preview">
            <el-image
              :src="formData.cover"
              fit="cover"
              class="preview-image"
              :preview-src-list="[formData.cover]"
            >
              <div slot="error" class="preview-error">
                <i class="el-icon-picture-outline"></i>
                <span>图片加载失败</span>
              </div>
            </el-image>
          </div>
        </div>
      </el-form-item>

      <el-form-item label="官网地址" prop="officialWebsite">
        <el-input
          v-model="formData.officialWebsite"
          placeholder="请输入官网地址"
          maxlength="255"
          clearable
        >
          <template slot="prepend">https://</template>
        </el-input>
      </el-form-item>

      <el-form-item label="技术描述" prop="description">
        <el-input
          v-model="formData.description"
          type="textarea"
          :rows="4"
          placeholder="请输入技术架构描述，最多500个字符"
          maxlength="500"
          show-word-limit
          resize="none"
        />
      </el-form-item>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="当前版本" prop="currentVersion">
            <el-input
              v-model="formData.currentVersion"
              placeholder="例如：1.0.0"
              maxlength="20"
              clearable
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="源码路径" prop="basePath">
        <el-input
          v-model="formData.basePath"
          placeholder="请输入服务器源码存放路径"
          maxlength="255"
          clearable
        >
          <template slot="prepend">
            <i class="el-icon-folder"></i>
          </template>
        </el-input>
      </el-form-item>
    </el-form>

    <div slot="footer" class="dialog-footer">
      <el-button @click="handleClose" :disabled="submitting">取 消</el-button>
      <el-button
        type="primary"
        @click="handleSubmit"
        :loading="submitting"
        :disabled="!isFormValid"
      >
        {{ submitting ? '提交中...' : '确 定' }}
      </el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'SourceMarketDialog',
  props: {
    visible: Boolean,
    data: Object,
    mode: String // 'create' 或 'edit'
  },
  data() {
    // 版本号验证规则
    const validateVersion = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入版本号'));
      } else if (!/^\d+(\.\d+)*$/.test(value)) {
        callback(new Error('版本号格式不正确，如：1.0.0'));
      } else {
        callback();
      }
    };

    // URL验证规则
    const validateURL = (rule, value, callback) => {
      if (value && !/^(https?:\/\/)?([\w.-]+)\.([a-z]{2,})(\/\S*)?$/i.test(value)) {
        callback(new Error('请输入正确的URL地址'));
      } else {
        callback();
      }
    };

    return {
      localVisible: this.visible,
      submitting: false,
      formData: this.getDefaultForm(),
      formRules: {
        title: [
          { required: true, message: '请输入源码名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择分类', trigger: 'change' }
        ],
        currentVersion: [
          { required: true, validator: validateVersion, trigger: 'blur' }
        ],
        officialWebsite: [
          { validator: validateURL, trigger: 'blur' }
        ],
        cover: [
          { validator: validateURL, trigger: 'blur' }
        ],
        description: [
          { max: 500, message: '描述不能超过500个字符', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' }
        ]
      }
    };
  },
  computed: {
    dialogTitle() {
      return this.mode === 'create' ? '新增源码' : `编辑源码 - ${this.formData.title}`;
    },
    isFormValid() {
      return this.formData.title && this.formData.category && this.formData.currentVersion;
    }
  },
  watch: {
    visible(val) {
      this.localVisible = val;
      if (val) {
        this.initializeForm();
      }
    },
    localVisible(val) {
      this.$emit('update:visible', val);
      if (!val) {
        // 对话框关闭时重置表单
        this.$nextTick(() => {
          this.formData = this.getDefaultForm();
          this.submitting = false;
        });
      }
    }
  },
  methods: {
    getDefaultForm() {
      return {
        title: '',
        category: 'default',
        cover: '',
        officialWebsite: '',
        description: '',
        currentVersion: '1.0.0',
        basePath: '',
        status: 1
      };
    },

    initializeForm() {
      if (this.mode === 'edit' && this.data) {
        this.formData = { ...this.getDefaultForm(), ...this.data };
      } else {
        this.formData = this.getDefaultForm();
      }

      // 清除表单验证
      this.$nextTick(() => {
        if (this.$refs.formRef) {
          this.$refs.formRef.clearValidate();
        }
      });
    },

    handleClose() {
      this.localVisible = false;
      this.$emit('close');
    },

    handlePreview() {
      if (this.formData.cover) {
        window.open(this.formData.cover, '_blank', 'noopener,noreferrer');
      }
    },

    async handleSubmit() {
      try {
        // 表单验证 [8](@ref)
        const valid = await this.$refs.formRef.validate();
        if (!valid) {
          this.$message.warning('请完善表单信息');
          return;
        }

        this.submitting = true;

        // 预处理数据
        const submitData = this.prepareSubmitData();
        this.$emit('confirm', submitData);

      } catch (error) {
        console.error('表单验证失败:', error);
        this.$message.error('表单验证失败，请检查输入');
      }
    },

    prepareSubmitData() {
      const data = { ...this.formData };

      // 清理空字符串
      Object.keys(data).forEach(key => {
        if (data[key] === '') {
          data[key] = null;
        }
      });

      // 确保状态为数字类型
      data.status = Number(data.status);

      return data;
    }
  }
};
</script>

<style scoped>
.dialog-footer {
  text-align: right;
  padding: 20px 0 0;
}

.cover-uploader {
  width: 100%;
}

.url-input {
  margin-bottom: 12px;
}

.cover-preview {
  margin-top: 8px;
  text-align: center;
}

.preview-image {
  width: 120px;
  height: 80px;
  border-radius: 6px;
  border: 1px solid #e8e8e8;
  cursor: pointer;
  transition: transform 0.2s ease;
}

.preview-image:hover {
  transform: scale(1.05);
}

.preview-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #c0c4cc;
  font-size: 12px;
}

.preview-error i {
  font-size: 24px;
  margin-bottom: 4px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .el-dialog {
    width: 95% !important;
    margin: 20px auto;
  }

  .el-form-item {
    margin-bottom: 20px;
  }
}

/* 表单样式优化 */
::v-deep .el-form-item__label {
  font-weight: 500;
  color: #606266;
}

::v-deep .el-input__count {
  background: transparent;
}

::v-deep .el-textarea__inner {
  min-height: 100px;
  resize: vertical;
}
</style>
