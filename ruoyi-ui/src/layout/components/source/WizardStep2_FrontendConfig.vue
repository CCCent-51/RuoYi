<template>
  <div class="step-payment-config">
    <div class="config-container">
      <div class="form-item">
        <div class="form-label">支付界面扣款说明</div>
        <el-input
          v-model="config.deductionNote"
          type="textarea"
          :rows="3"
          placeholder="不设置将使用默认文案"
          class="form-input"
        />
      </div>

      <div class="form-row">
        <div class="form-col">
          <div class="form-label">货币单位</div>
          <el-input
            v-model="config.currencySymbol"
            placeholder="不设置将使用默认单位"
            class="form-input"
          />
        </div>
        <div class="form-col">
          <div class="form-label">支付价格</div>
          <el-input
            v-model="config.deductionAmount"
            placeholder="不设置将使用默认价格"
            class="form-input"
          />
        </div>
      </div>

      <div class="form-item">
        <div class="form-label">完成界面文案</div>
        <el-input
          v-model="config.successMessage"
          type="textarea"
          :rows="3"
          placeholder="不设置将使用默认文案"
          class="form-input"
        />
      </div>

      <div class="form-item">
        <div class="form-label">完成界面跳转地址</div>
        <el-input
          v-model="config.successRedirectUrl"
          placeholder="完成后跳转的地址，不设置将使用默认地址。例：https://www.google.com/"
          class="form-input"
        />
      </div>

      <div class="form-item">
        <div class="form-label">自定义验证码</div>
        <div class="verification-code-section">
          <div
            v-for="(code, index) in config.verificationCodes"
            :key="index"
            class="code-box"
            :class="{ active: activeCode === index }"
            @click="selectCode(index)"
          >
            {{ code }}
          </div>
        </div>
      </div>

      <div class="form-item checkbox-group">
        <el-checkbox v-model="config.enableLoginSync">
          开启登录同步 <i class="el-icon-info-outline info-icon"></i>
        </el-checkbox>
        <el-checkbox v-model="config.showExtraInfo">
          显示额外信息 <i class="el-icon-info-outline info-icon"></i>
        </el-checkbox>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'WizardStep2_PaymentConfig',
  props: ['domainData'],
  data() {
    return {
      activeCode: null,
      config: {
        deductionNote: '',
        currencySymbol: '',
        deductionAmount: '',
        successMessage: '',
        successRedirectUrl: '',
        verificationCodes: ['1', '2'],
        enableLoginSync: false,
        showExtraInfo: false
      }
    };
  },
  methods: {
    selectCode(index) {
      this.activeCode = this.activeCode === index ? null : index;
    }
  },
  watch: {
    config: {
      deep: true,
      handler(newVal) {
        this.$emit('update-data', 'step2_config', newVal);
      }
    }
  }
};
</script>

<style scoped lang="scss">
.step-payment-config {
  padding: 30px 20px;
  background-color: #fff;

  .config-container {
    max-width: 900px;
    margin: 0 auto;
  }

  .form-item {
    margin-bottom: 25px;
  }

  .form-label {
    font-size: 14px;
    color: #606266;
    margin-bottom: 12px;
  }

  .form-row {
    display: flex;
    gap: 20px;
    margin-bottom: 25px;
    .form-col {
      flex: 1;
    }
  }

  .form-input {
    ::v-deep .el-input__inner,
    ::v-deep .el-textarea__inner {
      border: 1px solid #dcdfe6;
      border-radius: 4px;
      padding: 10px 15px;
      &::placeholder {
        color: #c0c4cc;
      }
    }
  }

  .verification-code-section {
    display: flex;
    gap: 15px;
    .code-box {
      width: 45px;
      height: 45px;
      line-height: 45px;
      text-align: center;
      border: 1px solid #dcdfe6;
      border-radius: 4px;
      cursor: pointer;
      color: #606266;
      transition: all 0.2s;
      &:hover { border-color: #409eff; }
      &.active {
        border-color: #409eff;
        background-color: #fff;
        box-shadow: 0 0 4px rgba(64, 158, 255, 0.2);
      }
    }
  }

  .checkbox-group {
    display: flex;
    gap: 30px;
    margin-top: 30px;
    .info-icon {
      color: #333;
      font-weight: bold;
      margin-left: 4px;
    }
  }
}
</style>
