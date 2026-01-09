<template>
  <el-dialog
    :visible.sync="localVisible"
    :title="isEdit ? '编辑验证码模板' : '新增验证码模板'"
    width="850px"
    append-to-body
    @close="handleClose"
    class="template-editor-dialog"
  >
    <div class="editor-container">
      <!-- 左侧：图片上传区域 -->
      <div class="upload-section">
        <div class="upload-header">
          <h4>选择图片</h4>
          <p class="upload-tip">下方会显示识别的卡类型</p>
        </div>

        <div class="upload-area" @click="triggerFileInput" :class="{ 'has-image': imageUrl }">
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            style="display: none"
            @change="handleImageUpload"
          />

          <div v-if="!imageUrl" class="upload-placeholder">
            <i class="el-icon-upload" style="font-size: 40px; color: #c0c4cc; margin-bottom: 10px;"></i>
            <p style="color: #8c939d; font-size: 12px;">点击上传图片</p>
            <p style="color: #a8abb2; font-size: 11px; margin-top: 5px;">支持 JPG, PNG, GIF 格式</p>
          </div>

          <div v-else class="image-preview">
            <img :src="imageUrl" alt="模板图片" />
            <div class="image-overlay">
              <i class="el-icon-view"></i>
            </div>
          </div>
        </div>

        <div class="image-actions" v-if="imageUrl">
          <el-button size="small" @click="triggerFileInput">更换图片</el-button>
          <el-button size="small" type="danger" @click="removeImage">删除图片</el-button>
        </div>

        <div class="card-type-display" v-if="cardType">
          <div class="card-type-label">识别卡类型：</div>
          <el-tag type="success" size="small">{{ cardType }}</el-tag>
        </div>
      </div>

      <!-- 右侧：表单区域 -->
      <div class="form-section">
        <el-form
          ref="form"
          :model="form"
          :rules="rules"
          label-width="120px"
          label-position="left"
          class="compact-form"
        >
          <div class="form-section-title">模板配置</div>

          <el-form-item label="模板名称" prop="templateName">
            <el-input
              v-model="form.templateName"
              placeholder="如：自定义验证码1"
              maxlength="100"
              size="medium"
            />
          </el-form-item>

          <el-form-item label="后台按钮名" prop="buttonText">
            <el-input
              v-model="form.buttonText"
              placeholder="后台按钮名"
              maxlength="50"
              size="medium"
            />
          </el-form-item>

          <el-form-item label="页面标题" prop="title">
            <el-input
              v-model="form.title"
              placeholder="页面标题"
              maxlength="200"
              size="medium"
            />
          </el-form-item>

          <el-form-item label="描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="2"
              placeholder="标题下的描述，空则隐藏"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <div class="form-section-title">输入框配置</div>

          <el-form-item label="输入框1标题" prop="input1Title">
            <el-input
              v-model="form.input1Title"
              placeholder="输入框1的标题（必填）"
              maxlength="100"
              size="medium"
            />
            <span class="field-hint">输入框1的标题，必填</span>
          </el-form-item>

          <el-form-item label="输入框2标题" prop="input2Title">
            <el-input
              v-model="form.input2Title"
              placeholder="输入框2的标题（空则隐藏）"
              maxlength="100"
              size="medium"
            />
            <span class="field-hint">留空则隐藏此输入框</span>
          </el-form-item>

          <el-form-item label="输入框3标题" prop="input3Title">
            <el-input
              v-model="form.input3Title"
              placeholder="输入框3的标题（空则隐藏）"
              maxlength="100"
              size="medium"
            />
            <span class="field-hint">留空则隐藏此输入框</span>
          </el-form-item>

          <el-form-item label="出生年月标题" prop="birthdayTitle">
            <el-input
              v-model="form.birthdayTitle"
              placeholder="出生年月标题（空则隐藏）"
              maxlength="100"
              size="medium"
            />
            <span class="field-hint">留空则隐藏出生日期选择</span>
          </el-form-item>

          <el-form-item label="提交按钮文本" prop="submitText">
            <el-input
              v-model="form.submitText"
              placeholder="默认为 Submit"
              maxlength="50"
              size="medium"
            />
          </el-form-item>

          <el-form-item label="错误提示" prop="errorMessage">
            <el-input
              v-model="form.errorMessage"
              type="textarea"
              :rows="2"
              placeholder="当拒绝通过时提示的内容"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>
    </div>

    <div slot="footer" class="dialog-footer">
      <el-button @click="handleReset" size="medium">重 置</el-button>
      <el-button type="danger" @click="handleSubmit" size="medium" :loading="submitting">提 交</el-button>
    </div>
  </el-dialog>
</template>

<script>
import { saveVcodeTemplate, updateVcodeTemplate } from '@/api/system/vcodeTemplate';

export default {
  name: 'TemplateEditor',
  props: {
    visible: Boolean,
    template: Object
  },
  data() {
    return {
      localVisible: this.visible,
      form: this.getDefaultForm(),
      imageUrl: '',
      cardType: '',
      submitting: false,
      rules: {
        templateName: [
          { required: true, message: '请输入模板名称', trigger: 'blur' }
        ],
        buttonText: [
          { required: true, message: '请输入后台按钮名', trigger: 'blur' }
        ],
        title: [
          { required: true, message: '请输入页面标题', trigger: 'blur' }
        ],
        input1Title: [
          { required: true, message: '请输入输入框1标题', trigger: 'blur' }
        ]
      }
    };
  },
  computed: {
    isEdit() {
      return !!this.template && !!this.template.id;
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
        templateName: '',
        buttonText: '',
        title: '',
        description: '',
        input1Title: '',
        input2Title: '',
        input3Title: '',
        birthdayTitle: '',
        submitText: 'Submit',
        errorMessage: ''
      };
    },
    initializeForm() {
      if (this.template) {
        this.form = { ...this.getDefaultForm(), ...this.template };
        // 如果有图片URL，设置图片预览
        if (this.template.imageUrl) {
          this.imageUrl = this.template.imageUrl;
        }
        if (this.template.cardType) {
          this.cardType = this.template.cardType;
        }
      } else {
        this.form = this.getDefaultForm();
        this.imageUrl = '';
        this.cardType = '';
      }
    },
    triggerFileInput() {
      this.$refs.fileInput.click();
    },
    handleImageUpload(event) {
      const file = event.target.files[0];
      if (!file) return;

      // 验证文件类型
      if (!file.type.match('image.*')) {
        this.$message.error('请选择图片文件');
        return;
      }

      // 验证文件大小（限制2MB）
      if (file.size > 2 * 1024 * 1024) {
        this.$message.error('图片大小不能超过2MB');
        return;
      }

      // 创建图片预览
      const reader = new FileReader();
      reader.onload = (e) => {
        this.imageUrl = e.target.result;
        // 这里可以调用API识别卡类型
        this.simulateCardTypeRecognition(file);
      };
      reader.readAsDataURL(file);

      // 重置文件输入
      event.target.value = '';
    },
    simulateCardTypeRecognition(file) {
      // 模拟识别卡类型
      const cardTypes = ['Visa', 'MasterCard', 'American Express', 'JCB', 'UnionPay'];
      const randomType = cardTypes[Math.floor(Math.random() * cardTypes.length)];

      setTimeout(() => {
        this.cardType = randomType;
        this.$message.success(`识别到卡类型: ${randomType}`);
      }, 1000);
    },
    removeImage() {
      this.imageUrl = '';
      this.cardType = '';
    },
    handleClose() {
      this.localVisible = false;
    },
    handleReset() {
      if (this.isEdit) {
        this.initializeForm(); // 重置为原始模板数据
      } else {
        this.form = this.getDefaultForm();
        this.imageUrl = '';
        this.cardType = '';
      }
      this.$refs.form.clearValidate();
    },
    async handleSubmit() {
      this.submitting = true;
      try {
        await this.$refs.form.validate();

        // 准备提交数据
        const submitData = {
          ...this.form,
          imageUrl: this.imageUrl,
          cardType: this.cardType
        };

        if (this.isEdit) {
          await updateVcodeTemplate(submitData);
          this.$message.success('更新成功');
        } else {
          await saveVcodeTemplate(submitData);
          this.$message.success('新增成功');
        }

        this.$emit('save');
        this.handleClose();
      } catch (error) {
        if (error !== 'validateError') {
          this.$message.error(this.isEdit ? '更新失败' : '新增失败');
        }
      } finally {
        this.submitting = false;
      }
    }
  }
};
</script>

<style lang="scss" scoped>
.template-editor-dialog {
  .el-dialog__body {
    padding: 0 !important;
  }

  .dialog-footer {
    padding: 20px 24px;
    border-top: 1px solid #e8e8e8;
    text-align: center;

    .el-button {
      min-width: 100px;
      font-weight: 500;
    }

    .el-button--danger {
      background: #f5222d;
      border-color: #f5222d;

      &:hover {
        background: #ff4d4f;
        border-color: #ff4d4f;
      }
    }
  }
}

.editor-container {
  display: flex;
  min-height: 550px;
  background: #fff;
}

.upload-section {
  width: 320px;
  border-right: 1px solid #f0f0f0;
  padding: 24px;
  display: flex;
  flex-direction: column;
  background: #fafafa;

  .upload-header {
    margin-bottom: 20px;

    h4 {
      margin: 0 0 8px 0;
      font-size: 16px;
      font-weight: 600;
      color: #262626;
    }

    .upload-tip {
      margin: 0;
      font-size: 12px;
      color: #8c8c8c;
    }
  }

  .upload-area {
    width: 100%;
    height: 240px;
    border: 2px dashed #d9d9d9;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s;
    overflow: hidden;
    position: relative;

    &:hover {
      border-color: #409eff;
      background: #f0f9ff;
    }

    &.has-image {
      border-style: solid;
      border-color: #e8e8e8;
    }

    .upload-placeholder {
      text-align: center;
      color: #bfbfbf;
    }

    .image-preview {
      width: 100%;
      height: 100%;
      position: relative;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }

      .image-overlay {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(0, 0, 0, 0.3);
        display: flex;
        align-items: center;
        justify-content: center;
        opacity: 0;
        transition: opacity 0.3s;

        i {
          color: white;
          font-size: 24px;
        }
      }

      &:hover .image-overlay {
        opacity: 1;
      }
    }
  }

  .image-actions {
    margin-top: 16px;
    display: flex;
    gap: 8px;

    .el-button {
      flex: 1;
    }
  }

  .card-type-display {
    margin-top: 20px;
    padding: 12px;
    background: #fff;
    border-radius: 6px;
    border: 1px solid #f0f0f0;

    .card-type-label {
      font-size: 13px;
      color: #595959;
      margin-bottom: 6px;
    }
  }
}

.form-section {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  max-height: 550px;

  .form-section-title {
    font-size: 15px;
    font-weight: 600;
    color: #262626;
    margin: 20px 0 16px 0;
    padding-bottom: 8px;
    border-bottom: 1px solid #f0f0f0;

    &:first-child {
      margin-top: 0;
    }
  }

  .compact-form {
    .el-form-item {
      margin-bottom: 20px;

      &:last-child {
        margin-bottom: 0;
      }
    }

    .el-form-item__label {
      font-weight: 500;
      color: #434343;
    }

    .field-hint {
      display: block;
      font-size: 12px;
      color: #8c8c8c;
      margin-top: 4px;
    }

    .el-textarea__inner {
      resize: vertical;
      min-height: 60px;
    }
  }
}
</style>
