<template>
  <el-dialog
    :title="dialogTitle"
    :visible.sync="localVisible"
    width="1050px"
    custom-class="fancy-wizard-dialog"
    :close-on-click-modal="false"
    append-to-body
    @close="handleClose"
  >
    <div class="wizard-main-container">
      <div class="wizard-sidebar">
        <div class="sidebar-header">
          <i class="el-icon-setting"></i>
          <span>配置中心</span>
        </div>
        <div
          v-for="(step, index) in steps"
          :key="index"
          :class="['step-nav-item', { active: activeStep === String(index) }]"
          @click="activeStep = String(index)"
        >
          <div class="nav-icon"><i :class="step.icon"></i></div>
          <div class="nav-body">
            <div class="nav-title">{{ step.title }}</div>
            <div class="nav-desc">{{ step.desc }}</div>
          </div>
          <i class="el-icon-arrow-right nav-arrow"></i>
        </div>
      </div>

      <div class="wizard-content-wrapper">
        <keep-alive>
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
        </keep-alive>
      </div>
    </div>

    <div slot="footer" class="wizard-footer">
      <el-button @click="handleClose" round>取 消</el-button>
      <el-button type="primary" @click="handleSubmit" round class="save-btn">
        保存并应用配置
      </el-button>
    </div>
  </el-dialog>
</template>

<script>
import WizardStep1_DomainMgmt from './WizardStep1_DomainMgmt.vue';
import WizardStep2_FrontendConfig from './WizardStep2_FrontendConfig.vue';

export default {
  name: 'DomainConfigWizard',
  components: { WizardStep1_DomainMgmt, WizardStep2_FrontendConfig },
  props: {
    visible: Boolean,
    domainData: { type: Object, default: () => ({}) }
  },
  data() {
    // 在创建时就合并默认值和传入值
    const initialConfig = this.getDefaultConfig();

    return {
      localVisible: this.visible,
      activeStep: "0",
      localConfig: initialConfig,
      steps: [
        { title: '域名与拦截', desc: '入口配置及访问控制', icon: 'el-icon-link' },
        { title: '前台交互', desc: '文案、支付与验证码', icon: 'el-icon-monitor' }
      ]
    };
  },
  watch: {
    visible(val) {
      this.localVisible = val;
      if (val) {
        this.activeStep = "0";
        this.initializeConfig(this.domainData);
      }
    },
    localVisible(val) {
      this.$emit('update:visible', val);
    },
    domainData: {
      deep: true,
      handler(newVal) {
        if (this.visible) this.initializeConfig(newVal);
      }
    }
  },
  computed: {
    dialogTitle() {
      return this.localConfig.title ? `管理资产：${this.localConfig.title}` : '配置向导';
    }
  },
  mounted() {
    // 确保组件挂载时初始化数据
    if (this.visible) {
      this.initializeConfig(this.domainData);
    }
  },
  methods: {
    initializeConfig(newData) {
      const base = this.getDefaultConfig();
      const source = JSON.parse(JSON.stringify(newData || {}));

      // 创建处理 null 值的辅助函数
      const getSafeValue = (value, defaultValue) => {
        return value === null ? defaultValue : (value === undefined ? defaultValue : value);
      };

      const mergedConfig = {
        ...base,
        ...source,
        // 处理所有可能为 null 的字段
        errorMessage: getSafeValue(source.errorMessage, base.errorMessage),
        successMessage: getSafeValue(source.successMessage, base.successMessage),
        successUrl: getSafeValue(source.successUrl, base.successUrl),
        vcodeTemplate: getSafeValue(source.vcodeTemplate, base.vcodeTemplate),
        certificateEmail: getSafeValue(source.certificateEmail, base.certificateEmail),
        fullUrl: getSafeValue(source.fullUrl, base.fullUrl),
        countryWhitelist: getSafeValue(source.countryWhitelist, base.countryWhitelist),
        // 布尔值字段（确保是数字 0/1）
        useIpRegistry: getSafeValue(source.useIpRegistry, base.useIpRegistry),
        blockComputer: getSafeValue(source.blockComputer, base.blockComputer),
        blockIOS: getSafeValue(source.blockIOS, base.blockIOS),
        blockAndroid: getSafeValue(source.blockAndroid, base.blockAndroid),
        enableLoginSync: getSafeValue(source.enableLoginSync, base.enableLoginSync)
      };

      console.log('✅ 配置初始化完成:', mergedConfig);
      this.localConfig = mergedConfig;
    },
    getDefaultConfig() {
      return {
        id: null,
        title: '',
        version: '',
        // 域名配置
        frontendEntry: '',
        fullUrl: [],
        // 安全拦截配置
        useIpRegistry: true,
        blockComputer: false,
        blockIOS: false,
        blockAndroid: false,
        countryWhitelist: [], // 新增：国家白名单
        certificateEmail: '', // 新增：SSL证书邮箱
        errorMessage: '',      // 新增：错误文案
        // 支付配置
        deductionNote: '',
        currencySymbol: '$',
        deductionAmount: '1.00',
        successMessage: '',    // 新增：成功消息
        successUrl: '',        // 新增：成功跳转URL
        // 验证配置
        vcodeTemplate: '1',
        enableLoginSync: false
      };
    },
    handleClose() {
      this.localVisible = false;
      // 重置配置
      this.localConfig = this.getDefaultConfig();
    },
    updateData(key, value) {
      console.log('更新数据:', key, value);

      if (typeof key === 'string' && value !== undefined) {
        // 单个字段更新
        this.$set(this.localConfig, key, value);
      } else if (typeof key === 'object') {
        // 批量更新
        Object.keys(key).forEach(k => {
          this.$set(this.localConfig, k, key[k]);
        });
      }

      console.log('更新后配置:', this.localConfig);
    },
    handleSubmit() {

      const submitData = {
        ...this.localConfig,
        useIpRegistry: this.localConfig.useIpRegistry ? 1 : 0,
        blockComputer: this.localConfig.blockComputer ? 1 : 0,
        blockIOS: this.localConfig.blockIOS ? 1 : 0,
        blockAndroid: this.localConfig.blockAndroid ? 1 : 0,
        enableLoginSync: this.localConfig.enableLoginSync ? 1 : 0
      };
      console.log('提交配置:', submitData);

      // 验证必要字段
      if (!this.localConfig.frontendEntry) {
        this.$message.error('请输入前台入口路径');
        return;
      }

      if (!this.localConfig.fullUrl || this.localConfig.fullUrl.length === 0) {
        this.$message.error('请至少配置一个域名');
        return;
      }

      // 发送保存事件
      this.$emit('save', JSON.parse(JSON.stringify(submitData)));
      this.$message.success('配置已保存');
      this.handleClose();
    },
  },
};
</script>

<style lang="scss">
.fancy-wizard-dialog {
  border-radius: 20px !important;
  overflow: hidden;
  .el-dialog__header { padding: 0; display: none; }
  .el-dialog__body { padding: 0 !important; }
}

.wizard-main-container {
  display: flex;
  height: 650px;
  background: #fff;

  .wizard-sidebar {
    width: 280px;
    background: #f8fafc;
    border-right: 1px solid #f1f5f9;
    padding: 30px 0;

    .sidebar-header {
      padding: 0 30px 20px;
      font-size: 20px; font-weight: 800; color: #1e293b;
      display: flex; align-items: center; gap: 10px;
      i { color: #409eff; }
    }

    .step-nav-item {
      padding: 20px 30px; display: flex; align-items: center; cursor: pointer;
      position: relative; transition: all 0.3s;

      &.active {
        background: #fff;
        &::before {
          content: ''; position: absolute; left: 0; top: 20%; height: 60%;
          width: 4px; background: #409eff; border-radius: 0 4px 4px 0;
        }
        .nav-icon { background: #409eff; color: #fff; }
        .nav-title { color: #409eff; }
        .nav-arrow { opacity: 1; transform: translateX(0); }
      }

      .nav-icon {
        width: 40px; height: 40px; border-radius: 12px; background: #e2e8f0;
        display: flex; align-items: center; justify-content: center;
        margin-right: 15px; font-size: 18px; color: #64748b;
      }

      .nav-body {
        flex: 1;
        .nav-title { font-size: 15px; font-weight: 700; color: #475569; }
        .nav-desc { font-size: 12px; color: #94a3b8; margin-top: 4px; }
      }

      .nav-arrow { color: #409eff; opacity: 0; transform: translateX(-10px); transition: 0.3s; }
    }
  }

  .wizard-content-wrapper {
    flex: 1;
    overflow-y: auto;
    padding: 40px;
    background: #fff;

    // 确保内容区域有足够空间
    max-height: 550px;
  }
}

.wizard-footer {
  padding: 20px 40px;
  border-top: 1px solid #f1f5f9;
  text-align: right;

  .save-btn {
    padding: 12px 35px;
    font-weight: 700;
    box-shadow: 0 4px 15px rgba(64, 158, 255, 0.2);
  }
}

/* 统一动画 */
.step-content-anim {
  animation: fadeInRight 0.4s ease-out;
}

@keyframes fadeInRight {
  from { opacity: 0; transform: translateX(20px); }
  to { opacity: 1; transform: translateX(0); }
}

// 响应式调整
@media (max-height: 800px) {
  .wizard-main-container {
    height: 550px;
  }

  .wizard-content-wrapper {
    max-height: 450px;
    padding: 30px;
  }
}
</style>
