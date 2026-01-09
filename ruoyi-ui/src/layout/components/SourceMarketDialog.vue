<template>
  <el-dialog
    :title="dialogTitle"
    :visible.sync="localVisible"
    width="600px"
    append-to-body
    @close="handleClose"
  >
    <el-form
      ref="form"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      label-position="left"
    >
      <el-form-item label="源码名称" prop="title">
        <el-input
          v-model="formData.title"
          placeholder="请输入源码名称"
          maxlength="100"
        />
      </el-form-item>

      <el-form-item label="分类" prop="category">
        <el-select v-model="formData.category" placeholder="请选择分类" style="width: 100%">
          <el-option label="支付" value="payment" />
          <el-option label="社交引导" value="social" />
          <el-option label="电商平台" value="ecommerce" />
          <el-option label="其他" value="default" />
        </el-select>
      </el-form-item>

      <el-form-item label="封面图片" prop="cover">
        <el-input
          v-model="formData.cover"
          placeholder="请输入封面图片URL"
          maxlength="255"
        >
          <el-button slot="append" icon="el-icon-picture" @click="handlePreview">
            预览
          </el-button>
        </el-input>
      </el-form-item>

      <el-form-item label="官网地址" prop="officialWebsite">
        <el-input
          v-model="formData.officialWebsite"
          placeholder="请输入官网地址"
          maxlength="255"
        />
      </el-form-item>

      <el-form-item label="技术描述" prop="description">
        <el-input
          v-model="formData.description"
          type="textarea"
          :rows="3"
          placeholder="请输入技术架构描述"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="当前版本" prop="currentVersion">
        <el-input
          v-model="formData.currentVersion"
          placeholder="例如：1.0.0"
          maxlength="20"
        />
      </el-form-item>

      <el-form-item label="源码路径" prop="basePath">
        <el-input
          v-model="formData.basePath"
          placeholder="请输入服务器源码存放路径"
          maxlength="255"
        />
      </el-form-item>
    </el-form>

    <div slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取 消</el-button>
      <el-button type="primary" @click="handleSubmit" :loading="submitting">
        确 定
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
    return {
      localVisible: this.visible,
      submitting: false,
      formData: this.getDefaultForm(),
      formRules: {
        title: [
          { required: true, message: '请输入源码名称', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择分类', trigger: 'change' }
        ],
        currentVersion: [
          { required: true, message: '请输入版本号', trigger: 'blur' }
        ]
      }
    };
  },
  computed: {
    dialogTitle() {
      return this.mode === 'create' ? '新增源码' : '编辑源码';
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
        basePath: ''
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
        if (this.$refs.form) {
          this.$refs.form.clearValidate();
        }
      });
    },
    handleClose() {
      this.localVisible = false;
      this.$emit('close');
    },
    handlePreview() {
      if (this.formData.cover) {
        window.open(this.formData.cover, '_blank');
      } else {
        this.$message.warning('请先输入图片URL');
      }
    },
    async handleSubmit() {
      try {
        const valid = await this.$refs.form.validate();
        if (!valid) return;

        this.submitting = true;
        this.$emit('confirm', this.formData);
      } catch (error) {
        // 验证失败
      } finally {
        this.submitting = false;
      }
    }
  }
};
</script>

<style scoped>
.dialog-footer {
  text-align: right;
}
</style>
