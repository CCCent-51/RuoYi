<template>
  <el-dialog
    title="域名配置"
    :visible.sync="visible"
    width="900px"
    :close-on-click-modal="false"
    append-to-body
    @close="handleClose"
  >
    <el-steps :active="activeStep" simple finish-status="success" style="margin-bottom: 20px;">
      <el-step title="域名管理" icon="el-icon-s-operation"></el-step>
      <el-step title="前台配置" icon="el-icon-setting"></el-step>
      <el-step title="提交" icon="el-icon-upload"></el-step>
    </el-steps>

    <div class="wizard-content">
      <WizardStep1_DomainMgmt
        v-if="activeStep === 0"
        :domain-data="internalData"
        @update-data="updateData"
      />

      <WizardStep2_FrontendConfig
        v-else-if="activeStep === 1"
        :domain-data="internalData"
        @update-data="updateData"
      />

      <WizardStep3_Submit v-else-if="activeStep === 2" />
    </div>

    <span slot="footer" class="dialog-footer">
      <el-button @click="prevStep" :disabled="activeStep === 0">上 一 页</el-button>

      <el-button v-if="activeStep < 2" type="primary" @click="nextStep">下 一 页 →</el-button>

      <el-button v-else type="success" @click="handleSubmit">提 交 <i class="el-icon-check"></i></el-button>
    </span>
  </el-dialog>
</template>

<script>
import WizardStep1_DomainMgmt from './WizardStep1_DomainMgmt.vue';
import WizardStep2_FrontendConfig from './WizardStep2_FrontendConfig.vue';
import WizardStep3_Submit from './WizardStep3_Submit.vue';

export default {
  name: 'DomainConfigWizard',
  components: {
    WizardStep1_DomainMgmt,
    WizardStep2_FrontendConfig,
    WizardStep3_Submit,
  },
  props: {
    visible: {
      type: Boolean,
      default: false,
    },
    domainData: { // 接收父组件传递过来的卡片数据
      type: Object,
      default: () => ({}),
    },
  },
  data() {
    return {
      activeStep: 0,
      internalData: {}, // 用于存储配置过程中修改的数据
    };
  },
  watch: {
    visible(val) {
      if (val) {
        // 弹窗打开时，重置步骤并初始化内部数据
        this.activeStep = 0;
        this.internalData = JSON.parse(JSON.stringify(this.domainData)); // 深拷贝初始数据
      }
    },
  },
  methods: {
    handleClose() {
      this.$emit('update:visible', false);
    },
    updateData(key, value) {
      // 接收子组件更新的数据
      this.$set(this.internalData, key, value);
    },
    nextStep() {
      // 可以在这里添加当前步骤的表单验证逻辑
      if (this.activeStep < 2) {
        this.activeStep++;
      }
    },
    prevStep() {
      if (this.activeStep > 0) {
        this.activeStep--;
      }
    },
    handleSubmit() {
      console.log('Final Configuration Data:', this.internalData);
      this.$message.success('配置已提交！');
      this.handleClose();
    },
  },
};
</script>

<style scoped>
.wizard-content {
  min-height: 400px;
}
.dialog-footer .el-button {
  min-width: 100px; /* 统一按钮宽度 */
}
</style>
