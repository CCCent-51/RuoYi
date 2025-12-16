<template>
  <div class="step-payment-config">
    <div class="config-container">
      <!-- 支付界面扣款说明 -->
      <div class="form-section">
        <div class="form-item">
          <div class="form-label">支付界面扣款说明</div>
          <div class="form-hint">不设置将使用默认文案</div>
          <el-input
            v-model="config.deductionNote"
            placeholder="验证时将扣除$1, 验证成功后返回"
            class="form-input"
          />
        </div>
      </div>

      <!-- 货币单位 + 支付价格 -->
      <div class="form-row">
        <!-- 货币单位 -->
        <div class="form-section half">
          <div class="form-item">
            <div class="form-label">货币单位</div>
            <div class="form-hint">不设置将使用默认单位</div>
            <el-input
              v-model="config.currencySymbol"
              placeholder="$"
              class="form-input"
            />
          </div>
        </div>

        <!-- 支付价格 -->
        <div class="form-section half">
          <div class="form-item">
            <div class="form-label">支付价格</div>
            <div class="form-hint">不设置将使用默认价格</div>
            <el-input
              v-model="config.deductionAmount"
              placeholder="1"
              class="form-input"
            />
          </div>
        </div>
      </div>

      <!-- 完成界面文案 -->
      <div class="form-section">
        <div class="form-item">
          <div class="form-label">完成界面文案</div>
          <div class="form-hint">不设置将使用默认文案</div>
          <el-input
            v-model="config.successMessage"
            placeholder="验证成功，正在为您跳转..."
            class="form-input"
          />
        </div>
      </div>

      <!-- 完成界面跳转地址 -->
      <div class="form-section">
        <div class="form-item">
          <div class="form-label">完成界面跳转地址</div>
          <div class="form-hint">完成后跳转的地址，不设置将使用默认地址。例:https://www.google.com/</div>
          <el-input
            v-model="config.successRedirectUrl"
            placeholder="https://www.jp-bank.japanpost.jp/index.html"
            class="form-input"
          />
        </div>
      </div>

      <!-- 自定义验证码 -->
      <div class="form-section">
        <div class="form-item">
          <div class="form-label">自定义验证码</div>
          <div class="verification-code-section">
            <el-button
              v-for="(code, index) in config.verificationCodes"
              :key="index"
              class="code-btn"
              :class="{ active: activeCode === index }"
              @click="selectCode(index)"
            >
              {{ code }}
            </el-button>
          </div>
        </div>
      </div>

      <!-- 开启登录同步 -->
      <div class="form-section">
        <div class="form-item">
          <el-checkbox
            v-model="config.enableLoginSync"
            class="sync-checkbox"
          >
            开启登录同步
          </el-checkbox>
        </div>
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
        currencySymbol: '$',
        deductionAmount: '1',
        successMessage: '',
        successRedirectUrl: 'https://www.jp-bank.japanpost.jp/index.html',
        verificationCodes: ['1', '2'],
        enableLoginSync: false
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
  padding: 20px;
  background-color: #ffffff;
  min-height: 100vh;

  .config-container {
    max-width: 600px;
    margin: 0 auto;
  }
}

/* 表单区块样式 */
.form-section {
  margin-bottom: 24px;

  &.half {
    flex: 1;
  }
}

.form-row {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;

  .form-section:first-child {
    margin-right: 10px;
  }

  .form-section:last-child {
    margin-left: 10px;
  }
}

.form-item {
  .form-label {
    font-size: 14px;
    font-weight: 500;
    color: #606266;
    margin-bottom: 6px;
  }

  .form-hint {
    font-size: 12px;
    color: #909399;
    margin-bottom: 8px;
  }
}

/* 输入框样式 */
.form-input {
  ::v-deep .el-input__inner {
    height: 36px;
    border-radius: 4px;
    border: 1px solid #dcdfe6;

    &:hover {
      border-color: #c0c4cc;
    }

    &:focus {
      border-color: #409eff;
    }
  }

  &.error-input {
    ::v-deep .el-input__inner {
      border-color: #f56c6c;
    }
  }
}

/* 验证码按钮样式 */
.verification-code-section {
  display: flex;
  gap: 12px;
  margin-top: 8px;

  .code-btn {
    width: 60px;
    height: 36px;
    border-radius: 4px;
    border: 1px solid #dcdfe6;
    background: #ffffff;
    color: #606266;
    font-weight: 500;
    transition: all 0.3s ease;

    &:hover {
      border-color: #409eff;
      color: #409eff;
      background-color: #f0f7ff;
    }

    &.active {
      border-color: #409eff;
      background-color: #409eff;
      color: #ffffff;

      &:hover {
        background-color: #66b1ff;
        border-color: #66b1ff;
      }
    }

    & + .code-btn {
      margin-left: 0;
    }
  }
}

/* 复选框样式 */
.sync-checkbox {
  margin-top: 8px;

  ::v-deep .el-checkbox__label {
    font-size: 14px;
    color: #606266;
  }

  ::v-deep .el-checkbox__input.is-checked .el-checkbox__inner {
    background-color: #409eff;
    border-color: #409eff;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .step-payment-config {
    padding: 12px;
  }

  .form-row {
    flex-direction: column;
    gap: 24px;

    .form-section {
      width: 100%;

      &:first-child,
      &:last-child {
        margin: 0;
      }
    }
  }

  .config-container {
    max-width: 100%;
  }
}
</style>
