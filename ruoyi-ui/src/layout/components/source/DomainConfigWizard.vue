<template>
  <el-dialog
    :title="'配置 '+domainData.title"
    :visible.sync="localVisible"
    width="900px"
    :close-on-click-modal="false"
    append-to-body
    @close="handleClose"
  >
    <el-menu :default-active="activeStep" class="el-menu-demo" mode="horizontal" @select="handleSelect">
      <el-menu-item index="0">域名管理</el-menu-item>
      <el-menu-item index="1">前台配置</el-menu-item>
    </el-menu>
    <div class="wizard-content">
      <WizardStep1_DomainMgmt
        v-if="activeStep === '0'"
        :domain-data="localConfig"
        @update-data="updateData"
      />

      <WizardStep2_FrontendConfig
        v-else-if="activeStep === '1'"
        :domain-data="localConfig"
        @update-data="updateData"
      />
    </div>

    <span slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取 消</el-button>
      <el-button type="success" @click="handleSubmit">提 交</el-button>
    </span>
  </el-dialog>
</template>

<script>
import WizardStep1_DomainMgmt from './WizardStep1_DomainMgmt.vue';
import WizardStep2_FrontendConfig from './WizardStep2_FrontendConfig.vue';

export default {
  name: 'DomainConfigWizard',
  components: {
    WizardStep1_DomainMgmt,
    WizardStep2_FrontendConfig,
  },
  props: {
    visible: {
      type: Boolean,
      default: false,
    },
    domainData: {
      type: Object,
      default: () => ({}),
    },
  },
  data() {
    return {
      localVisible: this.visible,
      activeStep: "0",
      // 删除 internalData，统一使用 localConfig
      localConfig: this.getDefaultConfig(), // 初始化为默认配置
      isDataReady: false,
    };
  },
  watch: {
    visible(val) {
      if (val) {
        this.activeStep = "0";
        this.localVisible = val;
        // 打开时重新初始化数据
        this.initializeConfig(this.domainData);
      }
    },
    localVisible(newVal) {
      this.$emit('update:visible', newVal);
    },
    domainData: {
      deep: true,
      immediate: true,
      handler(newVal) {
        this.initializeConfig(newVal);
      }
    }
  },
  computed: {
    dialogTitle() {
      if (!this.isDataReady) return '配置向导';
      return this.localConfig?.title ? `配置 - ${this.localConfig.title}` : '新建配置';
    }
  },
  methods: {
    initializeConfig(newData) {
      this.isDataReady = false;

      if (!newData || Object.keys(newData).length === 0) {
        this.localConfig = this.getDefaultConfig();
      } else {
        // 深拷贝传入的数据
        this.localConfig = {
          ...this.getDefaultConfig(), // 先使用默认值
          ...JSON.parse(JSON.stringify(newData)) // 再用传入数据覆盖
        };
      }
      this.isDataReady = true;
    },
    getDefaultConfig() {
      return {
        id: null,
        title: '',
        version: '',
        frontendEntry: '',
        frontendUrl: [],
        countryWhitelist: [],
        useIpRegistry: false,
        blockComputer: false,
        blockIOS: false,
        blockAndroid: false,
        certificateEmail: '',
        errorMessage: '',
        deductionNote: '',
        currencySymbol: '$',
        deductionAmount: '1',
        successMessage: '',
        successRedirectUrl: '',
        verificationCodes: [],
        enableLoginSync: false
      };
    },
    handleSelect(key, keyPath) {
      this.activeStep = key
    },
    handleClose() {
      this.$emit('update:visible', false);
    },
    updateData(key, value) {
      // 接收子组件更新的数据
      this.$set(this.localConfig, key, value);
    },
    handleSubmit() {
      this.$emit('save', this.localConfig);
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
.dialog-footer {
  min-width: 100px; /* 统一按钮宽度 */
}
</style>
